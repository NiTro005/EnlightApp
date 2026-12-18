
package com.example.enlightapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.enlightapp.presentation.ui.navigation.AppNavigation
import com.example.enlightapp.presentation.ui.theme.EnlightAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val appContainer = (application as EnlightApplication).appContainer

        lifecycleScope.launch {
            runCatching {
                appContainer.userSession.initialize()
            }
        }

        setContent {
            EnlightAppTheme(
                darkTheme = true,
                dynamicColor = false
            ) {
                AppNavigation(
                    courseRepository = appContainer.courseRepository,
                    userRepository = appContainer.userRepository,
                    userCourseRepository = appContainer.userCourseRepository,
                    aiRepository = appContainer.aiRepository
                )
            }
        }
    }
}
