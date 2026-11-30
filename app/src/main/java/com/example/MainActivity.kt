package com.example

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.webkit.ValueCallback
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import java.util.zip.GZIPInputStream

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private var uploadCallback: ValueCallback<Array<Uri>>? = null

    private val documentPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uploadCallback?.onReceiveValue(uri?.let { arrayOf(it) })
            uploadCallback = null
        }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(15, 20, 32)
        window.navigationBarColor = Color.rgb(15, 20, 32)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(15, 20, 32))
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(15, 20, 32))
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                javaScriptCanOpenWindowsAutomatically = false
                mediaPlaybackRequiresUserGesture = false
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
            }

            addJavascriptInterface(KronosDownloadBridge(this@MainActivity), "KronosAndroid")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    installNativeDownloadBridge(view)
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    view: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    uploadCallback?.onReceiveValue(null)
                    uploadCallback = filePathCallback
                    return try {
                        documentPicker.launch(arrayOf("application/json", "text/json", "*/*"))
                        true
                    } catch (_: Exception) {
                        uploadCallback = null
                        false
                    }
                }
            }
        }

        root.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right,
                bottom = bars.bottom
            )
            WindowInsetsCompat.CONSUMED
        }

        setContentView(root)
        ViewCompat.requestApplyInsets(root)
        loadKronosReferenceUi()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    webView.evaluateJavascript(
                        "(function(){var open=Array.from(document.querySelectorAll('[id]')).some(function(e){" +
                            "return /modal/i.test(e.id) && e.offsetWidth>0 && e.offsetHeight>0 && " +
                            "getComputedStyle(e).display!=='none' && getComputedStyle(e).visibility!=='hidden';" +
                            "});if(open){window.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape',bubbles:true}));}return open;})()"
                    ) { result -> if (result != "true") finish() }
                }
            }
        })
    }


    private fun installNativeDownloadBridge(view: WebView) {
        // Original Blob-based exports are routed to Android Downloads; the page UI is unchanged.
        val script = """
            (function () {
              if (window.__kronosAndroidDownloadBridgeInstalled) return;
              window.__kronosAndroidDownloadBridgeInstalled = true;
              var nativeCreateObjectURL = URL.createObjectURL.bind(URL);
              var blobsByUrl = new Map();
              URL.createObjectURL = function (blob) {
                var url = nativeCreateObjectURL(blob);
                if (blob instanceof Blob) blobsByUrl.set(url, blob);
                return url;
              };
              var nativeAnchorClick = HTMLAnchorElement.prototype.click;
              HTMLAnchorElement.prototype.click = function () {
                var blob = blobsByUrl.get(this.href);
                var fileName = this.getAttribute('download');
                if (blob && fileName && window.KronosAndroid && window.KronosAndroid.saveFile) {
                  var reader = new FileReader();
                  reader.onloadend = function () {
                    var dataUrl = String(reader.result || '');
                    var encoded = dataUrl.substring(dataUrl.indexOf(',') + 1);
                    window.KronosAndroid.saveFile(fileName, blob.type || 'application/octet-stream', encoded);
                    blobsByUrl.delete(this.href);
                  }.bind(this);
                  reader.readAsDataURL(blob);
                  return;
                }
                return nativeAnchorClick.apply(this, arguments);
              };
            })();
        """.trimIndent()
        view.evaluateJavascript(script, null)
    }

    private fun loadKronosReferenceUi() {
        try {
            val html = assets.open("www/index.html.gz").use { input ->
                GZIPInputStream(input).bufferedReader(Charsets.UTF_8).readText()
            }
            webView.loadDataWithBaseURL(
                "file:///android_asset/www/",
                html,
                "text/html",
                "UTF-8",
                null
            )
        } catch (error: Exception) {
            val safeMessage = error.localizedMessage
                ?.replace("&", "&amp;")
                ?.replace("<", "&lt;")
                ?.replace(">", "&gt;")
                ?: "Unknown error"
            val fallback = """
                <!doctype html>
                <html><head><meta name="viewport" content="width=device-width, initial-scale=1">
                <style>body{margin:0;padding:32px;background:#0f1420;color:#f1f5f9;font:16px system-ui}
                h2{color:#38bdf8}</style></head>
                <body><h2>KRONOS UI could not be opened</h2><p>$safeMessage</p></body></html>
            """.trimIndent()
            webView.loadDataWithBaseURL(
                "file:///android_asset/www/",
                fallback,
                "text/html",
                "UTF-8",
                null
            )
        }
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            uploadCallback?.onReceiveValue(null)
            uploadCallback = null
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.destroy()
        }
        super.onDestroy()
    }
    private class KronosDownloadBridge(private val context: Context) {
        @JavascriptInterface
        fun saveFile(fileName: String?, mimeType: String?, base64Data: String?) {
            if (fileName.isNullOrBlank() || base64Data.isNullOrBlank()) return
            try {
                if (base64Data.length > MAX_BASE64_LENGTH) {
                    showToast("Export is too large to save")
                    return
                }
                val bytes = Base64.decode(base64Data, Base64.DEFAULT)
                val safeName = File(fileName).name
                    .replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .ifBlank { "kronos-export.bin" }
                val mime = mimeType?.takeIf { it.contains('/') } ?: "application/octet-stream"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, safeName)
                        put(MediaStore.MediaColumns.MIME_TYPE, mime)
                        put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/KRONOS")
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Could not create Downloads entry")
                    resolver.openOutputStream(uri, "w")?.use { it.write(bytes) }
                        ?: throw IllegalStateException("Could not open Downloads output")
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } else {
                    val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                        ?: context.filesDir
                    FileOutputStream(File(directory, safeName)).use { it.write(bytes) }
                }
                showToast("Saved to Downloads/KRONOS/$safeName")
            } catch (error: Exception) {
                Log.e("KronosFlowStudio", "Could not save exported file", error)
                showToast("Could not save export: ${error.message ?: "unknown error"}")
            }
        }

        private fun showToast(message: String) {
            android.os.Handler(context.mainLooper).post {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }

        companion object {
            private const val MAX_BASE64_LENGTH = 32 * 1024 * 1024
        }
    }

}
