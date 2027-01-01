package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceRecordEntity
import com.example.data.AttendanceStatus
import com.example.data.CertificateCategory
import com.example.data.CertificateEntity
import com.example.data.CurriculumTemplates
import com.example.data.EngineeringBranch
import com.example.data.GoalEntity
import com.example.data.GoalHorizon
import com.example.data.GoalMilestone
import com.example.data.GoalPriority
import com.example.data.ProjectEntity
import com.example.data.ProjectStatus
import com.example.data.UserProfileEntity
import com.example.data.parseAttendanceStatus
import com.example.data.parseBranch
import com.example.data.parseCertCategory
import com.example.data.parseGoalHorizon
import com.example.data.parseGoalPriority
import com.example.data.parseMilestones
import com.example.data.parseProjectStatus
import com.example.data.serializeMilestones
import com.example.ui.components.LocalImageAsset
import kotlin.math.roundToInt

@Composable
fun ProfileEditorDialog(
    initial: UserProfileEntity,
    onDismiss: () -> Unit,
    onSave: (UserProfileEntity) -> Unit,
) {
    var fullName by remember { mutableStateOf(initial.fullName) }
    var roleTitle by remember { mutableStateOf(initial.roleTitle) }
    var branch by remember { mutableStateOf(parseBranch(initial.branch)) }
    var semester by remember { mutableIntStateOf(initial.semester) }
    var organization by remember { mutableStateOf(initial.organization) }
    var email by remember { mutableStateOf(initial.email) }
    var location by remember { mutableStateOf(initial.location) }
    var bio by remember { mutableStateOf(initial.bio) }
    var skillsCsv by remember { mutableStateOf(initial.skillsCsv) }
    var avatarUri by remember { mutableStateOf(initial.avatarUri) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) avatarUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LocalImageAsset(
                        model = avatarUri ?: R.drawable.img_profile_avatar_1798781267875,
                        drawableFallback = R.drawable.img_profile_avatar_1798781267875,
                        contentDescription = "Profile photo preview",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape),
                    )
                    OutlinedButton(onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick photo")
                    }
                }
                OutlinedTextField(fullName, { fullName = it }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(roleTitle, { roleTitle = it }, label = { Text("Dream role / title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Branch", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EngineeringBranch.entries.forEach { b ->
                        FilterChip(selected = branch == b, onClick = { branch = b }, label = { Text(b.code) })
                    }
                }
                Text("Semester: Sem $semester", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = semester.toFloat(),
                    onValueChange = { semester = it.roundToInt().coerceIn(1, 8) },
                    valueRange = 1f..8f,
                    steps = 6,
                )
                OutlinedTextField(organization, { organization = it }, label = { Text("College / organization") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(location, { location = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(skillsCsv, { skillsCsv = it }, label = { Text("Skills (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bio, { bio = it }, label = { Text("Short bio") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    initial.copy(
                        fullName = fullName.trim(),
                        roleTitle = roleTitle.trim().ifBlank { "Software Developer" },
                        branch = branch.name,
                        semester = semester,
                        organization = organization.trim(),
                        email = email.trim(),
                        location = location.trim(),
                        skillsCsv = skillsCsv.trim(),
                        bio = bio.trim(),
                        avatarUri = avatarUri,
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun CertificateEditorDialog(
    initial: CertificateEntity?,
    onDismiss: () -> Unit,
    onSave: (CertificateEntity) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var issuer by remember { mutableStateOf(initial?.issuer.orEmpty()) }
    var category by remember { mutableStateOf(parseCertCategory(initial?.category.orEmpty())) }
    var credentialId by remember { mutableStateOf(initial?.credentialId.orEmpty()) }
    var issueDate by remember { mutableStateOf(initial?.issueDate?.ifBlank { CurriculumTemplates.todayKey() } ?: CurriculumTemplates.todayKey()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var verified by remember { mutableStateOf(initial?.verified ?: true) }
    var imageUri by remember { mutableStateOf(initial?.imageUri) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) imageUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Certificate" else "Edit Certificate") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(title, { title = it }, label = { Text("Certificate title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(issuer, { issuer = it }, label = { Text("Issuing organization *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CertificateCategory.entries.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                    }
                }
                OutlinedTextField(credentialId, { credentialId = it }, label = { Text("Credential ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(issueDate, { issueDate = it }, label = { Text("Issue date (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes / skills covered") }, minLines = 2, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Verified credential", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = verified, onCheckedChange = { verified = it })
                }
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (imageUri == null) "Attach certificate photo" else "Change attached photo")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: CertificateEntity(title = "", issuer = "")).copy(
                            title = title.trim(),
                            issuer = issuer.trim(),
                            category = category.name,
                            credentialId = credentialId.trim(),
                            issueDate = issueDate.trim(),
                            notes = notes.trim(),
                            verified = verified,
                            imageUri = imageUri,
                        )
                    )
                },
                enabled = title.isNotBlank() && issuer.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun AttendanceEditorDialog(
    initial: AttendanceRecordEntity?,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (AttendanceRecordEntity) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title ?: "Daily Session") }
    var date by remember { mutableStateOf(initial?.date ?: defaultDate) }
    var status by remember { mutableStateOf(parseAttendanceStatus(initial?.status.orEmpty())) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Log Attendance" else "Edit Attendance") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Class / Event *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(date, { date = it }, label = { Text("Date (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Status", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AttendanceStatus.entries.forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label) })
                    }
                }
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes (optional)") }, minLines = 2, maxLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: AttendanceRecordEntity(date = date, title = title)).copy(
                            title = title.trim().ifBlank { "Daily Session" },
                            date = date.trim().ifBlank { defaultDate },
                            status = status.name,
                            notes = notes.trim(),
                        )
                    )
                },
                enabled = title.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun ProjectEditorDialog(
    initial: ProjectEntity?,
    onDismiss: () -> Unit,
    onSave: (ProjectEntity) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var role by remember { mutableStateOf(initial?.role.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: "Software") }
    var status by remember { mutableStateOf(parseProjectStatus(initial?.status.orEmpty())) }
    var progress by remember { mutableFloatStateOf((initial?.progress ?: 30).toFloat()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var techStack by remember { mutableStateOf(initial?.techStackCsv.orEmpty()) }
    var outcome by remember { mutableStateOf(initial?.outcome.orEmpty()) }
    var linkUrl by remember { mutableStateOf(initial?.linkUrl.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Project" else "Edit Project") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(title, { title = it }, label = { Text("Project title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(role, { role = it }, label = { Text("Role") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(category, { category = it }, label = { Text("Type") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Status", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProjectStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = {
                                status = st
                                if (st == ProjectStatus.COMPLETED) progress = 100f
                            },
                            label = { Text(st.label) },
                        )
                    }
                }
                Text("Progress: ${progress.roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                Slider(value = progress, onValueChange = { progress = it }, valueRange = 0f..100f)
                OutlinedTextField(techStack, { techStack = it }, label = { Text("Tech stack (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Description") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(outcome, { outcome = it }, label = { Text("Key result / impact") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(linkUrl, { linkUrl = it }, label = { Text("Repo / live link (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pct = progress.roundToInt().coerceIn(0, 100)
                    onSave(
                        (initial ?: ProjectEntity(title = title)).copy(
                            title = title.trim(),
                            role = role.trim(),
                            category = category.trim().ifBlank { "Software" },
                            status = if (pct == 100) ProjectStatus.COMPLETED.name else status.name,
                            progress = pct,
                            techStackCsv = techStack.trim(),
                            description = description.trim(),
                            outcome = outcome.trim(),
                            linkUrl = linkUrl.trim(),
                        )
                    )
                },
                enabled = title.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun GoalEditorDialog(
    initial: GoalEntity?,
    onDismiss: () -> Unit,
    onSave: (GoalEntity) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: "Career") }
    var horizon by remember { mutableStateOf(parseGoalHorizon(initial?.horizon.orEmpty())) }
    var priority by remember { mutableStateOf(parseGoalPriority(initial?.priority.orEmpty())) }
    var targetDate by remember { mutableStateOf(initial?.targetDate.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var milestonesText by remember {
        mutableStateOf(
            parseMilestones(initial?.milestonesSerialized.orEmpty())
                .joinToString("\n") { it.text }
        )
    }
    var progress by remember { mutableFloatStateOf((initial?.progress ?: 0).toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Future Goal" else "Edit Future Goal") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(title, { title = it }, label = { Text("Goal title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(category, { category = it }, label = { Text("Area") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(targetDate, { targetDate = it }, label = { Text("Target yyyy-MM-dd") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Horizon", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GoalHorizon.entries.forEach { h ->
                        FilterChip(selected = horizon == h, onClick = { horizon = h }, label = { Text(h.label) })
                    }
                }
                Text("Priority", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GoalPriority.entries.forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.label) })
                    }
                }
                Text("Progress: ${progress.roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                Slider(value = progress, onValueChange = { progress = it }, valueRange = 0f..100f)
                OutlinedTextField(description, { description = it }, label = { Text("Why it matters") }, minLines = 2, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = milestonesText,
                    onValueChange = { milestonesText = it },
                    label = { Text("Milestones (one per line)") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val existingMap = parseMilestones(initial?.milestonesSerialized.orEmpty()).associate { it.text to it.done }
                    val newMilestones = milestonesText.lineSequence()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .map { GoalMilestone(it, existingMap[it] ?: false) }
                        .toList()
                    val pct = progress.roundToInt().coerceIn(0, 100)
                    onSave(
                        (initial ?: GoalEntity(title = title)).copy(
                            title = title.trim(),
                            category = category.trim().ifBlank { "Career" },
                            horizon = horizon.name,
                            priority = priority.name,
                            targetDate = targetDate.trim(),
                            description = description.trim(),
                            milestonesSerialized = serializeMilestones(newMilestones),
                            progress = pct,
                            completed = pct == 100,
                        )
                    )
                },
                enabled = title.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
