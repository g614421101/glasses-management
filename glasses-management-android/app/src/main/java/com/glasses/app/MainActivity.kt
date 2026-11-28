package com.glasses.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebChromeClient
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.glasses.app.ui.SplashFragment
import com.glasses.app.webview.AppWebViewClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var fragmentContainer: FrameLayout
    private var currentUrl: String? = null
    private var filePathCallback: ValueCallback<Array<Uri>>? = null

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        filePathCallback?.onReceiveValue(uris)
        filePathCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        fragmentContainer = findViewById(R.id.fragmentContainer)

        setupWebView()
        showSplash()
    }

    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            setSupportZoom(false)
            builtInZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        webView.webViewClient = AppWebViewClient(
            onError = { handleWebViewError() }
        )

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                this@MainActivity.filePathCallback?.onReceiveValue(null)
                this@MainActivity.filePathCallback = filePathCallback
                return try {
                    val intent = fileChooserParams?.createIntent()
                        ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                        }
                    fileChooserLauncher.launch(intent)
                    true
                } catch (e: Exception) {
                    this@MainActivity.filePathCallback = null
                    false
                }
            }
        }

        webView.setOnLongClickListener {
            showReconnectDialog()
            true
        }
    }

    private fun showSplash() {
        val splash = SplashFragment.newInstance()
        splash.onConnected = { url ->
            currentUrl = url
            loadWebApp(url)
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, splash)
            .commit()
    }

    private fun loadWebApp(url: String) {
        fragmentContainer.visibility = View.GONE
        webView.visibility = View.VISIBLE
        webView.loadUrl(url)
    }

    private fun showReconnectDialog() {
        AlertDialog.Builder(this)
            .setTitle("连接管理")
            .setItems(arrayOf("重新连接")) { _, _ ->
                reconnect()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun reconnect() {
        webView.stopLoading()
        webView.visibility = View.GONE
        webView.loadUrl("about:blank")
        fragmentContainer.visibility = View.VISIBLE

        val prefs = getSharedPreferences("glasses_connection", MODE_PRIVATE)
        prefs.edit().clear().apply()

        showSplash()
    }

    private fun handleWebViewError() {
        lifecycleScope.launch {
            webView.visibility = View.GONE
            fragmentContainer.visibility = View.VISIBLE
            showSplash()
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
