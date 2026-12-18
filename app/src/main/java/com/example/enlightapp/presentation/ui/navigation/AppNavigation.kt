package com.example.enlightapp.presentation.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.enlightapp.di.AppViewModelFactory
import com.example.enlightapp.domain.repository.CourseRepository
import com.example.enlightapp.domain.repository.UserCourseRepository
import com.example.enlightapp.domain.repository.UserRepository
import com.example.enlightapp.presentation.ui.screen.CourseDetailsScreen
import com.example.enlightapp.presentation.ui.screen.CourseScreen
import com.example.enlightapp.presentation.ui.screen.MyCoursesScreen
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseDetailsViewModel
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseViewModel
import com.example.enlightapp.presentation.ui.screen.viewmodel.MyCoursesViewModel

private object AppRoutes {
    const val HOME = "home"
    const val CREATE_COURSE = "create_course"
    const val MY_COURSES = "my_courses"
    const val COURSE_DETAILS = "course_details/{courseId}"

    fun courseDetails(courseId: Int) = "course_details/$courseId"
}

private data class BottomNavigationItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

private val bottomNavigationItems = listOf(
    BottomNavigationItem(AppRoutes.CREATE_COURSE, "Создать курс", Icons.Filled.Add),
    BottomNavigationItem(AppRoutes.HOME, "Главная", Icons.Filled.Home),
    BottomNavigationItem(AppRoutes.MY_COURSES, "Мои курсы", Icons.Filled.Menu)
)

@Composable
fun AppNavigation(
    courseRepository: CourseRepository,
    userRepository: UserRepository,
    userCourseRepository: UserCourseRepository
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isCourseDetails = currentRoute?.startsWith("course_details/") == true

    Scaffold(
        bottomBar = {
            if (!isCourseDetails) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    bottomNavigationItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(imageVector = item.icon, contentDescription = item.title)
                            },
                            label = { Text(item.title) },
                            alwaysShowLabel = true
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            composable(AppRoutes.HOME) {
                val courseViewModel: CourseViewModel = viewModel(
                    factory = AppViewModelFactory(CourseViewModel::class.java) {
                        CourseViewModel(courseRepository = courseRepository)
                    }
                )
                CourseScreen(
                    viewModel = courseViewModel,
                    onCourseClick = { courseId ->
                        navController.navigate(AppRoutes.courseDetails(courseId))
                    }
                )
            }

            composable(
                route = AppRoutes.COURSE_DETAILS,
                arguments = listOf(navArgument("courseId") { type = NavType.IntType })
            ) { entry ->
                val courseId = requireNotNull(entry.arguments?.getInt("courseId"))
                val detailsViewModel: CourseDetailsViewModel = viewModel(
                    key = "course_details_$courseId",
                    factory = AppViewModelFactory(CourseDetailsViewModel::class.java) {
                        CourseDetailsViewModel(
                            courseId = courseId,
                            courseRepository = courseRepository,
                            userRepository = userRepository,
                            userCourseRepository = userCourseRepository
                        )
                    }
                )
                CourseDetailsScreen(
                    viewModel = detailsViewModel,
                    onBackClick = { navController.popBackStack() },
                    onOpenCourse = {
                        navController.navigate(AppRoutes.MY_COURSES) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoutes.CREATE_COURSE) {
                PlaceholderScreen(
                    title = "Создать курс",
                    description = "Здесь появится создание курса с помощью AI"
                )
            }

            composable(AppRoutes.MY_COURSES) {
                val myCoursesViewModel: MyCoursesViewModel = viewModel(
                    factory = AppViewModelFactory(MyCoursesViewModel::class.java) {
                        MyCoursesViewModel(
                            userRepository = userRepository,
                            userCourseRepository = userCourseRepository
                        )
                    }
                )
                MyCoursesScreen(viewModel = myCoursesViewModel)
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
