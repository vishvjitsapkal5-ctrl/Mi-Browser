package com.vishvjit.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Shortcut(val name: String, val url: String, val color: Long)

private val shortcuts = listOf(
    Shortcut("Google", "google.com", 0xFF4285F4),
    Shortcut("YouTube", "youtube.com", 0xFFE53935),
    Shortcut("Wikipedia", "wikipedia.org", 0xFF546E7A),
    Shortcut("GitHub", "github.com", 0xFF24292F),
    Shortcut("Maps", "maps.google.com", 0xFF34A853),
    Shortcut("Gmail", "mail.google.com", 0xFFD93025),
    Shortcut("News", "news.google.com", 0xFF1A73E8),
    Shortcut("Translate", "translate.google.com", 0xFF00897B)
)

@Composable
fun HomeScreen(onOpen: (String) -> Unit) {
    Surface(Modifier.fillMaxSize(), color = Color.White) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(72.dp))
            Text("Browser", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976F3))
            Spacer(Modifier.height(28.dp))
            AddressBar(url = "", onGo = onOpen, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(32.dp))
            shortcuts.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { item ->
                        Column(
                            modifier = Modifier.weight(1f).clickable { onOpen(item.url) }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier.size(52.dp).background(Color(item.color), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.name.take(1), color = Color.White, fontSize = 22.sp)
                            }
                            Text(item.name, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
    }
}
