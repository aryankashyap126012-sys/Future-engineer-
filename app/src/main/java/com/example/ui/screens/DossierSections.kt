package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceRecordEntity
import com.example.data.AttendanceStatus
import com.example.data.CertificateCategory
import com.example.data.CertificateEntity
import com.example.data.CurriculumTemplates
import com.example.data.GoalEntity
import com.example.data.GoalHorizon
import com.example.data.GoalPriority
import com.example.data.ProjectEntity
import com.example.data.ProjectStatus
import com.example.data.parseAttendanceStatus
import com.example.data.parseCertCategory
import com.example.data.parseGoalHorizon
import com.example.data.parseGoalPriority
import com.example.data.parseMilestones
import com.example.data.parseProjectStatus
import com.example.data.serializeMilestones
import com.example.data.splitCsvTags
import com.example.ui.components.AttendanceDonutChart
import com.example.ui.components.AttendanceMonthCalendar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LocalImageAsset
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusExcused
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusPresent

@Composable
fun CertificatesSection(
    certificates: List<CertificateEntity>,
    onAddClick: () -> Unit,
    onEditClick: (CertificateEntity) -> Unit,
    onDeleteClick: (CertificateEntity) -> Unit,
) {
    var selectedCat by remember { mutableStateOf<CertificateCategory?>(null) }
    var search by remember { mutableStateOf("") }
    val filtered = remember(certificates, selectedCat, search) {
        certificates.filter { cert ->
            val catOk = selectedCat == null || parseCertCategory(cert.category) == selectedCat
            val q = search.trim()
            val qOk = q.isEmpty() || cert.title.contains(q, true) || cert.issuer.contains(q, true) ||
                cert.credentialId.contains(q, true)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search title, issuer, or ID") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCat == null,
                    onClick = { selectedCat = null },
                    label = { Text("All") },
                )
                CertificateCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCat == cat,
                        onClick = { selectedCat = cat },
                        label = { Text(cat.label) },
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = if (certificates.isEmpty()) "No certificates yet" else "No matching certificates",
                    subtitle = "Save your verified credentials, course badges, and honors in one place.",
                    actionLabel = if (certificates.isEmpty()) "Add certificate" else null,
                    onAction = if (certificates.isEmpty()) onAddClick else null,
                )
            }
        } else {
            items(filtered, key = { it.id }) { cert ->
                CertificateCard(
                    cert = cert,
                    onEdit = { onEditClick(cert) },
                    onDelete = { onDeleteClick(cert) },
                )
            }
        }
    }
}

@Composable
private fun CertificateCard(
    cert: CertificateEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val cat = parseCertCategory(cert.category)
    Card(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle embossed foil background texture
            LocalImageAsset(
                model = R.drawable.img_certificate_accent_1798781266804,
                drawableFallback = R.drawable.img_certificate_accent_1798781266804,
                contentDescription = stringResource(R.string.cd_certificate_bg),
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.32f),
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = cert.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = cert.issuer,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete certificate",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    if (cert.verified) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified",
                                tint = StatusPresent,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Verified",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusPresent,
                            )
                        }
                    }
                    if (cert.issueDate.isNotBlank()) {
                        Text(
                            text = CurriculumTemplates.displayDate(cert.issueDate),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (cert.credentialId.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "ID: ${cert.credentialId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (!cert.imageUri.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    LocalImageAsset(
                        model = cert.imageUri,
                        drawableFallback = R.drawable.img_certificate_accent_1798781266804,
                        contentDescription = "Certificate attachment",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(MaterialTheme.shapes.small),
                    )
                }
                if (cert.notes.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = cert.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun AttendanceSection(
    records: List<AttendanceRecordEntity>,
    onQuickLog: (AttendanceStatus) -> Unit,
    onDayClick: (String) -> Unit,
    onEditClick: (AttendanceRecordEntity) -> Unit,
    onDeleteClick: (AttendanceRecordEntity) -> Unit,
) {
    var statusFilter by remember { mutableStateOf<AttendanceStatus?>(null) }
    val filtered = remember(records, statusFilter) {
        records.filter { statusFilter == null || parseAttendanceStatus(it.status) == statusFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Attendance Breakdown", style = MaterialTheme.typography.titleMedium)
                    AttendanceDonutChart(records = records)
                    Text("Quick log for today", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AttendanceStatus.entries.forEach { st ->
                            val c = statusColor(st)
                            Surface(
                                onClick = { onQuickLog(st) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = c.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, c.copy(alpha = 0.45f)),
                            ) {
                                Box(
                                    modifier = Modifier.height(48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = st.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            AttendanceMonthCalendar(
                records = records,
                onDayClick = onDayClick,
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All") })
                AttendanceStatus.entries.forEach { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = { Text(st.label) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "No attendance history",
                    subtitle = "Tap any quick-log button above or pick a date on the calendar to start tracking.",
                )
            }
        } else {
            items(filtered, key = { it.id }) { rec ->
                val st = parseAttendanceStatus(rec.status)
                val accent = statusColor(st)
                Card(
                    onClick = { onEditClick(rec) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = CurriculumTemplates.displayDate(rec.date) +
                                    if (rec.notes.isNotBlank()) " • ${rec.notes}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = st.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        IconButton(onClick = { onDeleteClick(rec) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete attendance entry",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectsSection(
    projects: List<ProjectEntity>,
    onAddClick: () -> Unit,
    onEditClick: (ProjectEntity) -> Unit,
    onDeleteClick: (ProjectEntity) -> Unit,
) {
    var filter by remember { mutableStateOf<ProjectStatus?>(null) }
    val filtered = remember(projects, filter) {
        projects.filter { filter == null || parseProjectStatus(it.status) == filter }
    }
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All") })
                ProjectStatus.entries.forEach { st ->
                    FilterChip(
                        selected = filter == st,
                        onClick = { filter = st },
                        label = { Text(st.label) },
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.FolderSpecial,
                    title = if (projects.isEmpty()) "No projects logged" else "No matching projects",
                    subtitle = "Showcase your capstone, apps, hardware builds, and open-source contributions.",
                    actionLabel = if (projects.isEmpty()) "Add project" else null,
                    onAction = if (projects.isEmpty()) onAddClick else null,
                )
            }
        } else {
            items(filtered, key = { it.id }) { proj ->
                val st = parseProjectStatus(proj.status)
                val accent = when (st) {
                    ProjectStatus.COMPLETED -> StatusPresent
                    ProjectStatus.IN_PROGRESS -> MaterialTheme.colorScheme.secondary
                    ProjectStatus.PLANNED -> MaterialTheme.colorScheme.tertiary
                }
                val tags = splitCsvTags(proj.techStackCsv)
                Card(
                    onClick = { onEditClick(proj) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accent.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = "${st.label} • ${proj.category}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(proj.title, style = MaterialTheme.typography.titleMedium)
                                if (proj.role.isNotBlank()) {
                                    Text(proj.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            IconButton(onClick = { onDeleteClick(proj) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete project", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (proj.description.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = proj.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Completion", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${proj.progress}%", style = MaterialTheme.typography.labelSmall, color = accent)
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { proj.progress / 100f },
                            color = accent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                        if (tags.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                tags.forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }
                        if (proj.outcome.isNotBlank() || proj.linkUrl.startsWith("https://")) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = proj.outcome,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (proj.linkUrl.startsWith("https://")) {
                                    TextButton(onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(proj.linkUrl)))
                                        }
                                    }) {
                                        Text("Open")
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open link", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoalsSection(
    goals: List<GoalEntity>,
    onAddClick: () -> Unit,
    onEditClick: (GoalEntity) -> Unit,
    onUpdateGoal: (GoalEntity) -> Unit,
    onDeleteClick: (GoalEntity) -> Unit,
) {
    var horizonFilter by remember { mutableStateOf<GoalHorizon?>(null) }
    val filtered = remember(goals, horizonFilter) {
        goals.filter { horizonFilter == null || parseGoalHorizon(it.horizon) == horizonFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(selected = horizonFilter == null, onClick = { horizonFilter = null }, label = { Text("All") })
                GoalHorizon.entries.forEach { h ->
                    FilterChip(
                        selected = horizonFilter == h,
                        onClick = { horizonFilter = h },
                        label = { Text(h.label) },
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Flag,
                    title = if (goals.isEmpty()) "No future goals yet" else "No goals in this horizon",
                    subtitle = "Break big career ambitions into clear milestones you can check off.",
                    actionLabel = if (goals.isEmpty()) "Add goal" else null,
                    onAction = if (goals.isEmpty()) onAddClick else null,
                )
            }
        } else {
            items(filtered, key = { it.id }) { goal ->
                GoalCard(
                    goal = goal,
                    onEdit = { onEditClick(goal) },
                    onUpdate = onUpdateGoal,
                    onDelete = { onDeleteClick(goal) },
                )
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: GoalEntity,
    onEdit: () -> Unit,
    onUpdate: (GoalEntity) -> Unit,
    onDelete: () -> Unit,
) {
    val priority = parseGoalPriority(goal.priority)
    val horizon = parseGoalHorizon(goal.horizon)
    val milestones = remember(goal.milestonesSerialized) { parseMilestones(goal.milestonesSerialized) }
    val pColor = when (priority) {
        GoalPriority.HIGH -> StatusAbsent
        GoalPriority.MEDIUM -> StatusLate
        GoalPriority.LOW -> StatusExcused
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = pColor.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = "${priority.label} Priority",
                                style = MaterialTheme.typography.labelSmall,
                                color = pColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            Text(
                                text = horizon.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(goal.title, style = MaterialTheme.typography.titleMedium)
                    if (goal.description.isNotBlank()) {
                        Text(
                            text = goal.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit goal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (goal.targetDate.isNotBlank()) "Target: ${CurriculumTemplates.displayDate(goal.targetDate)}" else goal.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${goal.progress}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (goal.completed) StatusPresent else MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { goal.progress / 100f },
                color = if (goal.completed) StatusPresent else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
            )
            if (milestones.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                milestones.forEachIndexed { idx, m ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val next = milestones.toMutableList()
                                next[idx] = m.copy(done = !m.done)
                                val donePct = (next.count { it.done } * 100) / next.size
                                onUpdate(
                                    goal.copy(
                                        milestonesSerialized = serializeMilestones(next),
                                        progress = donePct,
                                        completed = donePct == 100,
                                    )
                                )
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (m.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (m.done) "Milestone completed" else "Mark milestone done",
                            tint = if (m.done) StatusPresent else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = m.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (m.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (m.done) TextDecoration.LineThrough else TextDecoration.None,
                        )
                    }
                }
            }
        }
    }
}

private fun statusColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.PRESENT -> StatusPresent
    AttendanceStatus.LATE -> StatusLate
    AttendanceStatus.EXCUSED -> StatusExcused
    AttendanceStatus.ABSENT -> StatusAbsent
}
