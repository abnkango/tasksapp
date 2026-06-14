package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Task
import com.example.ui.theme.*

enum class ActiveTab {
    TASKS,
    POMODORO
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyFlowApp(viewModel: DailyFlowViewModel) {
    var activeTab by remember { mutableStateOf(ActiveTab.TASKS) }
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val selectedTask by viewModel.selectedTask.collectAsStateWithLifecycle()
    val timerCompletedTrigger by viewModel.timerCompletedTrigger.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_scaffold"),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("navigation_bar")
            ) {
                NavigationBarItem(
                    selected = activeTab == ActiveTab.TASKS,
                    onClick = { activeTab = ActiveTab.TASKS },
                    label = { Text("قائمة مهامي", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == ActiveTab.TASKS) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = "مهامي"
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangePrimary,
                        selectedTextColor = OrangePrimary,
                        indicatorColor = OrangeLight
                    ),
                    modifier = Modifier.testTag("nav_item_tasks")
                )

                NavigationBarItem(
                    selected = activeTab == ActiveTab.POMODORO,
                    onClick = { activeTab = ActiveTab.POMODORO },
                    label = { Text("بومودورو", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == ActiveTab.POMODORO) Icons.Filled.Timer else Icons.Outlined.Timer,
                            contentDescription = "مؤقت بومودورو"
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangePrimary,
                        selectedTextColor = OrangePrimary,
                        indicatorColor = OrangeLight
                    ),
                    modifier = Modifier.testTag("nav_item_pomodoro")
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (activeTab) {
                ActiveTab.TASKS -> {
                    TasksScreen(
                        tasks = tasks,
                        selectedTask = selectedTask,
                        onTaskSelectForFocus = { viewModel.selectTask(it) },
                        onAddTask = { viewModel.addTask(it) },
                        onToggleTask = { viewModel.toggleTaskCompletion(it) },
                        onDeleteTask = { viewModel.deleteTask(it) },
                        onClearCompleted = { viewModel.clearCompletedTasks() }
                    )
                }
                ActiveTab.POMODORO -> {
                    PomodoroScreen(viewModel = viewModel)
                }
            }

            // Congratulations celebration dialog
            if (timerCompletedTrigger) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissCompletedTrigger() },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.dismissCompletedTrigger() },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                        ) {
                            Text("رائع، سأكمل!", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🎉 عمل رائع!", color = OrangePrimary, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        }
                    },
                    text = {
                        Column {
                            Text(
                                "لقد أكملت جلسة التركيز بنجاح! خذ استراحة قصيرة لتجديد نشاطك.",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (selectedTask != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = OrangeLight),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Stars, contentDescription = "انجاز", tint = OrangePrimary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "مهمتك: ${selectedTask!!.title}\nتم زيادة مؤقتها لتصبح ⏱️ ${selectedTask!!.pomodorosDone + 1}",
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp,
                                            color = CharcoalDark
                                        )
                                    }
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    }
}

@Composable
fun TasksScreen(
    tasks: List<Task>,
    selectedTask: Task?,
    onTaskSelectForFocus: (Task?) -> Unit,
    onAddTask: (String) -> Unit,
    onToggleTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onClearCompleted: () -> Unit
) {
    var newTaskTitle by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    val completedCount = tasks.count { it.isCompleted }
    val totalCount = tasks.size
    val pendingCount = totalCount - completedCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Gorgeous custom rounded header bar matching Natural Tones design
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(OrangeDark, OrangePrimary)
                    )
                )
                .padding(top = 40.dp, start = 24.dp, end = 24.dp, bottom = 36.dp)
        ) {
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Daily Flow",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "مهامي اليومية ✨",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Progress indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp)) {
                            CircularProgressIndicator(
                                progress = { if (totalCount > 0) completedCount.toFloat() / totalCount else 0f },
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.3f),
                                strokeWidth = 5.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = if (totalCount > 0) "${(completedCount * 100) / totalCount}%" else "0%",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Right: Quick stats
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "المنجز اليوم: $completedCount من $totalCount",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (pendingCount > 0) {
                            Text(
                                text = "متبقي $pendingCount مهام تنتظرك 💪",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else if (totalCount > 0) {
                            Text(
                                text = "أكملت جميع مهامك، مذهل! 🎉",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Add task card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .offset(y = (-16).dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            onAddTask(newTaskTitle)
                            newTaskTitle = ""
                            keyboardController?.hide()
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(OrangePrimary, shape = RoundedCornerShape(12.dp))
                        .testTag("add_task_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "إضافة مهمة", tint = Color.White)
                }

                Spacer(modifier = Modifier.width(8.dp))

                TextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    placeholder = {
                        Text(
                            text = "اكتب مهمتك القادمة هنا...",
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (newTaskTitle.isNotBlank()) {
                                onAddTask(newTaskTitle)
                                newTaskTitle = ""
                                keyboardController?.hide()
                            }
                        }
                    ),
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, fontSize = 16.sp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("task_input_field")
                )
            }
        }

        // Task operations helper (Clear completed)
        if (completedCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-10).dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تصفية المهام المكتملة",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Button(
                    onClick = onClearCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeLight,
                        contentColor = OrangeDark
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(28.dp).testTag("clear_completed_button")
                ) {
                    Icon(
                        Icons.Default.DeleteSweep,
                        contentDescription = "تنظيف",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("مسح المنجز", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Tasks List
        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditCalendar,
                        contentDescription = "لا توجد مهام",
                        tint = OrangePrimary.copy(alpha = 0.3f),
                        modifier = Modifier.size(80.dp)
                    )
                    Text(
                        text = "لا توجد مهام حالياً.\nابدأ بإضافة مهمة جديدة ليومك! ✨",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 24.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskItemCard(
                        task = task,
                        isFocusedCurrent = selectedTask?.id == task.id,
                        onToggle = { onToggleTask(task) },
                        onDelete = { onDeleteTask(task) },
                        onFocusSelect = {
                            if (selectedTask?.id == task.id) {
                                onTaskSelectForFocus(null)
                            } else {
                                onTaskSelectForFocus(task)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskItemCard(
    task: Task,
    isFocusedCurrent: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onFocusSelect: () -> Unit
) {
    val strikeThroughColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
    val textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
    val taskTextColor = if (task.isCompleted) strikeThroughColor else MaterialTheme.colorScheme.onBackground

    val cardBorderColor by animateColorAsState(
        targetValue = if (isFocusedCurrent) OrangePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        animationSpec = spring(),
        label = "border_color"
    )

    val cardBgColor by animateColorAsState(
        targetValue = if (isFocusedCurrent) OrangeLight.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
        label = "card_bg"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isFocusedCurrent) 2.dp else 1.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isFocusedCurrent) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Delete button on the left (matches RTL structure nicely)
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("delete_task_${task.id}")
            ) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "حذف المهمة",
                    tint = Color.Red.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Focus selector button (Pomodoro Target)
            IconButton(
                onClick = onFocusSelect,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isFocusedCurrent) OrangePrimary else Color.Transparent)
                    .testTag("focus_task_${task.id}")
            ) {
                Icon(
                    Icons.Filled.Timer,
                    contentDescription = "اختر للتركيز",
                    tint = if (isFocusedCurrent) Color.White else OrangePrimary.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Text & Pomodoro Counter
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = task.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = taskTextColor,
                    textDecoration = textDecoration,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )

                if (task.pomodorosDone > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.background(OrangeLight, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${task.pomodorosDone} تركيز",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = OrangeDark
                        )
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "دورات مكتملة",
                            tint = OrangePrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            // Custom Checkbox on the right
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("toggle_task_${task.id}")
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = "تحديد كمنتهية",
                    tint = if (task.isCompleted) OrangePrimary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
fun PomodoroScreen(viewModel: DailyFlowViewModel) {
    val presetMinutes by viewModel.presetMinutes.collectAsStateWithLifecycle()
    val timeLeftSeconds by viewModel.timeLeftSeconds.collectAsStateWithLifecycle()
    val maxSeconds by viewModel.maxDurationSeconds.collectAsStateWithLifecycle()
    val isRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
    val selectedTask by viewModel.selectedTask.collectAsStateWithLifecycle()

    val progress = if (maxSeconds > 0) timeLeftSeconds.toFloat() / maxSeconds else 0f
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress_anim")

    val formattedMinutes = (timeLeftSeconds / 60).toString().padStart(2, '0')
    val formattedSeconds = (timeLeftSeconds % 60).toString().padStart(2, '0')

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // App title
        Text(
            text = "مؤقت بومودورو ⏱️",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = OrangeDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )

        // Selected Task banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = OrangeLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (selectedTask != null) {
                    IconButton(
                        onClick = { viewModel.selectTask(null) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "إزالة", tint = OrangeDark)
                    }
                } else {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = "تنبيه",
                        tint = OrangeDark,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(
                        text = if (selectedTask != null) "أنت تركز حالياً على:" else "التركيز الحالي:",
                        fontSize = 12.sp,
                        color = OrangeDark.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = selectedTask?.title ?: "تأمل عام أو ريجيم تركيز (غير محدد)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CharcoalDark,
                        maxLines = 1,
                        textAlign = TextAlign.Right
                    )
                }

                Icon(
                    imageVector = Icons.Filled.Stars,
                    contentDescription = "تركيز",
                    tint = OrangePrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Circular Timer Display
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(260.dp)
                .padding(16.dp)
        ) {
            // Elegant background soft circle
            CircularProgressIndicator(
                progress = { 1f },
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                strokeWidth = 12.dp,
                modifier = Modifier.fillMaxSize()
            )

            // Dynamic progress orange bar
            CircularProgressIndicator(
                progress = { animatedProgress },
                color = OrangePrimary,
                strokeWidth = 12.dp,
                modifier = Modifier.fillMaxSize()
            )

            // Digital Counter display
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$formattedMinutes:$formattedSeconds",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = OrangeDark,
                    letterSpacing = (-1).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isRunning) "جاري التركيز..." else "متوقف مؤقتاً",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        var showOptions by remember { mutableStateOf(false) }

        // Play, Pause, Reset Controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Reset button
            IconButton(
                onClick = { viewModel.resetTimer() },
                modifier = Modifier
                    .size(54.dp)
                    .background(MaterialTheme.colorScheme.surface, shape = CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                    .testTag("reset_timer_button")
            ) {
                Icon(
                    Icons.Filled.Refresh,
                    contentDescription = "بدء من جديد",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.size(26.dp)
                )
            }

            // Main Play/Pause Button
            Button(
                onClick = { if (isRunning) viewModel.pauseTimer() else viewModel.startTimer() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangePrimary,
                    contentColor = Color.White
                ),
                shape = CircleShape,
                modifier = Modifier
                    .size(76.dp)
                    .testTag("play_pause_timer_button"),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isRunning) "إيقاف مؤقت" else "تشغيل",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }

            // Quick Toggle options (Sound/Vibrate feedback indicators)
            IconButton(
                onClick = { showOptions = !showOptions },
                modifier = Modifier
                    .size(54.dp)
                    .background(MaterialTheme.colorScheme.surface, shape = CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = "خيارات التنبيه",
                    tint = if (showOptions) OrangePrimary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Options panel (Sound & vibration toggles)
        AnimatedVisibility(
            visible = showOptions,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    var isBeepByState by remember { mutableStateOf(viewModel.isSoundEnabled) }
                    var isVibByState by remember { mutableStateOf(viewModel.isVibrationEnabled) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(
                            checked = isBeepByState,
                            onCheckedChange = {
                                isBeepByState = it
                                viewModel.isSoundEnabled = it
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = OrangePrimary, checkedTrackColor = OrangeContainer)
                        )
                        Text("تنبيه صوتي رنين عند الاكتمال", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(
                            checked = isVibByState,
                            onCheckedChange = {
                                isVibByState = it
                                viewModel.isVibrationEnabled = it
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = OrangePrimary, checkedTrackColor = OrangeContainer)
                        )
                        Text("اهتزاز الهاتف عند الاكتمال", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // Custom duration selection (بومودورو مخصص كم دقيقة)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "تخصيص وقت بومودورو ⏱️",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Quick presets
                val presetOptions = listOf(5, 15, 25, 45, 60)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    presetOptions.forEach { mins ->
                        val isCurrent = presetMinutes == mins
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isCurrent) OrangePrimary else OrangeLight.copy(alpha = 0.5f))
                                .clickable { viewModel.setPresetMinutes(mins) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "$mins د",
                                color = if (isCurrent) Color.White else OrangeDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Fine slider selection to set exact custom minutes
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Slider(
                        value = presetMinutes.toFloat(),
                        onValueChange = { viewModel.setPresetMinutes(it.toInt()) },
                        valueRange = 1f..120f,
                        colors = SliderDefaults.colors(
                            thumbColor = OrangePrimary,
                            activeTrackColor = OrangePrimary,
                            inactiveTrackColor = OrangeContainer
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("120 دقيقة", fontSize = 11.sp, color = EarthyGrey)
                        Text(
                            text = "المؤقت الحالي: $presetMinutes دقيقة",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OrangePrimary
                        )
                        Text("1 دقيقة", fontSize = 11.sp, color = EarthyGrey)
                    }
                }
            }
        }
    }
}
