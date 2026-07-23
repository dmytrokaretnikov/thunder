package com.dakar.thunder.feature.tasklist.presentation.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dakar.thunder.feature.tasklist.domain.model.Priority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrioritySelector(
    selected: Priority,
    onSelect: (Priority) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val options = Priority.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, priority ->
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                selected = selected == priority,
                onClick = { onSelect(priority) },
                enabled = enabled,
            ) {
                Text(priority.wireValue)
            }
        }
    }
}
