package dev.bitinstaller.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.SaveEditableField
import dev.bitinstaller.app.save.SaveEditableValueKind

@Composable
internal fun SaveEditorField(
    field: SaveEditableField,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (field.valueKind) {
        SaveEditableValueKind.BOOLEAN -> {
            SaveInlineToggleField(
                label = field.label,
                checked = value.equals("true", ignoreCase = true),
                onCheckedChange = { checked -> onValueChange(checked.toString()) },
                modifier = modifier,
            )
        }

        else -> {
            SaveInlineTextField(
                field = field,
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun SaveInlineTextField(
    field: SaveEditableField,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = remember(field, value) { field.draftInputError(value) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(field.label) },
        isError = error != null,
        supportingText = if (error != null) ({ Text(error) }) else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = field.valueKind.keyboardType()),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun SaveInlineToggleField(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

private fun SaveEditableValueKind.keyboardType(): KeyboardType =
    when (this) {
        SaveEditableValueKind.BYTE,
        SaveEditableValueKind.SHORT,
        SaveEditableValueKind.INT,
        SaveEditableValueKind.LONG,
        -> KeyboardType.Number

        SaveEditableValueKind.FLOAT,
        SaveEditableValueKind.DOUBLE,
        -> KeyboardType.Decimal

        else -> KeyboardType.Text
    }
