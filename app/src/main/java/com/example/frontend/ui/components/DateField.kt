package com.example.frontend.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.frontend.util.DateUtils

/**
 * Kolom tanggal. value dan hasil pilihan memakai format backend (yyyy-MM-dd),
 * sedangkan yang tampil di layar berbahasa Indonesia.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null
) {
    var terbuka by remember { mutableStateOf(false) }
    val interaksi = remember { MutableInteractionSource() }

    // Kolom hanya-baca tidak punya onClick, jadi sentuhan dibaca dari interaksinya
    LaunchedEffect(interaksi) {
        interaksi.interactions.collect {
            if (it is PressInteraction.Release) terbuka = true
        }
    }

    OutlinedTextField(
        value = if (value.isEmpty()) "" else DateUtils.toDisplay(value),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        trailingIcon = {
            IconButton(onClick = { terbuka = true }) {
                Icon(Icons.Filled.DateRange, contentDescription = "Pilih tanggal")
            }
        },
        interactionSource = interaksi,
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )

    if (terbuka) {
        val pilihan = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.apiDateToMillis(value)
        )
        DatePickerDialog(
            onDismissRequest = { terbuka = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pilihan.selectedDateMillis?.let {
                            onDateSelected(DateUtils.millisToApiDate(it))
                        }
                        terbuka = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { terbuka = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pilihan)
        }
    }
}