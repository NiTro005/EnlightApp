package com.example.enlightapp.presentation.ui.screen

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.presentation.ui.screen.viewmodel.CourseViewModel
import com.example.enlightapp.presentation.ui.theme.EnlightPrimary
import com.example.enlightapp.presentation.ui.theme.EnlightPrimaryContainer
import com.example.enlightapp.presentation.ui.theme.EnlightSurfaceElevated
import com.example.enlightapp.presentation.ui.theme.EnlightTextSecondary
import com.example.enlightapp.presentation.util.courseTypeImage

@Composable
fun CourseScreen(
    viewModel: CourseViewModel,
    onCourseClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Все") }

    val categories = remember(uiState.courses) {
        uiState.courses.mapNotNull { it.type?.name }.distinct().sorted()
    }
    val filteredCourses = remember(uiState.courses, searchQuery, selectedCategory) {
        uiState.courses.filter { course ->
            val matchesSearch = course.title.contains(searchQuery, true) ||
                    course.description.contains(searchQuery, true)
            val matchesCategory = selectedCategory == "Все" || course.type?.name == selectedCategory
            matchesSearch && matchesCategory
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when {
            uiState.isLoading && uiState.courses.isEmpty() -> LoadingCatalogState()
            uiState.courses.isEmpty() && uiState.error != null -> EmptyState(
                title = "Не удалось загрузить курсы",
                description = uiState.error.orEmpty(),
                buttonText = "Повторить",
                onClick = viewModel::refreshCourses
            )
            uiState.courses.isEmpty() -> EmptyState(
                title = "Каталог пока пуст",
                description = "Загляни сюда немного позже — новые направления скоро появятся.",
                buttonText = "Обновить",
                onClick = viewModel::refreshCourses
            )
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = "ENLIGHT  /  ТВОЯ ПЛАТФОРМА",
                                style = MaterialTheme.typography.labelLarge,
                                color = EnlightPrimary
                            )
                            Text("Привет! 👋", style = MaterialTheme.typography.headlineLarge)
                            Text(
                                "Чему хочешь научиться сегодня?",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    item { HeroLearningCard(courseCount = uiState.courses.size) }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Найти интересующую тему") },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = EnlightTextSecondary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    Text(
                                        "Очистить",
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { searchQuery = "" }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        color = EnlightPrimary,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                } else {
                                    Icon(Icons.Default.Tune, contentDescription = "Фильтры", tint = EnlightTextSecondary)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = EnlightPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                cursorColor = EnlightPrimary
                            )
                        )
                    }

                    if (categories.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeading(title = "Направления", subtitle = "Выбери то, что интересно")
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    (listOf("Все") + categories).forEach { category ->
                                        FilterChip(
                                            selected = selectedCategory == category,
                                            onClick = { selectedCategory = category },
                                            label = { Text(category) },
                                            shape = RoundedCornerShape(50),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EnlightPrimaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Подобрали для тебя", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Курсы, с которых можно начать",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${filteredCourses.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = EnlightPrimary
                            )
                        }
                    }

                    if (uiState.error != null) {
                        item {
                            Text(
                                "Не удалось обновить каталог: ${uiState.error}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    if (uiState.isRefreshing) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Обновляем каталог…", color = EnlightTextSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (filteredCourses.isEmpty()) {
                        item {
                            EmptySearchState(
                                query = searchQuery,
                                onReset = {
                                    searchQuery = ""
                                    selectedCategory = "Все"
                                }
                            )
                        }
                    } else {
                        items(filteredCourses, key = { it.id }) { course ->
                            CourseCard(course = course, onClick = { onCourseClick(course.id) })
                        }
                    }

                    item {
                        Button(
                            onClick = viewModel::refreshCourses,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EnlightSurfaceElevated,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text("Обновить каталог")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroLearningCard(courseCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF39265D), Color(0xFF211B34), Color(0xFF191824))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 32.dp, y = (-34).dp)
                .size(150.dp)
                .background(Color(0x267F55D9), CircleShape)
        )
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Surface(color = Color(0x337F5CE5), shape = RoundedCornerShape(50)) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFE0D1FF), modifier = Modifier.size(15.dp))
                    Text("ТВОЙ ПЕРСОНАЛЬНЫЙ РОСТ", color = Color(0xFFE0D1FF), style = MaterialTheme.typography.labelLarge)
                }
            }
            Text(
                "Знания, которые\nменяют возможности.",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                "Изучай готовые программы или создай собственный курс с помощью AI.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD0C7E0)
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color(0xFFC9B4FF), modifier = Modifier.size(17.dp))
                Text("$courseCount курсов в каталоге", color = Color(0xFFE5DCFA), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CourseCard(course: Course, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF292735))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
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

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(course.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("Образовательный курс", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("↗", color = EnlightPrimary, style = MaterialTheme.typography.titleLarge)
            }
            Text(
                course.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CourseTag(text = course.difficulty, accent = true)
                course.type?.let { CourseTag(text = it.name) }
            }
        }
    }
}

@Composable
private fun CourseTag(text: String, accent: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (accent) EnlightPrimaryContainer else EnlightSurfaceElevated
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) Color(0xFFE5D9FF) else EnlightTextSecondary
        )
    }
}

@Composable
private fun LoadingCatalogState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            CircularProgressIndicator(color = EnlightPrimary, strokeWidth = 3.dp)
            Text("Готовим каталог…", color = EnlightTextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun EmptySearchState(query: String, onReset: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surface).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = EnlightPrimary, modifier = Modifier.size(30.dp))
        Text("Ничего не нашлось", style = MaterialTheme.typography.titleMedium)
        Text(
            if (query.isBlank()) "В этой категории пока нет курсов." else "Попробуй изменить запрос или выбрать другое направление.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Text("Сбросить фильтры", modifier = Modifier.clickable(onClick = onReset).padding(8.dp), color = EnlightPrimary, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun EmptyState(title: String, description: String, buttonText: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Default.MenuBook, contentDescription = null, tint = EnlightPrimary, modifier = Modifier.size(42.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onClick, shape = RoundedCornerShape(14.dp)) { Text(buttonText) }
        }
    }
}
