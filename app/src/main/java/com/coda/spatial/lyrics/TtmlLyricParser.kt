package com.coda.spatial.lyrics

import com.coda.spatial.model.LyricLine
import com.coda.spatial.model.LyricWord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL

data class TtmlParseResult(
    val lines: List<LyricLine>,
    val metadata: Map<String, List<String>>,
)

/**
 * AMLL-compatible TTML lyric parser ported from Wow-CaiCai/Coda's TTMLLyricParser design.
 * Supports:
 * - <amll:meta key="..." value="..."> metadata
 * - <p begin="..." end="..."> line timing
 * - <span begin="..." end="..."> word-by-word karaoke timing
 * - ttm:role="x-translation" and ttm:role="x-roman"
 */
object TtmlLyricParser {

    fun parse(xmlSource: String): TtmlParseResult {
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xmlSource.trim()))

        val metadata = mutableMapOf<String, MutableList<String>>()
        val lines = mutableListOf<LyricLine>()

        var inParagraph = false
        var pStartMs = 0L
        var pEndMs = 0L
        val pText = StringBuilder()
        val pTranslation = StringBuilder()
        val pRomaji = StringBuilder()
        val pWords = mutableListOf<LyricWord>()

        var currentSpanRole: String? = null
        var currentSpanStart: Long? = null
        var currentSpanEnd: Long? = null
        val currentSpanText = StringBuilder()
        var spanDepth = 0

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val local = localName(parser.name)
                    when (local) {
                        "meta" -> {
                            val key = attrByLocal(parser, "key")?.trim()
                            val value = attrByLocal(parser, "value")?.trim()
                            if (!key.isNullOrEmpty() && !value.isNullOrEmpty()) {
                                metadata.getOrPut(key) { mutableListOf() }.add(value)
                            }
                        }
                        "p" -> {
                            inParagraph = true
                            pStartMs = parseTimestamp(attrByLocal(parser, "begin")) ?: 0L
                            pEndMs = parseTimestamp(attrByLocal(parser, "end")) ?: (pStartMs + 5_000L)
                            pText.clear()
                            pTranslation.clear()
                            pRomaji.clear()
                            pWords.clear()
                            spanDepth = 0
                            currentSpanRole = null
                        }
                        "span" -> if (inParagraph) {
                            spanDepth++
                            if (spanDepth == 1) {
                                currentSpanRole = attrByLocal(parser, "role")
                                currentSpanStart = parseTimestamp(attrByLocal(parser, "begin"))
                                currentSpanEnd = parseTimestamp(attrByLocal(parser, "end"))
                                currentSpanText.clear()
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> if (inParagraph) {
                    val chunk = parser.text ?: ""
                    if (spanDepth > 0) {
                        currentSpanText.append(chunk)
                    } else {
                        pText.append(chunk)
                    }
                }
                XmlPullParser.END_TAG -> {
                    val local = localName(parser.name)
                    when (local) {
                        "span" -> if (inParagraph && spanDepth > 0) {
                            if (spanDepth == 1) {
                                val text = currentSpanText.toString()
                                when (currentSpanRole) {
                                    "x-translation" -> pTranslation.append(text)
                                    "x-roman" -> pRomaji.append(text)
                                    "x-bg" -> Unit // Skip background annotation noise if unlabeled
                                    else -> {
                                        pText.append(text)
                                        if (currentSpanStart != null && currentSpanEnd != null && text.isNotEmpty()) {
                                            pWords.add(
                                                LyricWord(
                                                    text = text,
                                                    startMs = currentSpanStart!!,
                                                    endMs = currentSpanEnd!!.coerceAtLeast(currentSpanStart!! + 1L),
                                                )
                                            )
                                        }
                                    }
                                }
                                currentSpanRole = null
                                currentSpanStart = null
                                currentSpanEnd = null
                                currentSpanText.clear()
                            }
                            spanDepth--
                        }
                        "p" -> if (inParagraph) {
                            val cleanText = pText.toString().trim()
                            val cleanTrans = pTranslation.toString().trim().ifEmpty { null }
                            val cleanRoman = pRomaji.toString().trim().ifEmpty { null }
                            if (cleanText.isNotEmpty()) {
                                val finalWords = if (pWords.isNotEmpty()) {
                                    pWords.toList()
                                } else {
                                    synthesizeWords(cleanText, pStartMs, pEndMs)
                                }
                                lines.add(
                                    LyricLine(
                                        startMs = pStartMs,
                                        endMs = pEndMs.coerceAtLeast(pStartMs + 500L),
                                        text = cleanText,
                                        translation = cleanTrans,
                                        romaji = cleanRoman,
                                        words = finalWords,
                                    )
                                )
                            }
                            inParagraph = false
                        }
                    }
                }
            }
            eventType = parser.next()
        }

        return TtmlParseResult(
            lines = lines.sortedBy { it.startMs },
            metadata = metadata,
        )
    }

    suspend fun fetchAndParse(urlString: String): Result<TtmlParseResult> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                requestMethod = "GET"
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    error("HTTP $code")
                }
                val xml = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val parsed = parse(xml)
                if (parsed.lines.isEmpty()) error("TTML 未包含有效歌词行")
                parsed
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun synthesizeWords(text: String, startMs: Long, endMs: Long): List<LyricWord> {
        if (text.isEmpty()) return emptyList()
        val duration = (endMs - startMs).coerceAtLeast(300L)
        val step = duration.toDouble() / text.length
        return text.mapIndexed { idx, ch ->
            LyricWord(
                text = ch.toString(),
                startMs = startMs + (idx * step).toLong(),
                endMs = startMs + ((idx + 1) * step).toLong(),
            )
        }
    }

    private fun localName(rawName: String): String =
        rawName.substringAfter(':')

    private fun attrByLocal(parser: XmlPullParser, targetLocal: String): String? {
        for (i in 0 until parser.attributeCount) {
            if (localName(parser.getAttributeName(i)) == targetLocal) {
                return parser.getAttributeValue(i)
            }
        }
        return null
    }

    /**
     * Parses TTML timestamps: HH:MM:SS.mmm, MM:SS.mmm, SS.mmm, 12.5s, 12500ms
     */
    fun parseTimestamp(raw: String?): Long? {
        val s = raw?.trim().orEmpty()
        if (s.isEmpty()) return null
        return when {
            s.endsWith("ms") -> s.removeSuffix("ms").toDoubleOrNull()?.toLong()
            s.endsWith("s") -> s.removeSuffix("s").toDoubleOrNull()?.let { (it * 1000.0).toLong() }
            s.contains(':') -> {
                val parts = s.split(':')
                when (parts.size) {
                    2 -> {
                        val min = parts[0].toLongOrNull() ?: return null
                        val sec = parts[1].toDoubleOrNull() ?: return null
                        min * 60_000L + (sec * 1000.0).toLong()
                    }
                    3 -> {
                        val hr = parts[0].toLongOrNull() ?: return null
                        val min = parts[1].toLongOrNull() ?: return null
                        val sec = parts[2].toDoubleOrNull() ?: return null
                        hr * 3_600_000L + min * 60_000L + (sec * 1000.0).toLong()
                    }
                    else -> null
                }
            }
            else -> s.toDoubleOrNull()?.let { (it * 1000.0).toLong() }
        }
    }

    /**
     * Built-in AMLL TTML demo document showcasing word-by-word spans, translation & romanization.
     */
    const val SAMPLE_AMLL_TTML: String = """<?xml version="1.0" encoding="UTF-8"?>
<tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata" xmlns:amll="http://www.example.com/ns/amll">
  <head>
    <metadata>
      <amll:meta key="musicName" value="深海电台 (AMLL TTML Demo)"/>
      <amll:meta key="artists" value="林屿"/>
    </metadata>
  </head>
  <body>
    <div>
      <p begin="00:00.000" end="00:06.200">
        <span begin="00:00.000" end="00:01.000">信号</span>
        <span begin="00:01.000" end="00:02.100">穿过</span>
        <span begin="00:02.100" end="00:04.000">午夜的</span>
        <span begin="00:04.000" end="00:06.200">海面</span>
        <span ttm:role="x-roman">Xìnhào chuānguò wǔyè de hǎimiàn</span>
        <span ttm:role="x-translation">The signal drifts across the midnight sea</span>
      </p>
      <p begin="00:06.200" end="00:13.000">
        <span begin="00:06.200" end="00:07.800">我在</span>
        <span begin="00:07.800" end="00:09.600">玻璃窗外</span>
        <span begin="00:09.600" end="00:11.400">听见</span>
        <span begin="00:11.400" end="00:13.000">浪声</span>
        <span ttm:role="x-roman">Wǒ zài bōli chuāngwài tīngjiàn làngshēng</span>
        <span ttm:role="x-translation">Outside the glass I hear the quiet tide</span>
      </p>
      <p begin="00:13.000" end="00:19.800">
        <span begin="00:13.000" end="00:14.600">戴上</span>
        <span begin="00:14.600" end="00:16.400">头显</span>
        <span begin="00:16.400" end="00:18.200">进入</span>
        <span begin="00:18.200" end="00:19.800">三维声场</span>
        <span ttm:role="x-roman">Dàishang tóuxiǎn jìnrù sānwéi shēngchǎng</span>
        <span ttm:role="x-translation">Slip on the headset into a 3D soundstage</span>
      </p>
      <p begin="00:19.800" end="00:27.000">
        <span begin="00:19.800" end="00:21.600">每一颗</span>
        <span begin="00:21.600" end="00:23.800">逐字高亮</span>
        <span begin="00:23.800" end="00:27.000">随旋律点亮</span>
        <span ttm:role="x-roman">Měi yì kē zhúzì gāoliàng suí xuánlǜ diǎnliàng</span>
        <span ttm:role="x-translation">Every timed syllable glows along the melody</span>
      </p>
      <p begin="00:27.000" end="01:12.000">
        <span begin="00:27.000" end="01:12.000">♪ AMLL TTML 解析器已就绪 ♪</span>
        <span ttm:role="x-translation">Parsed directly via XMLPullParser on PICO OS 6</span>
      </p>
    </div>
  </body>
</tt>"""
}
