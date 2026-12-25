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

private const val HOME_URL = "https://www.google.com"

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
    var error by mutableStateOf<String?>(null)
        private set

    private var lastUrl = HOME_URL

    init {
        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                lastUrl = url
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

            override fun onLoadError(
                session: GeckoSession,
                uri: String?,
                error: WebRequestError
            ): GeckoResult<String>? {
                uri?.let { lastUrl = it }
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
        session.loadUri(HOME_URL)
    }

    private fun onEngineStopped() {
        loading = false
        canGoBack = false
        error = "The page stopped unexpectedly."
    }

    fun retry() {
        error = null
        if (!session.isOpen) session.open(Engine.runtime(getApplication()))
        session.loadUri(lastUrl)
    }

    fun goBack() = session.goBack()

    override fun onCleared() = session.close()
}
