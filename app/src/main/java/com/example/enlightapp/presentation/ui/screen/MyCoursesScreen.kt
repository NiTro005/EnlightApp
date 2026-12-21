package com.example.enlightapp.presentation.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.enlightapp.domain.model.UserCourse
import com.example.enlightapp.presentation.ui.screen.viewmodel.MyCoursesViewModel
import com.example.enlightapp.presentation.ui.theme.EnlightBackground
import com.example.enlightapp.presentation.ui.theme.EnlightPrimary
import com.example.enlightapp.presentation.ui.theme.EnlightPrimaryContainer
import com.example.enlightapp.presentation.ui.theme.EnlightSuccess
import com.example.enlightapp.presentation.ui.theme.EnlightSurface
import com.example.enlightapp.presentation.ui.theme.EnlightSurfaceElevated
import com.example.enlightapp.presentation.ui.theme.EnlightText
import com.example.enlightapp.presentation.ui.theme.EnlightTextSecondary
import com.example.enlightapp.presentation.util.courseTypeImage

private enum class MyCoursesFilter(val title: String) {
    ALL("Все"),
    ACTIVE("В процессе"),
    COMPLETED("Завершённые")
}

@Composable
fun MyCoursesScreen(
    viewModel: MyCoursesViewModel,
    onCourseClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedFilterName by rememberSaveable { mutableStateOf(MyCoursesFilter.ALL.name) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val selectedFilter = MyCoursesFilter.valueOf(selectedFilterName)
    val completedCount = uiState.courses.count(::isCourseCompleted)
    val activeCount = uiState.courses.size - completedCount
    val filteredCourses = uiState.courses.filter { userCourse ->
        val course = userCourse.course
        val matchesSearch = course.title.contains(searchQuery, true) ||
                course.description.contains(searchQuery, true) ||
                course.type?.name.orEmpty().contains(searchQuery, true)
        val matchesFilter = when (selectedFilter) {
            MyCoursesFilter.ALL -> true
            MyCoursesFilter.ACTIVE -> !isCourseCompleted(userCourse)
            MyCoursesFilter.COMPLETED -> isCourseCompleted(userCourse)
        }
        matchesSearch && matchesFilter
    }

    Surface(Modifier.fillMaxSize(), color = EnlightBackground) {
        when {
            uiState.isLoading && uiState.courses.isEmpty() -> MyCoursesLoadingState()
            uiState.error != null && uiState.courses.isEmpty() -> MyCoursesMessageState(
                title = "Не удалось загрузить курсы",
                description = uiState.error.orEmpty(),
                icon = Icons.Default.MenuBook
            )
            uiState.courses.isEmpty() -> MyCoursesMessageState(
                title = "Здесь начнётся твой путь",
                description = "Запишись на первый курс из каталога — он появится здесь вместе с твоим прогрессом.",
                icon = Icons.Default.School
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ENLIGHT  /  ЛИЧНОЕ ПРОСТРАНСТВО", style = MaterialTheme.typography.labelLarge, color = EnlightPrimary)
                        Text("Моё обучение", style = MaterialTheme.typography.headlineLarge, color = EnlightText)
                        Text("Всё, что ты изучаешь, — в одном месте.", style = MaterialTheme.typography.bodyLarge, color = EnlightTextSecondary)
                    }
                }
                item { ProfilePreviewCard() }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LearningStatCard(Modifier.weight(1f), uiState.courses.size.toString(), "Мои курсы", Icons.Default.MenuBook, EnlightPrimary)
                        LearningStatCard(Modifier.weight(1f), activeCount.toString(), "Активные", Icons.Default.PlayArrow, Color(0xFF8F9DFF))
                        LearningStatCard(Modifier.weight(1f), completedCount.toString(), "Готово", Icons.Default.CheckCircle, EnlightSuccess)
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Твоя библиотека", style = MaterialTheme.typography.titleLarge, color = EnlightText)
                        CourseSearchField(searchQuery, onValueChange = { searchQuery = it })
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MyCoursesFilter.values().forEach { filter ->
                                FilterChip(
                                    selected = selectedFilter == filter,
                                    onClick = { selectedFilterName = filter.name },
                                    label = { Text(filter.title) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EnlightPrimaryContainer,
                                        selectedLabelColor = EnlightPrimary,
                                        containerColor = EnlightSurface,
                                        labelColor = EnlightTextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
                if (filteredCourses.isEmpty()) {
                    item {
                        NoMatchingCoursesState(
                            hasSearch = searchQuery.isNotBlank(),
                            onClearSearch = { searchQuery = "" },
                            onShowAll = { selectedFilterName = MyCoursesFilter.ALL.name }
                        )
                    }
                } else {
                    item {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                when (selectedFilter) {
                                    MyCoursesFilter.ALL -> "Все курсы"
                                    MyCoursesFilter.ACTIVE -> "Продолжай обучение"
                                    MyCoursesFilter.COMPLETED -> "Твои достижения"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = EnlightText
                            )
                            Spacer(Modifier.weight(1f))
                            Text(filteredCourses.size.toString(), style = MaterialTheme.typography.labelLarge, color = EnlightTextSecondary)
                        }
                    }
                    items(filteredCourses, key = { it.course.id }) { userCourse ->
                        MyCourseCard(userCourse) { onCourseClick(userCourse.course.id) }
                    }
                }
                if (uiState.error != null) {
                    item {
                        Text(
                            "Не удалось обновить некоторые данные: ${uiState.error}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePreviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = EnlightSurface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(
                Brush.linearGradient(listOf(Color(0xFF28213A), Color(0xFF1C1B29), Color(0xFF171720)))
            ).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF3A2D55)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFD4C2FF), modifier = Modifier.size(27.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Твой учебный профиль", style = MaterialTheme.typography.titleMedium, color = EnlightText)
                Text("Статистика и серия занятий появятся здесь", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB7AEC9))
            }
            Box(Modifier.size(7.dp).clip(CircleShape).background(EnlightPrimary))
        }
    }
}

@Composable
private fun LearningStatCard(
    modifier: Modifier,
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color
) {
    Card(modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = EnlightSurface)) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(11.dp)).background(accent.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(value, style = MaterialTheme.typography.headlineMedium, color = EnlightText, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = EnlightTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CourseSearchField(value: String, onValueChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(EnlightSurface).padding(horizontal = 15.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = EnlightTextSecondary, modifier = Modifier.size(20.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text("Найти свой курс", color = EnlightTextSecondary, style = MaterialTheme.typography.bodyMedium)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = EnlightText),
                cursorBrush = Brush.verticalGradient(listOf(EnlightPrimary, EnlightPrimary)),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Text("×", color = EnlightPrimary, style = MaterialTheme.typography.titleLarge, modifier = Modifier.clickable { onValueChange("") })
        }
    }
}

@Composable
private fun MyCourseCard(userCourse: UserCourse, onClick: () -> Unit) {
    val course = userCourse.course
    val progress = userCourse.progress.coerceIn(0, 100)
    val completed = isCourseCompleted(userCourse)
    val animatedProgress by animateFloatAsState(progress / 100f, label = "course-progress")
    val statusText = when {
        completed -> "Курс завершён"
        progress > 0 -> "В процессе"
        else -> "Готов к старту"
    }
    val statusColor = if (completed) EnlightSuccess else EnlightPrimary

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = EnlightSurface)
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(EnlightSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            id = courseTypeImage(course.type)
                        ),
                        contentDescription = course.type?.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(course.type?.name ?: "Обучение", color = EnlightPrimary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("·", color = EnlightTextSecondary)
                        Text(difficultyLabel(course.difficulty), color = EnlightTextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    Text(course.title, style = MaterialTheme.typography.titleMedium, color = EnlightText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (course.description.isNotBlank()) {
                Text(course.description, style = MaterialTheme.typography.bodySmall, color = EnlightTextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(if (completed) Icons.Default.CheckCircle else Icons.Default.Schedule, contentDescription = null, tint = statusColor, modifier = Modifier.size(16.dp))
                        Text(statusText, color = statusColor, style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("$progress%", color = EnlightText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = statusColor,
                    trackColor = EnlightSurfaceElevated
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (completed) "Посмотреть курс" else "Продолжить обучение", color = EnlightPrimary, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(32.dp).clip(CircleShape).background(EnlightPrimaryContainer), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = EnlightPrimary, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun MyCoursesLoadingState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            CircularProgressIndicator(color = EnlightPrimary)
            Text("Собираем твоё обучение…", style = MaterialTheme.typography.bodyMedium, color = EnlightTextSecondary)
        }
    }
}

@Composable
private fun MyCoursesMessageState(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(76.dp).clip(RoundedCornerShape(25.dp)).background(EnlightPrimaryContainer), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = EnlightPrimary, modifier = Modifier.size(34.dp))
            }
            Text(title, style = MaterialTheme.typography.titleLarge, color = EnlightText)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = EnlightTextSecondary)
        }
    }
}

@Composable
private fun NoMatchingCoursesState(
    hasSearch: Boolean,
    onClearSearch: () -> Unit,
    onShowAll: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(EnlightSurface).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = EnlightTextSecondary, modifier = Modifier.size(28.dp))
        Text("Ничего не найдено", style = MaterialTheme.typography.titleMedium, color = EnlightText)
        Text("Попробуй изменить запрос или выбранный фильтр.", style = MaterialTheme.typography.bodySmall, color = EnlightTextSecondary)
        Text(
            if (hasSearch) "Очистить поиск" else "Показать все курсы",
            color = EnlightPrimary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { if (hasSearch) onClearSearch() else onShowAll() }.padding(8.dp)
        )
    }
}

private fun isCourseCompleted(userCourse: UserCourse): Boolean {
    val status = userCourse.status.trim().uppercase()
    return userCourse.progress >= 100 || status == "COMPLETED" || status == "FINISHED" ||
            status == "ЗАВЕРШЕН" || status == "ЗАВЕРШЁН"
}

private fun difficultyLabel(value: String): String = when (value.trim().uppercase()) {
    "EASY" -> "Начальный"
    "MEDIUM" -> "Средний"
    "HARD" -> "Продвинутый"
    else -> value
}
