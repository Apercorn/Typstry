package dev.apercorn.typstry.editor.presentation

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import com.multiplatform.webview.web.AccompanistWebViewClient
import com.multiplatform.webview.web.PlatformWebViewParams
import java.io.ByteArrayInputStream
import java.io.File

internal actual fun createBundleInterceptParams(
    bundleBytes: ByteArray,
    compilerWasmBytes: ByteArray,
    rendererWasmBytes: ByteArray,
    fontFiles: Map<String, ByteArray>,
): PlatformWebViewParams? = PlatformWebViewParams(
    client = object : AccompanistWebViewClient() {
        @Volatile
        private var initialized = false
        private var typstAssetLoader: WebViewAssetLoader? = null

        private fun ensureLoader(context: android.content.Context) {
            if (initialized) return
            synchronized(this) {
                if (initialized) return
                val dir = File(context.cacheDir, "typst")
                dir.mkdirs()
                File(dir, "index.html").writeBytes(buildTypstPreviewHtml().encodeToByteArray())
                File(dir, "typst-bundle.js").writeBytes(bundleBytes)
                File(dir, "typst_ts_web_compiler_bg.wasm").writeBytes(compilerWasmBytes)
                File(dir, "typst_ts_renderer_bg.wasm").writeBytes(rendererWasmBytes)
                // Write font files under /fonts/
                val fontsDir = File(dir, "fonts")
                fontsDir.mkdirs()
                for ((name, data) in fontFiles) {
                    File(fontsDir, name).writeBytes(data)
                }
                typstAssetLoader = WebViewAssetLoader.Builder()
                    .setDomain("app.typst.local")
                    .addPathHandler("/", WebViewAssetLoader.InternalStoragePathHandler(context, dir))
                    .build()
                initialized = true
            }
        }

        override fun shouldInterceptRequest(
            view: WebView?,
            request: WebResourceRequest?,
        ): WebResourceResponse? {
            val context = view?.context ?: return super.shouldInterceptRequest(view, request)
            ensureLoader(context)
            val url = request?.url ?: return super.shouldInterceptRequest(view, request)
            if (url.host == "app.typst.local") {
                if (url.path?.endsWith("favicon.ico") == true) {
                    return WebResourceResponse("image/x-icon", null, ByteArrayInputStream(ByteArray(0)))
                }
                val response = typstAssetLoader?.shouldInterceptRequest(url)
                if (response != null) return response
                if (url.path?.endsWith(".wasm") == true) {
                    val fileName = url.lastPathSegment ?: return null
                    val file = File(File(context.cacheDir, "typst"), fileName)
                    if (file.exists()) return WebResourceResponse("application/wasm", null, file.inputStream())
                }
                return WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", null, ByteArrayInputStream(ByteArray(0)))
            }
            return super.shouldInterceptRequest(view, request)
        }
    },
)