package dev.apercorn.typstry.editor.presentation

import com.multiplatform.webview.web.PlatformWebViewParams

internal expect fun createBundleInterceptParams(
    bundleBytes: ByteArray,
    compilerWasmBytes: ByteArray,
    rendererWasmBytes: ByteArray,
    fontFiles: Map<String, ByteArray>,
): PlatformWebViewParams?
