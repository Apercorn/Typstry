package dev.apercorn.typstry.editor.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.multiplatform.webview.web.LoadingState
import com.multiplatform.webview.web.WebView
import com.multiplatform.webview.web.rememberWebViewNavigator
import com.multiplatform.webview.web.rememberWebViewState
import dev.apercorn.typstry.explorer.data.ExplorerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.jetbrains.compose.resources.ExperimentalResourceApi
import typstry.shared.generated.resources.Res

internal val textFonts = listOf(
    "DejaVuSansMono-Bold.ttf",
    "DejaVuSansMono-BoldOblique.ttf",
    "DejaVuSansMono-Oblique.ttf",
    "DejaVuSansMono.ttf",
    "LibertinusSerif-Bold.otf",
    "LibertinusSerif-BoldItalic.otf",
    "LibertinusSerif-Italic.otf",
    "LibertinusSerif-Regular.otf",
    "LibertinusSerif-Semibold.otf",
    "LibertinusSerif-SemiboldItalic.otf",
    "NewCM10-Bold.otf",
    "NewCM10-BoldItalic.otf",
    "NewCM10-Italic.otf",
    "NewCM10-Regular.otf",
    "NewCMMath-Bold.otf",
    "NewCMMath-Book.otf",
    "NewCMMath-Regular.otf",
)

/**
 * Typst preview composable.
 *
 * Serves the all-in-one bundle, WASM modules, and font files from a virtual
 * https://app.typst.local/ domain via WebViewAssetLoader, avoiding any
 * CDN fetches for fonts or WASM.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun TypstPreview(
    mainContent: String,
    projectRoot: String,
    modifier: Modifier = Modifier,
) {
    var loaded by remember { mutableStateOf(false) }
    var bundleBytes by remember { mutableStateOf<ByteArray?>(null) }
    var compilerWasmBytes by remember { mutableStateOf<ByteArray?>(null) }
    var rendererWasmBytes by remember { mutableStateOf<ByteArray?>(null) }
    var fontFiles by remember { mutableStateOf<Map<String, ByteArray>?>(null) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) {
            bundleBytes = Res.readBytes("files/typst-all-in-one.bundle.js")
            compilerWasmBytes = Res.readBytes("files/typst_ts_web_compiler_bg.wasm")
            rendererWasmBytes = Res.readBytes("files/typst_ts_renderer_bg.wasm")
            fontFiles = textFonts.associateWith { name ->
                Res.readBytes("files/fonts/$name")
            }
        }
        loaded = true
    }

    if (!loaded) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val platformParams = remember(bundleBytes, compilerWasmBytes, rendererWasmBytes, fontFiles) {
        createBundleInterceptParams(bundleBytes!!, compilerWasmBytes!!, rendererWasmBytes!!, fontFiles!!)
    }

    val state = rememberWebViewState(
        url = "https://app.typst.local/index.html",
    )
    state.webSettings.isJavaScriptEnabled = true

    val navigator = rememberWebViewNavigator()
    val currentMainContent by rememberUpdatedState(mainContent)
    val currentProjectRoot by rememberUpdatedState(projectRoot)
    var isRendering by remember { mutableStateOf(false) }
    var renderError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        snapshotFlow { state.loadingState }
            .first { it is LoadingState.Finished }

        snapshotFlow { currentMainContent to currentProjectRoot }
            .distinctUntilChanged()
            .collect { (content, root) ->
                if (content.isBlank()) { renderError = null; return@collect }

                isRendering = true
                renderError = null

                val filesMap = withContext(Dispatchers.Default) {
                    ExplorerRepository.collectProjectFiles(root)
                }

                val escapedContent = Json.encodeToString(JsonElement.serializer(), JsonPrimitive(content))
                val escapedFiles = Json.encodeToString(
                    JsonElement.serializer(),
                    buildJsonObject { filesMap.forEach { (p, c) -> put(p, JsonPrimitive(c)) } }
                )

                val jsCall = "(function(){ window.renderTypst($escapedContent, $escapedFiles); })();"
                navigator.evaluateJavaScript(jsCall) { _ -> isRendering = false }
            }
    }

    val isLoading = state.loadingState is LoadingState.Loading

    Column(modifier = modifier) {
        if (isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Box(modifier = Modifier.fillMaxSize()) {
            WebView(
                state = state,
                navigator = navigator,
                modifier = Modifier.fillMaxSize(),
                platformWebViewParams = platformParams,
            )
            if (isRendering) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            renderError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                )
            }
        }
    }
}
