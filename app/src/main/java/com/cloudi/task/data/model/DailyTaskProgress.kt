package com.cloudi.task.data.model

data class DailyTaskProgress(
    val date: Long,
    val total: Int,
    val completed: Int
)

data class CategoryProgress(
    val category: String,
    val total: Int,
    val completed: Int
)
