package com.cloudi.task.ui.screens

import android.os.Build
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.cloudi.task.R
import com.cloudi.task.data.model.CategoryEntity
import com.cloudi.task.data.model.TaskEntity
import com.cloudi.task.data.viewmodel.CategoryViewModel
import com.cloudi.task.data.viewmodel.TaskViewModel
import com.cloudi.task.ui.theme.BlueSecondary
import com.cloudi.task.ui.theme.BlueTertiary
import com.cloudi.task.ui.theme.GrayPrimary
import com.cloudi.task.ui.theme.OrangePrimary
import com.cloudi.task.ui.theme.Typography
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PendingScreen() {
    val taskViewModel = hiltViewModel<TaskViewModel>()
    val pendingTasks by taskViewModel.getPendingTasks().collectAsState(initial = emptyList())

    var selectedCategory by remember { mutableStateOf("All") }
    var filterValue by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTask by remember { mutableStateOf<TaskEntity?>(null) }
    var selectedSortType by rememberSaveable { mutableStateOf("") }

    var filteredPendingTasks by remember { mutableStateOf<List<TaskEntity>>(emptyList()) }

    filteredPendingTasks = if (selectedCategory != "All") {
        pendingTasks.filter { it.category == selectedCategory }
    } else {
        pendingTasks
    }

    val tasks = remember { mutableStateListOf<TaskEntity>() }

    LaunchedEffect(filteredPendingTasks) {
        tasks.clear()
        tasks.addAll(filteredPendingTasks)
    }

    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val itemHeightPx = with(LocalDensity.current) { 72.dp.toPx() }

    LaunchedEffect(selectedSortType) {
        when (selectedSortType) {
            "Due Date & Time" -> {
                taskViewModel.sortTasksByDate().collect {
                    filteredPendingTasks = it
                }
            }

            "Task Creation Time(Latest at the bottom)" -> {
                taskViewModel.sortTasksByDateCreatedDescending().collect {
                    filteredPendingTasks = it
                }
            }

            "Task Creation Time(Latest at the top)" -> {
                taskViewModel.sortTasksByDateCreatedAscending().collect {
                    filteredPendingTasks = it
                }
            }

            "Alphabetical A-Z" -> {
                taskViewModel.sortTasksByTitleAscending().collect {
                    filteredPendingTasks = it
                }
            }

            "Alphabetical Z-A" -> {
                taskViewModel.sortTasksByTitleDescending().collect {
                    filteredPendingTasks = it
                }
            }

            "" -> {
                filteredPendingTasks = pendingTasks
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(if (selectedCategory == "All") R.drawable.background_no_text else R.drawable.category_selected),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (filterValue.isEmpty()) {
            CategoryHeader(
                selectedCategory,
                onSelectedCategory = { selectedCategory = it },
                onFilterValue = { filterValue = it },
                onShowDialog = { showDialog = it }
            )
        } else {
            if (filterValue == "Search") {
                SearchHeader(
                    onFilterValue = { filterValue = it },
                    onSearchedTasks = { filteredPendingTasks = it })
            }
        }

        var lastTaskCreatedDate: String? = null

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 68.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(
                items = tasks,
                key = { _, task -> task.id }
            ) { index, task ->
                val label = dateLabelFor(localDateToTimestamp(task.dateCreated))
                if (lastTaskCreatedDate == null || lastTaskCreatedDate != label) {
                    DateDivider(label)
                    lastTaskCreatedDate = label
                }

                Task(
                    task = task,
                    selectedTask = selectedTask,
                    isDragging = draggingIndex == index,
                    dragOffsetY = if (draggingIndex == index) dragOffsetY else 0f,
                    onDragStart = {
                        draggingIndex = index
                    },
                    onDrag = { deltaY ->
                        dragOffsetY += deltaY

                        val newIndex = (index + (dragOffsetY / itemHeightPx).toInt())
                            .coerceIn(0, tasks.lastIndex)

                        if (newIndex != index) {
                            tasks.add(newIndex, tasks.removeAt(index))
                            draggingIndex = newIndex
                            dragOffsetY = 0f
                        }
                    },
                    onDragEnd = {
                        draggingIndex = null
                        dragOffsetY = 0f
                    },
                    onSelectedTask = { selectedTask = it }
                )
            }
        }

        Box(
            modifier = Modifier
                .padding(end = 34.dp, bottom = 100.dp)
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

    if (showDialog) {
        ShowSortDialog(
            onShowDialog = { showDialog = it },
            onFilterValue = { filterValue = it },
            onSelectedSortType = { selectedSortType = it }
        )
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onShowAddDialog = { showAddDialog = it }
        )
    }
}

@Composable
private fun DateDivider(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text = label,
            style = Typography.bodyLarge.copy(Color.Black, fontWeight = FontWeight.Bold),
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun localDateToTimestamp(date: LocalDate): Long {
    return date
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}

fun dateLabelFor(tsMillis: Long): String {
    val d = Date(tsMillis)
    val today = Calendar.getInstance()
    val cal = Calendar.getInstance().apply { time = d }
    return when {
        isSameDay(today, cal) -> "Today"
        isYesterday(today, cal) -> "Yesterday"
        else -> {
            val fmt = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            fmt.format(d)
        }
    }
}

fun isSameDay(a: Calendar, b: Calendar): Boolean {
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
            && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

fun isYesterday(today: Calendar, cal: Calendar): Boolean {
    val yesterday = today.clone() as Calendar
    yesterday.add(Calendar.DAY_OF_YEAR, -1)
    return isSameDay(yesterday, cal)
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun Task(
    task: TaskEntity,
    selectedTask: TaskEntity?,
    isDragging: Boolean,
    dragOffsetY: Float,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onSelectedTask: (TaskEntity) -> Unit
) {
    val taskViewModel = hiltViewModel<TaskViewModel>()

    val isSelected = selectedTask == task

    var offsetX by remember { mutableFloatStateOf(0f) }
    var isSwiped by remember { mutableStateOf(false) }

    val swipeLimit = -1f

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .offset(x = (offsetX * 120).dp)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        offsetX += delta / 120f
                        offsetX = offsetX.coerceIn(-1f, 0f)
                        isSwiped = offsetX <= swipeLimit
                    }
                )
                .offset { IntOffset(0, dragOffsetY.roundToInt()) }
                .pointerInput(Unit) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { onDragStart() },
                        onDragEnd = { onDragEnd() },
                        onDragCancel = { onDragEnd() },
                        onDrag = { _, dragAmount ->
                            onDrag(dragAmount.y)
                        }
                    )
                }
                .zIndex(if (isDragging) 1f else 0f)
                .shadow(if (isDragging) 8.dp else 0.dp)
                .background(
                    if (isDragging) Color.LightGray else Color.White,
                    CircleShape
                )
                .background(if (task.isFavorite) OrangePrimary else Color.White, CircleShape)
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
                    modifier = Modifier.clickable { onSelectedTask(task) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color.White, CircleShape)
                            .border(2.dp, Color.Black, CircleShape)
                            .clickable {
                                taskViewModel.updateTask(task.copy(isCompleted = true))
                            },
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
                        color = if (task.isFavorite) Color.White else Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    painter = painterResource(R.drawable.flag),
                    contentDescription = "Flag",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            taskViewModel.updateTask(task.copy(isFavorite = !task.isFavorite))
                        },
                    tint = if (task.isFavorite) Color.White else Color.Black
                )
            }
        }


        if (isSwiped) {
            Box(
                modifier = Modifier
                    .padding(end = 32.dp)
                    .align(Alignment.CenterEnd)
                    .clickable {
                        isSwiped = false
                        offsetX = 0f
                        taskViewModel.deleteTask(task.id)
                    }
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

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onShowAddDialog: (Boolean) -> Unit) {
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var taskTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(width = 1.dp, color = BlueSecondary, shape = RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                Text(
                    text = "TASK",
                    color = Color.Black,
                    style = Typography.titleLarge
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AddDateTime(
                        selectedDate,
                        onSelectedDate = { selectedDate = it },
                        taskTitle,
                        category,
                        notes,
                        onShowAddDialog
                    )
                    AddTaskTitle(onTaskTitleCreated = { taskTitle = it })
                    AddCategory(onCategoryCreated = { category = it })
                    AddDescription(onDescriptionCreated = { notes = it })
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddDateTime(
    selectedDate: LocalDate?,
    onSelectedDate: (LocalDate?) -> Unit,
    taskTitle: String,
    category: String,
    notes: String,
    onShowAddDialog: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val taskViewModel = hiltViewModel<TaskViewModel>()

    var showDateTimeDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(200.dp)
                .border(
                    width = 1.dp,
                    color = BlueSecondary,
                    shape = CircleShape
                )
                .clip(CircleShape)
                .clickable { showDateTimeDialog = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                text = selectedDate?.toString() ?: "Enter Date & Time",
                color = Color.Black
            )
        }

        Button(
            onClick = {
                if (selectedDate == null) {
                    Toast.makeText(context, "Please enter date and time", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (taskTitle.isBlank()) {
                    Toast.makeText(context, "Please enter task title", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (category.isBlank()) {
                    Toast.makeText(context, "Please enter category", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (notes.isBlank()) {
                    Toast.makeText(context, "Please enter notes", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                taskViewModel.insertTask(
                    TaskEntity(
                        title = taskTitle,
                        category = category,
                        notes = notes,
                        date = selectedDate
                    )
                )

                onShowAddDialog(false)

                Toast.makeText(context, "Task added successfully", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
        ) {
            Text(
                text = "Save",
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }

    if (showDateTimeDialog) {
        ShowDateTimeDialog(onDismiss = { showDateTimeDialog = false }, onSelectedDate)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ShowDateTimeDialog(onDismiss: () -> Unit, onSelectedDate: (LocalDate?) -> Unit) {
    val reminders1 = listOf("No Date", "Today", "Tomorrow")
    val reminders2 = listOf("3 Days Later", "This Sunday")
    var selectedReminder by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(width = 2.dp, color = BlueSecondary, shape = RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DatePicker(
                    Modifier.padding(vertical = 0.dp),
                    onSelectedDate = { selectedDate = it }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    reminders1.forEach { reminder ->
                        val isSelected = selectedReminder == reminder

                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) BlueSecondary else Color.White,
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 2.dp,
                                    color = BlueSecondary,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedReminder = reminder },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                text = reminder,
                                style = Typography.bodyLarge.copy(
                                    color = if (isSelected) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    reminders2.forEach { reminder ->
                        val isSelected = selectedReminder == reminder

                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) BlueSecondary else Color.White,
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 2.dp,
                                    color = BlueSecondary,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedReminder = reminder },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                text = reminder,
                                style = Typography.bodyLarge.copy(
                                    color = if (isSelected) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                listOf(
                    Pair(R.drawable.timer, "Timer"),
                    Pair(R.drawable.repeat, "Repeat Task")
                ).forEach { (iconRes, text) ->
                    Scheduler(iconRes, text)
                }
            }

            TextButton(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 38.dp, top = 68.dp),
                onClick = {
                    onSelectedDate(selectedDate)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
            ) {
                Text(
                    text = "Save",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun Scheduler(@DrawableRes iconRes: Int, text: String) {
    var isSelected by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = BlueSecondary,
                shape = RoundedCornerShape(16.dp)
            )
            .background(
                if (isSelected) BlueSecondary else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { isSelected = !isSelected }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = text,
                    modifier = Modifier.size(34.dp),
                    tint = if (isSelected) Color.White else Color.Black
                )

                Text(
                    text = text,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else Color.Black
                )
            }

            Box(
                modifier = Modifier
                    .background(if (isSelected) Color.White else Color.Transparent, CircleShape)
                    .border(
                        width = 2.dp,
                        color = BlueSecondary,
                        shape = CircleShape
                    )
            ) {
                Text(
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 20.dp),
                    text = if (isSelected) "Yes" else "No",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun AddTaskTitle(onTaskTitleCreated: (String) -> Unit) {
    var value by remember { mutableStateOf("") }

    TextField(
        value = value,
        onValueChange = { value = it },
        placeholder = {
            Text(
                text = "Enter Task Title",
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            focusedContainerColor = BlueSecondary,
            focusedTextColor = Color.White,
            focusedPlaceholderColor = Color.White,
            unfocusedPlaceholderColor = Color.Black
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = BlueSecondary, shape = CircleShape),
        shape = CircleShape
    )

    onTaskTitleCreated(value)
}

@Composable
private fun AddCategory(onCategoryCreated: (String) -> Unit) {
    val categoryViewModel = hiltViewModel<CategoryViewModel>()

    var selectedCategory by remember { mutableStateOf("No Category") }
    var showCategories by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val categories = listOf("No Category", "Work", "Personal", "Wishlist")

    val allCategories by categoryViewModel.getAllCategories().collectAsState(initial = emptyList())

    Box {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .border(width = 1.dp, color = BlueSecondary, shape = CircleShape)
                .clickable { showCategories = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = selectedCategory,
                modifier = Modifier.padding(vertical = 12.dp),
                color = Color.Black
            )
        }

        DropdownMenu(
            expanded = showCategories,
            onDismissRequest = { showCategories = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            modifier = Modifier
                .border(
                    1.dp,
                    BlueSecondary,
                    RoundedCornerShape(24.dp)
                )
        ) {
            categories.forEach { category ->
                val isSelected = category == selectedCategory

                DropdownMenuItem(
                    text = { Text(category, color = Color.Black) },
                    onClick = {
                        selectedCategory = category
                        onCategoryCreated(category)
                        showCategories = false
                    },
                    modifier = Modifier.background(if (isSelected) BlueSecondary else Color.Transparent)
                )
            }

            if (allCategories.isNotEmpty()) {
                allCategories.forEach { category ->
                    val isSelected = category.categoryName == selectedCategory

                    DropdownMenuItem(
                        text = { Text(category.categoryName, color = Color.Black) },
                        onClick = {
                            selectedCategory = category.categoryName
                            onCategoryCreated(category.categoryName)
                            showCategories = false
                        },
                        modifier = Modifier.background(if (isSelected) BlueSecondary else Color.Transparent)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { showCreateDialog = true },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = Color.Black
                )
                Text("Create New", color = Color.Black)
            }
        }
    }

    if (showCreateDialog) {
        AddCategoryDialog(onDismiss = { showCreateDialog = false })
    }
}

@Composable
fun AddCategoryDialog(onDismiss: () -> Unit) {
    val categoryViewModel = hiltViewModel<CategoryViewModel>()

    var value by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(width = 2.dp, color = BlueSecondary, shape = RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Create New Category",
                    style = Typography.bodyLarge.copy(
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                )

                TextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = { Text(text = "Enter Category Name") },
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        focusedContainerColor = BlueSecondary,
                        focusedTextColor = Color.White,
                        focusedPlaceholderColor = Color.White,
                        unfocusedPlaceholderColor = Color.Black,
                    ),
                    shape = CircleShape,
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = BlueSecondary,
                        shape = CircleShape
                    )
                )

                Button(
                    onClick = {
                        categoryViewModel.createCategory(CategoryEntity(categoryName = value))
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BlueSecondary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Create",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AddDescription(onDescriptionCreated: (String) -> Unit) {
    var value by remember { mutableStateOf("") }

    TextField(
        value = value,
        onValueChange = { value = it },
        placeholder = { Text(text = "Notes...") },
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            focusedContainerColor = BlueSecondary,
            focusedTextColor = Color.White,
            focusedPlaceholderColor = Color.White,
            unfocusedPlaceholderColor = Color.Black
        ),
        modifier = Modifier
            .height(180.dp)
            .fillMaxWidth()
            .border(width = 1.dp, color = BlueSecondary, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp)
    )

    onDescriptionCreated(value)
}

@Composable
private fun CategoryHeader(
    selectedCategory: String,
    onSelectedCategory: (String) -> Unit,
    onFilterValue: (String) -> Unit,
    onShowDialog: (Boolean) -> Unit
) {
    val categoryViewModel = hiltViewModel<CategoryViewModel>()

    val defaultCategories = listOf("Work", "Personal", "Wishlist")
    var showDropDown by remember { mutableStateOf(false) }

    val allCategories by categoryViewModel.getAllCategories().collectAsState(initial = emptyList())

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(
                modifier = Modifier
                    .width(306.dp)
                    .height(70.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .clickable { onSelectedCategory("All") }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.cloud),
                            contentDescription = "Logo",
                            modifier = Modifier.size(64.dp),
                            tint = if (selectedCategory != "All") BlueTertiary else BlueSecondary
                        )

                        Text(
                            text = "All",
                            color = if (selectedCategory == "All") Color.White else GrayPrimary,
                            modifier = Modifier.offset(y = 4.dp)
                        )
                    }
                }

                items(defaultCategories) { category ->
                    val isSelected = selectedCategory == category

                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) BlueSecondary else BlueTertiary,
                                CircleShape
                            )
                            .clickable { onSelectedCategory(category) }
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) Color.White else GrayPrimary,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 12.dp)
                        )
                    }
                }

                items(allCategories) { category ->
                    val isSelected = selectedCategory == category.categoryName

                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) BlueSecondary else BlueTertiary,
                                CircleShape
                            )
                            .clickable { onSelectedCategory(category.categoryName) }
                    ) {
                        Text(
                            text = category.categoryName,
                            color = if (isSelected) Color.White else GrayPrimary,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 12.dp)
                        )
                    }
                }
            }

            Box {
                Icon(
                    painter = painterResource(R.drawable.more),
                    contentDescription = "More",
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { showDropDown = true },
                    tint = GrayPrimary
                )

                DropdownMenu(
                    modifier = Modifier
                        .border(
                            width = 3.dp,
                            color = BlueSecondary,
                            shape = RoundedCornerShape(24.dp)
                        )
                        .background(Color.White, RoundedCornerShape(24.dp)),
                    expanded = showDropDown,
                    onDismissRequest = { showDropDown = false },
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Manage Categories",
                            color = GrayPrimary
                        )

                        listOf("Search", "Sort by").forEach { text ->
                            var isHovered by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = if (isHovered) BlueSecondary else Color.White,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap = {
                                                onFilterValue(text)

                                                if (text == "Sort by") {
                                                    onShowDialog(true)
                                                }

                                                showDropDown = false
                                            },
                                            onLongPress = { isHovered = true }
                                        )
                                    },
                                contentAlignment = Alignment.CenterStart,
                                content = {
                                    Text(
                                        text = text,
                                        color = GrayPrimary,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHeader(
    onFilterValue: (String) -> Unit,
    onSearchedTasks: (List<TaskEntity>) -> Unit
) {
    val taskViewModel = hiltViewModel<TaskViewModel>()
    var value by remember { mutableStateOf("") }
    var showDropDown by remember { mutableStateOf(false) }

    LaunchedEffect(value) {
        taskViewModel.searchTasksByTitle(value).collect {
            onSearchedTasks(it)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onFilterValue("") },
                tint = Color.Black
            )

            TextField(
                modifier = Modifier.width(260.dp),
                value = value,
                onValueChange = {
                    value = it
                },
                placeholder = { Text(text = "Search...", fontWeight = FontWeight.Bold) },
                colors = TextFieldDefaults.colors(
                    unfocusedPlaceholderColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    unfocusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Black,
                    focusedTextColor = Color.Black,
                    focusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Black,
                    focusedPlaceholderColor = Color.Black,
                )
            )

            Box {
                Icon(
                    painter = painterResource(R.drawable.more),
                    contentDescription = "More",
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { showDropDown = true },
                    tint = GrayPrimary
                )

                DropdownMenu(
                    modifier = Modifier
                        .border(
                            width = 3.dp,
                            color = BlueSecondary,
                            shape = RoundedCornerShape(24.dp)
                        )
                        .background(Color.White, RoundedCornerShape(24.dp)),
                    expanded = showDropDown,
                    onDismissRequest = { showDropDown = false },
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Manage Categories",
                            color = GrayPrimary
                        )

                        listOf("Search", "Sort by").forEach { text ->
                            var isHovered by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = if (isHovered) BlueSecondary else Color.White,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap = {
                                                onFilterValue(text)
                                                showDropDown = false
                                            },
                                            onLongPress = { isHovered = true }
                                        )
                                    },
                                contentAlignment = Alignment.CenterStart,
                                content = {
                                    Text(
                                        text = text,
                                        color = GrayPrimary,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowSortDialog(
    onShowDialog: (Boolean) -> Unit,
    onFilterValue: (String) -> Unit,
    onSelectedSortType: (String) -> Unit
) {
    var selectedType by rememberSaveable { mutableStateOf("") }

    val types = listOf(
        "Due Date & Time",
        "Task Creation Time(Latest at the bottom)",
        "Task Creation Time(Latest at the top)",
        "Alphabetical A-Z",
        "Alphabetical Z-A",
        "Manual(Long press to sort)",
    )

    Dialog(
        onDismissRequest = {
            onFilterValue("")
            onShowDialog(false)
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .border(width = 2.dp, color = BlueSecondary, shape = RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 24.dp)) {
                Text(
                    text = "Tasks Sorted by",
                    style = Typography.titleMedium.copy(
                        fontWeight = FontWeight.W900,
                        color = Color.Black
                    ),
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    types.forEach { type ->
                        val isSelected = selectedType == type

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectedSortType(type)
                                    onFilterValue("")
                                    /*selectedType = type
                                    */
                                    onShowDialog(false)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(Color.White, CircleShape)
                                    .border(
                                        width = 2.dp,
                                        color = Color.Black,
                                        shape = CircleShape
                                    ),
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
                                text = type,
                                color = Color.Black,
                                style = Typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}