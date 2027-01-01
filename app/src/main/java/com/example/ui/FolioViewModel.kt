package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceRecordEntity
import com.example.data.AttendanceStatus
import com.example.data.CertificateEntity
import com.example.data.CurriculumTemplates
import com.example.data.DailyTaskEntity
import com.example.data.EngineeringBranch
import com.example.data.FolioRepository
import com.example.data.GoalEntity
import com.example.data.ProjectEntity
import com.example.data.ReadinessMetrics
import com.example.data.RoadmapMilestoneEntity
import com.example.data.StreakHistoryEntity
import com.example.data.UserProfileEntity
import com.example.data.parseBranch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FolioUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val dailyTasks: List<DailyTaskEntity> = emptyList(),
    val streakHistory: List<StreakHistoryEntity> = emptyList(),
    val roadmap: List<RoadmapMilestoneEntity> = emptyList(),
    val certificates: List<CertificateEntity> = emptyList(),
    val attendance: List<AttendanceRecordEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val readiness: ReadinessMetrics = FolioRepository.computeReadiness(
        UserProfileEntity(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
    ),
    val isReady: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class FolioViewModel(
    private val repository: FolioRepository,
) : ViewModel() {

    private val _confettiBurstId = MutableStateFlow(0)
    val confettiBurstId: StateFlow<Int> = _confettiBurstId.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val roadmapFlow = repository.profile.flatMapLatest { profile ->
        repository.observeRoadmap(profile.branch)
    }

    private val coreDataFlow = combine(
        repository.profile,
        repository.dailyTasks,
        repository.streakHistory,
        roadmapFlow,
    ) { profile, tasks, history, roadmap ->
        Quad(profile, tasks, history, roadmap)
    }

    private val dossierFlow = combine(
        repository.certificates,
        repository.attendance,
        repository.projects,
        repository.goals,
    ) { certs, attendance, projects, goals ->
        Quad(certs, attendance, projects, goals)
    }

    val uiState: StateFlow<FolioUiState> = combine(coreDataFlow, dossierFlow) { core, dossier ->
        val readiness = FolioRepository.computeReadiness(
            profile = core.first,
            milestones = core.fourth,
            tasks = core.second,
            certificates = dossier.first,
            attendance = dossier.second,
            projects = dossier.third,
            goals = dossier.fourth,
        )
        FolioUiState(
            profile = core.first,
            dailyTasks = core.second,
            streakHistory = core.third,
            roadmap = core.fourth,
            certificates = dossier.first,
            attendance = dossier.second,
            projects = dossier.third,
            goals = dossier.fourth,
            readiness = readiness,
            isReady = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FolioUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized().onFailure {
                _messages.tryEmit("Storage initialized in safe mode")
            }
        }
    }

    private fun emitOutcome(result: Result<*>, successMessage: String? = null, celebrate: Boolean = false) {
        result.fold(
            onSuccess = {
                if (celebrate) _confettiBurstId.value = _confettiBurstId.value + 1
                if (successMessage != null) _messages.tryEmit(successMessage)
            },
            onFailure = { err ->
                _messages.tryEmit(err.localizedMessage ?: "Couldn't save locally. Please try again.")
            },
        )
    }

    fun toggleDailyTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            val result = repository.toggleDailyTask(task)
            result.onSuccess { nowDone ->
                if (nowDone) {
                    _confettiBurstId.value = _confettiBurstId.value + 1
                    _messages.tryEmit("Mission complete! Streak & readiness updated.")
                }
            }.onFailure {
                _messages.tryEmit("Could not update task.")
            }
        }
    }

    fun addCustomDailyTask(title: String, category: String, minutes: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            emitOutcome(
                repository.addCustomDailyTask(title, category, minutes),
                successMessage = "Daily mission added",
            )
        }
    }

    fun deleteDailyTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            emitOutcome(repository.deleteDailyTask(task), successMessage = "Task removed")
        }
    }

    fun grantAdReward() {
        viewModelScope.launch {
            emitOutcome(
                repository.grantAdReward(),
                successMessage = "Reward claimed: +1 Streak Shield & bonus tip unlocked!",
                celebrate = true,
            )
        }
    }

    fun toggleRoadmapMilestone(item: RoadmapMilestoneEntity) {
        viewModelScope.launch {
            repository.toggleRoadmapMilestone(item).onSuccess { nowDone ->
                if (nowDone) {
                    _confettiBurstId.value = _confettiBurstId.value + 1
                    _messages.tryEmit("Milestone cleared! Readiness score boosted.")
                }
            }.onFailure {
                _messages.tryEmit("Could not update milestone.")
            }
        }
    }

    fun updateBranchAndRole(branch: EngineeringBranch, semester: Int, dreamRole: String) {
        viewModelScope.launch {
            emitOutcome(
                repository.updateBranchAndRole(branch, semester, dreamRole),
                successMessage = "Roadmap updated for ${branch.code} • Sem $semester",
            )
        }
    }

    fun setDarkModePreference(mode: Int) {
        viewModelScope.launch {
            emitOutcome(repository.setDarkModePreference(mode))
        }
    }

    fun saveProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            emitOutcome(repository.saveProfile(profile), successMessage = "Profile saved locally")
        }
    }

    fun upsertCertificate(cert: CertificateEntity) {
        viewModelScope.launch {
            emitOutcome(
                repository.upsertCertificate(cert),
                successMessage = if (cert.id == 0L) "Certificate added" else "Certificate updated",
                celebrate = cert.id == 0L,
            )
        }
    }

    fun deleteCertificate(cert: CertificateEntity) {
        viewModelScope.launch {
            emitOutcome(repository.deleteCertificate(cert), successMessage = "Certificate deleted")
        }
    }

    fun quickLogAttendance(status: AttendanceStatus, title: String = "Daily Session", date: String = CurriculumTemplates.todayKey()) {
        viewModelScope.launch {
            emitOutcome(
                repository.upsertAttendance(
                    AttendanceRecordEntity(
                        date = date,
                        title = title,
                        status = status.name,
                    )
                ),
                successMessage = "Marked ${status.label} for ${CurriculumTemplates.displayDate(date)}",
            )
        }
    }

    fun upsertAttendance(record: AttendanceRecordEntity) {
        viewModelScope.launch {
            emitOutcome(repository.upsertAttendance(record), successMessage = "Attendance saved")
        }
    }

    fun deleteAttendance(record: AttendanceRecordEntity) {
        viewModelScope.launch {
            emitOutcome(repository.deleteAttendance(record), successMessage = "Attendance record removed")
        }
    }

    fun upsertProject(project: ProjectEntity) {
        viewModelScope.launch {
            emitOutcome(
                repository.upsertProject(project),
                successMessage = if (project.id == 0L) "Project added" else "Project updated",
                celebrate = project.id == 0L,
            )
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            emitOutcome(repository.deleteProject(project), successMessage = "Project deleted")
        }
    }

    fun upsertGoal(goal: GoalEntity) {
        viewModelScope.launch {
            emitOutcome(
                repository.upsertGoal(goal),
                successMessage = if (goal.id == 0L) "Goal added" else "Goal updated",
                celebrate = goal.completed,
            )
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            emitOutcome(repository.deleteGoal(goal), successMessage = "Goal deleted")
        }
    }

    fun loadSamplePortfolio() {
        viewModelScope.launch {
            emitOutcome(
                repository.loadSamplePortfolio(),
                successMessage = "Sample profile loaded locally",
                celebrate = true,
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            emitOutcome(repository.clearAllUserData(), successMessage = "Local data cleared")
        }
    }

    fun buildExportSummary(state: FolioUiState): String {
        val p = state.profile
        val b = parseBranch(p.branch)
        return buildString {
            appendLine("=== FOLIO CAREER SUMMARY ===")
            appendLine("Name: ${p.fullName.ifBlank { "Student" }}")
            appendLine("Branch: ${b.code} (Semester ${p.semester})")
            appendLine("Dream Role: ${p.roleTitle}")
            appendLine("Job Readiness: ${state.readiness.scorePercent}% (${state.readiness.tier.label})")
            appendLine("Fire Streak: ${p.streakCount} days (Best: ${p.bestStreak})")
            appendLine()
            appendLine("Certificates (${state.certificates.size}):")
            state.certificates.forEach { appendLine("• ${it.title} — ${it.issuer} (${it.issueDate})") }
            appendLine()
            appendLine("Attendance: ${state.readiness.attendancePercent}% across ${state.attendance.size} logs")
            appendLine()
            appendLine("Projects (${state.projects.size}):")
            state.projects.forEach { appendLine("• ${it.title} [${it.status}] (${it.progress}%)") }
            appendLine()
            appendLine("Future Goals (${state.goals.size}):")
            state.goals.forEach { appendLine("• ${it.title} (${it.progress}%)") }
        }
    }

    private data class Quad<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
    )
}
