package com.anton.englishclass.util

import com.anton.englishclass.domain.tense.TenseComparison
import com.anton.englishclass.domain.tense.TenseComparisonEntry
import com.anton.englishclass.domain.tense.TenseTimeline
import com.anton.englishclass.domain.tense.TimelineStyle
import org.json.JSONArray
import org.json.JSONObject

object TenseJsonCodec {
    fun encodeTimeline(timeline: TenseTimeline): String = JSONObject().apply {
        put("style", timeline.style.name)
        put("start", timeline.startFraction.toDouble())
        put("end", timeline.endFraction.toDouble())
        put("labelEn", timeline.labelEn)
        put("labelRu", timeline.labelRu)
    }.toString()

    fun decodeTimeline(raw: String?): TenseTimeline? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            TenseTimeline(
                style = runCatching { TimelineStyle.valueOf(obj.optString("style")) }
                    .getOrDefault(TimelineStyle.POINT),
                startFraction = obj.optDouble("start", 0.4).toFloat(),
                endFraction = obj.optDouble("end", 0.6).toFloat(),
                labelEn = obj.optString("labelEn"),
                labelRu = obj.optString("labelRu"),
            )
        }.getOrNull()
    }

    fun encodeComparison(comparison: TenseComparison?): String? {
        if (comparison == null) return null
        return JSONObject().apply {
            put("introRu", comparison.introRu)
            put(
                "entries",
                JSONArray().apply {
                    comparison.entries.forEach { entry ->
                        put(
                            JSONObject()
                                .put("tenseEn", entry.tenseEn)
                                .put("tenseRu", entry.tenseRu)
                                .put("sentenceEn", entry.sentenceEn)
                                .put("sentenceRu", entry.sentenceRu)
                                .put("whyRu", entry.whyRu)
                                .put("timeMarkersRu", entry.timeMarkersRu)
                                .put("timeline", JSONObject(encodeTimeline(entry.timeline))),
                        )
                    }
                },
            )
        }.toString()
    }

    fun decodeComparison(raw: String?): TenseComparison? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val array = obj.optJSONArray("entries") ?: JSONArray()
            val entries = (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val timeline = decodeTimeline(item.optJSONObject("timeline")?.toString())
                    ?: return@mapNotNull null
                TenseComparisonEntry(
                    tenseEn = item.optString("tenseEn"),
                    tenseRu = item.optString("tenseRu"),
                    sentenceEn = item.optString("sentenceEn"),
                    sentenceRu = item.optString("sentenceRu"),
                    whyRu = item.optString("whyRu"),
                    timeMarkersRu = item.optString("timeMarkersRu"),
                    timeline = timeline,
                )
            }
            if (entries.isEmpty()) null else TenseComparison(
                introRu = obj.optString("introRu"),
                entries = entries,
            )
        }.getOrNull()
    }
}
