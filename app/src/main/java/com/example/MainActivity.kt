package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CurriculumTemplates
import com.example.data.FolioDatabase
import com.example.data.FolioRepository
import com.example.ui.FolioViewModel
import com.example.ui.components.AdBannerSafeZone
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.RewardedTipDialog
import com.example.ui.screens.DailyGoalsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DossierScreen
import com.example.ui.screens.ProfileEditorDialog
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.FolioTheme

private enum class FolioDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    DAILY("Daily", Icons.Rounded.TaskAlt, Icons.Outlined.TaskAlt, "nav_daily"),
    ROADMAP("Roadmap", Icons.Rounded.Map, Icons.Outlined.Map, "nav_roadmap"),
    DOSSIER("Dossier", Icons.Rounded.FolderCopy, Icons.Outlined.FolderCopy, "nav_dossier"),
    TOOLS("Tools", Icons.Rounded.Build, Icons.Outlined.Build, "nav_tools"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = FolioDatabase.getInstance(applicationContext)
        val repository = FolioRepository(db.folioDao())

        setContent {
            val viewModel: FolioViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { FolioViewModel(repository) }
                }
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val confettiBurstId by viewModel.confettiBurstId.collectAsStateWithLifecycle()

            val darkTheme = when (state.profile.darkModePreference) {
                1 -> false
                2 -> true
                else -> isSystemInDarkTheme()
            }

            FolioTheme(darkTheme = darkTheme) {
                FolioAppShell(
                    viewModel = viewModel,
                    state = state,
                    confettiBurstId = confettiBurstId,
                )
            }
        }
    }
}

@Composable
private fun FolioAppShell(
    viewModel: FolioViewModel,
    state: com.example.ui.FolioUiState,
    confettiBurstId: Int,
) {
    var currentTab by rememberSaveable { mutableStateOf(FolioDestination.HOME) }
    var dossierSubTab by rememberSaveable { mutableIntStateOf(0) }
    var showProfileEditor by remember { mutableStateOf(false) }
    var showRewardDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back press from secondary tabs returns to Home smoothly
    BackHandler(enabled = currentTab != FolioDestination.HOME) {
        currentTab = FolioDestination.HOME
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 700.dp

            Box(modifier = Modifier.fillMaxSize()) {
                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars),
                    ) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            FolioDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                        Scaffold(
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.background,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(WindowInsets.navigationBars),
                                ) {
                                    AdBannerSafeZone()
                                }
                            },
                        ) { innerPadding ->
                            FolioContentHost(
                                currentTab = currentTab,
                                state = state,
                                viewModel = viewModel,
                                dossierSubTab = dossierSubTab,
                                onSelectDossierSubTab = { dossierSubTab = it },
                                onNavigateTab = { currentTab = it },
                                onEditProfile = { showProfileEditor = true },
                                onOpenRewardDialog = { showRewardDialog = true },
                                modifier = Modifier.padding(innerPadding),
                            )
                        }
                    }
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.statusBars,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 3.dp,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(WindowInsets.navigationBars),
                                ) {
                                    AdBannerSafeZone()
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        tonalElevation = 0.dp,
                                    ) {
                                        FolioDestination.entries.forEach { dest ->
                                            val selected = currentTab == dest
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { currentTab = dest },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label,
                                                    )
                                                },
                                                label = { Text(dest.label, maxLines = 1) },
                                                modifier = Modifier.testTag(dest.testTag),
                                            )
                                        }
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        FolioContentHost(
                            currentTab = currentTab,
                            state = state,
                            viewModel = viewModel,
                            dossierSubTab = dossierSubTab,
                            onSelectDossierSubTab = { dossierSubTab = it },
                            onNavigateTab = { currentTab = it },
                            onEditProfile = { showProfileEditor = true },
                            onOpenRewardDialog = { showRewardDialog = true },
                            modifier = Modifier.padding(innerPadding),
                        )
                    }
                }

                // Fullscreen non-blocking confetti particle celebration overlay
                ConfettiBurstOverlay(burstId = confettiBurstId)
            }
        }
    }

    if (showProfileEditor) {
        ProfileEditorDialog(
            initial = state.profile,
            onDismiss = { showProfileEditor = false },
            onSave = {
                viewModel.saveProfile(it)
                showProfileEditor = false
            },
        )
    }

    if (showRewardDialog) {
        val tipIndex = state.profile.bonusTipsUnlocked % CurriculumTemplates.bonusTips.size
        RewardedTipDialog(
            unlockedTip = CurriculumTemplates.bonusTips[tipIndex],
            onDismiss = { showRewardDialog = false },
            onClaimReward = {
                viewModel.grantAdReward()
                showRewardDialog = false
            },
        )
    }
}

@Composable
private fun FolioContentHost(
    currentTab: FolioDestination,
    state: com.example.ui.FolioUiState,
    viewModel: FolioViewModel,
    dossierSubTab: Int,
    onSelectDossierSubTab: (Int) -> Unit,
    onNavigateTab: (FolioDestination) -> Unit,
    onEditProfile: () -> Unit,
    onOpenRewardDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Crossfade(
        targetState = currentTab,
        animationSpec = tween(durationMillis = 220),
        modifier = modifier.fillMaxSize(),
        label = "tab_crossfade",
    ) { tab ->
        when (tab) {
            FolioDestination.HOME -> DashboardScreen(
                state = state,
                onToggleDailyTask = viewModel::toggleDailyTask,
                onOpenDailyTab = { onNavigateTab(FolioDestination.DAILY) },
                onOpenDossierTab = { sub ->
                    onSelectDossierSubTab(sub)
                    onNavigateTab(FolioDestination.DOSSIER)
                },
                onOpenRoadmapTab = { onNavigateTab(FolioDestination.ROADMAP) },
                onEditProfile = onEditProfile,
                onOpenRewardDialog = onOpenRewardDialog,
                onLoadSampleData = viewModel::loadSamplePortfolio,
            )
            FolioDestination.DAILY -> DailyGoalsScreen(
                state = state,
                onToggleTask = viewModel::toggleDailyTask,
                onAddCustomTask = viewModel::addCustomDailyTask,
                onDeleteTask = viewModel::deleteDailyTask,
                onOpenRewardDialog = onOpenRewardDialog,
            )
            FolioDestination.ROADMAP -> RoadmapScreen(
                state = state,
                onUpdateBranchAndRole = viewModel::updateBranchAndRole,
                onToggleMilestone = viewModel::toggleRoadmapMilestone,
            )
            FolioDestination.DOSSIER -> DossierScreen(
                state = state,
                selectedSubTab = dossierSubTab,
                onSelectSubTab = onSelectDossierSubTab,
                onUpsertCertificate = viewModel::upsertCertificate,
                onDeleteCertificate = viewModel::deleteCertificate,
                onQuickLogAttendance = viewModel::quickLogAttendance,
                onUpsertAttendance = viewModel::upsertAttendance,
                onDeleteAttendance = viewModel::deleteAttendance,
                onUpsertProject = viewModel::upsertProject,
                onDeleteProject = viewModel::deleteProject,
                onUpsertGoal = viewModel::upsertGoal,
                onDeleteGoal = viewModel::deleteGoal,
            )
            FolioDestination.TOOLS -> ToolsScreen(
                state = state,
                exportSummary = viewModel.buildExportSummary(state),
                onSetDarkMode = viewModel::setDarkModePreference,
                onLoadSampleData = viewModel::loadSamplePortfolio,
                onResetAllData = viewModel::resetAllData,
            )
        }
    }
}
