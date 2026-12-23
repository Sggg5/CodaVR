package com.coda.spatial.plugin

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import com.coda.spatial.model.MusicProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.coroutines.resume

data class ResolvedStream(
    val url: String,
    val quality: String,
    val sourceName: String,
    val provider: MusicProvider,
)

/**
 * Headless JavaScript plugin runtime inspired by Coda's LXScriptRuntime (JavaScriptCore on Apple).
 * On Android / PICO OS 6, runs user-supplied LX / Coda JS scripts inside an isolated WebView engine
 * exposing `globalThis.codaBridge` and evaluates `resolveAudioUrl(trackJson)`.
 */
class CustomSourceRuntime(private val context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var webView: WebView? = null
    private var loadedScriptHash: Int = 0

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun ensureWebView(): WebView = withContext(Dispatchers.Main) {
        webView ?: WebView(context.applicationContext).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            loadDataWithBaseURL("https://coda.local/", "<html><body></body></html>", "text/html", "UTF-8", null)
        }.also { webView = it }
    }

    suspend fun loadScript(jsSource: String): Result<String> {
        if (jsSource.isBlank()) return Result.failure(IllegalArgumentException("插件脚本为空"))
        val wv = ensureWebView()
        return evaluateJs(
            wv,
            """
            (function() {
              try {
                window.__codaPlugin = null;
                $jsSource
                var info = window.__codaPlugin || {};
                return JSON.stringify({
                  ok: true,
                  name: info.name || "Custom JS Source",
                  version: info.version || "1.0.0",
                  hasResolver: (typeof window.resolveAudioUrl === "function")
                });
              } catch (e) {
                return JSON.stringify({ ok: false, error: String(e) });
              }
            })();
            """.trimIndent()
        ).mapCatching { raw ->
            val obj = JSONObject(raw)
            if (!obj.optBoolean("ok", false)) {
                error(obj.optString("error", "脚本执行失败"))
            }
            loadedScriptHash = jsSource.hashCode()
            "${obj.optString("name")} v${obj.optString("version")}" +
                if (obj.optBoolean("hasResolver")) " (resolveAudioUrl 已就绪)" else " (未注册 resolveAudioUrl)"
        }
    }

    suspend fun resolveStream(
        trackId: String,
        title: String,
        artist: String,
        provider: MusicProvider,
        quality: String,
    ): Result<ResolvedStream> {
        val wv = ensureWebView()
        val payload = JSONObject().apply {
            put("id", trackId)
            put("title", title)
            put("artist", artist)
            put("provider", provider.name.lowercase())
            put("quality", quality)
        }.toString()

        return evaluateJs(
            wv,
            """
            (function() {
              try {
                if (typeof window.resolveAudioUrl !== "function") {
                  return JSON.stringify({ ok: false, error: "当前插件未定义 resolveAudioUrl(track)" });
                }
                var res = window.resolveAudioUrl($payload);
                if (typeof res === "string") {
                  return JSON.stringify({ ok: true, url: res, quality: "$quality" });
                }
                return JSON.stringify({
                  ok: !!(res && res.url),
                  url: (res && res.url) || "",
                  quality: (res && res.quality) || "$quality",
                  source: (res && res.source) || "CustomJS"
                });
              } catch (e) {
                return JSON.stringify({ ok: false, error: String(e) });
              }
            })();
            """.trimIndent()
        ).mapCatching { raw ->
            val obj = JSONObject(raw)
            if (!obj.optBoolean("ok", false)) {
                error(obj.optString("error", "未能解析音频地址"))
            }
            val url = obj.optString("url")
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                error("插件返回了无效 URL：$url")
            }
            ResolvedStream(
                url = url,
                quality = obj.optString("quality", quality),
                sourceName = obj.optString("source", "CustomJS"),
                provider = provider,
            )
        }
    }

    private suspend fun evaluateJs(wv: WebView, script: String): Result<String> =
        suspendCancellableCoroutine { cont ->
            mainHandler.post {
                wv.evaluateJavascript(script) { value ->
                    if (!cont.isActive) return@evaluateJavascript
                    val unquoted = decodeJsString(value)
                    cont.resume(Result.success(unquoted))
                }
            }
        }

    private fun decodeJsString(raw: String?): String {
        if (raw == null || raw == "null") return "{}"
        return try {
            org.json.JSONTokener(raw).nextValue().toString()
        } catch (_: Throwable) {
            raw.trim('"')
        }
    }

    fun destroy() {
        mainHandler.post {
            try {
                webView?.destroy()
            } catch (_: Throwable) {
            }
            webView = null
        }
    }

    companion object {
        val DEFAULT_DEMO_JS_PLUGIN: String = """
            window.__codaPlugin = {
              name: "Coda LX Bridge Demo",
              version: "1.0.0"
            };
            window.resolveAudioUrl = function(track) {
              // 在此处接入你自己的合规音频 API 或局域网/HTTP 音频流地址
              return {
                url: "https://example.com/audio/" + encodeURIComponent(track.id) + ".mp3",
                quality: track.quality,
                source: "LX-Bridge-Demo"
              };
            };
        """.trimIndent()
    }
}
