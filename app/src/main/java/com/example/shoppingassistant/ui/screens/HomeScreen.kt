package com.example.shoppingassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoppingassistant.ui.ShoppingListViewModel
import com.example.shoppingassistant.ui.collectAsStateLifecycle

@Composable
fun HomeScreen(
    onOpenList: () -> Unit,
    onOpenOffers: () -> Unit,
    onOpenRecommend: () -> Unit,
) {
    val listVm: ShoppingListViewModel = viewModel()
    val items by listVm.items.collectAsStateLifecycle(initial = emptyList())
    val openCount = items.count { !it.checked }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Pozdravljen!", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Sledim akcijam v Lidlu, Hoferju, Intersparu in Leclercu, ti pa pripravim seznam, ko je čas za nakup.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Trenutni seznam", style = MaterialTheme.typography.titleMedium)
                Text("Odprti artikli: $openCount", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Button(onClick = onOpenList, modifier = Modifier.fillMaxWidth()) {
                    Text("Odpri seznam")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Akcije v trgovinah", style = MaterialTheme.typography.titleMedium)
                Text("Preglej, kaj je trenutno znižano.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onOpenOffers, modifier = Modifier.fillMaxWidth()) {
                    Text("Pokaži akcije")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Predlog trgovin", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Glede na akcije in tvoje preference predlagam, kje (in kdaj 2x) opraviti nakup.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(onClick = onOpenRecommend, modifier = Modifier.fillMaxWidth()) {
                    Text("Pokaži predlog")
                }
            }
        }
    }
}
