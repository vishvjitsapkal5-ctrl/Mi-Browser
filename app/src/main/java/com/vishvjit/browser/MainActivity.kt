package com.vishvjit.browser

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.mozilla.geckoview.GeckoView

class MainActivity : ComponentActivity() {
    private val browser: BrowserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) { BrowserScreen(browser) }
            }
        }
    }
}

@Composable
private fun BrowserScreen(browser: BrowserViewModel) {
    BackHandler(enabled = !browser.showHome) {
        if (browser.canGoBack) browser.goBack() else browser.goHome()
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        if (!browser.showHome) TopBar(browser)

        Box(Modifier.weight(1f).fillMaxWidth()) {
        AndroidView(
            factory = { context -> GeckoView(context).apply { setSession(browser.session) } },
            onRelease = { it.releaseSession() },
            modifier = Modifier.fillMaxSize()
        )

        browser.error?.let { message ->
            Surface(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(message, textAlign = TextAlign.Center)
                    Button(onClick = browser::retry, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Retry")
                    }
                }
            }
        }

        if (browser.showHome) HomeScreen(onOpen = browser::load)

        if (browser.loading && !browser.showHome) {
            LinearProgressIndicator(
                progress = { browser.progress / 100f },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    }
}
