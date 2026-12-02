package com.leonida.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val neonPalette = darkColorScheme(
            primary = Color(0xFFFF2A85),
            secondary = Color(0xFF00E5FF),
            tertiary = Color(0xFFFFD600),
            background = Color(0xFF0B0B12),
            surface = Color(0xFF141422),
            onBackground = Color(0xFFF4F4F8),
            onSurface = Color(0xFFF4F4F8)
        )
        setContent {
            MaterialTheme(colorScheme = neonPalette) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LeonidaBurnrApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeonidaBurnrApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Loot Bag", "Grind & Saves", "Trunk Gear", "Heat & Pins")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("LEONIDA OS // BURNR v2.6", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.secondary)
                        Text("VICE CITY FIELD HUD • OFFLINE ENCRYPTED", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = Color.Gray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF10101A))
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF10101A)) {
                tabs.forEachIndexed { index, title ->
                    val icon = when (index) {
                        0 -> Icons.Default.AttachMoney
                        1 -> Icons.Default.Timer
                        2 -> Icons.Default.DirectionsCar
                        else -> Icons.Default.MyLocation
                    }
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = title) },
                        label = { Text(title, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> LootBagOptimizerTab()
                1 -> GrindAndSaveTab()
                2 -> TrunkLoadoutTab()
                3 -> HeatAndPinbookTab()
            }
        }
    }
}
