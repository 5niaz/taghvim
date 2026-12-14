package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.signOut
import com.example.calendar.JalaliDate
import com.example.data.CalendarPreferences
import com.example.ui.components.EventEditorSheet
import com.example.ui.screens.AgendaScreen
import com.example.ui.screens.CalendarMonthScreen
import com.example.ui.screens.ConverterAndSettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: CalendarViewModel,
    preferences: CalendarPreferences,
    userDisplayName: String?,
    userEmail: String?,
    onSignedOut: () -> Unit
) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val displayedMonth by viewModel.displayedMonth.collectAsStateWithLifecycle()
    val eventsState by viewModel.eventsState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val todayText = remember { JalaliDate.today().formatFullPersian() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    if (activeTab != AppTab.CALENDAR) {
        BackHandler {
            viewModel.selectTab(AppTab.CALENDAR)
        }
    }

    if (editorState != null) {
        EventEditorSheet(
            editorState = editorState!!,
            isSaving = isSaving,
            onDismiss = { viewModel.dismissEditor() },
            onSave = { id, title, desc, date, allDay, startMin, endMin, category, colorTag, completed ->
                viewModel.saveEvent(
                    editingEventId = id,
                    title = title,
                    description = desc,
                    date = date,
                    allDay = allDay,
                    startMinute = startMin,
                    endMinute = endMin,
                    category = category,
                    colorTag = colorTag,
                    completed = completed
                )
            },
            onDelete = { eventId -> viewModel.deleteEvent(eventId) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "تقویم نگار",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    actions = {
                        Text(
                            text = todayText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 14.dp)
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = activeTab == AppTab.CALENDAR,
                            onClick = { viewModel.selectTab(AppTab.CALENDAR) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppTab.CALENDAR) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth,
                                    contentDescription = "تقویم"
                                )
                            },
                            label = { Text("تقویم") },
                            modifier = Modifier.testTag("nav_tab_calendar")
                        )
                        NavigationBarItem(
                            selected = activeTab == AppTab.AGENDA,
                            onClick = { viewModel.selectTab(AppTab.AGENDA) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppTab.AGENDA) Icons.AutoMirrored.Rounded.EventNote else Icons.AutoMirrored.Outlined.EventNote,
                                    contentDescription = "رویدادها"
                                )
                            },
                            label = { Text("رویدادها") },
                            modifier = Modifier.testTag("nav_tab_agenda")
                        )
                        NavigationBarItem(
                            selected = activeTab == AppTab.CONVERTER,
                            onClick = { viewModel.selectTab(AppTab.CONVERTER) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppTab.CONVERTER) Icons.Rounded.Tune else Icons.Outlined.Tune,
                                    contentDescription = "مبدل و تنظیمات"
                                )
                            },
                            label = { Text("مبدل و تنظیمات") },
                            modifier = Modifier.testTag("nav_tab_converter")
                        )
                    }
                }
            },
            floatingActionButton = {
                if (activeTab != AppTab.CONVERTER) {
                    if (useNavRail) {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openNewEventEditor() },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("رویداد جدید") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("add_event_fab")
                        )
                    } else {
                        FloatingActionButton(
                            onClick = { viewModel.openNewEventEditor() },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("add_event_fab")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "افزودن رویداد")
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        NavigationRailItem(
                            selected = activeTab == AppTab.CALENDAR,
                            onClick = { viewModel.selectTab(AppTab.CALENDAR) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppTab.CALENDAR) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth,
                                    contentDescription = "تقویم"
                                )
                            },
                            label = { Text("تقویم") },
                            modifier = Modifier.testTag("rail_tab_calendar")
                        )
                        NavigationRailItem(
                            selected = activeTab == AppTab.AGENDA,
                            onClick = { viewModel.selectTab(AppTab.AGENDA) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppTab.AGENDA) Icons.AutoMirrored.Rounded.EventNote else Icons.AutoMirrored.Outlined.EventNote,
                                    contentDescription = "رویدادها"
                                )
                            },
                            label = { Text("رویدادها") },
                            modifier = Modifier.testTag("rail_tab_agenda")
                        )
                        NavigationRailItem(
                            selected = activeTab == AppTab.CONVERTER,
                            onClick = { viewModel.selectTab(AppTab.CONVERTER) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppTab.CONVERTER) Icons.Rounded.Tune else Icons.Outlined.Tune,
                                    contentDescription = "مبدل"
                                )
                            },
                            label = { Text("مبدل و تنظیمات") },
                            modifier = Modifier.testTag("rail_tab_converter")
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (activeTab) {
                        AppTab.CALENDAR -> CalendarMonthScreen(
                            displayedYear = displayedMonth.first,
                            displayedMonth = displayedMonth.second,
                            selectedDate = selectedDate,
                            eventsState = eventsState,
                            preferences = preferences,
                            onSelectDate = { viewModel.selectDate(it) },
                            onShiftMonth = { viewModel.shiftDisplayedMonth(it) },
                            onJumpToToday = { viewModel.jumpToToday() },
                            onAddEventForSelected = { viewModel.openNewEventEditor(selectedDate) },
                            onToggleCompleted = { viewModel.toggleCompleted(it) },
                            onEditEvent = { viewModel.openEditEventEditor(it) }
                        )

                        AppTab.AGENDA -> AgendaScreen(
                            eventsState = eventsState,
                            searchQuery = searchQuery,
                            selectedCategory = categoryFilter,
                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                            onSelectCategory = { viewModel.selectCategoryFilter(it) },
                            onToggleCompleted = { viewModel.toggleCompleted(it) },
                            onEditEvent = { viewModel.openEditEventEditor(it) }
                        )

                        AppTab.CONVERTER -> ConverterAndSettingsScreen(
                            preferences = preferences,
                            userDisplayName = userDisplayName,
                            userEmail = userEmail,
                            onSetShowGregorian = { viewModel.setShowGregorian(it) },
                            onSetShowHijri = { viewModel.setShowHijri(it) },
                            onSetThemeMode = { viewModel.setThemeMode(it) },
                            onOpenDateInCalendar = { date ->
                                viewModel.selectDate(date)
                                viewModel.selectTab(AppTab.CALENDAR)
                            },
                            onSignOut = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onSignedOut
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
