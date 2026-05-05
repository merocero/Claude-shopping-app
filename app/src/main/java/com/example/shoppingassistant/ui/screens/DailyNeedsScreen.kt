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
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoppingassistant.ui.DailyNeedsViewModel
import com.example.shoppingassistant.ui.collectAsStateLifecycle

@Composable
fun DailyNeedsScreen() {
    val vm: DailyNeedsViewModel = viewModel()
    val needs by vm.needs.collectAsStateLifecycle(initial = emptyList())

    var title by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("kos") }
    var qty by remember { mutableStateOf("1") }
    var interval by remember { mutableStateOf("3") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Vsakodnevne potrebe", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Aplikacija jih sama doda na seznam, ko mine ustrezno število dni od zadnjega nakupa.",
            style = MaterialTheme.typography.bodyMedium,
        )

        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Artikel (npr. Mleko)") },
            modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Količina") },
                modifier = Modifier.weight(1f))
            OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Enota") },
                modifier = Modifier.weight(1f))
            OutlinedTextField(value = interval, onValueChange = { interval = it }, label = { Text("Vsakih X dni") },
                modifier = Modifier.weight(1f))
        }
        Button(onClick = {
            vm.add(title, unit.ifBlank { "kos" }, qty.toDoubleOrNull() ?: 1.0, interval.toIntOrNull() ?: 3)
            title = ""
        }) { Text("Dodaj potrebo") }

        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(needs, key = { it.id }) { need ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${need.title} (${need.typicalQuantity} ${need.unit})",
                                style = MaterialTheme.typography.bodyLarge)
                            Text("vsake ${need.intervalDays} dni",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = need.active, onCheckedChange = { vm.toggleActive(need) })
                        IconButton(onClick = { vm.delete(need.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Izbriši")
                        }
                    }
                }
            }
        }
    }
}
