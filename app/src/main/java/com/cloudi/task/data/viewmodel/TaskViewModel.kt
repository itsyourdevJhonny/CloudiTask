package com.cloudi.task.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudi.task.data.dao.TaskDao
import com.cloudi.task.data.model.TaskEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskDao: TaskDao
) : ViewModel() {

    fun insertTask(task: TaskEntity) = viewModelScope.launch {
        taskDao.insertTask(task)
    }

    fun getAllTasks() = flow {
        emit(taskDao.getAllTasks())
    }.flowOn(Dispatchers.IO)

    fun getPendingTasks() = taskDao.getPendingTasks()

    fun getCompletedTasks() = flow {
        emit(taskDao.getCompletedTasks())
    }.flowOn(Dispatchers.IO)

    fun updateTask(task: TaskEntity) = viewModelScope.launch {
        taskDao.updateTask(task)
    }

    fun deleteTask(taskId: Long) = viewModelScope.launch {
        taskDao.deleteTask(taskId)
    }

    fun searchTasksByTitle(title: String) = taskDao.searchByTitle(title)
    fun sortTasksByDate() = taskDao.sortTasksByDate()

    fun sortTasksByDateCreatedDescending() = taskDao.sortTasksByDateCreatedDescending()

    fun sortTasksByDateCreatedAscending() = taskDao.sortTasksByDateCreatedAscending()

    fun sortTasksByTitleDescending() = taskDao.sortTasksByTitleDescending()

    fun sortTasksByTitleAscending() = taskDao.sortTasksByTitleAscending()

    fun getPendingTasksByCategory(category: String) = taskDao.getPendingTasksByCategory(category)

    fun getTasksForNext7Days(startDate: Long, endDate: Long) = taskDao.getTasksForNext7Days(startDate, endDate)

    fun getDailyProgress() = taskDao.getDailyProgress()

    fun getCategoryProgress() = taskDao.getCategoryProgress()

}