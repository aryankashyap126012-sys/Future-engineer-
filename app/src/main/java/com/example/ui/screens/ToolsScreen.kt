package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.FolioUiState
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusPresent
import kotlin.math.ceil
import kotlin.math.floor

@Composable
fun ToolsScreen(
    state: FolioUiState,
    exportSummary: String,
    onSetDarkMode: (Int) -> Unit,
    onLoadSampleData: () -> Unit,
    onResetAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }

    // Attendance Target Predictor state
    var attendedStr by remember { mutableStateOf("18") }
    var totalStr by remember { mutableStateOf("24") }
    var targetPctStr by remember { mutableStateOf("75") }

    // Quick CGPA Estimator state
    var currentCgpaStr by remember { mutableStateOf("8.2") }
    var completedSemsStr by remember { mutableStateOf("${(state.profile.semester - 1).coerceAtLeast(1)}") }
    var expectedSgpaStr by remember { mutableStateOf("8.8") }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Student Tools",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "Offline-first calculators, theme & local data controls.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Theme selector
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Appearance", style = MaterialTheme.typography.titleMedium)
                        }
                        val modes = listOf("System", "Light", "Dark")
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            modes.forEachIndexed { idx, label ->
                                SegmentedButton(
                                    selected = state.profile.darkModePreference == idx,
                                    onClick = { onSetDarkMode(idx) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                                    modifier = Modifier.testTag("theme_mode_${label.lowercase()}"),
                                ) {
                                    Text(label)
                                }
                            }
                        }
                    }
                }
            }

            // Attendance Target Predictor
            item {
                val attended = attendedStr.toIntOrNull()?.coerceAtLeast(0) ?: 0
                val total = totalStr.toIntOrNull()?.coerceAtLeast(1) ?: 1
                val clampedAttended = attended.coerceAtMost(total)
                val targetPct = (targetPctStr.toDoubleOrNull() ?: 75.0).coerceIn(1.0, 99.0)
                val currentPct = (clampedAttended * 100.0) / total
                val targetRatio = targetPct / 100.0
                val statusText = if (currentPct >= targetPct) {
                    val canSkip = floor((clampedAttended - targetRatio * total) / targetRatio).toInt().coerceAtLeast(0)
                    "Safe! You can miss up to $canSkip upcoming class${if (canSkip == 1) "" else "es"} and stay at ${targetPct.toInt()}%."
                } else {
                    val mustAttend = ceil((targetRatio * total - clampedAttended) / (1.0 - targetRatio)).toInt().coerceAtLeast(1)
                    "Attend the next $mustAttend class${if (mustAttend == 1) "" else "es"} in a row to reach ${targetPct.toInt()}%."
                }
                val ok = currentPct >= targetPct

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Attendance Target Predictor", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = attendedStr,
                                onValueChange = { attendedStr = it.filter(Char::isDigit).take(4) },
                                label = { Text("Attended") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = totalStr,
                                onValueChange = { totalStr = it.filter(Char::isDigit).take(4) },
                                label = { Text("Total") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = targetPctStr,
                                onValueChange = { targetPctStr = it.filter(Char::isDigit).take(2) },
                                label = { Text("Goal %") },
                                singleLine = true,
                                modifier = Modifier.weight(0.9f),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = (if (ok) StatusPresent else StatusAbsent).copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Current: ${String.format("%.1f", currentPct)}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (ok) StatusPresent else StatusAbsent,
                                )
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            // Quick CGPA Predictor
            item {
                val curr = currentCgpaStr.toDoubleOrNull()?.coerceIn(0.0, 10.0) ?: 0.0
                val sems = completedSemsStr.toIntOrNull()?.coerceIn(1, 7) ?: 1
                val next = expectedSgpaStr.toDoubleOrNull()?.coerceIn(0.0, 10.0) ?: 0.0
                val projected = (curr * sems + next) / (sems + 1)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text("CGPA Estimator", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = currentCgpaStr,
                                onValueChange = { currentCgpaStr = it.filter { ch -> ch.isDigit() || ch == '.' }.take(4) },
                                label = { Text("Current") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = completedSemsStr,
                                onValueChange = { completedSemsStr = it.filter(Char::isDigit).take(1) },
                                label = { Text("Sems Done") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = expectedSgpaStr,
                                onValueChange = { expectedSgpaStr = it.filter { ch -> ch.isDigit() || ch == '.' }.take(4) },
                                label = { Text("Next SGPA") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Projected CGPA", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = String.format("%.2f / 10", projected),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                    }
                }
            }

            // Offline Storage & Data Controls
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Offline Storage & Backup", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "All profile details, certificates, attendance logs, projects, goals, and streaks stay 100% locally on your device using SQLite (zero backend server dependency).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "My Folio Career Summary")
                                            putExtra(Intent.EXTRA_TEXT, exportSummary)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Career Summary"))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_summary_button"),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share Summary")
                            }
                            OutlinedButton(
                                onClick = onLoadSampleData,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Load Sample")
                            }
                        }
                        TextButton(
                            onClick = { showResetConfirm = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Clear all local data")
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset all local records?") },
            text = { Text("This clears all saved certificates, attendance logs, projects, goals, and streak progress on this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllData()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            },
        )
    }
}
