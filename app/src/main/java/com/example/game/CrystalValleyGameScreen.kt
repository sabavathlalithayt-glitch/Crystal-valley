package com.example.game

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.auth.findActivity
import com.example.data.ChatMessage
import com.example.data.ServerPresence
import com.example.data.UserProfile
import com.example.ui.components.CrystalGlowButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.MistText
import com.example.ui.theme.StrongBorder
import com.example.ui.theme.SubtleBorder
import org.json.JSONArray
import org.json.JSONObject

private const val GAME_ASSET_URL = "file:///android_asset/crystal_valley.html"

private class CrystalValleyJsBridge(
    private val onReady: () -> Unit,
    private val onCrystal: (indices: List<Long>, runTimeSec: Long) -> Unit,
    private val onComplete: (runTimeSec: Long) -> Unit,
    private val onTick: (runTimeSec: Long, playDeltaSec: Long, indices: List<Long>) -> Unit,
    private val onLeaderboard: () -> Unit,
    private val onPresence: (
        username: String,
        hero: Long,
        x: Double,
        y: Double,
        z: Double,
        face: Double,
        vehicle: String,
        colorIndex: Long,
        crystals: Long,
        inServer: Boolean
    ) -> Unit,
    private val onLeave: () -> Unit,
    private val onSendChat: (String) -> Unit,
    private val onControlMode: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    private fun parseIndices(json: String?): List<Long> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optLong(i, -1L)
                    if (v in 0L..9L) add(v)
                }
            }.distinct().sorted().take(10)
        } catch (_: Exception) {
            emptyList()
        }
    }

    @JavascriptInterface
    fun onGameReady() {
        mainHandler.post { onReady() }
    }

    @JavascriptInterface
    fun onCrystalCollected(indicesJson: String?, runTimeSec: Int) {
        val list = parseIndices(indicesJson)
        mainHandler.post { onCrystal(list, runTimeSec.coerceAtLeast(0).toLong()) }
    }

    @JavascriptInterface
    fun onRunCompleted(runTimeSec: Int) {
        mainHandler.post { onComplete(runTimeSec.coerceAtLeast(0).toLong()) }
    }

    @JavascriptInterface
    fun onProgressTick(runTimeSec: Int, playDeltaSec: Int, indicesJson: String?) {
        val list = parseIndices(indicesJson)
        mainHandler.post {
            onTick(
                runTimeSec.coerceAtLeast(0).toLong(),
                playDeltaSec.coerceAtLeast(0).toLong(),
                list
            )
        }
    }

    @JavascriptInterface
    fun onOpenLeaderboard() {
        mainHandler.post { onLeaderboard() }
    }

    @JavascriptInterface
    fun onPresenceUpdate(json: String?) {
        if (json.isNullOrBlank()) return
        try {
            val obj = JSONObject(json)
            val username = obj.optString("username", "")
            val hero = obj.optLong("hero", 0L)
            val x = obj.optDouble("x", 0.0)
            val y = obj.optDouble("y", 0.0)
            val z = obj.optDouble("z", 0.0)
            val face = obj.optDouble("f", 0.0)
            val vehicle = obj.optString("v", "")
            val colorIndex = obj.optLong("c", 0L)
            val crystals = obj.optLong("p", 0L)
            val inServer = obj.optInt("s", 0) == 1
            if (!x.isFinite() || !y.isFinite() || !z.isFinite() || !face.isFinite()) return
            mainHandler.post {
                onPresence(username, hero, x, y, z, face, vehicle, colorIndex, crystals, inServer)
            }
        } catch (_: Exception) {
            // Ignore malformed presence packets
        }
    }

    @JavascriptInterface
    fun onLeaveServer() {
        mainHandler.post { onLeave() }
    }

    @JavascriptInterface
    fun onSendChatMessage(text: String?) {
        val cleaned = text?.trim()?.take(160).orEmpty()
        if (cleaned.isNotEmpty()) {
            mainHandler.post { onSendChat(cleaned) }
        }
    }

    @JavascriptInterface
    fun onControlModeChanged(mode: String?) {
        val safe = if (mode == "steering") "steering" else "buttons"
        mainHandler.post { onControlMode(safe) }
    }

    @JavascriptInterface
    fun onWebGlError(message: String?) {
        mainHandler.post {
            onError(
                message?.takeIf { it.isNotBlank() }
                    ?: "WebGL 3D graphics could not initialize on this device."
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CrystalValleyGameScreen(
    profile: UserProfile,
    serverPeers: List<ServerPresence>,
    chatMessages: List<ChatMessage>,
    startMultiplayer: Boolean,
    controlMode: String,
    onControlModeChanged: (String) -> Unit,
    onSendChatMessage: (String) -> Unit,
    onCrystalCollected: (List<Long>, Long) -> Unit,
    onRunCompleted: (Long) -> Unit,
    onProgressTick: (Long, Long, List<Long>) -> Unit,
    onPresenceUpdate: (String, Long, Double, Double, Double, Double, String, Long, Long, Boolean) -> Unit,
    onLeaveServer: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onExitToHome: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val webViewHolder = remember { arrayOfNulls<WebView>(1) }
    var webGlError by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    fun flushAndExit() {
        onLeaveServer()
        val wv = webViewHolder[0]
        if (wv == null) {
            onExitToHome()
            return
        }
        wv.evaluateJavascript("window.__CV_FLUSH && window.__CV_FLUSH(); true;") {
            onExitToHome()
        }
    }

    BackHandler { flushAndExit() }

    // Switch to landscape for authentic 3D gameplay & immersive bars; restore on exit
    DisposableEffect(activity) {
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val insetsController = activity?.let {
            WindowCompat.getInsetsController(it.window, it.window.decorView)
        }
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            activity?.requestedOrientation = prevOrientation
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Lifecycle pause/resume guard (never keyed on WebView ref so it won't destroy on mount)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val wv = webViewHolder[0] ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    onLeaveServer()
                    wv.evaluateJavascript("window.__CV_FLUSH && window.__CV_FLUSH(); window.__CV_PAUSE && window.__CV_PAUSE();", null)
                    wv.onPause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    wv.onResume()
                    wv.evaluateJavascript("window.__CV_RESUME && window.__CV_RESUME();", null)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            onLeaveServer()
        }
    }

    val peersJson = remember(serverPeers) {
        JSONArray().apply {
            serverPeers.forEach { p ->
                put(
                    JSONObject().apply {
                        put("peer", p.uid)
                        put("username", p.username.ifBlank { "Player" })
                        put("hero", p.hero)
                        put("x", p.x)
                        put("y", p.y)
                        put("z", p.z)
                        put("f", p.face)
                        put("v", p.vehicle)
                        put("c", p.colorIndex)
                        put("p", p.crystals)
                        put("s", if (p.inServer) 1 else 0)
                    }
                )
            }
        }.toString()
    }

    LaunchedEffect(peersJson) {
        val wv = webViewHolder[0] ?: return@LaunchedEffect
        val safe = JSONObject.quote(peersJson)
        wv.evaluateJavascript("window.__CV_SET_PEERS && window.__CV_SET_PEERS(JSON.parse($safe));", null)
    }

    val chatJson = remember(chatMessages) {
        JSONArray().apply {
            chatMessages.forEach { m ->
                put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("uid", m.uid)
                        put("username", m.username.ifBlank { "Player" })
                        put("text", m.text)
                        put("ts", m.createdAt?.toDate()?.time ?: 0L)
                    }
                )
            }
        }.toString()
    }

    LaunchedEffect(chatJson) {
        val wv = webViewHolder[0] ?: return@LaunchedEffect
        val safe = JSONObject.quote(chatJson)
        wv.evaluateJavascript("window.__CV_SET_CHAT && window.__CV_SET_CHAT(JSON.parse($safe));", null)
    }

    LaunchedEffect(controlMode) {
        val wv = webViewHolder[0] ?: return@LaunchedEffect
        val safe = JSONObject.quote(controlMode)
        wv.evaluateJavascript("window.__CV_SET_CONTROL_MODE && window.__CV_SET_CONTROL_MODE($safe);", null)
    }

    val payloadJson = remember(profile, controlMode) {
        JSONObject().apply {
            put("username", profile.username)
            put("preferredHero", profile.preferredHero.coerceIn(0, 2))
            put("soundEnabled", profile.soundEnabled)
            put("autoDayEnabled", profile.autoDayEnabled)
            put("controlMode", controlMode)
            put("bestTimeSec", profile.bestTimeSec)
            put("currentRunTimeSec", profile.currentRunTimeSec)
            put("collectedIndices", JSONArray(profile.collectedIndices))
        }.toString()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        if (webGlError == null) {
            androidx.compose.runtime.key(reloadNonce) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(AndroidColor.parseColor("#071B24"))
                        isVerticalScrollBarEnabled = false
                        isHorizontalScrollBarEnabled = false
                        overScrollMode = View.OVER_SCROLL_NEVER
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            mediaPlaybackRequiresUserGesture = false
                            cacheMode = WebSettings.LOAD_DEFAULT
                            allowFileAccess = true
                            useWideViewPort = true
                            loadWithOverviewMode = true
                        }
                        addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                            scrollTo(0, 0)
                            post {
                                scrollTo(0, 0)
                                evaluateJavascript("window.__CV_RESIZE && window.__CV_RESIZE();", null)
                            }
                        }
                        addJavascriptInterface(
                            CrystalValleyJsBridge(
                                onReady = {
                                    val safe = JSONObject.quote(payloadJson)
                                    val safePeers = JSONObject.quote(peersJson)
                                    val safeChat = JSONObject.quote(chatJson)
                                    val startMode = if (startMultiplayer) "'multi'" else "'single'"
                                    evaluateJavascript(
                                        "window.__CV_APPLY_PROFILE && window.__CV_APPLY_PROFILE(JSON.parse($safe)); window.__CV_SET_PEERS && window.__CV_SET_PEERS(JSON.parse($safePeers)); window.__CV_SET_CHAT && window.__CV_SET_CHAT(JSON.parse($safeChat)); window.__CV_START_MODE && window.__CV_START_MODE($startMode);",
                                        null
                                    )
                                },
                                onCrystal = onCrystalCollected,
                                onComplete = onRunCompleted,
                                onTick = onProgressTick,
                                onLeaderboard = onOpenLeaderboard,
                                onPresence = onPresenceUpdate,
                                onLeave = onLeaveServer,
                                onSendChat = onSendChatMessage,
                                onControlMode = onControlModeChanged,
                                onError = { msg -> webGlError = msg }
                            ),
                            "CrystalValleyBridge"
                        )
                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean = true
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                val url = request?.url?.toString().orEmpty()
                                if (url.contains("three.min.js") || url.contains("cdnjs")) {
                                    webGlError = "Could not load the 3D engine (Three.js). Please check your internet connection and try again."
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                webGlError = "The 3D graphics engine stopped unexpectedly. Tap Retry to resume your saved adventure."
                                return true
                            }
                        }
                        webViewHolder[0] = this
                        loadUrl(GAME_ASSET_URL)
                    }
                },
                onRelease = { wv ->
                    if (webViewHolder[0] === wv) webViewHolder[0] = null
                    wv.evaluateJavascript("window.__CV_PAUSE && window.__CV_PAUSE();", null)
                    wv.removeJavascriptInterface("CrystalValleyBridge")
                    wv.stopLoading()
                    wv.destroy()
                }
            )
            }

            // Compact, non-intrusive Exit pill tucked beneath top-left HUD bar
            Surface(
                onClick = { flushAndExit() },
                shape = RoundedCornerShape(999.dp),
                color = GlassSurfaceStrong,
                border = BorderStroke(1.dp, StrongBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 10.dp, top = 118.dp)
                    .testTag("game_exit_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Exit to Home",
                        tint = CrystalCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Home",
                        style = MaterialTheme.typography.labelSmall,
                        color = FrostWhite
                    )
                }
            }
        } else {
            // Useful WebGL / network error fallback instead of a black screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    backgroundColor = GlassSurfaceStrong,
                    borderColor = StrongBorder
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "3D engine error",
                            tint = AmberWarn,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Unable to Start 3D World",
                            style = MaterialTheme.typography.headlineMedium,
                            color = FrostWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = webGlError.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { flushAndExit() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("webgl_error_home_button")
                            ) {
                                Text("Back to Home", color = FrostWhite)
                            }
                            CrystalGlowButton(
                                text = "Retry",
                                height = 50.dp,
                                onClick = {
                                    webGlError = null
                                    reloadNonce++
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("webgl_error_retry_button")
                            )
                        }
                    }
                }
            }
        }
    }
}
