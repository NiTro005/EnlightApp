
package com.example.enlightapp.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.enlightapp.domain.model.UserCourse
import com.example.enlightapp.presentation.ui.screen.viewmodel.MyCoursesViewModel

private val AccentPurple = Color(0xFFB18AFF)
private val CardBackground = Color(0xFF1B1B25)
private val MutedText = Color(0xFF9A9AAE)

private enum class CourseFilter(val title: String) {
    ALL("Все"),
    IN_PROGRESS("В процессе"),
    COMPLETED("Завершённые")
}

@Composable
fun MyCoursesScreen(
    viewModel: MyCoursesViewModel,
    onCourseClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var selectedFilter by rememberSaveable {
        mutableStateOf(CourseFilter.ALL.name)
    }

    val filter = CourseFilter.valueOf(selectedFilter)

    val filteredCourses = uiState.courses.filter { course ->
        when (filter) {
            CourseFilter.ALL -> true
            CourseFilter.COMPLETED -> isCompleted(course)
            CourseFilter.IN_PROGRESS -> isInProgress(course)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            uiState.isLoading && uiState.courses.isEmpty() -> LoadingState()

            uiState.error != null && uiState.courses.isEmpty() -> EmptyState(
                title = "Не удалось загрузить курсы",
                description = uiState.error.orEmpty(),
                buttonText = "Повторить",
                onClick = viewModel::refreshCourses
            )

            uiState.courses.isEmpty() -> EmptyState(
                title = "Пока здесь пусто",
                description = "Запишись на понравившийся курс на главной странице — он появится здесь.",
                buttonText = "Обновить",
                onClick = viewModel::refreshCourses
            )

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 22.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Мои курсы",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Твой путь к новым знаниям",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedText
                            )
                        }
                    }

                    item {
                        ProfilePlaceholder()
                    }

                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SummaryCard(
                                modifier = Modifier.weight(1f),
                                value = uiState.courses.size.toString(),
                                label = "Моих курсов",
                                icon = Icons.Default.Menu
                            )

                            SummaryCard(
                                modifier = Modifier.weight(1f),
                                value = uiState.courses.count(::isCompleted).toString(),
                                label = "Завершено",
                                icon = Icons.Default.CheckCircle,
                                accent = Color(0xFF78D6A0)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Твоё обучение",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = AccentPurple
                                )
                            } else {
                                IconButton(
                                    onClick = viewModel::refreshCourses
                                ) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Обновить"
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CourseFilter.values().forEach { option ->
                                FilterChip(
                                    selected = filter == option,
                                    onClick = {
                                        selectedFilter = option.name
                                    },
                                    label = {
                                        Text(option.title)
                                    }
                                )
                            }
                        }
                    }

                    if (filteredCourses.isEmpty()) {
                        item {
                            Text(
                                text = "В этой категории пока нет курсов.",
                                color = MutedText,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(
                            items = filteredCourses,
                            key = { it.course.id }
                        ) { userCourse ->
                            UserCourseCard(
                                userCourse = userCourse,
                                onClick = {
                                    onCourseClick(userCourse.course.id)
                                }
                            )
                        }
                    }

                    if (uiState.error != null) {
                        item {
                            Text(
                                text = "Не удалось обновить данные: ${uiState.error}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePlaceholder() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Color(0xFF30283F),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = AccentPurple
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Мой профиль",
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    "Здесь появятся твоя статистика и серия занятий",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color = AccentPurple
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = accent
            )

            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )
        }
    }
}

@Composable
private fun UserCourseCard(
    userCourse: UserCourse,
    onClick: () -> Unit
) {
    val course = userCourse.course
    val progress = userCourse.progress.coerceIn(0, 100)
    val completed = isCompleted(userCourse)

    val statusText = when {
        completed -> "Завершён"
        progress > 0 -> "В процессе"
        else -> "Не начат"
    }

    val statusColor = if (completed) {
        Color(0xFF78D6A0)
    } else {
        AccentPurple
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            Color(0xFF30283F),
                            RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = null,
                        tint = AccentPurple
                    )
                }

                Spacer(Modifier.size(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        course.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        listOfNotNull(
                            course.type?.name,
                            difficultyLabel(course.difficulty)
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }
            }

            if (course.description.isNotBlank()) {
                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText,
                    maxLines = 3
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (completed) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.Schedule
                    },
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp)
                )

                Text(
                    text = statusText,
                    color = statusColor,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(start = 6.dp)
                )

                Spacer(Modifier.weight(1f))

                Text(
                    "$progress%",
                    fontWeight = FontWeight.SemiBold
                )
            }

            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp),
                color = statusColor,
                trackColor = Color(0xFF343440)
            )

            Text(
                text = "Открыть курс →",
                color = AccentPurple,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = AccentPurple)
    }
}

@Composable
private fun EmptyState(
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Default.School,
                contentDescription = null,
                tint = AccentPurple,
                modifier = Modifier.size(48.dp)
            )

            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                description,
                color = MutedText,
                style = MaterialTheme.typography.bodyMedium
            )

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentPurple
                )
            ) {
                Text(
                    buttonText,
                    color = Color(0xFF17131F)
                )
            }
        }
    }
}

private fun isInProgress(userCourse: UserCourse): Boolean {
    val status = userCourse.status.uppercase()

    return !isCompleted(userCourse) && (
            userCourse.progress > 0 ||
                    status.contains("PROGRESS") ||
                    status.contains("ACTIVE") ||
                    status.contains("STARTED") ||
                    status.contains("В ПРОЦЕССЕ")
            )
}

private fun isCompleted(userCourse: UserCourse): Boolean {
    return userCourse.progress >= 100 ||
            userCourse.status.equals("COMPLETED", ignoreCase = true) ||
            userCourse.status.equals("FINISHED", ignoreCase = true) ||
            userCourse.status.equals("ЗАВЕРШЕН", ignoreCase = true) ||
            userCourse.status.equals("ЗАВЕРШЁН", ignoreCase = true)
}

private fun difficultyLabel(value: String): String = when (value.uppercase()) {
    "EASY" -> "Начальный"
    "MEDIUM" -> "Средний"
    "HARD" -> "Продвинутый"
    else -> value
}
