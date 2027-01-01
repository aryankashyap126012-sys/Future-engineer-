package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceRecordEntity
import com.example.data.AttendanceStatus
import com.example.data.CertificateEntity
import com.example.data.CurriculumTemplates
import com.example.data.GoalEntity
import com.example.data.ProjectEntity
import com.example.ui.FolioUiState

@Composable
fun DossierScreen(
    state: FolioUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onUpsertCertificate: (CertificateEntity) -> Unit,
    onDeleteCertificate: (CertificateEntity) -> Unit,
    onQuickLogAttendance: (AttendanceStatus, String, String) -> Unit,
    onUpsertAttendance: (AttendanceRecordEntity) -> Unit,
    onDeleteAttendance: (AttendanceRecordEntity) -> Unit,
    onUpsertProject: (ProjectEntity) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onUpsertGoal: (GoalEntity) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingCert by remember { mutableStateOf<CertificateEntity?>(null) }
    var showCertDialog by remember { mutableStateOf(false) }

    var editingAttendance by remember { mutableStateOf<AttendanceRecordEntity?>(null) }
    var prefillDate by remember { mutableStateOf<String?>(null) }
    var showAttendanceDialog by remember { mutableStateOf(false) }

    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var showProjectDialog by remember { mutableStateOf(false) }

    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }

    val subTabs = listOf("Certs", "Attend", "Projects", "Goals")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedSubTab) {
                        0 -> { editingCert = null; showCertDialog = true }
                        1 -> { editingAttendance = null; prefillDate = CurriculumTemplates.todayKey(); showAttendanceDialog = true }
                        2 -> { editingProject = null; showProjectDialog = true }
                        else -> { editingGoal = null; showGoalDialog = true }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("dossier_add_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add ${subTabs[selectedSubTab]}")
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Personal Dossier",
                            style = MaterialTheme.typography.headlineLarge,
                        )
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        subTabs.forEachIndexed { index, label ->
                            SegmentedButton(
                                selected = selectedSubTab == index,
                                onClick = { onSelectSubTab(index) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = subTabs.size),
                                modifier = Modifier.testTag("dossier_tab_${label.lowercase()}"),
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }

                when (selectedSubTab) {
                    0 -> CertificatesSection(
                        certificates = state.certificates,
                        onAddClick = { editingCert = null; showCertDialog = true },
                        onEditClick = { editingCert = it; showCertDialog = true },
                        onDeleteClick = onDeleteCertificate,
                    )
                    1 -> AttendanceSection(
                        records = state.attendance,
                        onQuickLog = { status ->
                            onQuickLogAttendance(status, "Daily Class", CurriculumTemplates.todayKey())
                        },
                        onDayClick = { iso ->
                            val existing = state.attendance.firstOrNull { it.date == iso }
                            editingAttendance = existing
                            prefillDate = iso
                            showAttendanceDialog = true
                        },
                        onEditClick = {
                            editingAttendance = it
                            prefillDate = it.date
                            showAttendanceDialog = true
                        },
                        onDeleteClick = onDeleteAttendance,
                    )
                    2 -> ProjectsSection(
                        projects = state.projects,
                        onAddClick = { editingProject = null; showProjectDialog = true },
                        onEditClick = { editingProject = it; showProjectDialog = true },
                        onDeleteClick = onDeleteProject,
                    )
                    else -> GoalsSection(
                        goals = state.goals,
                        onAddClick = { editingGoal = null; showGoalDialog = true },
                        onEditClick = { editingGoal = it; showGoalDialog = true },
                        onUpdateGoal = onUpsertGoal,
                        onDeleteClick = onDeleteGoal,
                    )
                }
            }
        }
    }

    if (showCertDialog) {
        CertificateEditorDialog(
            initial = editingCert,
            onDismiss = { showCertDialog = false },
            onSave = {
                onUpsertCertificate(it)
                showCertDialog = false
            },
        )
    }

    if (showAttendanceDialog) {
        AttendanceEditorDialog(
            initial = editingAttendance,
            defaultDate = prefillDate ?: CurriculumTemplates.todayKey(),
            onDismiss = { showAttendanceDialog = false },
            onSave = {
                onUpsertAttendance(it)
                showAttendanceDialog = false
            },
        )
    }

    if (showProjectDialog) {
        ProjectEditorDialog(
            initial = editingProject,
            onDismiss = { showProjectDialog = false },
            onSave = {
                onUpsertProject(it)
                showProjectDialog = false
            },
        )
    }

    if (showGoalDialog) {
        GoalEditorDialog(
            initial = editingGoal,
            onDismiss = { showGoalDialog = false },
            onSave = {
                onUpsertGoal(it)
                showGoalDialog = false
            },
        )
    }
}
