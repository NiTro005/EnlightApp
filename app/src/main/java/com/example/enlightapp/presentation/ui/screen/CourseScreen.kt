package com.example.enlightapp.presentation.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseScreen(
    viewModel: CourseViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Каталог курсов")
                }
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier.Companion
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.Companion.align(
                            Alignment.Companion.Center
                        )
                    )
                }

                uiState.error != null &&
                        uiState.courses.isEmpty() -> {

                    Column(
                        modifier = Modifier.Companion
                            .align(Alignment.Companion.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.Companion.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Не удалось загрузить курсы",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = uiState.error.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Button(
                            onClick = viewModel::refreshCourses
                        ) {
                            Text("Повторить")
                        }
                    }
                }

                uiState.courses.isEmpty() -> {
                    Column(
                        modifier = Modifier.Companion
                            .align(Alignment.Companion.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.Companion.CenterHorizontally
                    ) {
                        Text("Курсы пока отсутствуют")

                        Button(
                            onClick = viewModel::refreshCourses
                        ) {
                            Text("Обновить")
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.Companion.fillMaxSize()
                    ) {

                        if (uiState.error != null) {
                            Text(
                                text = "Не удалось обновить данные: " +
                                        uiState.error,
                                modifier = Modifier.Companion.padding(16.dp),
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (uiState.isRefreshing) {
                            Text(
                                text = "Обновление курсов...",
                                modifier = Modifier.Companion.padding(
                                    horizontal = 16.dp,
                                    vertical = 8.dp
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.Companion.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = uiState.courses,
                                key = { course -> course.id }
                            ) { course ->

                                CourseCard(
                                    course = course
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseCard(
    course: Course
) {
    Card(
        modifier = Modifier.Companion.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.Companion.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = course.description,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Сложность: ${course.difficulty}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            course.type?.let { type ->
                Text(
                    text = "Категория: ${type.name}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}