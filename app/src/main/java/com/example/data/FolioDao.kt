package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FolioDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Daily tasks
    @Query("SELECT * FROM daily_tasks ORDER BY sortOrder ASC, id ASC")
    fun observeDailyTasks(): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks ORDER BY sortOrder ASC, id ASC")
    suspend fun getDailyTasksOnce(): List<DailyTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyTask(task: DailyTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyTasks(tasks: List<DailyTaskEntity>)

    @Update
    suspend fun updateDailyTask(task: DailyTaskEntity)

    @Delete
    suspend fun deleteDailyTask(task: DailyTaskEntity)

    @Query("DELETE FROM daily_tasks WHERE isCustom = 0")
    suspend fun deleteDefaultDailyTasks()

    // Streak history
    @Query("SELECT * FROM streak_history ORDER BY date DESC LIMIT 30")
    fun observeStreakHistory(): Flow<List<StreakHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreakDay(entry: StreakHistoryEntity)

    @Query("DELETE FROM streak_history")
    suspend fun clearStreakHistory()

    // Roadmap milestones
    @Query("SELECT * FROM roadmap_milestones WHERE branch = :branch ORDER BY stepOrder ASC")
    fun observeRoadmapForBranch(branch: String): Flow<List<RoadmapMilestoneEntity>>

    @Query("SELECT COUNT(*) FROM roadmap_milestones WHERE branch = :branch")
    suspend fun countRoadmapForBranch(branch: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmapMilestones(items: List<RoadmapMilestoneEntity>)

    @Update
    suspend fun updateRoadmapMilestone(item: RoadmapMilestoneEntity)

    @Query("DELETE FROM roadmap_milestones")
    suspend fun clearRoadmaps()

    // Certificates
    @Query("SELECT * FROM certificates ORDER BY issueDate DESC, createdAt DESC")
    fun observeCertificates(): Flow<List<CertificateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertificate(cert: CertificateEntity)

    @Delete
    suspend fun deleteCertificate(cert: CertificateEntity)

    @Query("DELETE FROM certificates")
    suspend fun clearCertificates()

    // Attendance
    @Query("SELECT * FROM attendance_records ORDER BY date DESC, createdAt DESC")
    fun observeAttendance(): Flow<List<AttendanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceRecordEntity)

    @Delete
    suspend fun deleteAttendance(record: AttendanceRecordEntity)

    @Query("DELETE FROM attendance_records")
    suspend fun clearAttendance()

    // Projects
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("DELETE FROM projects")
    suspend fun clearProjects()

    // Goals
    @Query("SELECT * FROM goals ORDER BY completed ASC, updatedAt DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("DELETE FROM goals")
    suspend fun clearGoals()
}
