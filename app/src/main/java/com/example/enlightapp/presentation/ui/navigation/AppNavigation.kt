package com.example.enlightapp.presentation.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.enlightapp.di.AppViewModelFactory
import com.example.enlightapp.domain.repository.AiRepository
import com.example.enlightapp.domain.repository.CourseRepository
import com.example.enlightapp.domain.repository.UserCourseRepository
import com.example.enlightapp.domain.repository.UserRepository
import com.example.enlightapp.presentation.ui.screen.CourseDetailsScreen
import com.example.enlightapp.presentation.ui.screen.CourseScreen
import com.example.enlightapp.presentation.ui.screen.CreateCourseScreen
import com.example.enlightapp.presentation.ui.screen.ModuleDetailsScreen
import com.example.enlightapp.presentation.ui.screen.MyCoursesScreen
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseDetailsViewModel
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseViewModel
import com.example.enlightapp.presentation.ui.screen.viewmodel.CreateCourseViewModel
import com.example.enlightapp.presentation.ui.screen.viewmodel.MyCoursesViewModel
import com.example.enlightapp.presentation.ui.theme.EnlightBackground
import com.example.enlightapp.presentation.ui.theme.EnlightPrimary
import com.example.enlightapp.presentation.ui.theme.EnlightPrimaryContainer
import com.example.enlightapp.presentation.ui.theme.EnlightSurface
import com.example.enlightapp.presentation.ui.theme.EnlightTextSecondary

private object AppRoutes {

    const val HOME = "home"
    const val CREATE_COURSE = "create_course"
    const val MY_COURSES = "my_courses"

    const val COURSE_DETAILS = "course_details/{courseId}"
    const val MODULE_DETAILS =
        "course_details/{courseId}/module/{moduleId}"

    fun courseDetails(courseId: Int) =
        "course_details/$courseId"

    fun moduleDetails(courseId: Int, moduleId: Int) =
        "course_details/$courseId/module/$moduleId"
}

private data class BottomNavigationItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

private val bottomNavigationItems = listOf(
    BottomNavigationItem(
        AppRoutes.CREATE_COURSE,
        "Создать курс",
        Icons.Filled.Add
    ),
    BottomNavigationItem(
        AppRoutes.HOME,
        "Главная",
        Icons.Filled.Home
    ),
    BottomNavigationItem(
        AppRoutes.MY_COURSES,
        "Мои курсы",
        Icons.Filled.School
    )
)

@Composable
fun AppNavigation(
    courseRepository: CourseRepository,
    userRepository: UserRepository,
    userCourseRepository: UserCourseRepository,
    aiRepository: AiRepository
) {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val isCourseDetails =
        currentRoute?.startsWith("course_details/") == true

    Scaffold(
        containerColor = EnlightBackground,
        bottomBar = {
            if (!isCourseDetails) {
                NavigationBar(
                    containerColor = EnlightSurface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 0.dp
                ) {
                    bottomNavigationItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(
                                            navController.graph.findStartDestination().id
                                        ) {
                                            saveState = true
                                        }

                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(item.title, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EnlightPrimary,
                                selectedTextColor = EnlightPrimary,
                                indicatorColor = EnlightPrimaryContainer,
                                unselectedIconColor = EnlightTextSecondary,
                                unselectedTextColor = EnlightTextSecondary
                            ),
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
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            composable(AppRoutes.HOME) {
                val courseViewModel: CourseViewModel = viewModel(
                    factory = AppViewModelFactory(
                        CourseViewModel::class.java
                    ) {
                        CourseViewModel(
                            courseRepository = courseRepository
                        )
                    }
                )

                CourseScreen(
                    viewModel = courseViewModel,
                    onCourseClick = { courseId ->
                        navController.navigate(
                            AppRoutes.courseDetails(courseId)
                        )
                    }
                )
            }

            composable(
                route = AppRoutes.COURSE_DETAILS,
                arguments = listOf(
                    navArgument("courseId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val courseId = requireNotNull(
                    entry.arguments?.getInt("courseId")
                )

                val detailsViewModel: CourseDetailsViewModel = viewModel(
                    viewModelStoreOwner = entry,
                    key = "course_details_$courseId",
                    factory = AppViewModelFactory(
                        CourseDetailsViewModel::class.java
                    ) {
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
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onModuleClick = { moduleId ->
                        navController.navigate(
                            AppRoutes.moduleDetails(
                                courseId = courseId,
                                moduleId = moduleId
                            )
                        )
                    }
                )
            }

            composable(
                route = AppRoutes.MODULE_DETAILS,
                arguments = listOf(
                    navArgument("courseId") {
                        type = NavType.IntType
                    },
                    navArgument("moduleId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val courseId = requireNotNull(
                    entry.arguments?.getInt("courseId")
                )

                val moduleId = requireNotNull(
                    entry.arguments?.getInt("moduleId")
                )

                val courseDetailsEntry = remember(entry) {
                    navController.getBackStackEntry(
                        AppRoutes.courseDetails(courseId)
                    )
                }

                val detailsViewModel: CourseDetailsViewModel = viewModel(
                    viewModelStoreOwner = courseDetailsEntry,
                    key = "course_details_$courseId",
                    factory = AppViewModelFactory(
                        CourseDetailsViewModel::class.java
                    ) {
                        CourseDetailsViewModel(
                            courseId = courseId,
                            courseRepository = courseRepository,
                            userRepository = userRepository,
                            userCourseRepository = userCourseRepository
                        )
                    }
                )

                val uiState by detailsViewModel.uiState.collectAsState()

                val selectedModule = uiState.userModules
                    .firstOrNull { it.module.id == moduleId }

                ModuleDetailsScreen(
                    userModule = selectedModule,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onCompleteClick = {
                        detailsViewModel.completeModule(moduleId) { nextModuleId ->
                            if (nextModuleId != null) {
                                navController.popBackStack()

                                navController.navigate(
                                    AppRoutes.moduleDetails(
                                        courseId = courseId,
                                        moduleId = nextModuleId
                                    )
                                )
                            } else {
                                navController.popBackStack()
                            }
                        }
                    },
                    isCompleting = uiState.isCompletingModule
                )
            }

            composable(AppRoutes.CREATE_COURSE) {
                val createCourseViewModel: CreateCourseViewModel = viewModel(
                    factory = AppViewModelFactory(
                        CreateCourseViewModel::class.java
                    ) {
                        CreateCourseViewModel(
                            aiRepository = aiRepository,
                            userRepository = userRepository
                        )
                    }
                )

                CreateCourseScreen(
                    viewModel = createCourseViewModel
                )
            }

            composable(AppRoutes.MY_COURSES) {
                val myCoursesViewModel: MyCoursesViewModel = viewModel(
                    factory = AppViewModelFactory(
                        MyCoursesViewModel::class.java
                    ) {
                        MyCoursesViewModel(
                            userRepository = userRepository,
                            userCourseRepository = userCourseRepository
                        )
                    }
                )

                MyCoursesScreen(
                    viewModel = myCoursesViewModel,
                    onCourseClick = { courseId ->
                        navController.navigate(
                            AppRoutes.courseDetails(courseId)
                        )
                    }
                )
            }
        }
    }
}