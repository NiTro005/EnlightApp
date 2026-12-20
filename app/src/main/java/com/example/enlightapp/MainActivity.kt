
package com.example.enlightapp

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.enlightapp.presentation.ui.navigation.AppNavigation
import com.example.enlightapp.presentation.ui.screen.LoadingScreen
import com.example.enlightapp.presentation.ui.theme.EnlightAppTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val appContainer = (application as EnlightApplication).appContainer

        setContent {
            EnlightAppTheme(
                darkTheme = true,
                dynamicColor = false
            ) {
                var isLoading by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    val loadingStartedAt = SystemClock.elapsedRealtime()

                    runCatching {
                        appContainer.userSession.initialize()
                    }

                    val elapsed =
                        SystemClock.elapsedRealtime() - loadingStartedAt

                    val remaining = 2400L - elapsed

                    if (remaining > 0) {
                        delay(remaining)
                    }

                    isLoading = false
                }

                if (isLoading) {
                    LoadingScreen()
                } else {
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
}
