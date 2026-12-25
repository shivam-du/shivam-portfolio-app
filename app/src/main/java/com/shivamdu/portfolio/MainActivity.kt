package com.shivamdu.portfolio

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.CookieManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val cream = Color.parseColor("#F7F7F2")
    private val forest = Color.parseColor("#17483E")
    private val muted = Color.parseColor("#5B6861")
    private val sage = Color.parseColor("#DCE9E0")
    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var errorPanel: LinearLayout
    private lateinit var errorMessage: TextView
    private lateinit var content: FrameLayout
    private val navIcons = mutableListOf<ImageView>()
    private val navLabels = mutableListOf<TextView>()
    private val navItems = mutableListOf<LinearLayout>()
    private var failed = false
    private var lastRequested = PortfolioLinks.HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            startPortfolio(savedInstanceState)
        } catch (failure: Exception) {
            showRecovery(failure)
        } catch (failure: LinkageError) {
            showRecovery(failure)
        }
    }

    private var recovering = false
    private var stage = "Layout"

    private fun showRecovery(failure: Throwable) {
        recovering = true
        android.util.Log.e("ShivamPortfolio", "Startup failed at $stage", failure)
        val reason = failure.cause ?: failure
        val line = failure.stackTrace.firstOrNull { it.className.startsWith("com.shivamdu.portfolio") }?.lineNumber
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(48), dp(24), dp(48))
            setBackgroundColor(cream)
        }
        panel.addView(TextView(this).apply {
            text = "Shivam Chaurasiya"
            textSize = 24f
            setTextColor(forest)
            gravity = Gravity.CENTER
        })
        panel.addView(TextView(this).apply {
            text = "The app could not start. You can still open the portfolio in your browser.\n\n1.0.1 · $stage · ${reason.javaClass.simpleName} · $line"
            gravity = Gravity.CENTER
            textSize = 15f
            setTextColor(muted)
            setPadding(0, dp(16), 0, dp(24))
        })
        panel.addView(Button(this).apply {
            text = "Open portfolio in browser"
            isAllCaps = false
            setOnClickListener {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PortfolioLinks.HOME))) }
                catch (_: Exception) { toast("Open shivam-du.github.io in your browser.") }
            }
        })
        panel.addView(Button(this).apply {
            text = "Try again"
            isAllCaps = false
            setOnClickListener { recreate() }
        })
        setContentView(panel)
    }

    private fun startPortfolio(savedInstanceState: Bundle?) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
        }
        root.setOnApplyWindowInsetsListener { v, insets ->
            if (Build.VERSION.SDK_INT >= 30) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                v.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                    insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            }
            insets
        }
        content = FrameLayout(this)
        stage = "WebView"
        web = WebView(this).apply {
            setBackgroundColor(cream)
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        }
        content.addView(web)
        stage = "Controls"
        errorPanel = buildErrorPanel().apply { visibility = View.GONE }
        content.addView(errorPanel, FrameLayout.LayoutParams(-1, -1))
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = ColorStateList.valueOf(forest)
            progressBackgroundTintList = ColorStateList.valueOf(sage)
            visibility = View.GONE
        }
        content.addView(progress, FrameLayout.LayoutParams(-1, dp(3), Gravity.TOP))
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(View(this).apply { setBackgroundColor(Color.parseColor("#D6DCD4")) },
            LinearLayout.LayoutParams(-1, dp(1)))
        root.addView(buildNavigation(), LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
        stage = "Window"
        configureSystemBars()
        root.requestApplyInsets()
        stage = "Browser settings"
        configureWebView()
        selectTab(0)

        stage = "Page load"
        if (savedInstanceState != null && web.restoreState(savedInstanceState) != null) {
            lastRequested = web.url ?: PortfolioLinks.HOME
            selectTab(PortfolioLinks.tabFor(lastRequested))
        } else {
            navigate(PortfolioLinks.HOME)
        }
    }

    @Suppress("DEPRECATION")
    private fun configureSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )
        } else {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        window.isNavigationBarContrastEnforced = false
    }

    private fun configureWebView() {
        web.settings.apply {
            javaScriptEnabled = true // The existing portfolio uses JS for theme, filters, and consent.
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setSupportMultipleWindows(false)
            javaScriptCanOpenWindowsAutomatically = false
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (!request.isForMainFrame) return false
                return handleLink(request.url.toString())
            }
            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                if (PortfolioLinks.classify(url) != PortfolioLinks.Destination.INTERNAL) return
                lastRequested = url
                failed = false
                errorPanel.visibility = View.GONE
                view.visibility = View.VISIBLE
                progress.progress = 0
                progress.visibility = View.VISIBLE
                selectTab(PortfolioLinks.tabFor(url))
            }
            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                if (PortfolioLinks.classify(url) == PortfolioLinks.Destination.INTERNAL) {
                    lastRequested = url
                    selectTab(PortfolioLinks.tabFor(url))
                }
            }
            override fun onPageFinished(view: WebView, url: String) {
                progress.visibility = View.GONE
            }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) showError("Unable to load the portfolio. Check your connection and try again.")
            }
            override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {
                if (request.isForMainFrame) showError("The portfolio server returned an error (${errorResponse.statusCode}). Please try again.")
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (failed || newProgress == 100) View.GONE else View.VISIBLE
            }
        }
        web.setDownloadListener { url, _, _, mimeType, _ ->
            if (PortfolioLinks.classify(url) == PortfolioLinks.Destination.PDF) downloadPdf(url)
            else if (PortfolioLinks.classify(url) == PortfolioLinks.Destination.EXTERNAL) openExternal(url)
            else if (mimeType == "application/pdf" &&
                PortfolioLinks.classify(url) == PortfolioLinks.Destination.INTERNAL) downloadPdf(url)
            else toast("This file cannot be downloaded inside the app.")
        }
    }

    private fun handleLink(url: String): Boolean = when (PortfolioLinks.classify(url)) {
        PortfolioLinks.Destination.INTERNAL -> false
        PortfolioLinks.Destination.PDF -> { downloadPdf(url); true }
        PortfolioLinks.Destination.EXTERNAL -> { openExternal(url); true }
        PortfolioLinks.Destination.BLOCKED -> { toast("Unsupported link"); true }
    }

    private fun navigate(url: String) {
        if (PortfolioLinks.classify(url) != PortfolioLinks.Destination.INTERNAL) {
            handleLink(url)
            return
        }
        failed = false
        errorPanel.visibility = View.GONE
        web.visibility = View.VISIBLE
        lastRequested = url
        selectTab(PortfolioLinks.tabFor(url))
        web.loadUrl(url)
    }

    private fun openExternal(url: String) {
        if (PortfolioLinks.classify(url) != PortfolioLinks.Destination.EXTERNAL) return
        try {
            val uri = Uri.parse(url)
            val action = if (uri.scheme.equals("tel", true)) Intent.ACTION_DIAL else Intent.ACTION_VIEW
            startActivity(Intent(action, uri))
        } catch (_: Exception) {
            toast("No app is available to open this link.")
        }
    }

    private fun downloadPdf(url: String) {
        if (PortfolioLinks.classify(url) !in setOf(PortfolioLinks.Destination.PDF, PortfolioLinks.Destination.INTERNAL)) return
        try {
            val raw = Uri.parse(url).lastPathSegment ?: "Portfolio"
            val base = raw.removeSuffix(".pdf").removeSuffix(".PDF")
                .replace(Regex("[^A-Za-z0-9_-]"), "_").take(80).ifBlank { "Portfolio" }
            val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.US).format(Date())
            val name = "${base}_${timestamp}.pdf"
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(raw)
                .setDescription("Shivam Chaurasiya · Portfolio")
                .setMimeType("application/pdf")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
            (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            toast("Download started. Find the PDF in Downloads when it completes.")
        } catch (_: Exception) {
            toast("Download could not start. Please try again.")
        }
    }

    private fun buildNavigation(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(cream)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            gravity = Gravity.CENTER
        }
        val names = listOf("Home", "Projects", "Certificates", "CV", "More")
        val icons = listOf(R.drawable.ic_home, R.drawable.ic_projects,
            R.drawable.ic_credentials, R.drawable.ic_cv, R.drawable.ic_more)
        names.forEachIndexed { i, name ->
            val item = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                orientation = LinearLayout.VERTICAL
                minimumHeight = dp(56)
                isClickable = true
                isFocusable = true
                contentDescription = if (i == 3) "Download CV" else name
            }
            val icon = ImageView(this).apply {
                setImageResource(icons[i])
                setPadding(dp(12), dp(3), dp(12), dp(3))
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            val label = TextView(this).apply {
                text = name
                textSize = 10.5f
                gravity = Gravity.CENTER
                maxLines = 1
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            item.addView(icon, LinearLayout.LayoutParams(dp(56), dp(31)))
            item.addView(label, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(3) })
            navIcons.add(icon)
            navLabels.add(label)
            navItems.add(item)
            item.setOnClickListener {
                when (i) {
                    0 -> navigate(PortfolioLinks.HOME)
                    1 -> navigate(PortfolioLinks.PROJECTS)
                    2 -> navigate(PortfolioLinks.CREDENTIALS)
                    3 -> downloadPdf(PortfolioLinks.CV)
                    4 -> showMore(item)
                }
            }
            bar.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
        return bar
    }

    private fun selectTab(selected: Int) {
        navItems.forEachIndexed { index, item ->
            val active = index == selected
            item.isSelected = active
            navIcons[index].background = if (active) rounded(sage, 18) else null
            navIcons[index].imageTintList = ColorStateList.valueOf(if (active) forest else muted)
            navLabels[index].setTextColor(if (active) forest else muted)
            navLabels[index].setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
        }
    }

    private fun showMore(anchor: View) {
        PopupMenu(this, anchor).apply {
            val options = listOf("About", "Experience", "Contact", "Refresh", "Share portfolio", "Open in browser")
            options.forEachIndexed { i, label -> menu.add(0, i, i, label) }
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    0 -> navigate(PortfolioLinks.ABOUT)
                    1 -> navigate(PortfolioLinks.EXPERIENCE)
                    2 -> navigate(PortfolioLinks.CONTACT)
                    3 -> if (failed) navigate(lastRequested) else web.reload()
                    4 -> startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Shivam Chaurasiya · Engineering portfolio\n${PortfolioLinks.HOME}")
                    }, "Share portfolio"))
                    5 -> try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lastRequested))) }
                        catch (_: Exception) { toast("No browser is available.") }
                }
                true
            }
            show()
        }
    }

    private fun buildErrorPanel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(32), dp(28), dp(32), dp(28))
        setBackgroundColor(cream)
        addView(ImageView(this@MainActivity).apply { setImageResource(R.drawable.ic_app) },
            LinearLayout.LayoutParams(dp(72), dp(72)))
        addView(TextView(this@MainActivity).apply {
            text = "Portfolio unavailable"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(forest)
            typeface = Typeface.DEFAULT_BOLD
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(18) })
        errorMessage = TextView(this@MainActivity).apply {
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(muted)
        }
        addView(errorMessage, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        addView(Button(this@MainActivity).apply {
            text = "Try again"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(forest, 8)
            setOnClickListener { navigate(lastRequested) }
        }, LinearLayout.LayoutParams(dp(156), dp(48)).apply { topMargin = dp(24) })
    }

    private fun showError(message: String) {
        failed = true
        progress.visibility = View.GONE
        web.visibility = View.INVISIBLE
        errorMessage.text = message
        errorPanel.visibility = View.VISIBLE
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    @Deprecated("Native back compatibility for WebView navigation")
    override fun onBackPressed() {
        if (!recovering && ::web.isInitialized && web.canGoBack()) {
            failed = false
            errorPanel.visibility = View.GONE
            web.visibility = View.VISIBLE
            web.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (!recovering && ::web.isInitialized) web.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            (web.parent as? ViewGroup)?.removeView(web)
            web.destroy()
        }
        super.onDestroy()
    }
}
