package com.example.ui.apps

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.LocalFluentColors

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserApp(initialUrl: String? = null) {
    val fluent = LocalFluentColors.current
    var addressText by remember { mutableStateOf(initialUrl ?: "") }
    var activeUrl by remember { mutableStateOf(initialUrl) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun navigateTo(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            activeUrl = null
            addressText = ""
            return
        }
        val url = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=${trimmed.replace(" ", "+")}"
        }
        addressText = url
        activeUrl = url
        webViewRef?.loadUrl(url)
    }

    val bookmarks = listOf(
        "Google" to "https://www.google.com",
        "Wikipedia" to "https://www.wikipedia.org",
        "YouTube" to "https://m.youtube.com",
        "GitHub" to "https://github.com",
        "News" to "https://news.google.com"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Browser Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(fluent.windowHeaderActive.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BrowserNavBtn(Icons.AutoMirrored.Outlined.ArrowBack, "Back") {
                if (webViewRef?.canGoBack() == true) webViewRef?.goBack()
            }
            BrowserNavBtn(Icons.AutoMirrored.Outlined.ArrowForward, "Forward") {
                if (webViewRef?.canGoForward() == true) webViewRef?.goForward()
            }
            BrowserNavBtn(Icons.Outlined.Refresh, "Reload") {
                webViewRef?.reload()
            }
            BrowserNavBtn(Icons.Outlined.Home, "Home") {
                activeUrl = null
                addressText = ""
            }

            // Address / Search Omnibox
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(fluent.cardBg)
                    .border(1.dp, fluent.borderStrong, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (activeUrl?.startsWith("https") == true) Icons.Outlined.Lock else Icons.Outlined.Search,
                    contentDescription = null,
                    tint = fluent.textMuted,
                    modifier = Modifier.size(14.dp)
                )
                Box(Modifier.weight(1f)) {
                    if (addressText.isEmpty()) {
                        Text(
                            text = "Search or enter web address",
                            style = MaterialTheme.typography.bodySmall,
                            color = fluent.textMuted
                        )
                    }
                    BasicTextField(
                        value = addressText,
                        onValueChange = { addressText = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = fluent.textPrimary),
                        cursorBrush = SolidColor(fluent.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { navigateTo(addressText) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (isLoading && activeUrl != null) {
            LinearProgressIndicator(
                progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                color = fluent.accent,
                trackColor = fluent.border,
                modifier = Modifier.fillMaxWidth().height(2.5.dp)
            )
        }

        if (activeUrl == null) {
            // New Tab Speed Dial Start Page
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Public,
                    contentDescription = "Edge Browser",
                    tint = fluent.accent,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Edge Desktop Browser",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = fluent.textPrimary
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(fluent.cardBg)
                        .border(1.dp, fluent.borderStrong, RoundedCornerShape(21.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = fluent.accent, modifier = Modifier.size(18.dp))
                    Box(Modifier.weight(1f)) {
                        if (addressText.isEmpty()) {
                            Text("Search the web or type a URL...", style = MaterialTheme.typography.bodyMedium, color = fluent.textMuted)
                        }
                        BasicTextField(
                            value = addressText,
                            onValueChange = { addressText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = fluent.textPrimary),
                            cursorBrush = SolidColor(fluent.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { navigateTo(addressText) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    bookmarks.forEach { (name, url) ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(fluent.cardBg)
                                .border(1.dp, fluent.border, RoundedCornerShape(10.dp))
                                .clickable { navigateTo(url) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(name, style = MaterialTheme.typography.labelMedium, color = fluent.textPrimary)
                        }
                    }
                }
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                return false
                            }

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                                url?.let { addressText = it }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }
                        }
                        webViewRef = this
                        loadUrl(activeUrl!!)
                    }
                },
                update = { wv ->
                    webViewRef = wv
                }
            )
        }
    }
}

@Composable
private fun BrowserNavBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = fluent.textPrimary, modifier = Modifier.size(17.dp))
    }
}
