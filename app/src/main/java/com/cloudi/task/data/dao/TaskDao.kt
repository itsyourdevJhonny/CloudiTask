package com.cloudi.task.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.cloudi.task.data.model.CategoryProgress
import com.cloudi.task.data.model.DailyTaskProgress
import com.cloudi.task.data.model.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks")
    suspend fun getAllTasks(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE isCompleted = :isCompleted")
    fun getPendingTasks(isCompleted: Boolean = false): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = :isCompleted")
    suspend fun getCompletedTasks(isCompleted: Boolean = true): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Long)

    @Query(
        """
        SELECT * FROM tasks
        WHERE LOWER(REPLACE(title, ' ', '')) LIKE '%' || LOWER(REPLACE(:title, ' ', '')) || '%'
        ORDER BY dateCreated DESC
    """
    )
    fun searchByTitle(title: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY date DESC")
    fun sortTasksByDate(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY dateCreated DESC")
    fun sortTasksByDateCreatedDescending(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY dateCreated ASC")
    fun sortTasksByDateCreatedAscending(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY title DESC")
    fun sortTasksByTitleDescending(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY title ASC")
    fun sortTasksByTitleAscending(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE category = :category AND isCompleted = 0")
    fun getPendingTasksByCategory(category: String): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE date BETWEEN :startDate AND :endDate
        AND isCompleted = 0
        ORDER BY date ASC
    """
    )
    fun getTasksForNext7Days(
        startDate: Long,
        endDate: Long
    ): Flow<List<TaskEntity>>

    @Query(
        """
    SELECT
        date,
        COUNT(*) AS total,
        SUM(CASE WHEN isCompleted = 1 THEN 1 ELSE 0 END) AS completed
    FROM tasks
    GROUP BY date
    ORDER BY date ASC
"""
    )
    fun getDailyProgress(): Flow<List<DailyTaskProgress>>

    @Query("""
    SELECT
        category,
        COUNT(*) AS total,
        SUM(CASE WHEN isCompleted = 1 THEN 1 ELSE 0 END) AS completed
    FROM tasks
    GROUP BY category
""")
    fun getCategoryProgress(): Flow<List<CategoryProgress>>

}