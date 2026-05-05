package com.example.shoppingassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoppingassistant.ui.ShoppingListViewModel
import com.example.shoppingassistant.ui.collectAsStateLifecycle

@Composable
fun ShoppingListScreen() {
    val vm: ShoppingListViewModel = viewModel()
    val items by vm.items.collectAsStateLifecycle(initial = emptyList())

    var title by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("kos") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Nakupovalni seznam", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Artikel") },
            modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Količina") },
                modifier = Modifier.weight(1f))
            OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Enota") },
                modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                vm.add(title, qty.toDoubleOrNull() ?: 1.0, unit.ifBlank { "kos" })
                title = ""; qty = "1"
            }) { Text("Dodaj") }
            TextButton(onClick = vm::clearChecked) { Text("Pobriši opravljeno") }
        }

        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(items, key = { it.id }) { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = item.checked, onCheckedChange = { vm.toggle(item) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${item.title} (${item.quantity} ${item.unit})",
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None,
                        )
                        if (item.source != "manual") {
                            Text(
                                when (item.source) {
                                    "daily" -> "iz dnevnih potreb"
                                    "suggestion" -> "predlog"
                                    else -> item.source
                                },
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                    IconButton(onClick = { vm.delete(item.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Izbriši")
                    }
                }
            }
        }
    }
}
