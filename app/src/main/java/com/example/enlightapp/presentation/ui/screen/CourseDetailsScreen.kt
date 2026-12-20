package com.example.enlightapp.presentation.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.enlightapp.domain.model.CourseModule
import com.example.enlightapp.domain.model.UserCourseModule
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseDetailsViewModel

@Composable
fun CourseDetailsScreen(
    viewModel: CourseDetailsViewModel,
    onBackClick: () -> Unit,
    onModuleClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            uiState.isLoading && uiState.course == null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.course == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.error ?: "Не удалось найти курс",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Button(onClick = viewModel::retry) {
                        Text("Повторить")
                    }

                    OutlinedButton(onClick = onBackClick) {
                        Text("Назад")
                    }
                }
            }

            else -> {
                val course = uiState.course!!

                val completedModules = uiState.userModules.count {
                    it.status == "COMPLETED"
                }

                val progress = if (uiState.userModules.isNotEmpty()) {
                    completedModules * 100 / uiState.userModules.size
                } else {
                    0
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 8.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = onBackClick) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Назад"
                                    )
                                }

                                Text(
                                    text = if (uiState.isEnrolled) {
                                        "Обучение"
                                    } else {
                                        "О курсе"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp)
                                    )

                                    Text(
                                        text = course.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        course.type?.name?.let {
                                            CourseInfoTag(it)
                                        }

                                        CourseInfoTag(
                                            difficultyLabel(course.difficulty)
                                        )
                                    }

                                    if (course.description.isNotBlank()) {
                                        Text(
                                            text = course.description,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                "Модули",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            Text(
                                                "${if (uiState.isEnrolled) uiState.userModules.size else uiState.modules.size}",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                "Время обучения",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            Text(
                                                formatWorkHours(
                                                    uiState.modules.sumOf {
                                                        it.workHours
                                                    }
                                                ),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    if (uiState.isEnrolled) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "Прогресс обучения",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )

                                            Text(
                                                "$progress%",
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        LinearProgressIndicator(
                                            progress = {
                                                progress / 100f
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (uiState.isEnrolled) {
                                        "Модули обучения"
                                    } else {
                                        "Программа курса"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = if (uiState.isEnrolled) {
                                        "Выбери доступный модуль, чтобы продолжить обучение"
                                    } else {
                                        "Познакомься с темами, которые предстоит изучить"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (uiState.isEnrolled) {
                            if (uiState.userModules.isEmpty()) {
                                item {
                                    Text(
                                        "Модули пока не загружены.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(
                                    items = uiState.userModules,
                                    key = { it.module.id }
                                ) { userModule ->
                                    UserModuleCard(
                                        userModule = userModule,
                                        onClick = {
                                            if (userModule.status == "AVAILABLE" ||
                                                userModule.status == "IN_PROGRESS"
                                            ) {
                                                viewModel.markModuleAsInProgress(
                                                    userModule.module.id
                                                )
                                                onModuleClick(userModule.module.id)
                                            }
                                        }
                                    )
                                }
                            }
                        } else {
                            if (uiState.modules.isEmpty()) {
                                item {
                                    Text(
                                        "Список модулей пока не заполнен.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(
                                    items = uiState.modules,
                                    key = { it.id }
                                ) { module ->
                                    ModuleCard(module)
                                }
                            }
                        }

                        uiState.error?.let { error ->
                            item {
                                Text(
                                    text = error,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    if (uiState.isEnrollmentChecked && !uiState.isEnrolled) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 20.dp,
                                    vertical = 12.dp
                                )
                        ) {
                            Button(
                                onClick = viewModel::enrollOnCourse,
                                enabled = !uiState.isEnrolling,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                if (uiState.isEnrolling) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.size(10.dp))
                                }

                                Text(
                                    if (uiState.isEnrolling) {
                                        "Записываем..."
                                    } else {
                                        "Записаться на курс"
                                    }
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
private fun UserModuleCard(
    userModule: UserCourseModule,
    onClick: () -> Unit
) {
    val isLocked = userModule.status == "LOCKED"

    val statusText = when (userModule.status) {
        "AVAILABLE" -> "Открыто"
        "IN_PROGRESS" -> "В процессе"
        "COMPLETED" -> "Завершено"
        "LOCKED" -> "Закрыто"
        else -> userModule.status
    }

    val canOpen = userModule.status == "AVAILABLE" ||
            userModule.status == "IN_PROGRESS"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (canOpen) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userModule.module.serialNumber.toString(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = userModule.module.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (userModule.module.description.isNotBlank()) {
                    Text(
                        text = userModule.module.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = formatWorkHours(userModule.module.workHours),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = when (userModule.status) {
                    "AVAILABLE" -> MaterialTheme.colorScheme.primaryContainer
                    "IN_PROGRESS" -> MaterialTheme.colorScheme.secondaryContainer
                    "COMPLETED" -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Text(
                    text = statusText,
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 6.dp
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = when (userModule.status) {
                        "AVAILABLE" -> MaterialTheme.colorScheme.onPrimaryContainer
                        "IN_PROGRESS" -> MaterialTheme.colorScheme.onSecondaryContainer
                        "COMPLETED" -> MaterialTheme.colorScheme.onTertiaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun ModuleCard(module: CourseModule) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = module.serialNumber.toString(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    module.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (module.description.isNotBlank()) {
                    Text(
                        module.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    formatWorkHours(module.workHours),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CourseInfoTag(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 7.dp
            ),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

private fun difficultyLabel(value: String): String = when (value.uppercase()) {
    "EASY" -> "Начальный"
    "MEDIUM" -> "Средний"
    "HARD" -> "Продвинутый"
    else -> value
}

private fun formatWorkHours(hours: Int): String = when {
    hours <= 0 -> "Не указано"
    hours == 1 -> "1 час"
    hours in 2..4 -> "$hours часа"
    else -> "$hours часов"
}