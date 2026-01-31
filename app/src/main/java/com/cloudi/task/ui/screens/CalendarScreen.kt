package com.cloudi.task.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cloudi.task.R
import com.cloudi.task.data.model.TaskEntity
import com.cloudi.task.data.viewmodel.TaskViewModel
import com.cloudi.task.ui.theme.BlueSecondary
import com.cloudi.task.ui.theme.BlueTertiary
import com.cloudi.task.ui.theme.OrangePrimary
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarScreen() {
    var showAddDialog by remember { mutableStateOf(false) }

    var selectedDate by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }


    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DatePicker(onSelectedDate = { selectedDate = it })
            Tasks(selectedDate)
        }

        Box(
            modifier = Modifier
                .padding(end = 34.dp, bottom = 70.dp)
                .align(Alignment.BottomEnd)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { showAddDialog = true }
                )
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onShowAddDialog = { showAddDialog = it }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePicker(modifier: Modifier = Modifier, onSelectedDate: (LocalDate) -> Unit) {
    val datePickerState = rememberDatePickerState()

    DatePicker(
        title = null,
        headline = null,
        showModeToggle = false,
        state = datePickerState,
        modifier = modifier
            .fillMaxWidth()
            .background(BlueTertiary, RoundedCornerShape(12.dp)),
        colors = DatePickerDefaults.colors(
            headlineContentColor = Color.Black,
            containerColor = Color.Transparent,
            weekdayContentColor = Color.Black,
            yearContentColor = Color.Black,
            titleContentColor = Color.Black,
            selectedDayContainerColor = BlueSecondary,
            dayInSelectionRangeContainerColor = BlueSecondary,
            dayInSelectionRangeContentColor = Color.Black,
            todayContentColor = Color.Black,
            todayDateBorderColor = BlueSecondary,
            dayContentColor = Color.Black,
            selectedYearContentColor = Color.Black,
            navigationContentColor = Color.Black,
            currentYearContentColor = BlueSecondary,
            selectedYearContainerColor = BlueSecondary
        )
    )

    val selectedDate = datePickerState.selectedDateMillis?.let {
        LocalDate.ofEpochDay(it / (1000 * 60 * 60 * 24))
    }

    selectedDate?.let {
        onSelectedDate(it)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun Tasks(selectedDate: LocalDate?) {
    val taskViewModel = hiltViewModel<TaskViewModel>()
    val allTasks by taskViewModel.getAllTasks().collectAsState(initial = emptyList())

    var selectedTask by rememberSaveable { mutableStateOf<TaskEntity?>(null) }
    var filteredTasks by remember { mutableStateOf(emptyList<TaskEntity>()) }

    filteredTasks = if (selectedDate != null) {
        allTasks.filter { it.date == selectedDate }
    } else {
        allTasks
    }

    filteredTasks.forEach { task ->
        var isFavorite by remember { mutableStateOf(false) }
        val isSelected = selectedTask == task

        var offsetX by remember { mutableFloatStateOf(0f) }
        var isSwiped by remember { mutableStateOf(false) }
        var isRemoved by remember { mutableStateOf(false) }

        val swipeLimit = -1f   // normalized limit, same as your requirement

        if (!isRemoved) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .offset(x = (offsetX * 120).dp) // multiply to control movement distance
                        .draggable(
                            orientation = Orientation.Horizontal,
                            state = rememberDraggableState { delta ->
                                // update offset
                                offsetX += delta / 120f   // normalize movement

                                // CLAMP BETWEEN 0 AND -1F
                                offsetX = offsetX.coerceIn(-1f, 0f)

                                // show icon only when fully swiped
                                isSwiped = offsetX <= swipeLimit
                            }
                        )
                        .background(
                            if (isFavorite) OrangePrimary else Color.White,
                            CircleShape
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(Color.White, CircleShape)
                                    .border(2.dp, Color.Black, CircleShape)
                                    .clickable { selectedTask = task },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(BlueSecondary, CircleShape)
                                    )
                                }
                            }

                            Text(
                                text = task.title,
                                color = if (isFavorite) Color.White else Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Icon(
                            painter = painterResource(R.drawable.flag),
                            contentDescription = "Flag",
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { isFavorite = !isFavorite },
                            tint = if (isFavorite) Color.White else Color.Black
                        )
                    }
                }


                if (isSwiped) {
                    Box(
                        modifier = Modifier
                            .padding(end = 32.dp)
                            .align(Alignment.CenterEnd)
                            .clickable { isRemoved = true }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(Color.Red, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
