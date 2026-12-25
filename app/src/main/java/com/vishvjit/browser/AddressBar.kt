package com.vishvjit.browser

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddressBar(url: String, onGo: (String) -> Unit, modifier: Modifier = Modifier) {
    var text by remember(url) { mutableStateOf(url) }
    val focus = LocalFocusManager.current

    Surface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFF1F3F6)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = TextStyle(fontSize = 16.sp, color = Color(0xFF202124)),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(onGo = {
                    focus.clearFocus()
                    onGo(text)
                }),
                modifier = Modifier.weight(1f).padding(start = 18.dp),
                decorationBox = { field ->
                    if (text.isEmpty()) Text("Search or enter address", color = Color.Gray)
                    field()
                }
            )
            if (text.isNotEmpty()) {
                Text(
                    "✕",
                    color = Color.Gray,
                    modifier = Modifier.clickable { text = "" }.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun TopBar(browser: BrowserViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "⌂",
            fontSize = 26.sp,
            modifier = Modifier.clickable { browser.goHome() }.padding(horizontal = 10.dp)
        )
        AddressBar(browser.pageUrl, browser::load, Modifier.weight(1f))
    }
}
