package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dakar.thunder.feature.tasklist.domain.model.Priority

@Composable
fun PriorityIndicator(
    priority: Priority,
    modifier: Modifier = Modifier,
) {
    val color = priority.indicatorColor()
    Box(
        modifier =
            modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
    )
}

@Composable
private fun Priority.indicatorColor(): Color =
    when (this) {
        Priority.LOW -> MaterialTheme.colorScheme.tertiary
        Priority.MEDIUM -> MaterialTheme.colorScheme.secondary
        Priority.HIGH -> MaterialTheme.colorScheme.error
    }
