
package com.example.enlightapp.presentation.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.model.CourseModule
import com.example.enlightapp.domain.model.UserCourseModule
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseDetailsViewModel
import com.example.enlightapp.presentation.util.courseTypeImage

private val PageBackground = Color(0xFF0B0B10)
private val CardBackground = Color(0xFF17171F)
private val AccentPurple = Color(0xFFB69AFF)
private val AccentPurpleDark = Color(0xFF392B55)
private val TextPrimary = Color(0xFFF4F1FA)
private val TextSecondary = Color(0xFFA6A1B2)
private val AccentGreen = Color(0xFF65D6A2)
private val AccentBlue = Color(0xFF8DA4FF)

@Composable
fun CourseDetailsScreen(
    viewModel: CourseDetailsViewModel,
    onBackClick: () -> Unit,
    onModuleClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PageBackground
    ) {
        when {
            uiState.isLoading && uiState.course == null -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentPurple)
                }
            }

            uiState.course == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.error ?: "Не удалось найти курс",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = viewModel::retry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPurpleDark
                        )
                    ) {
                        Text("Повторить", color = TextPrimary)
                    }

                    OutlinedButton(onClick = onBackClick) {
                        Text("Назад")
                    }
                }
            }

            else -> {
                val course = requireNotNull(uiState.course)

                val modules = if (uiState.isEnrolled) {
                    uiState.userModules.sortedBy {
                        it.module.serialNumber
                    }
                } else {
                    uiState.modules.sortedBy {
                        it.serialNumber
                    }
                }

                val totalModules = if (uiState.isEnrolled) {
                    uiState.userModules.size
                } else {
                    uiState.modules.size
                }

                val completedModules = uiState.userModules.count {
                    it.status.equals("COMPLETED", ignoreCase = true)
                }

                val progress = if (totalModules > 0 && uiState.isEnrolled) {
                    (completedModules * 100 / totalModules).coerceIn(0, 100)
                } else {
                    0
                }

                val totalHours = uiState.modules.sumOf {
                    it.workHours
                }

                Column(Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 8.dp,
                            bottom = 28.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = onBackClick) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Назад",
                                        tint = TextPrimary
                                    )
                                }

                                Text(
                                    text = if (uiState.isEnrolled) {
                                        "Моё обучение"
                                    } else {
                                        "О курсе"
                                    },
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        item {
                            CourseHeroCard(
                                course = course,
                                difficulty = difficultyLabel(course.difficulty),
                                isEnrolled = uiState.isEnrolled,
                                progress = progress,
                                completedModules = completedModules,
                                totalModules = totalModules
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CourseMetric(
                                    modifier = Modifier.weight(1f),
                                    value = totalModules.toString(),
                                    label = "Модулей",
                                    icon = Icons.Default.MenuBook
                                )

                                CourseMetric(
                                    modifier = Modifier.weight(1f),
                                    value = formatWorkHours(totalHours),
                                    label = "Обучение",
                                    icon = Icons.Default.Schedule
                                )

                                CourseMetric(
                                    modifier = Modifier.weight(1f),
                                    value = difficultyShort(course.difficulty),
                                    label = "Уровень",
                                    icon = Icons.Default.School
                                )
                            }
                        }

                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (uiState.isEnrolled) {
                                            "Твоя программа"
                                        } else {
                                            "Программа курса"
                                        },
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(Modifier.weight(1f))

                                    Text(
                                        text = "${modules.size} ${moduleWord(modules.size)}",
                                        color = TextSecondary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                Text(
                                    text = if (uiState.isEnrolled) {
                                        "Проходи модули последовательно и отмечай свой прогресс."
                                    } else {
                                        "Посмотри, какие темы ты освоишь на этом курсе."
                                    },
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        if (modules.isEmpty()) {
                            item {
                                EmptyModulesCard()
                            }
                        } else if (uiState.isEnrolled) {
                            items(
                                items = modules.filterIsInstance<UserCourseModule>(),
                                key = { "module-${it.module.id}" }
                            ) { userModule ->
                                EnrolledModuleCard(
                                    userModule = userModule,
                                    onClick = {
                                        if (
                                            userModule.status == "AVAILABLE" ||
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
                        } else {
                            items(
                                items = modules.filterIsInstance<CourseModule>(),
                                key = { "preview-${it.id}" }
                            ) { module ->
                                PreviewModuleCard(module)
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

                    if (
                        uiState.isEnrollmentChecked &&
                        !uiState.isEnrolled
                    ) {
                        Surface(
                            color = PageBackground,
                            shadowElevation = 12.dp
                        ) {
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
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),
                                    shape = RoundedCornerShape(17.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentPurpleDark,
                                        contentColor = TextPrimary
                                    )
                                ) {
                                    if (uiState.isEnrolling) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(19.dp),
                                            strokeWidth = 2.dp,
                                            color = TextPrimary
                                        )

                                        Spacer(Modifier.size(10.dp))
                                    }

                                    Text(
                                        text = if (uiState.isEnrolling) {
                                            "Записываем..."
                                        } else {
                                            "Записаться на курс"
                                        },
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseHeroCard(
    course: Course,
    difficulty: String,
    isEnrolled: Boolean,
    progress: Int,
    completedModules: Int,
    totalModules: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        ),
        border = BorderStroke(
            1.dp,
            Color(0xFF292735)
        )
    ) {
        Column {
            // Большая иллюстрация на всю ширину карточки
            Image(
                painter = painterResource(
                    id = courseTypeImage(course.type)
                ),
                contentDescription = course.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Категория и количество модулей
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoursePill(
                        text = (
                                course.type?.name ?: "Образование"
                                ).uppercase(),
                        tint = AccentPurple
                    )

                    Spacer(Modifier.weight(1f))

                    Text(
                        text = "$totalModules ${moduleWord(totalModules)}",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                // Название курса
                Text(
                    text = course.title,
                    color = TextPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                // Уровень сложности и статус
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoursePill(
                        text = difficulty,
                        tint = AccentBlue
                    )

                    if (isEnrolled) {
                        CoursePill(
                            text = "ТВОЙ КУРС",
                            tint = AccentGreen
                        )
                    }
                }

                // Описание курса
                if (course.description.isNotBlank()) {
                    Text(
                        text = course.description,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Прогресс показываем только для записанного курса
                if (isEnrolled) {
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.12f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Твой прогресс",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = "$completedModules из $totalModules модулей завершено",
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.weight(1f))

                        Text(
                            text = "$progress%",
                            color = AccentPurple,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val animatedProgress by animateFloatAsState(
                        targetValue = progress.coerceIn(0, 100) / 100f,
                        label = "course-detail-progress"
                    )

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = AccentPurple,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CourseMetric(
    modifier: Modifier,
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 13.dp,
                    horizontal = 11.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = AccentPurple,
                modifier = Modifier.size(19.dp)
            )

            Text(
                text = value,
                color = TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = label,
                color = TextSecondary,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun EnrolledModuleCard(
    userModule: UserCourseModule,
    onClick: () -> Unit
) {
    val status = userModule.status.uppercase()
    val completed = status == "COMPLETED"
    val locked = status == "LOCKED"
    val available = status == "AVAILABLE"

    val accent = when {
        completed -> AccentGreen
        locked -> TextSecondary
        available -> AccentPurple
        else -> AccentBlue
    }

    val statusLabel = when {
        completed -> "Завершён"
        locked -> "Закрыт"
        available -> "Открыт"
        status == "IN_PROGRESS" -> "В процессе"
        else -> userModule.status
    }

    Card(
        onClick = onClick,
        enabled = !locked,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (locked) {
                Color(0xFF131319)
            } else {
                CardBackground
            },
            disabledContainerColor = Color(0xFF131319)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    completed -> Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = accent
                    )

                    locked -> Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = accent
                    )

                    else -> Text(
                        text = userModule.module.serialNumber
                            .toString()
                            .padStart(2, '0'),
                        color = accent,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = userModule.module.title,
                    color = if (locked) TextSecondary else TextPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (userModule.module.description.isNotBlank()) {
                    Text(
                        text = userModule.module.description,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )

                    Text(
                        formatWorkHours(userModule.module.workHours),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )

                    Text("·", color = TextSecondary)

                    Text(
                        statusLabel,
                        color = accent,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (!locked && !completed) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Открыть модуль",
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            } else if (completed) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = AccentGreen,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun PreviewModuleCard(module: CourseModule) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(AccentPurpleDark.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    module.serialNumber.toString().padStart(2, '0'),
                    color = AccentPurple,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    module.title,
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                if (module.description.isNotBlank()) {
                    Text(
                        module.description,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    formatWorkHours(module.workHours),
                    color = AccentPurple,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun CoursePill(
    text: String,
    tint: Color
) {
    Surface(
        color = tint.copy(alpha = 0.13f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 6.dp
            ),
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyModulesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.MenuBook,
                contentDescription = null,
                tint = AccentPurple,
                modifier = Modifier.size(30.dp)
            )

            Text(
                "Модули скоро появятся",
                color = TextPrimary,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "Программа этого курса пока не заполнена.",
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun difficultyLabel(value: String): String =
    when (value.trim().uppercase()) {
        "EASY" -> "Начальный уровень"
        "MEDIUM" -> "Средний уровень"
        "HARD" -> "Продвинутый уровень"
        else -> value
    }

private fun difficultyShort(value: String): String =
    when (value.trim().uppercase()) {
        "EASY" -> "Лёгкий"
        "MEDIUM" -> "Средний"
        "HARD" -> "Сложный"
        else -> value
    }

private fun formatWorkHours(hours: Int): String =
    when {
        hours <= 0 -> "Время не указано"
        hours == 1 -> "1 час"
        hours % 10 in 2..4 && hours % 100 !in 12..14 ->
            "$hours часа"
        else -> "$hours часов"
    }

private fun moduleWord(count: Int): String =
    when {
        count % 10 == 1 && count % 100 != 11 ->
            "модуль"

        count % 10 in 2..4 && count % 100 !in 12..14 ->
            "модуля"

        else -> "модулей"
    }
