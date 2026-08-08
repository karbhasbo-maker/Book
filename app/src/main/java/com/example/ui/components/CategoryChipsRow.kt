package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LanguageMode
import com.example.model.PhonicsCategory
import com.example.model.PhonicsRepository

@Composable
fun CategoryChipsRow(
    categories: List<PhonicsCategory>,
    selectedCategoryIndex: Int,
    languageMode: LanguageMode,
    onCategorySelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val icons = listOf(
        Icons.Default.MusicNote,
        Icons.Default.GridView,
        Icons.Default.AccessTime,
        Icons.Default.SwapHoriz,
        Icons.Default.Explore,
        Icons.Default.Shuffle
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEachIndexed { index, category ->
            val theme = PhonicsRepository.colorThemes[category.themeKey]
                ?: PhonicsRepository.colorThemes["blue"]!!
            val isSelected = selectedCategoryIndex == index
            val label = when (languageMode) {
                LanguageMode.HINDI -> category.titleHi
                else -> category.titleEn
            }
            val icon = icons.getOrElse(index) { Icons.Default.MusicNote }

            FilterChip(
                selected = isSelected,
                onClick = { onCategorySelected(index) },
                label = {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) Color.White else theme.solid
                    )
                },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = theme.solid,
                    selectedLabelColor = Color.White,
                    containerColor = theme.tint,
                    labelColor = theme.text
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = theme.solid,
                    selectedBorderColor = theme.solid
                ),
                modifier = Modifier.testTag("category_chip_$index")
            )
        }
    }
}
