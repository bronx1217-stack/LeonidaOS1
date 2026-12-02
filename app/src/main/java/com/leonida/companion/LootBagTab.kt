package com.leonida.companion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

@Composable
fun LootBagOptimizerTab() {
    val currency = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }
    var goldStacks by remember { mutableIntStateOf(1) }
    var cashStacks by remember { mutableIntStateOf(2) }
    var jewelryCases by remember { mutableIntStateOf(1) }
    var electronics by remember { mutableIntStateOf(0) }
    var crewCutPercent by remember { mutableFloatStateOf(15f) }
    var fenceFeePercent by remember { mutableFloatStateOf(10f) }

    val totalWeight = (goldStacks * 45) + (cashStacks * 20) + (jewelryCases * 15) + (electronics * 25)
    val grossValue = (goldStacks * 340000) + (cashStacks * 115000) + (jewelryCases * 165000) + (electronics * 140000)
    val netTake = grossValue * (1f - (crewCutPercent + fenceFeePercent) / 100f)
    val overweight = totalWeight > 100

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, if (overweight) Color.Red else MaterialTheme.colorScheme.secondary)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("DUFFEL CAPACITY", fontFamily = FontFamily.Monospace, color = Color.Gray)
                        Text("$totalWeight / 100 UNITS", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = if (overweight) Color.Red else MaterialTheme.colorScheme.secondary)
                    }
                    LinearProgressIndicator(progress = { (totalWeight / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(8.dp), color = if (overweight) Color.Red else MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("GROSS HAUL: ${currency.format(grossValue)}", style = MaterialTheme.typography.bodyMedium)
                    Text("NET TAKE: ${currency.format(netTake)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                    if (overweight) {
                        Text("WARNING: OVER CAPACITY - DROP LOW-YIELD LOOT", color = Color.Red, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item { LootCounterRow("Gold Bars (45u • $340k)", goldStacks) { goldStacks = it.coerceAtLeast(0) } }
        item { LootCounterRow("Jewelry Cases (15u • $165k)", jewelryCases) { jewelryCases = it.coerceAtLeast(0) } }
        item { LootCounterRow("High-End Tech (25u • $140k)", electronics) { electronics = it.coerceAtLeast(0) } }
        item { LootCounterRow("Marked Cash (20u • $115k)", cashStacks) { cashStacks = it.coerceAtLeast(0) } }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Crew Cut: ${crewCutPercent.toInt()}%", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = crewCutPercent, onValueChange = { crewCutPercent = it }, valueRange = 0f..50f)
                    Text("Fence Fee: ${fenceFeePercent.toInt()}%", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = fenceFeePercent, onValueChange = { fenceFeePercent = it }, valueRange = 0f..30f)
                }
            }
        }
    }
}

@Composable
fun LootCounterRow(label: String, count: Int, onUpdate: (Int) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { onUpdate(count - 1) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) { Text("-") }
                Text("$count", modifier = Modifier.padding(horizontal = 14.dp), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Button(onClick = { onUpdate(count + 1) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) { Text("+") }
            }
        }
    }
}
