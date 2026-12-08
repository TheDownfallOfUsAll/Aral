package com.it342g02.groupname.thedownfallofusall.arallink.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.it342g02.groupname.thedownfallofusall.arallink.data.ClassroomDto
import com.it342g02.groupname.thedownfallofusall.arallink.data.StudentDto
import com.it342g02.groupname.thedownfallofusall.arallink.viewmodel.LearningViewModel

private const val ROUTE_LESSONS = "lessons"
private const val ROUTE_PROGRESS = "progress"
private const val ROUTE_PRACTICE = "practice"

private fun goToTab(nav: NavController, route: String) {
    nav.navigate(route) {
        popUpTo(ROUTE_LESSONS) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Everything a signed-in student sees: lessons, progress and the practice screen. */
@Composable
fun MainScreen(
    student: StudentDto,
    classroom: ClassroomDto,
    onSignOut: () -> Unit,
    onSessionExpired: () -> Unit,
) {
    // A new student gets a fresh ViewModel, so nobody ever sees another student's lessons or stars.
    val learning: LearningViewModel = viewModel(key = "learning-${student.id}")
    val state by learning.state.collectAsState()
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) onSessionExpired()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (route == ROUTE_LESSONS || route == ROUTE_PROGRESS) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = route == ROUTE_LESSONS,
                        onClick = { goToTab(nav, ROUTE_LESSONS) },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("Lessons") },
                    )
                    NavigationBarItem(
                        selected = route == ROUTE_PROGRESS,
                        onClick = { goToTab(nav, ROUTE_PROGRESS) },
                        icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                        label = { Text("Progress") },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(navController = nav, startDestination = ROUTE_LESSONS, modifier = Modifier.padding(innerPadding)) {
            composable(ROUTE_LESSONS) {
                LessonsScreen(
                    studentName = student.name,
                    classroomName = classroom.name,
                    state = state,
                    onOpenLesson = { lesson ->
                        learning.openLesson(lesson)
                        nav.navigate(ROUTE_PRACTICE)
                    },
                    onRefresh = learning::refresh,
                    onSignOut = onSignOut,
                )
            }
            composable(ROUTE_PROGRESS) {
                ProgressScreen(state = state, onRefresh = learning::refresh)
            }
            composable(ROUTE_PRACTICE) {
                PracticeScreen(viewModel = learning, onBack = { nav.popBackStack() })
            }
        }
    }
}
