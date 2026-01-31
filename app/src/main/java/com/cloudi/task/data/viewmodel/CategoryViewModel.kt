package com.cloudi.task.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudi.task.data.dao.CategoryDao
import com.cloudi.task.data.model.CategoryEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    val categoryDao: CategoryDao
) : ViewModel() {

    fun createCategory(category: CategoryEntity) = viewModelScope.launch {
        categoryDao.insertCategory(category)
    }

    fun getAllCategories() = flow {
        emit(categoryDao.getAllCategories())
    }.flowOn(Dispatchers.IO)
}