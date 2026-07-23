package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dakar.thunder.core.domain.model.Priority
import com.dakar.thunder.core.ui.theme.LocalIsDarkTheme
import com.dakar.thunder.core.ui.theme.PriorityHighDark
import com.dakar.thunder.core.ui.theme.PriorityHighLight
import com.dakar.thunder.core.ui.theme.PriorityLowDark
import com.dakar.thunder.core.ui.theme.PriorityLowLight
import com.dakar.thunder.core.ui.theme.PriorityMediumDark
import com.dakar.thunder.core.ui.theme.PriorityMediumLight

@Composable
fun PriorityIndicator(
    priority: Priority,
    modifier: Modifier = Modifier,
) {
    val color = priority.color()
    Box(
        modifier =
            modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
    )
}

/** Fixed semantic color for a priority — bypasses the (possibly dynamic) Material color scheme. */
@Composable
fun Priority.color(): Color {
    val isDark = LocalIsDarkTheme.current
    return when (this) {
        Priority.LOW -> if (isDark) PriorityLowDark else PriorityLowLight
        Priority.MEDIUM -> if (isDark) PriorityMediumDark else PriorityMediumLight
        Priority.HIGH -> if (isDark) PriorityHighDark else PriorityHighLight
    }
}
