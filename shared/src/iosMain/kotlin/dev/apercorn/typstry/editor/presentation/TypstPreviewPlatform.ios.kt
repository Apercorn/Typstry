package dev.apercorn.typstry.editor.presentation

import com.multiplatform.webview.web.PlatformWebViewParams

internal actual fun createBundleInterceptParams(
    bundleBytes: ByteArray,
    compilerWasmBytes: ByteArray,
    rendererWasmBytes: ByteArray,
    fontFiles: Map<String, ByteArray>,
): PlatformWebViewParams? = null
