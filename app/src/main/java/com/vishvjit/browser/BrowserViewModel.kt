package com.vishvjit.browser

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.WebRequestError

/** Only one GeckoRuntime may exist per app process. */
object Engine {
    private var runtime: GeckoRuntime? = null

    fun runtime(context: Context): GeckoRuntime =
        runtime ?: GeckoRuntime.create(context.applicationContext).also { runtime = it }
}

class BrowserViewModel(app: Application) : AndroidViewModel(app) {
    val session = GeckoSession()

    var progress by mutableIntStateOf(0)
        private set
    var loading by mutableStateOf(false)
        private set
    var canGoBack by mutableStateOf(false)
        private set
    var canGoForward by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    var showHome by mutableStateOf(true)
        private set
    var pageUrl by mutableStateOf("")
        private set

    init {
        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                pageUrl = url
                loading = true
                error = null
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                this@BrowserViewModel.progress = progress
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                loading = false
            }
        }
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                this@BrowserViewModel.canGoBack = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                this@BrowserViewModel.canGoForward = canGoForward
            }

            override fun onLocationChange(
                session: GeckoSession,
                url: String?,
                perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
                hasUserGesture: Boolean
            ) {
                if (url != null && url != "about:blank") pageUrl = url
            }

            override fun onLoadError(
                session: GeckoSession,
                uri: String?,
                error: WebRequestError
            ): GeckoResult<String>? {
                uri?.let { pageUrl = it }
                this@BrowserViewModel.error =
                    "Can’t load this page. Check your connection. (code ${error.code})"
                return null
            }
        }
        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onCrash(session: GeckoSession) = onEngineStopped()
            override fun onKill(session: GeckoSession) = onEngineStopped()
        }
        session.open(Engine.runtime(app))
    }

    private fun onEngineStopped() {
        loading = false
        canGoBack = false
        canGoForward = false
        error = "The page stopped unexpectedly."
    }

    /** Opens a typed address or runs a Google search. */
    fun load(input: String) {
        if (input.isBlank()) return
        val url = toUrl(input)
        error = null
        showHome = false
        pageUrl = url
        if (!session.isOpen) session.open(Engine.runtime(getApplication()))
        session.loadUri(url)
    }

    fun retry() = load(pageUrl)

    fun goHome() {
        session.stop()
        loading = false
        error = null
        showHome = true
    }

    val backEnabled get() = !showHome
    val forwardEnabled get() = if (showHome) pageUrl.isNotEmpty() else canGoForward

    fun goBack() = if (canGoBack) session.goBack() else goHome()

    /** From the homepage, Forward returns to the page you left. */
    fun goForward() {
        if (showHome) showHome = false else session.goForward()
    }

    fun reloadOrStop() {
        when {
            loading -> {
                session.stop()
                loading = false
            }
            error != null -> retry()
            else -> session.reload()
        }
    }

    override fun onCleared() = session.close()
}
