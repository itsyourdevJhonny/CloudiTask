package com.cloudi.task.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cloudi.task.R
import com.cloudi.task.data.model.DailyTaskProgress
import com.cloudi.task.data.viewmodel.CategoryViewModel
import com.cloudi.task.data.viewmodel.TaskViewModel
import com.cloudi.task.data.viewmodel.UserViewModel
import com.cloudi.task.ui.theme.BlueSecondary
import com.cloudi.task.ui.theme.GrayPrimary
import com.cloudi.task.ui.theme.Typography
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onClick: (String) -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Header()
            CompletedAndPendingTask(onClick)
            DailyTaskCompletion()
            TaskInNext7Days()
            PendingTasksCategories()
        }
    }
}

@Composable
fun Header(modifier: Modifier = Modifier) {
    val userViewModel = hiltViewModel<UserViewModel>()
    val user by userViewModel.getUser().collectAsState(initial = null)

    Row(
        modifier = modifier
            .padding(12.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(BlueSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.user),
                contentDescription = "User",
                modifier = Modifier.size(28.dp),
                tint = Color.White
            )
        }

        Text(
            text = if (user != null) user!!.name else "User",
            style = Typography.titleMedium.copy(fontWeight = FontWeight.W900),
            color = Color.Black
        )
    }
}

@Composable
private fun CompletedAndPendingTask(onClick: (String) -> Unit) {
    val taskViewModel = hiltViewModel<TaskViewModel>()

    val completedTasks by taskViewModel.getCompletedTasks().collectAsState(initial = emptyList())
    val pendingTasks by taskViewModel.getPendingTasks().collectAsState(initial = emptyList())

    val tasks = listOf(completedTasks.size to "Completed", pendingTasks.size to "Pending")

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        tasks.forEach { (count, type) ->
            Column(
                modifier = Modifier
                    .width(150.dp)
                    .height(110.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .clickable {
                        onClick(type)
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$count",
                    style = Typography.headlineSmall.copy(
                        color = Color.Black,
                        fontWeight = FontWeight.W900
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "$type tasks",
                    color = GrayPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DailyTaskCompletion() {
    val scope = rememberCoroutineScope()
    val taskViewModel = hiltViewModel<TaskViewModel>()

    val dailyProgress by remember {
        taskViewModel.getDailyProgress().stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    }.collectAsState(initial = emptyList())

    val categoryProgress by remember {
        taskViewModel.getCategoryProgress()
            .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())
    }.collectAsState(initial = emptyList())

    var range by remember { mutableStateOf("WEEK") }

    val filteredProgress =
        if (range == "WEEK") dailyProgress.takeLast(7)
        else dailyProgress.takeLast(30)

    val streak = remember(dailyProgress) {
        var count = 0
        var expectedDate = LocalDate.now()

        for (item in dailyProgress.asReversed()) {
            val date = LocalDate.ofEpochDay(item.date)
            if (date == expectedDate && item.total > 0 && item.completed == item.total) {
                count++
                expectedDate = expectedDate.minusDays(1)
            } else break
        }
        count
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

            Text(
                text = "Completion of Daily Tasks",
                fontWeight = FontWeight.Bold,
                color = GrayPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("WEEK", "MONTH").forEach {
                    Text(
                        text = it,
                        modifier = Modifier
                            .background(
                                if (range == it) BlueSecondary else Color.LightGray,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { range = it }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "🔥 $streak Day Streak",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF5722)
            )

            if (filteredProgress.isEmpty()) {
                Text(
                    text = "No task data",
                    color = GrayPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    val points = filteredProgress.map {
                        it.completed.toFloat() / it.total.coerceAtLeast(1)
                    }

                    val stepX = size.width / (points.size - 1).coerceAtLeast(1)

                    points.forEachIndexed { i, value ->
                        if (i < points.lastIndex) {
                            drawLine(
                                color = BlueSecondary,
                                start = Offset(
                                    x = i * stepX,
                                    y = size.height * (1f - value)
                                ),
                                end = Offset(
                                    x = (i + 1) * stepX,
                                    y = size.height * (1f - points[i + 1])
                                ),
                                strokeWidth = 4f
                            )
                        }

                        drawCircle(
                            color = BlueSecondary,
                            radius = 6f,
                            center = Offset(
                                x = i * stepX,
                                y = size.height * (1f - value)
                            )
                        )
                    }
                }
            }

            Text(
                text = "Completion by Category",
                fontWeight = FontWeight.Bold,
                color = GrayPrimary
            )

            if (categoryProgress.isEmpty()) {
                Text(
                    text = "No category data",
                    color = GrayPrimary,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    categoryProgress.forEach { category ->

                        val ratio =
                            category.completed.toFloat() / category.total.coerceAtLeast(1)

                        Column {
                            Text(
                                text = category.category,
                                fontWeight = FontWeight.Bold,
                                color = GrayPrimary
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .background(Color.LightGray, RoundedCornerShape(4.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .height(8.dp)
                                        .background(
                                            when {
                                                ratio == 1f -> Color(0xFF4CAF50)
                                                ratio >= 0.5f -> Color(0xFFFFC107)
                                                else -> Color(0xFFF44336)
                                            },
                                            RoundedCornerShape(4.dp)
                                        )
                                )
                            }

                            Text(
                                text = "${(ratio * 100).toInt()}% completed",
                                fontSize = 12.sp,
                                color = GrayPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun TaskInNext7Days() {
    val taskViewModel = hiltViewModel<TaskViewModel>()

    val today = LocalDate.now().toEpochDay()
    val next7Days = LocalDate.now().plusDays(7).toEpochDay()

    val tasks by taskViewModel.getTasksForNext7Days(today, next7Days)
        .collectAsState(initial = emptyList())

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tasks in Next 7 days",
                color = GrayPrimary,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier.background(BlueSecondary, CircleShape)
            ) {
                Text(
                    text = "(${tasks.size})",
                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun PendingTasksCategories() {
    val categoryViewModel = hiltViewModel<CategoryViewModel>()
    val taskViewModel = hiltViewModel<TaskViewModel>()

    val categories by categoryViewModel.getAllCategories().collectAsState(initial = emptyList())

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .background(Color.White, RoundedCornerShape(8.dp))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Pending Tasks in Categories",
                color = GrayPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            categories.forEach { category ->
                val pendingTasks by taskViewModel.getPendingTasksByCategory(category.categoryName)
                    .collectAsState(initial = emptyList())

                if (pendingTasks.isNotEmpty()) {
                    Text(
                        text = "${category.categoryName} (${pendingTasks.size})",
                        color = Color.Black,
                        style = Typography.bodyLarge
                    )
                }
            }
        }
    }
}