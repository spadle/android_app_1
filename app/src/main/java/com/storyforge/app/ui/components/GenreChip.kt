package com.storyforge.app.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.storyforge.app.domain.model.Genre
import com.storyforge.app.ui.theme.*

@Composable
fun GenreChip(
    genre: Genre,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = "${genre.emoji} ${genre.displayName}",
                style = MaterialTheme.typography.labelLarge
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = genreColor(genre).copy(alpha = 0.15f),
            selectedLabelColor = genreColor(genre)
        ),
        border = FilterChipDefaults.filterChipBorder(
            borderColor = genreColor(genre).copy(alpha = 0.3f),
            selectedBorderColor = genreColor(genre),
            enabled = true,
            selected = selected
        ),
        modifier = modifier
    )
}

fun genreColor(genre: Genre) = when (genre) {
    Genre.FANTASY -> FantasyPurple
    Genre.SCI_FI -> SciFiCyan
    Genre.MYSTERY -> MysteryNavy
    Genre.ROMANCE -> RomancePink
    Genre.HORROR -> HorrorRed
    Genre.ADVENTURE -> AdventureGreen
    Genre.FAIRY_TALE -> FairyTaleLavender
    Genre.THRILLER -> ThrillerOrange
}
