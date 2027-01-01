package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

class FolioRepository(private val dao: FolioDao) {

    val profile: Flow<UserProfileEntity> = dao.observeProfile().map { it ?: UserProfileEntity() }
    val dailyTasks: Flow<List<DailyTaskEntity>> = dao.observeDailyTasks()
    val streakHistory: Flow<List<StreakHistoryEntity>> = dao.observeStreakHistory()
    val certificates: Flow<List<CertificateEntity>> = dao.observeCertificates()
    val attendance: Flow<List<AttendanceRecordEntity>> = dao.observeAttendance()
    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val goals: Flow<List<GoalEntity>> = dao.observeGoals()

    fun observeRoadmap(branch: String): Flow<List<RoadmapMilestoneEntity>> =
        dao.observeRoadmapForBranch(branch)

    private suspend inline fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun ensureInitialized(): Result<Unit> = safeCall {
        val today = CurriculumTemplates.todayKey()
        val existingProfile = dao.getProfileOnce()
        val profile = existingProfile ?: UserProfileEntity().also { dao.upsertProfile(it) }
        val branch = parseBranch(profile.branch)

        if (dao.countRoadmapForBranch(branch.name) == 0) {
            dao.insertRoadmapMilestones(CurriculumTemplates.roadmapForBranch(branch))
        }

        val tasks = dao.getDailyTasksOnce()
        if (tasks.isEmpty()) {
            dao.insertDailyTasks(CurriculumTemplates.defaultDailyTasks(branch, today))
        } else {
            // Roll over daily completion state when a new day starts
            tasks.filter { it.completed && it.completedDate != today }.forEach { stale ->
                dao.updateDailyTask(stale.copy(completed = false))
            }
        }
    }

    suspend fun saveProfile(profile: UserProfileEntity): Result<Unit> = safeCall {
        val oldProfile = dao.getProfileOnce()
        val branchChanged = oldProfile != null && oldProfile.branch != profile.branch
        dao.upsertProfile(profile.copy(updatedAt = System.currentTimeMillis()))
        val branch = parseBranch(profile.branch)
        if (dao.countRoadmapForBranch(branch.name) == 0) {
            dao.insertRoadmapMilestones(CurriculumTemplates.roadmapForBranch(branch))
        }
        if (branchChanged) {
            dao.deleteDefaultDailyTasks()
            dao.insertDailyTasks(CurriculumTemplates.defaultDailyTasks(branch, CurriculumTemplates.todayKey()))
        }
    }

    suspend fun updateBranchAndRole(
        branch: EngineeringBranch,
        semester: Int,
        dreamRole: String,
    ): Result<Unit> = safeCall {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val changedBranch = current.branch != branch.name
        dao.upsertProfile(
            current.copy(
                branch = branch.name,
                semester = semester.coerceIn(1, 8),
                roleTitle = dreamRole.trim().ifBlank {
                    CurriculumTemplates.dreamRolesByBranch[branch]?.firstOrNull() ?: "Engineer"
                },
                updatedAt = System.currentTimeMillis(),
            )
        )
        if (dao.countRoadmapForBranch(branch.name) == 0) {
            dao.insertRoadmapMilestones(CurriculumTemplates.roadmapForBranch(branch))
        }
        if (changedBranch) {
            dao.deleteDefaultDailyTasks()
            dao.insertDailyTasks(CurriculumTemplates.defaultDailyTasks(branch, CurriculumTemplates.todayKey()))
        }
    }

    suspend fun setDarkModePreference(mode: Int): Result<Unit> = safeCall {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(darkModePreference = mode))
    }

    suspend fun toggleDailyTask(task: DailyTaskEntity): Result<Boolean> = safeCall {
        val today = CurriculumTemplates.todayKey()
        val nextDone = !task.completed
        dao.updateDailyTask(
            task.copy(
                completed = nextDone,
                completedDate = if (nextDone) today else "",
            )
        )
        val updatedTasks = dao.getDailyTasksOnce()
        val doneTodayCount = updatedTasks.count { it.completed && it.completedDate == today }
        dao.upsertStreakDay(StreakHistoryEntity(date = today, tasksCompleted = doneTodayCount))

        val profile = dao.getProfileOnce() ?: UserProfileEntity()
        if (nextDone && profile.lastCompletedDay != today) {
            val yesterday = CurriculumTemplates.dayOffsetKey(1)
            val newStreak = if (profile.lastCompletedDay == yesterday || profile.streakShields > 0 && profile.lastCompletedDay.isNotBlank()) {
                profile.streakCount + 1
            } else {
                if (profile.streakCount == 0) 1 else 1
            }
            val usedShield = profile.lastCompletedDay != yesterday && profile.lastCompletedDay.isNotBlank() && profile.streakShields > 0
            dao.upsertProfile(
                profile.copy(
                    streakCount = newStreak,
                    bestStreak = maxOf(profile.bestStreak, newStreak),
                    lastCompletedDay = today,
                    streakShields = if (usedShield) (profile.streakShields - 1).coerceAtLeast(0) else profile.streakShields,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
        nextDone
    }

    suspend fun addCustomDailyTask(title: String, category: String, minutes: Int): Result<Unit> = safeCall {
        val existing = dao.getDailyTasksOnce()
        dao.insertDailyTask(
            DailyTaskEntity(
                title = title.trim(),
                category = category.trim().ifBlank { "Study" },
                estimatedMinutes = minutes.coerceIn(5, 240),
                isCustom = true,
                sortOrder = (existing.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            )
        )
    }

    suspend fun deleteDailyTask(task: DailyTaskEntity): Result<Unit> = safeCall {
        dao.deleteDailyTask(task)
    }

    suspend fun grantAdReward(): Result<Unit> = safeCall {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val maxTips = CurriculumTemplates.bonusTips.size
        dao.upsertProfile(
            current.copy(
                streakShields = current.streakShields + 1,
                bonusTipsUnlocked = (current.bonusTipsUnlocked + 1).coerceAtMost(maxTips),
                streakCount = if (current.streakCount == 0) 1 else current.streakCount,
                bestStreak = maxOf(current.bestStreak, if (current.streakCount == 0) 1 else current.streakCount),
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun toggleRoadmapMilestone(item: RoadmapMilestoneEntity): Result<Boolean> = safeCall {
        val nextCompleted = !item.isCompleted
        dao.updateRoadmapMilestone(item.copy(isCompleted = nextCompleted))
        nextCompleted
    }

    suspend fun upsertCertificate(cert: CertificateEntity): Result<Unit> = safeCall {
        dao.upsertCertificate(cert)
    }

    suspend fun deleteCertificate(cert: CertificateEntity): Result<Unit> = safeCall {
        dao.deleteCertificate(cert)
    }

    suspend fun upsertAttendance(record: AttendanceRecordEntity): Result<Unit> = safeCall {
        dao.upsertAttendance(record)
    }

    suspend fun deleteAttendance(record: AttendanceRecordEntity): Result<Unit> = safeCall {
        dao.deleteAttendance(record)
    }

    suspend fun upsertProject(project: ProjectEntity): Result<Unit> = safeCall {
        dao.upsertProject(project.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProject(project: ProjectEntity): Result<Unit> = safeCall {
        dao.deleteProject(project)
    }

    suspend fun upsertGoal(goal: GoalEntity): Result<Unit> = safeCall {
        dao.upsertGoal(goal.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteGoal(goal: GoalEntity): Result<Unit> = safeCall {
        dao.deleteGoal(goal)
    }

    suspend fun loadSamplePortfolio(): Result<Unit> = safeCall {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                fullName = current.fullName.ifBlank { "Aarav Mehta" },
                roleTitle = current.roleTitle.ifBlank { "Software Developer" },
                organization = current.organization.ifBlank { "National Institute of Technology" },
                email = current.email.ifBlank { "aarav.mehta@campus.edu" },
                location = current.location.ifBlank { "Bengaluru, IN" },
                bio = current.bio.ifBlank { "Pre-final year engineering student focused on Android, distributed systems, and crisp problem solving." },
                skillsCsv = current.skillsCsv.ifBlank { "Kotlin, Jetpack Compose, DSA, SQL, Git" },
                streakCount = maxOf(current.streakCount, 5),
                bestStreak = maxOf(current.bestStreak, 12),
                lastCompletedDay = CurriculumTemplates.dayOffsetKey(1),
                updatedAt = System.currentTimeMillis(),
            )
        )
        CurriculumTemplates.sampleCertificates().forEach { dao.upsertCertificate(it) }
        CurriculumTemplates.sampleAttendance().forEach { dao.upsertAttendance(it) }
        CurriculumTemplates.sampleProjects().forEach { dao.upsertProject(it) }
        CurriculumTemplates.sampleGoals().forEach { dao.upsertGoal(it) }
        val today = CurriculumTemplates.todayKey()
        listOf(1, 2, 3, 4, 5).forEach { ago ->
            dao.upsertStreakDay(
                StreakHistoryEntity(
                    date = CurriculumTemplates.dayOffsetKey(ago),
                    tasksCompleted = 3 + (ago % 2),
                )
            )
        }
        val branch = parseBranch(current.branch)
        if (dao.countRoadmapForBranch(branch.name) == 0) {
            dao.insertRoadmapMilestones(CurriculumTemplates.roadmapForBranch(branch))
        }
        if (dao.getDailyTasksOnce().isEmpty()) {
            dao.insertDailyTasks(CurriculumTemplates.defaultDailyTasks(branch, today))
        }
    }

    suspend fun clearAllUserData(): Result<Unit> = safeCall {
        dao.clearCertificates()
        dao.clearAttendance()
        dao.clearProjects()
        dao.clearGoals()
        dao.clearStreakHistory()
        dao.clearRoadmaps()
        dao.deleteDefaultDailyTasks()
        val resetProfile = UserProfileEntity()
        dao.upsertProfile(resetProfile)
        val branch = parseBranch(resetProfile.branch)
        dao.insertRoadmapMilestones(CurriculumTemplates.roadmapForBranch(branch))
        dao.insertDailyTasks(CurriculumTemplates.defaultDailyTasks(branch, CurriculumTemplates.todayKey()))
    }

    companion object {
        fun computeReadiness(
            profile: UserProfileEntity,
            milestones: List<RoadmapMilestoneEntity>,
            tasks: List<DailyTaskEntity>,
            certificates: List<CertificateEntity>,
            attendance: List<AttendanceRecordEntity>,
            projects: List<ProjectEntity>,
            goals: List<GoalEntity>,
        ): ReadinessMetrics {
            val totalM = milestones.size.coerceAtLeast(1)
            val doneM = milestones.count { it.isCompleted }
            val roadmapRatio = doneM.toFloat() / totalM.toFloat()

            val today = CurriculumTemplates.todayKey()
            val taskTotal = tasks.size.coerceAtLeast(1)
            val taskDone = tasks.count { it.completed && it.completedDate == today }
            val dailyRatio = taskDone.toFloat() / taskTotal.toFloat()

            val streakBonus = (profile.streakCount.coerceAtMost(14) / 14f)
            val certRatio = (certificates.size.coerceAtMost(4) / 4f)

            val doneProjects = projects.count { parseProjectStatus(it.status) == ProjectStatus.COMPLETED }
            val avgProjProgress = if (projects.isEmpty()) 0f else projects.map { it.progress }.average().toFloat() / 100f
            val projectRatio = ((doneProjects.coerceAtMost(2) / 2f) * 0.6f + avgProjProgress * 0.4f).coerceIn(0f, 1f)

            val attRatio = if (attendance.isEmpty()) 0f else {
                val good = attendance.count {
                    val s = parseAttendanceStatus(it.status)
                    s == AttendanceStatus.PRESENT || s == AttendanceStatus.LATE || s == AttendanceStatus.EXCUSED
                }
                good.toFloat() / attendance.size.toFloat()
            }

            val goalAvg = if (goals.isEmpty()) 0f else goals.map {
                if (it.completed) 100 else it.progress
            }.average().toFloat() / 100f

            // Weighted score emphasizing roadmap, projects, daily consistency, credentials, goals
            val weighted = (roadmapRatio * 0.35f) +
                (projectRatio * 0.25f) +
                (certRatio * 0.15f) +
                (dailyRatio * 0.10f) +
                (streakBonus * 0.05f) +
                (goalAvg * 0.05f) +
                (attRatio * 0.05f)

            val score = (weighted * 100f).roundToInt().coerceIn(0, 100)
            val remainingSkills = milestones.filterNot { it.isCompleted }.sumOf { it.skillCount }
            val remainingProjects = (2 - doneProjects).coerceAtLeast(0)
            val remainingDays = milestones.filterNot { it.isCompleted }.sumOf { it.estimatedDays }

            return ReadinessMetrics(
                scorePercent = score,
                tier = tierForScore(score),
                remainingSkills = remainingSkills,
                remainingProjects = remainingProjects,
                remainingDays = remainingDays,
                completedMilestones = doneM,
                totalMilestones = milestones.size,
                completedProjects = doneProjects,
                certificateCount = certificates.size,
                attendancePercent = (attRatio * 100f).roundToInt(),
                goalAveragePercent = (goalAvg * 100f).roundToInt(),
            )
        }
    }
}
