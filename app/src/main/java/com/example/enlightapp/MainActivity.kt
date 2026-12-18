
package com.example.enlightapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.enlightapp.di.AppViewModelFactory
import com.example.enlightapp.presentation.ui.screen.CourseScreen
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseViewModel
import com.example.enlightapp.presentation.ui.theme.EnlightAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val appContainer = (application as EnlightApplication)
            .appContainer

        setContent {
            EnlightAppTheme {

                val courseViewModel: CourseViewModel = viewModel(
                    factory = AppViewModelFactory(
                        CourseViewModel::class.java
                    ) {
                        CourseViewModel(
                            courseRepository = appContainer.courseRepository
                        )
                    }
                )

                CourseScreen(
                    viewModel = courseViewModel
                )
            }
        }
    }
}
