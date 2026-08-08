package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LanguageMode
import com.example.model.PhonicsCategoryTheme
import com.example.model.PhonicsItem

@Composable
fun PhonicsCard(
    item: PhonicsItem,
    theme: PhonicsCategoryTheme,
    languageMode: LanguageMode,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onCardClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isPlaying) 0.96f else 1.0f,
        animationSpec = spring(),
        label = "cardScale"
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (isPlaying) theme.tint else Color.White,
        label = "bgColor"
    )

    Card(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .testTag("phonics_card_${item.id}")
            .clickable { onCardClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isPlaying) 4.dp else 0.dp,
            pressedElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .background(backgroundColor)
                .border(
                    width = if (isPlaying) 2.dp else 1.dp,
                    color = if (isPlaying) theme.solid else Color(0xFFE5E5D8),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top row: star favorite toggle and audio indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Bookmark",
                        tint = if (isFavorite) Color(0xFFFFB800) else Color.Gray.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (isPlaying) {
                    SoundWaveAnimation(color = theme.solid)
                } else {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Play sound",
                        tint = theme.solid.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // English phonics text
            Text(
                text = item.text,
                fontSize = if (item.text.length > 4) 22.sp else 30.sp,
                fontWeight = FontWeight.Bold,
                color = theme.text,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Hindi Devanagari script label
            if (languageMode != LanguageMode.ENGLISH) {
                Text(
                    text = item.hi,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.solid.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Example Word hint
            if (item.exampleWordEn.isNotEmpty()) {
                val exampleText = when (languageMode) {
                    LanguageMode.HINDI -> item.exampleWordHi
                    LanguageMode.BOTH -> "${item.exampleWordEn} (${item.exampleWordHi})"
                    else -> item.exampleWordEn
                }
                Text(
                    text = exampleText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom theme stripe
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(theme.solid, RoundedCornerShape(2.dp))
            )
        }
    }
}
