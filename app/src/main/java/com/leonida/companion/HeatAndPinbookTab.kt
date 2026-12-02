package com.leonida.companion

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HeatAndPinbookTab() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("leonida_os", Context.MODE_PRIVATE) }
    var heatSeconds by remember { mutableIntStateOf(0) }
    var heatRunning by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var pins by remember {
        mutableStateOf(
            prefs.getStringSet(
                "pins",
                setOf("Port Gellhorn Docks — Night Fence", "Vice Beach Alley — Blind Spot", "Grassrivers Airboat Shack — Stash Spawn")
            )?.toList() ?: emptyList()
        )
    }

    LaunchedEffect(heatRunning, heatSeconds) {
        if (heatRunning && heatSeconds > 0) {
            delay(1000L)
            heatSeconds -= 1
            if (heatSeconds == 0) heatRunning = false
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("WANTED HEAT EVASION MONITOR", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.tertiary)
                    Text(String.format(Locale.US, "EVASION: %02d:%02d", heatSeconds / 60, heatSeconds % 60), style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { heatSeconds = 45; heatRunning = true }) { Text("1-2 ★ (45s)") }
                        Button(onClick = { heatSeconds = 90; heatRunning = true }) { Text("3 ★ (90s)") }
                        Button(onClick = { heatSeconds = 180; heatRunning = true }) { Text("4-5 ★ (3m)") }
                    }
                }
            }
        }
        item {
            Text("LEONIDA MAP PINBOOK", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.secondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = newPin, onValueChange = { newPin = it }, label = { Text("Add Location / Stash Note") }, modifier = Modifier.weight(1f))
                Button(onClick = {
                    if (newPin.isNotBlank()) {
                        pins = listOf(newPin.trim()) + pins
                        prefs.edit().putStringSet("pins", pins.toSet()).apply()
                        newPin = ""
                    }
                }, modifier = Modifier.align(Alignment.CenterVertically)) { Text("Pin") }
            }
        }
        items(pins) { pin ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(pin, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = { pins = pins - pin; prefs.edit().putStringSet("pins", pins.toSet()).apply() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Pin", tint = Color.Gray)
                    }
                }
            }
        }
    }
}
