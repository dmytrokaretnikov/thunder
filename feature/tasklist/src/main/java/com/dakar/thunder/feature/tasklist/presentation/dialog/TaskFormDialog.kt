package com.dakar.thunder.feature.tasklist.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dakar.thunder.core.domain.model.Priority
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val DUE_DATE_DISPLAY_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

/** Shared by task creation and editing — only the caller-supplied initial values and save action differ. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormDialog(
    dialogTitle: String,
    initialTitle: String,
    initialNotes: String,
    initialPriority: Priority,
    initialDueDate: LocalDate? = null,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (title: String, notes: String, priority: Priority, dueDate: LocalDate?) -> Unit,
) {
    // Saveable (not just remember) so in-progress, unsaved edits survive process death — the
    // dialog reopens (per TaskListViewModel's SavedStateHandle-backed open/editing state) with
    // whatever the user had typed, not the last-saved values.
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var notes by rememberSaveable { mutableStateOf(initialNotes) }
    var priority by rememberSaveable { mutableStateOf(initialPriority) }
    var dueDate by rememberSaveable { mutableStateOf(initialDueDate) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                PrioritySelector(selected = priority, onSelect = { priority = it }, enabled = !isSaving)
                DueDateField(
                    dueDate = dueDate,
                    enabled = !isSaving,
                    onClick = { showDatePicker = true },
                    onClear = { dueDate = null },
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(title.trim(), notes.trim(), priority, dueDate) },
                enabled = !isSaving && title.isNotBlank(),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel") }
        },
    )

    if (showDatePicker) {
        val datePickerState =
            rememberDatePickerState(initialSelectedDateMillis = (dueDate ?: LocalDate.now()).toUtcMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { dueDate = it.toLocalDateUtc() }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrioritySelector(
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

@Composable
private fun DueDateField(
    dueDate: LocalDate?,
    enabled: Boolean,
    onClick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = dueDate != null,
        onClick = onClick,
        enabled = enabled,
        label = { Text(dueDate?.format(DUE_DATE_DISPLAY_FORMAT) ?: "Due date") },
        trailingIcon =
            if (dueDate != null) {
                {
                    IconButton(onClick = onClear, enabled = enabled, modifier = Modifier.size(18.dp)) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Clear due date",
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            } else {
                null
            },
        modifier = modifier,
    )
}

private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDateUtc(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
