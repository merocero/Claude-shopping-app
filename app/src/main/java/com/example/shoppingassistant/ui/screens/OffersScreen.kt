package com.example.shoppingassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import com.example.shoppingassistant.ui.OffersViewModel
import com.example.shoppingassistant.ui.collectAsStateLifecycle

@Composable
fun OffersScreen() {
    val vm: OffersViewModel = viewModel()
    val state by vm.state.collectAsStateLifecycle(initial = OffersViewModel.State(emptyList(), emptyList()))
    val refreshing by vm.refreshing.collectAsStateLifecycle(initial = false)

    var selected by remember { mutableStateOf<String?>(null) }
    val storeNames = state.stores.associate { it.id to it.displayName }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Akcije", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            Button(onClick = vm::refresh, enabled = !refreshing) {
                Text(if (refreshing) "Osvežujem..." else "Osveži")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = selected == null, onClick = { selected = null }, label = { Text("Vse") })
            state.stores.forEach { s ->
                FilterChip(
                    selected = selected == s.id,
                    onClick = { selected = s.id },
                    label = { Text(s.displayName) },
                )
            }
        }

        val filtered = state.offers.filter { selected == null || it.storeId == selected }

        if (filtered.isEmpty()) {
            Text(
                "Ni podatkov o akcijah. Pritisni Osveži.",
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.id }) { offer ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(offer.title, style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AssistChip(onClick = {}, label = { Text(storeNames[offer.storeId] ?: offer.storeId) })
                                offer.discountPercent?.let { AssistChip(onClick = {}, label = { Text("-$it%") }) }
                                if (offer.packageSize > 1) AssistChip(onClick = {}, label = { Text("${offer.packageSize.toInt()}x") })
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("%.2f €/%s".format(offer.pricePerUnit, offer.unit))
                                offer.regularPrice?.let {
                                    Text("(prej %.2f €)".format(it), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
