package com.example.ui

import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Task
import java.text.SimpleDateFormat
import java.util.*

enum class ScreenTab {
    TASKS, CALENDAR, SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var currentTab by remember { mutableStateOf(ScreenTab.TASKS) }
    var showAddDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }

    val categories = listOf("All", "Work", "Personal", "Health", "Shopping", "Others")

    // For the Calendar tab
    var selectedCalendarDate by remember { mutableStateOf(Calendar.getInstance()) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF)),
        containerColor = Color(0xFFFEF7FF),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFEF7FF))
            ) {
                // Large App Bar Custom Styling for Clean Minimalism
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 24.dp, start = 24.dp, end = 24.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val titleText = when (currentTab) {
                            ScreenTab.TASKS -> "Today"
                            ScreenTab.CALENDAR -> "Calendar"
                            ScreenTab.SETTINGS -> "Settings"
                        }
                        Text(
                            text = titleText,
                            color = Color(0xFF1D1B20),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 40.sp
                        )
                        val subtitle = when (currentTab) {
                            ScreenTab.TASKS -> SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(Date())
                            ScreenTab.CALENDAR -> "Organize by deadline"
                            ScreenTab.SETTINGS -> "Customization & Storage"
                        }
                        Text(
                            text = subtitle.uppercase(),
                            color = Color(0xFF49454F),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (currentTab == ScreenTab.TASKS) {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.Sort,
                                    contentDescription = "Sort Tasks",
                                    tint = Color(0xFF1D1B20)
                                )
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Default (Priority & Status)") },
                                    leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF6750A4)) },
                                    onClick = {
                                        viewModel.setSortBy(SortOption.DEFAULT)
                                        showSortMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("By Priority") },
                                    leadingIcon = { Icon(Icons.Default.KeyboardDoubleArrowUp, contentDescription = null, tint = Color(0xFFFFA726)) },
                                    onClick = {
                                        viewModel.setSortBy(SortOption.PRIORITY)
                                        showSortMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("By Due Date") },
                                    leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color(0xFF6750A4)) },
                                    onClick = {
                                        viewModel.setSortBy(SortOption.DUE_DATE)
                                        showSortMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Alphabetical") },
                                    leadingIcon = { Icon(Icons.Default.SortByAlpha, contentDescription = null, tint = Color(0xFF6750A4)) },
                                    onClick = {
                                        viewModel.setSortBy(SortOption.ALPHABETICAL)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }

                        // Profile Circle
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFEADDFF),
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { currentTab = ScreenTab.SETTINGS }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "JD",
                                    color = Color(0xFF21005D),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Elegant M3 Pill Navigation Bar matching design properties
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF3EDF7),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(80.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        Triple(ScreenTab.TASKS, "Tasks", Icons.Default.FormatListBulleted),
                        Triple(ScreenTab.CALENDAR, "Calendar", Icons.Default.CalendarToday),
                        Triple(ScreenTab.SETTINGS, "Settings", Icons.Default.Settings)
                    )

                    tabs.forEach { (tab, label, icon) ->
                        val isActive = currentTab == tab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { currentTab = tab }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isActive) Color(0xFFE8DEF8) else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isActive) Color(0xFF6750A4) else Color(0xFF49454F)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = label.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                color = if (isActive) Color(0xFF6750A4) else Color(0xFF49454F),
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (currentTab != ScreenTab.SETTINGS) {
                FloatingActionButton(
                    onClick = {
                        taskToEdit = null
                        showAddDialog = true
                    },
                    containerColor = Color(0xFFD0BCFF),
                    contentColor = Color(0xFF21005D),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_task_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Task",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = currentTab,
            animationSpec = spring(),
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFFEF7FF))
        ) { targetTab ->
            when (targetTab) {
                ScreenTab.TASKS -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Stat display matching design mockup
                        DashboardProgressCard(
                            totalCount = uiState.totalCount,
                            completedCount = uiState.completedCount,
                            completionRate = uiState.completionRate,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )

                        // Search Input capsule style with very clean border
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.setSearchQuery(it) },
                            placeholder = { Text("Search tasks...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF49454F)) },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color(0xFF49454F))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = Color(0xFF6750A4).copy(alpha = 0.3f),
                                unfocusedIndicatorColor = Color(0xFFCAC4D0).copy(alpha = 0.5f),
                                focusedLabelColor = Color(0xFF1D1B20),
                                unfocusedLabelColor = Color(0xFF49454F)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 8.dp)
                                .testTag("search_input")
                        )

                        // Category selection chip row
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(categories) { category ->
                                val isSelected = uiState.currentCategory == category
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.setCategoryFilter(category) },
                                    label = { Text(category, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                    leadingIcon = {
                                        val icon = when (category) {
                                            "Work" -> Icons.Default.BusinessCenter
                                            "Personal" -> Icons.Default.Person
                                            "Health" -> Icons.Default.Favorite
                                            "Shopping" -> Icons.Default.ShoppingCart
                                            "Others" -> Icons.Default.List
                                            else -> Icons.Default.DoneAll
                                        }
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF6750A4),
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = Color.White,
                                        labelColor = Color(0xFF1D1B20)
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = if (isSelected) Color(0xFF6750A4) else Color(0xFFCAC4D0).copy(alpha = 0.5f),
                                        selectedBorderColor = Color(0xFF6750A4)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        // Main Checklist Scroll list
                        if (uiState.tasks.isEmpty()) {
                            EmptyStateLayout(
                                searchQuery = uiState.searchQuery,
                                currentCategory = uiState.currentCategory
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 80.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(uiState.tasks, key = { it.id }) { task ->
                                    TaskCardItem(
                                        task = task,
                                        onToggleCompletion = { viewModel.toggleTaskCompletion(task) },
                                        onEditClick = {
                                            taskToEdit = task
                                            showAddDialog = true
                                        },
                                        onDeleteClick = { viewModel.deleteTask(task) }
                                    )
                                }
                            }
                        }
                    }
                }

                ScreenTab.CALENDAR -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp)
                    ) {
                        // Calendar timeline
                        HorizontalCalendarRow(
                            selectedDate = selectedCalendarDate,
                            tasks = uiState.tasks,
                            onDateSelected = { selectedCalendarDate = it }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Filtered specific to calendar tap day
                        val datedTasks = uiState.tasks.filter { task ->
                            task.dueDate != null && isSameDay(task.dueDate, selectedCalendarDate.timeInMillis)
                        }

                        Text(
                            text = "Tasks for " + SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(selectedCalendarDate.time),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF1D1B20),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (datedTasks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = Color(0xFFCAC4D0),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No tasks due today",
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF49454F)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Enjoy your peaceful schedule space!",
                                        fontSize = 12.sp,
                                        color = Color(0xFF79747E)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(bottom = 80.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(datedTasks, key = { it.id }) { task ->
                                    TaskCardItem(
                                        task = task,
                                        onToggleCompletion = { viewModel.toggleTaskCompletion(task) },
                                        onEditClick = {
                                            taskToEdit = task
                                            showAddDialog = true
                                        },
                                        onDeleteClick = { viewModel.deleteTask(task) }
                                    )
                                }
                            }
                        }
                    }
                }

                ScreenTab.SETTINGS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        // User profile details matching initials card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFEADDFF),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "JD",
                                            color = Color(0xFF21005D),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = "John Doe",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color(0xFF1D1B20)
                                    )
                                    Text(
                                        text = "likhonrobidas@gmail.com",
                                        fontSize = 13.sp,
                                        color = Color(0xFF49454F)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Actions",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF6750A4),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f))
                        ) {
                            Column {
                                ListItem(
                                    headlineContent = { Text("Clear Completed Goals", fontWeight = FontWeight.Bold) },
                                    supportingContent = { Text("Permanently delete only checked items") },
                                    leadingContent = { Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color(0xFFB3261E)) },
                                    trailingContent = {
                                        IconButton(onClick = { viewModel.clearCompleted() }) {
                                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                                        }
                                    },
                                    colors = ListItemDefaults.colors(containerColor = Color.White)
                                )
                                HorizontalDivider(color = Color(0xFFCAC4D0).copy(alpha = 0.2f))
                                ListItem(
                                    headlineContent = { Text("Sort Rules", fontWeight = FontWeight.Bold) },
                                    supportingContent = { Text("Currently: ${uiState.currentSort.name}") },
                                    leadingContent = { Icon(Icons.Default.Sort, contentDescription = null, tint = Color(0xFF6750A4)) },
                                    colors = ListItemDefaults.colors(containerColor = Color.White)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Platform & Storage Metrics",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF6750A4),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Local Database Engine", fontSize = 13.sp, color = Color(0xFF49454F))
                                    Text("SQLite (Room)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D1B20))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Active Schema Version", fontSize = 13.sp, color = Color(0xFF49454F))
                                    Text("1 (Export False)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D1B20))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Uncompleted Task Counter", fontSize = 13.sp, color = Color(0xFF49454F))
                                    Text("${uiState.totalCount - uiState.completedCount} entries", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D1B20))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "To-Do List • Clean Minimalism Style Proto",
                            fontSize = 11.sp,
                            color = Color(0xFF79747E),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 32.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditTaskDialog(
            task = taskToEdit,
            onDismiss = {
                showAddDialog = false
                taskToEdit = null
            },
            onConfirm = { title, desc, cat, priority, dueDate ->
                if (taskToEdit == null) {
                    viewModel.addTask(title, desc, cat, priority, dueDate)
                } else {
                    viewModel.updateTask(
                        taskToEdit!!.copy(
                            title = title,
                            description = desc,
                            category = cat,
                            priority = priority,
                            dueDate = dueDate
                        )
                    )
                }
                showAddDialog = false
                taskToEdit = null
            }
        )
    }
}

@Composable
fun DashboardProgressCard(
    totalCount: Int,
    completedCount: Int,
    completionRate: Float,
    modifier: Modifier = Modifier
) {
    // Left Completed Card: bg-[#D0BCFF] text-[#21005D]. Right Pending Card: bg-[#E8DEF8] text-[#1D192B].
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .weight(1f)
                .height(96.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFD0BCFF))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$completedCount",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF21005D)
                )
                Text(
                    text = "Tasks done",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF21005D)
                )
            }
        }

        val pendingCount = totalCount - completedCount
        Card(
            modifier = Modifier
                .weight(1f)
                .height(96.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$pendingCount",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20)
                )
                Text(
                    text = "Pending",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20)
                )
            }
        }
    }
}

@Composable
fun TaskCardItem(
    task: Task,
    onToggleCompletion: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strikeAlpha = if (task.isCompleted) 0.6f else 1f
    val priorityColor = when (task.priority) {
        3 -> Color(0xFFB3261E) // Premium Red
        2 -> Color(0xFFFFA726) // Premium Orange
        else -> Color(0xFF4CAF50) // Easy Green
    }
    val priorityText = when (task.priority) {
        3 -> "High"
        2 -> "Medium"
        else -> "Low"
    }

    val cardBackground = when {
        task.isCompleted -> Color.White.copy(alpha = 0.6f)
        task.priority == 3 -> Color(0xFFEADDFF).copy(alpha = 0.5f) // selected focus vibe from design details
        else -> Color.White
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_item_card_${task.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        border = BorderStroke(
            width = 1.dp,
            color = if (task.isCompleted) Color(0xFFCAC4D0).copy(alpha = 0.2f) else Color(0xFF6750A4).copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (task.isCompleted) 0.dp else 1.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Replicated Custom Rounded-Corner Vector style checkbox buttons from design mockup HTML
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (task.isCompleted) Color(0xFF6750A4) else Color.Transparent)
                    .border(width = 2.dp, color = Color(0xFF6750A4), shape = RoundedCornerShape(6.dp))
                    .clickable { onToggleCompletion() }
                    .testTag("task_checkbox_${task.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed checkmark",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onEditClick() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = task.title,
                        fontWeight = if (task.isCompleted) FontWeight.Medium else FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF1D1B20).copy(alpha = strikeAlpha),
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    // Dot prioritizing
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(priorityColor, CircleShape)
                    )
                }

                if (task.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.description,
                        fontSize = 13.sp,
                        color = Color(0xFF49454F).copy(alpha = strikeAlpha),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Category Custom Tag
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF3EDF7),
                        contentColor = Color(0xFF6750A4)
                    ) {
                        Text(
                            text = task.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Priority label
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = priorityColor.copy(alpha = 0.15f),
                        contentColor = priorityColor
                    ) {
                        Text(
                            text = priorityText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Due date tag
                    if (task.dueDate != null) {
                        val isOverdue = !task.isCompleted && task.dueDate < System.currentTimeMillis() - 86400000
                        val dateText = formatDate(task.dueDate)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = (if (isOverdue) Color(0xFFB3261E) else Color(0xFF6750A4)).copy(alpha = 0.1f),
                            contentColor = if (isOverdue) Color(0xFFB3261E) else Color(0xFF6750A4)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = dateText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Task",
                    tint = Color(0xFF49454F).copy(alpha = 0.6f)
                )
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Task",
                    tint = Color(0xFFB3261E).copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun EmptyStateLayout(
    searchQuery: String,
    currentCategory: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFEADDFF).copy(alpha = 0.4f),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.AssignmentLate,
                        contentDescription = null,
                        tint = Color(0xFF6750A4),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (searchQuery.isNotEmpty() || currentCategory != "All") {
                    "No matches found"
                } else {
                    "All duties complete!"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF1D1B20)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (searchQuery.isNotEmpty() || currentCategory != "All") {
                    "Try revising your search text or chip filters"
                } else {
                    "Enjoy this peaceful space or add fresh task cards!"
                },
                fontSize = 13.sp,
                color = Color(0xFF49454F),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HorizontalCalendarRow(
    selectedDate: Calendar,
    tasks: List<Task>,
    onDateSelected: (Calendar) -> Unit
) {
    val datesHorizontal = remember {
        val list = mutableListOf<Calendar>()
        val start = Calendar.getInstance()
        // Today and upcoming study dates
        for (i in 0 until 10) {
            val item = Calendar.getInstance().apply {
                timeInMillis = start.timeInMillis
                add(Calendar.DAY_OF_YEAR, i)
            }
            list.add(item)
        }
        list
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        datesHorizontal.forEach { dateItem ->
            val isSelected = isSameDay(dateItem.timeInMillis, selectedDate.timeInMillis)
            val dayName = SimpleDateFormat("EEE", Locale.getDefault()).format(dateItem.time).substring(0, 1) // First character representation
            val dayNum = SimpleDateFormat("dd", Locale.getDefault()).format(dateItem.time)

            // Render Dot Indicator if has task due on this day
            val hasTask = tasks.any { task ->
                task.dueDate != null && isSameDay(task.dueDate, dateItem.timeInMillis)
            }

            Surface(
                onClick = { onDateSelected(dateItem) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) Color(0xFF6750A4) else Color.White,
                contentColor = if (isSelected) Color.White else Color(0xFF1D1B20),
                border = BorderStroke(1.dp, if (isSelected) Color(0xFF6750A4) else Color(0xFFCAC4D0).copy(alpha = 0.3f)),
                modifier = Modifier
                    .width(54.dp)
                    .height(72.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = dayName.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color(0xFF49454F)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dayNum,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (hasTask) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(if (isSelected) Color.White else Color(0xFF6750A4), CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditTaskDialog(
    task: Task?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int, Long?) -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var category by remember { mutableStateOf(task?.category ?: "Personal") }
    var priority by remember { mutableStateOf(task?.priority ?: 1) }
    var dueDate by remember { mutableStateOf(task?.dueDate) }

    var isTitleError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    if (dueDate != null) {
        calendar.timeInMillis = dueDate!!
    }

    val datePickerDialog = remember(context) {
        val initCal = Calendar.getInstance()
        if (dueDate != null) {
            initCal.timeInMillis = dueDate!!
        }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                }
                dueDate = selectCal.timeInMillis
            },
            initCal.get(Calendar.YEAR),
            initCal.get(Calendar.MONTH),
            initCal.get(Calendar.DAY_OF_MONTH)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (task == null) "Create Task Goal" else "Edit Task Goal",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D1B20)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (isTitleError && it.isNotBlank()) isTitleError = false
                    },
                    label = { Text("Task Title *") },
                    isError = isTitleError,
                    supportingText = {
                        if (isTitleError) {
                            Text("The title cannot be blank", color = Color(0xFFB3261E))
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description details...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_desc_input")
                )

                // Category chips
                Text(
                    text = "Category",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1D1B20)
                )
                val categories = listOf("Work", "Personal", "Health", "Shopping", "Others")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFEADDFF),
                                selectedLabelColor = Color(0xFF21005D),
                                containerColor = Color.White,
                                labelColor = Color(0xFF49454F)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = category == cat,
                                borderColor = Color(0xFFCAC4D0).copy(alpha = 0.5f),
                                selectedBorderColor = Color(0xFF6750A4)
                            )
                        )
                    }
                }

                // Priority level selection card
                Text(
                    text = "Priority Level",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1D1B20)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val priorities = listOf(
                        1 to "Low",
                        2 to "Medium",
                        3 to "High"
                    )
                    priorities.forEach { (level, name) ->
                        val isSel = priority == level
                        val chipColor = when (level) {
                            3 -> Color(0xFFB3261E)
                            2 -> Color(0xFFFFA726)
                            else -> Color(0xFF4CAF50)
                        }

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSel) {
                                    chipColor.copy(alpha = 0.15f)
                                } else {
                                    Color.White
                                }
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (isSel) 2.dp else 1.dp,
                                color = if (isSel) chipColor else Color(0xFFCAC4D0).copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clickable { priority = level }
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(chipColor, CircleShape)
                                    )
                                    Text(
                                        text = name,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = if (isSel) chipColor else Color(0xFF1D1B20)
                                    )
                                }
                            }
                        }
                    }
                }

                // Due date selector
                Text(
                    text = "Optional Due Date",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1D1B20)
                )
                Surface(
                    onClick = { datePickerDialog.show() },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF6750A4))
                            Text(
                                text = if (dueDate == null) {
                                    "No due date selected"
                                } else {
                                    formatDate(dueDate)
                                },
                                fontSize = 14.sp,
                                color = Color(0xFF1D1B20)
                            )
                        }

                        if (dueDate != null) {
                            IconButton(
                                onClick = { dueDate = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Clear Date",
                                    tint = Color(0xFF49454F),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFF49454F),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        isTitleError = true
                    } else {
                        onConfirm(title.trim(), description.trim(), category, priority, dueDate)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                modifier = Modifier.testTag("submit_button")
            ) {
                Text(if (task == null) "Create" else "Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF49454F))
            }
        }
    )
}

fun isSameDay(time1: Long, time2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

fun formatDate(timestamp: Long?): String {
    if (timestamp == null) return ""
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
