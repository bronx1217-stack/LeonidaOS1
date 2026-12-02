package com.leonida.companion

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

data class GrindTimer(val name: String, val durationSec: Int)

@Composable
fun GrindAndSaveTab() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("leonida_os", Context.MODE_PRIVATE) }
    val timers = remember {
        listOf(
            GrindTimer("Armored Truck Route Loop (48m)", 2880),
            GrindTimer("Fence Heat Cooldown (20m)", 1200),
            GrindTimer("Stash House Safe Respawn (15m)", 900)
        )
    }
    var activeSeconds by remember { mutableIntStateOf(0) }
    var activeLabel by remember { mutableStateOf("No Active Timer") }
    var slot1Note by remember { mutableStateOf(prefs.getString("slot1", "CLEAN CH2 ANCHOR — Pre-Vault ($420k)") ?: "") }
    var slot2Note by remember { mutableStateOf(prefs.getString("slot2", "ACTIVE GRIND — Post-Fence Drop") ?: "") }
    var slot3Note by remember { mutableStateOf(prefs.getString("slot3", "BACKUP ANCHOR — Do Not Overwrite") ?: "") }

    LaunchedEffect(activeSeconds) {
        if (activeSeconds > 0) {
            delay(1000L)
            activeSeconds -= 1
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(activeLabel.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Text(String.format(Locale.US, "%02d:%02d", activeSeconds / 60, activeSeconds % 60), style = MaterialTheme.typography.displayMedium, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    if (activeSeconds > 0) {
                        TextButton(onClick = { activeSeconds = 0; activeLabel = "Timer Stopped" }) { Text("STOP TIMER", color = Color.Red) }
                    }
                }
            }
        }
        items(timers) { timer ->
            Button(onClick = { activeLabel = timer.name; activeSeconds = timer.durationSec }, modifier = Modifier.fillMaxWidth()) { Text("Start: ${timer.name}") }
        }
        item { Text("MANUAL SAVE-SLOT TRACKER", style = MaterialTheme.typography.titleSmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.tertiary) }
        item { OutlinedTextField(value = slot1Note, onValueChange = { slot1Note = it; prefs.edit().putString("slot1", it).apply() }, label = { Text("Save Slot 1") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = slot2Note, onValueChange = { slot2Note = it; prefs.edit().putString("slot2", it).apply() }, label = { Text("Save Slot 2") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = slot3Note, onValueChange = { slot3Note = it; prefs.edit().putString("slot3", it).apply() }, label = { Text("Save Slot 3 (Protected)") }, modifier = Modifier.fillMaxWidth()) }
    }
}

@Composable
fun TrunkLoadoutTab() {
    var selectedPreset by remember { mutableStateOf("Stealth Vault") }
    val presets = mapOf(
        "Stealth Vault" to listOf("Suppressed Tactical SMG (Slot 1)", "Thermal Vault Charges x2 (Slot 2)", "Keypad Cracker", "Clean Getaway Plates", "Empty Duffel Bag"),
        "Heavy Assault" to listOf("Carbine Rifle + Drum (Slot 1)", "Combat Shotgun (Slot 2)", "Heavy Armor x3", "Sticky Bombs & Smoke", "Tire Repair Kit"),
        "Quick Grind" to listOf("Compact AP Pistol", "Lockpick & Safe Drill", "Light Armor x2", "Adrenaline Boosts", "High-Capacity Duffel")
    )
    val checkedItems = remember { mutableStateMapOf<String, Boolean>() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SELECT VEHICLE TRUNK PRESET", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.secondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.keys.forEach { preset ->
                FilterChip(selected = selectedPreset == preset, onClick = { selectedPreset = preset }, label = { Text(preset) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets[selectedPreset].orEmpty()) { gear ->
                val key = "$selectedPreset:$gear"
                val isChecked = checkedItems[key] ?: false
                Card(onClick = { checkedItems[key] = !isChecked }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isChecked, onCheckedChange = { checkedItems[key] = it })
                        Spacer(Modifier.width(8.dp))
                        Text(gear, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
