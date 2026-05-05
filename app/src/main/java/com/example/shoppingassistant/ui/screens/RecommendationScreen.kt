package com.example.shoppingassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoppingassistant.domain.RecommendationEngine
import com.example.shoppingassistant.ui.RecommendationViewModel
import com.example.shoppingassistant.ui.collectAsStateLifecycle

@Composable
fun RecommendationScreen() {
    val vm: RecommendationViewModel = viewModel()
    val plan by vm.plan.collectAsStateLifecycle(initial = null)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Predlog nakupa", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            Button(onClick = vm::recompute) { Text("Preračunaj") }
        }

        val current = plan
        if (current?.primary == null) {
            Text(
                "Dodaj artikle na seznam in osveži akcije, da pripravim predlog.",
                style = MaterialTheme.typography.bodyMedium,
            )
            return@Column
        }

        StoreCard("Glavna trgovina", current.primary, vm)
        current.secondary?.let { StoreCard("Druga trgovina (smiselno splača)", it, vm) }

        if (current.unmatched.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Brez akcijske ponudbe", style = MaterialTheme.typography.titleMedium)
                    current.unmatched.forEach { item ->
                        Text("• ${item.title} (${item.quantity} ${item.unit})")
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreCard(
    label: String,
    plan: RecommendationEngine.StorePlan,
    vm: RecommendationViewModel,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium)
                AssistChip(onClick = {}, label = { Text(plan.storeId.replaceFirstChar { it.uppercase() }) })
            }
            Text(
                "Skupaj: %.2f €  •  Prihranek: %.2f €".format(plan.totalCost, plan.totalSavings),
                style = MaterialTheme.typography.titleMedium,
            )
            plan.items.forEach { p ->
                Column {
                    Text(
                        "${p.item.title} — %.2f €".format(p.cost),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (p.reason.isNotBlank()) {
                        Text(p.reason, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { vm.ratePreference(p.item.productKey, plan.storeId, +2) }) { Text("Top tu") }
                        TextButton(onClick = { vm.ratePreference(p.item.productKey, plan.storeId, +1) }) { Text("Boljše tu") }
                        TextButton(onClick = { vm.ratePreference(p.item.productKey, plan.storeId, -1) }) { Text("Slabše tu") }
                    }
                }
            }
        }
    }
}
