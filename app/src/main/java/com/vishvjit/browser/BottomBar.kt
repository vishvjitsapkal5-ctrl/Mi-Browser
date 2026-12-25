package com.vishvjit.browser

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun BottomBar(browser: BrowserViewModel) {
    Surface(color = Color.White) {
        Column {
            HorizontalDivider(color = Color(0xFFE8EAED))
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavButton(R.drawable.ic_back, "Back", browser.backEnabled) { browser.goBack() }
                NavButton(R.drawable.ic_forward, "Forward", browser.forwardEnabled) {
                    browser.goForward()
                }
                NavButton(R.drawable.ic_home, "Home", true) { browser.goHome() }
                NavButton(
                    if (browser.loading) R.drawable.ic_stop else R.drawable.ic_reload,
                    if (browser.loading) "Stop" else "Reload",
                    !browser.showHome
                ) { browser.reloadOrStop() }
            }
        }
    }
}

@Composable
private fun NavButton(
    @DrawableRes icon: Int,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(painterResource(icon), contentDescription = label)
    }
}
