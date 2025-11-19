package com.marvapps.verodigitalsolutionsandroidtask.data.local.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.entity.TaskEntity


@Dao
interface TaskDao {

    @Query("""
    SELECT * FROM tasks
    WHERE title LIKE '%' || :query || '%' 
       OR task LIKE '%' || :query || '%'
       OR description LIKE '%' || :query || '%'
       OR wageType LIKE '%' || :query || '%'
       OR BusinessUnitKey LIKE '%' || :query || '%'
       OR businessUnit LIKE '%' || :query || '%'
       OR colorCode LIKE '%' || :query || '%'
    ORDER BY sort ASC
""")
    fun getTasksPagingFiltered(query: String): PagingSource<Int, TaskEntity>

    @Query("SELECT * FROM tasks ORDER BY sort ASC")
    fun getTasksPaging(): PagingSource<Int, TaskEntity>

    @Upsert
    suspend fun upsertTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE task IN (:taskIds)")
    suspend fun deleteTasksByIds(taskIds: List<String>)

    @Query("SELECT task FROM tasks")
    suspend fun getAllTaskIds(): List<String>

    @Transaction
    suspend fun syncTasks(newTasks: List<TaskEntity>) {
        upsertTasks(newTasks)

        val localIds = getAllTaskIds()
        val newIds = newTasks.map { it.task }

        val idsToDelete = localIds.filter { it !in newIds }

        if (idsToDelete.isNotEmpty()) {
            deleteTasksByIds(idsToDelete)
        }
    }
}