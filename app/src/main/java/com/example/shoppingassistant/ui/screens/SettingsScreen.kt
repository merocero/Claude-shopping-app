package com.example.shoppingassistant.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoppingassistant.data.db.LocationEntity
import com.example.shoppingassistant.notify.HomeGeofence
import com.example.shoppingassistant.ui.SettingsViewModel
import com.example.shoppingassistant.ui.collectAsStateLifecycle

@Composable
fun SettingsScreen(onOpenDailyNeeds: () -> Unit) {
    val vm: SettingsViewModel = viewModel()
    val locations by vm.locations.collectAsStateLifecycle(initial = emptyList())
    val context = LocalContext.current

    var homeLat by remember { mutableStateOf("") }
    var homeLon by remember { mutableStateOf("") }
    var radius by remember { mutableStateOf("150") }

    var cityLabel by remember { mutableStateOf("Grosuplje") }
    var cityLat by remember { mutableStateOf("45.9558") }
    var cityLon by remember { mutableStateOf("14.6580") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Nastavitve", style = MaterialTheme.typography.headlineSmall)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dom (geofence za obvestila)", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(homeLat, { homeLat = it }, label = { Text("Lat") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(homeLon, { homeLon = it }, label = { Text("Lon") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(radius, { radius = it }, label = { Text("R(m)") }, modifier = Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        val lat = homeLat.toDoubleOrNull() ?: return@Button
                        val lon = homeLon.toDoubleOrNull() ?: return@Button
                        val r = radius.toFloatOrNull() ?: 150f
                        vm.upsertHome("Dom", lat, lon, r)
                        HomeGeofence.register(
                            context,
                            LocationEntity(
                                label = "Dom", isHome = true,
                                latitude = lat, longitude = lon, radiusMeters = r,
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Shrani dom in registriraj geofence") }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mesto za predloge (npr. Grosuplje)", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(cityLabel, { cityLabel = it }, label = { Text("Ime") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(cityLat, { cityLat = it }, label = { Text("Lat") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(cityLon, { cityLon = it }, label = { Text("Lon") }, modifier = Modifier.weight(1f))
                }
                Button(onClick = {
                    val lat = cityLat.toDoubleOrNull() ?: return@Button
                    val lon = cityLon.toDoubleOrNull() ?: return@Button
                    vm.upsertCity(cityLabel, lat, lon)
                }, modifier = Modifier.fillMaxWidth()) { Text("Shrani mesto") }
            }
        }

        TextButton(onClick = onOpenDailyNeeds) { Text("Uredi vsakodnevne potrebe →") }

        Text("Shranjene lokacije", style = MaterialTheme.typography.titleMedium)
        locations.forEach { loc ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (loc.isHome) "🏠 ${loc.label}" else "📍 ${loc.label}",
                            style = MaterialTheme.typography.bodyLarge)
                        Text("%.4f, %.4f".format(loc.latitude, loc.longitude),
                            style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.delete(loc.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Izbriši")
                    }
                }
            }
        }
    }
}
