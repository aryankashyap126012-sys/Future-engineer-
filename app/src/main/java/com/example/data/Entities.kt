package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EngineeringBranch(val code: String, val displayName: String) {
    CSE("CSE", "Computer Science"),
    IT("IT", "Information Tech"),
    ECE("ECE", "Electronics & Comm"),
    MECH("MECH", "Mechanical Engg"),
    CIVIL("CIVIL", "Civil Engg"),
}

enum class MilestoneState(val label: String) {
    COMPLETED("Completed"),
    IN_PROGRESS("In Progress"),
    LOCKED("Locked"),
}

enum class ReadinessTier(val label: String, val minScore: Int) {
    BEGINNER("Beginner", 0),
    EXPLORER("Explorer", 25),
    BUILDER("Builder", 55),
    JOB_READY("Job-Ready", 80),
}

fun tierForScore(score: Int): ReadinessTier = when {
    score >= ReadinessTier.JOB_READY.minScore -> ReadinessTier.JOB_READY
    score >= ReadinessTier.BUILDER.minScore -> ReadinessTier.BUILDER
    score >= ReadinessTier.EXPLORER.minScore -> ReadinessTier.EXPLORER
    else -> ReadinessTier.BEGINNER
}

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "",
    val roleTitle: String = "Software Developer",
    val branch: String = EngineeringBranch.CSE.name,
    val semester: Int = 5,
    val organization: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val bio: String = "",
    val avatarUri: String? = null,
    val skillsCsv: String = "",
    val targetDays: Int = 120,
    val streakCount: Int = 0,
    val bestStreak: Int = 0,
    val lastCompletedDay: String = "", // yyyy-MM-dd
    val streakShields: Int = 0,
    val bonusTipsUnlocked: Int = 1,
    val darkModePreference: Int = 0, // 0 = system, 1 = light, 2 = dark
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "DSA",
    val estimatedMinutes: Int = 30,
    val completed: Boolean = false,
    val completedDate: String = "", // yyyy-MM-dd of last completion
    val isCustom: Boolean = false,
    val sortOrder: Int = 0,
)

@Entity(tableName = "roadmap_milestones")
data class RoadmapMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val branch: String,
    val stepOrder: Int,
    val title: String,
    val subtitle: String,
    val category: String,
    val skillCount: Int = 3,
    val estimatedDays: Int = 14,
    val isCompleted: Boolean = false,
)

enum class CertificateCategory(val label: String) {
    TECHNICAL("Technical"),
    ACADEMIC("Academic"),
    LEADERSHIP("Leadership"),
    LANGUAGE("Language"),
    OTHER("Other"),
}

@Entity(tableName = "certificates")
data class CertificateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val issuer: String,
    val category: String = CertificateCategory.TECHNICAL.name,
    val credentialId: String = "",
    val issueDate: String = "",
    val expiryDate: String = "",
    val credentialUrl: String = "",
    val imageUri: String? = null,
    val notes: String = "",
    val verified: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

enum class AttendanceStatus(val label: String) {
    PRESENT("Present"),
    LATE("Late"),
    EXCUSED("Excused"),
    ABSENT("Absent"),
}

@Entity(tableName = "attendance_records")
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val title: String,
    val status: String = AttendanceStatus.PRESENT.name,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

enum class ProjectStatus(val label: String) {
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    PLANNED("Planned"),
}

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val role: String = "",
    val category: String = "Software",
    val status: String = ProjectStatus.IN_PROGRESS.name,
    val progress: Int = 0,
    val description: String = "",
    val techStackCsv: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val outcome: String = "",
    val linkUrl: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)

enum class GoalPriority(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low"),
}

enum class GoalHorizon(val label: String) {
    SHORT_TERM("Short-term"),
    ONE_YEAR("1 Year"),
    LONG_TERM("3–5 Years"),
}

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Career",
    val horizon: String = GoalHorizon.ONE_YEAR.name,
    val priority: String = GoalPriority.MEDIUM.name,
    val targetDate: String = "",
    val progress: Int = 0,
    val description: String = "",
    val milestonesSerialized: String = "",
    val completed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "streak_history")
data class StreakHistoryEntity(
    @PrimaryKey val date: String, // yyyy-MM-dd
    val tasksCompleted: Int = 0,
)

data class GoalMilestone(
    val text: String,
    val done: Boolean,
)

data class ReadinessMetrics(
    val scorePercent: Int,
    val tier: ReadinessTier,
    val remainingSkills: Int,
    val remainingProjects: Int,
    val remainingDays: Int,
    val completedMilestones: Int,
    val totalMilestones: Int,
    val completedProjects: Int,
    val certificateCount: Int,
    val attendancePercent: Int,
    val goalAveragePercent: Int,
)

fun parseMilestones(serialized: String): List<GoalMilestone> =
    serialized.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { line ->
            when {
                line.startsWith("[x] ", ignoreCase = true) -> GoalMilestone(line.drop(4).trim(), true)
                line.startsWith("[ ] ") -> GoalMilestone(line.drop(4).trim(), false)
                else -> GoalMilestone(line, false)
            }
        }
        .toList()

fun serializeMilestones(items: List<GoalMilestone>): String =
    items.filter { it.text.isNotBlank() }
        .joinToString("\n") { (text, done) ->
            val mark = if (done) "[x]" else "[ ]"
            "$mark ${text.trim()}"
        }

fun splitCsvTags(csv: String): List<String> =
    csv.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

fun parseBranch(raw: String): EngineeringBranch =
    EngineeringBranch.entries.firstOrNull { it.name == raw } ?: EngineeringBranch.CSE

fun parseCertCategory(raw: String): CertificateCategory =
    CertificateCategory.entries.firstOrNull { it.name == raw } ?: CertificateCategory.OTHER

fun parseAttendanceStatus(raw: String): AttendanceStatus =
    AttendanceStatus.entries.firstOrNull { it.name == raw } ?: AttendanceStatus.PRESENT

fun parseProjectStatus(raw: String): ProjectStatus =
    ProjectStatus.entries.firstOrNull { it.name == raw } ?: ProjectStatus.IN_PROGRESS

fun parseGoalPriority(raw: String): GoalPriority =
    GoalPriority.entries.firstOrNull { it.name == raw } ?: GoalPriority.MEDIUM

fun parseGoalHorizon(raw: String): GoalHorizon =
    GoalHorizon.entries.firstOrNull { it.name == raw } ?: GoalHorizon.ONE_YEAR
