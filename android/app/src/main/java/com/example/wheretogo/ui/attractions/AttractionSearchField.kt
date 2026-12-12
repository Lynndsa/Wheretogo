package com.example.wheretogo.ui.attractions

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.wheretogo.ui.theme.*

/** Запрос хранится на экране, поэтому очистка сразу обновляет и список мест. */
@Composable
fun AttractionSearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Поиск места") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Поиск") },
        trailingIcon = {
            if (query.isNotEmpty()) IconButton(onClick = { onQueryChange("") }) {
                Icon(Icons.Default.Close, contentDescription = "Очистить поиск")
            }
        },
        singleLine = true,
        shape = AppShapes.InputField,
        colors = customTextFieldColors()
    )
}