package com.trace.slhkb

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView as ContentRenderer
import android.webkit.WebViewClient as ContentClient
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class FullscreenActivity : ComponentActivity() {

    private lateinit var contentRenderer: ContentRenderer
    private lateinit var loadingIndicator: ProgressBar
    private lateinit var containerLayout: FrameLayout
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var isInitialLoad = true

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { arrayOf(it) }
        } else null
        filePathCallback?.onReceiveValue(data)
        filePathCallback = null
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        hideSystemBars()

        containerLayout = FrameLayout(this).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
        }

        loadingIndicator = ProgressBar(this, null, android.R.attr.progressBarStyleLarge).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = android.view.Gravity.CENTER
            }
            indeterminateTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
        }

        contentRenderer = ContentRenderer(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.INVISIBLE
        }

        containerLayout.addView(contentRenderer)
        containerLayout.addView(loadingIndicator)

        setContentView(containerLayout)

        setupRenderer()

        val contentPath = intent.getStringExtra("content_path") ?: ""
        if (contentPath.isNotEmpty()) {
            contentRenderer.loadUrl(contentPath)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (contentRenderer.canGoBack()) {
                    contentRenderer.goBack()
                }
            }
        })
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }


        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupRenderer() {
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(contentRenderer, true)

        contentRenderer.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            allowFileAccess = true
            allowContentAccess = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            cacheMode = WebSettings.LOAD_DEFAULT
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
        }

        contentRenderer.webViewClient = object : ContentClient() {
            override fun onPageFinished(view: ContentRenderer?, destination: String?) {
                super.onPageFinished(view, destination)
                if (isInitialLoad) {
                    isInitialLoad = false
                    loadingIndicator.visibility = View.GONE
                    containerLayout.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    contentRenderer.visibility = View.VISIBLE
                }
            }

            override fun shouldOverrideUrlLoading(view: ContentRenderer?, request: WebResourceRequest?): Boolean {
                val destination = request?.url?.toString() ?: return false
                return if (destination.startsWith("http://") || destination.startsWith("https://")) {
                    false
                } else {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(destination))
                        startActivity(intent)
                    } catch (_: Exception) { }
                    true
                }
            }
        }

        contentRenderer.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                renderer: ContentRenderer?,
                callback: ValueCallback<Array<Uri>>?,
                params: FileChooserParams?
            ): Boolean {
                filePathCallback?.onReceiveValue(null)
                filePathCallback = callback

                val intent = params?.createIntent() ?: return false
                try {
                    fileChooserLauncher.launch(intent)
                } catch (_: Exception) {
                    filePathCallback = null
                    return false
                }
                return true
            }
        }
    }

    override fun onResume() {
        super.onResume()
        contentRenderer.onResume()
        hideSystemBars()
    }

    override fun onPause() {
        super.onPause()
        contentRenderer.onPause()
    }

    override fun onDestroy() {
        contentRenderer.destroy()
        super.onDestroy()
    }
}

