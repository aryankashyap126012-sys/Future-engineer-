package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumTemplates
import com.example.data.EngineeringBranch
import com.example.data.MilestoneState
import com.example.data.RoadmapMilestoneEntity
import com.example.data.parseBranch
import com.example.ui.FolioUiState
import com.example.ui.theme.StatusPresent

@Composable
fun RoadmapScreen(
    state: FolioUiState,
    onUpdateBranchAndRole: (EngineeringBranch, Int, String) -> Unit,
    onToggleMilestone: (RoadmapMilestoneEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = state.profile
    val selectedBranch = parseBranch(profile.branch)
    val roles = remember(selectedBranch) {
        CurriculumTemplates.dreamRolesByBranch[selectedBranch].orEmpty()
    }
    val milestones = state.roadmap
    val firstIncompleteIdx = milestones.indexOfFirst { !it.isCompleted }
    val completedCount = milestones.count { it.isCompleted }
    val totalCount = milestones.size.coerceAtLeast(1)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Smart Roadmap",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "Tailored milestones from campus to ${profile.roleTitle.ifBlank { "your dream role" }}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Branch, Semester & Dream Role Picker Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Branch", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            EngineeringBranch.entries.forEach { branch ->
                                FilterChip(
                                    selected = branch == selectedBranch,
                                    onClick = {
                                        val nextRole = CurriculumTemplates.dreamRolesByBranch[branch]?.firstOrNull() ?: profile.roleTitle
                                        onUpdateBranchAndRole(branch, profile.semester, nextRole)
                                    },
                                    label = { Text(branch.code) },
                                    modifier = Modifier.testTag("branch_chip_${branch.code.lowercase()}"),
                                )
                            }
                        }

                        Text("Current Semester", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            (1..8).forEach { sem ->
                                FilterChip(
                                    selected = profile.semester == sem,
                                    onClick = { onUpdateBranchAndRole(selectedBranch, sem, profile.roleTitle) },
                                    label = { Text("Sem $sem") },
                                )
                            }
                        }

                        Text("Dream Role", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            roles.forEach { role ->
                                FilterChip(
                                    selected = profile.roleTitle == role,
                                    onClick = { onUpdateBranchAndRole(selectedBranch, profile.semester, role) },
                                    label = { Text(role) },
                                )
                            }
                        }
                    }
                }
            }

            // Progress summary strip
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${selectedBranch.displayName} Track",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "$completedCount / ${milestones.size} done",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { completedCount.toFloat() / totalCount.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                    }
                }
            }

            // Step-by-step Milestones: Completed / In Progress / Locked
            itemsIndexed(milestones, key = { _, item -> item.id }) { idx, item ->
                val stateLabel = when {
                    item.isCompleted -> MilestoneState.COMPLETED
                    idx == firstIncompleteIdx || idx == 0 && firstIncompleteIdx == 0 -> MilestoneState.IN_PROGRESS
                    else -> MilestoneState.LOCKED
                }
                val isInteractive = stateLabel != MilestoneState.LOCKED || idx <= firstIncompleteIdx + 1
                RoadmapStepCard(
                    item = item,
                    milestoneState = stateLabel,
                    onClick = { if (isInteractive || item.isCompleted) onToggleMilestone(item) },
                )
            }
        }
    }
}

@Composable
private fun RoadmapStepCard(
    item: RoadmapMilestoneEntity,
    milestoneState: MilestoneState,
    onClick: () -> Unit,
) {
    val accent = when (milestoneState) {
        MilestoneState.COMPLETED -> StatusPresent
        MilestoneState.IN_PROGRESS -> MaterialTheme.colorScheme.secondary
        MilestoneState.LOCKED -> MaterialTheme.colorScheme.outline
    }
    val icon = when (milestoneState) {
        MilestoneState.COMPLETED -> Icons.Rounded.CheckCircle
        MilestoneState.IN_PROGRESS -> Icons.Rounded.PlayCircle
        MilestoneState.LOCKED -> Icons.Rounded.Lock
    }
    val container = when (milestoneState) {
        MilestoneState.COMPLETED -> MaterialTheme.colorScheme.surface
        MilestoneState.IN_PROGRESS -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
        MilestoneState.LOCKED -> MaterialTheme.colorScheme.surfaceContainerLow
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("roadmap_step_${item.stepOrder}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(
            width = if (milestoneState == MilestoneState.IN_PROGRESS) 1.5.dp else 1.dp,
            color = if (milestoneState == MilestoneState.IN_PROGRESS) accent.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = milestoneState.label,
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "STEP ${item.stepOrder} • ${item.category.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = milestoneState.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${item.skillCount} core skills • ~${item.estimatedDays} days" +
                        if (milestoneState == MilestoneState.IN_PROGRESS) " • Tap to complete" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
