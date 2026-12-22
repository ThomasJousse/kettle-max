package com.kettlemax.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kettlemax.app.domain.model.MovementDifficulty

fun MovementDifficulty.accentColor(): Color = when (this) {
    MovementDifficulty.VERY_EASY -> Color(0xFF10B981)   // Emerald — rassurant / fondamental
    MovementDifficulty.ACCESSIBLE -> Color(0xFF38BDF8)  // Sky blue — progression modérée
    MovementDifficulty.TECHNICAL -> Color(0xFFF59E0B)   // Amber — technique confirmé
    MovementDifficulty.EXPERT -> Color(0xFFF43F5E)      // Rose — expert / haute technicité
}

@Composable
fun MovementDifficultyBadge(
    difficulty: MovementDifficulty,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val accent = difficulty.accentColor()
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 7.dp else 9.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = difficulty.stars,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (compact) "Niv. ${difficulty.tier}" else difficulty.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
