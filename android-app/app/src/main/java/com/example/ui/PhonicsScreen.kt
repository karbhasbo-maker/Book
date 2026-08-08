package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LanguageMode
import com.example.model.PhonicsCategory
import com.example.model.PhonicsItem
import com.example.model.PhonicsRepository
import com.example.ui.components.CategoryChipsRow
import com.example.ui.components.HeaderBanner
import com.example.ui.components.PhonicsCard
import com.example.ui.components.PracticeQuizDialog

@Composable
fun PhonicsScreen(
    viewModel: PhonicsViewModel,
    modifier: Modifier = Modifier
) {
    val languageMode by viewModel.languageMode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val selectedCategoryIndex by viewModel.selectedCategoryIndex.collectAsState()
    val quizState by viewModel.quizState.collectAsState()

    val isHindiSupported by viewModel.speechEngine.isHindiSupported.collectAsState()
    val activePlayingItemId by viewModel.speechEngine.activeItemId.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFDFCF9))
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("phonics_board_scroll"),
                contentPadding = WindowInsets.navigationBars.asPaddingValues()
            ) {
                // Top Insets Spacer
                item {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                            .background(Color(0xFF5A5A40))
                    )
                }

                // Header Banner
                item {
                    HeaderBanner(
                        languageMode = languageMode,
                        searchQuery = searchQuery,
                        isHindiVoiceSupported = isHindiSupported,
                        onLanguageSelected = viewModel::setLanguageMode,
                        onSearchQueryChanged = viewModel::setSearchQuery,
                        onStartQuizClicked = viewModel::startQuiz
                    )
                }

                // Category Navigation Swatches
                item {
                    CategoryChipsRow(
                        categories = viewModel.categories,
                        selectedCategoryIndex = selectedCategoryIndex,
                        languageMode = languageMode,
                        onCategorySelected = viewModel::setSelectedCategory
                    )
                }

                // Favorite items bar if any are bookmarked
                if (favorites.isNotEmpty()) {
                    item {
                        FavoritesSection(
                            favorites = favorites,
                            allCategories = viewModel.categories,
                            languageMode = languageMode,
                            activePlayingItemId = activePlayingItemId,
                            onCardClick = { item ->
                                if (quizState.isActive) {
                                    viewModel.answerQuiz(item)
                                } else {
                                    viewModel.playSound(item)
                                }
                            },
                            onFavoriteToggle = viewModel::toggleFavorite
                        )
                    }
                }

                // Filtered List or Category Cards
                val filteredCategories = if (searchQuery.isBlank()) {
                    // Show either selected category or all
                    listOf(viewModel.categories.getOrElse(selectedCategoryIndex) { viewModel.categories.first() })
                } else {
                    // Filter matching items
                    viewModel.categories.mapNotNull { cat ->
                        val matching = cat.items.filter { item ->
                            item.text.contains(searchQuery, ignoreCase = true) ||
                                    item.pronounce.contains(searchQuery, ignoreCase = true) ||
                                    item.hi.contains(searchQuery, ignoreCase = true) ||
                                    item.exampleWordEn.contains(searchQuery, ignoreCase = true) ||
                                    item.exampleWordHi.contains(searchQuery, ignoreCase = true)
                        }
                        if (matching.isNotEmpty()) cat.copy(items = matching) else null
                    }
                }

                if (filteredCategories.isEmpty() && searchQuery.isNotBlank()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No sounds found for '$searchQuery'. Try searching another letter or word!",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    itemsIndexed(filteredCategories) { catIdx, category ->
                        CategorySectionCard(
                            category = category,
                            categoryIndex = viewModel.categories.indexOfFirst { it.titleEn == category.titleEn },
                            languageMode = languageMode,
                            activePlayingItemId = activePlayingItemId,
                            favorites = favorites,
                            onCardClick = { item ->
                                if (quizState.isActive) {
                                    viewModel.answerQuiz(item)
                                } else {
                                    viewModel.playSound(item)
                                }
                            },
                            onFavoriteToggle = viewModel::toggleFavorite
                        )
                    }
                }

                // Footer
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (languageMode == LanguageMode.HINDI)
                                "इंटरैक्टिव फोनिक्स बोर्ड • शुरुआती पाठकों के लिए"
                            else
                                "Interactive Phonics Board • Designed for Early Readers",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }

            // Interactive Practice Quiz Dialog Overlay
            if (quizState.isActive) {
                PracticeQuizDialog(
                    quizState = quizState,
                    languageMode = languageMode,
                    onReplaySound = viewModel::replayQuizTargetSound,
                    onCloseQuiz = viewModel::closeQuiz
                )
            }
        }
    }
}

@Composable
private fun FavoritesSection(
    favorites: Set<String>,
    allCategories: List<PhonicsCategory>,
    languageMode: LanguageMode,
    activePlayingItemId: String?,
    onCardClick: (PhonicsItem) -> Unit,
    onFavoriteToggle: (String) -> Unit
) {
    val favoriteItems = allCategories.flatMap { it.items }.filter { favorites.contains(it.id) }
    if (favoriteItems.isEmpty()) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = "Favorites",
                    tint = Color(0xFFFFB800),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "My Bookmarked Practice Sounds (${favoriteItems.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Grid chunking (2 items per row)
            favoriteItems.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        val theme = PhonicsRepository.colorThemes["amber"]!!
                        PhonicsCard(
                            item = item,
                            theme = theme,
                            languageMode = languageMode,
                            isPlaying = activePlayingItemId == item.id,
                            isFavorite = true,
                            onCardClick = { onCardClick(item) },
                            onFavoriteToggle = { onFavoriteToggle(item.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CategorySectionCard(
    category: PhonicsCategory,
    categoryIndex: Int,
    languageMode: LanguageMode,
    activePlayingItemId: String?,
    favorites: Set<String>,
    onCardClick: (PhonicsItem) -> Unit,
    onFavoriteToggle: (String) -> Unit
) {
    val theme = PhonicsRepository.colorThemes[category.themeKey]
        ?: PhonicsRepository.colorThemes["blue"]!!

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .border(1.dp, Color(0xFFE5E5D8), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F1E8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Section Header with workbook tab badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Workbook Index Badge
                    Box(
                        modifier = Modifier
                            .background(theme.solid, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = String.format("%02d", (if (categoryIndex >= 0) categoryIndex else 0) + 1),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        val title = when (languageMode) {
                            LanguageMode.HINDI -> category.titleHi
                            else -> category.titleEn
                        }
                        Text(
                            text = title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = theme.text
                        )
                        val desc = when (languageMode) {
                            LanguageMode.HINDI -> category.descriptionHi
                            else -> category.descriptionEn
                        }
                        Text(
                            text = desc,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Item Count pill
                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = CircleShape
                ) {
                    Text(
                        text = "${category.items.size} items",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chunk grid 2 items per row for mobile friendly vertical layout
            category.items.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        PhonicsCard(
                            item = item,
                            theme = theme,
                            languageMode = languageMode,
                            isPlaying = activePlayingItemId == item.id,
                            isFavorite = favorites.contains(item.id),
                            onCardClick = { onCardClick(item) },
                            onFavoriteToggle = { onFavoriteToggle(item.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
