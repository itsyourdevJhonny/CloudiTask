package com.cloudi.task.data.model

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "tasks")
@RequiresApi(Build.VERSION_CODES.O)
data class TaskEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateCreated: LocalDate = LocalDate.now(),
    val date: LocalDate,
    val title: String,
    val category: String,
    val notes: String,
    val isCompleted: Boolean = false,
    val isFavorite: Boolean = false
)