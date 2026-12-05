package com.anton.englishclass.util

import com.anton.englishclass.domain.CommonMistake
import com.anton.englishclass.domain.Example
import com.anton.englishclass.domain.ExpressionCard
import com.anton.englishclass.domain.StructurePoint
import org.json.JSONArray
import org.json.JSONObject

/**
 * Small JSON helpers for composite fields. Room stores collections as JSON so
 * the schema stays flat and queries remain fast. Parsing is defensive: corrupt
 * or older content must never crash a lesson screen.
 */
object JsonCodec {
    fun encodeExamples(items: List<Example>): String {
        val array = JSONArray()
        items.forEach {
            array.put(JSONObject().put("en", it.en).put("ru", it.ru).put("labelRu", it.labelRu ?: ""))
        }
        return array.toString()
    }

    fun decodeExamples(raw: String?): List<Example> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val en = obj.optString("en")
                if (en.isBlank()) null else Example(
                    en = en,
                    ru = obj.optString("ru"),
                    labelRu = obj.optString("labelRu").takeIf { it.isNotBlank() },
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeExpressionCards(items: List<ExpressionCard>): String {
        val array = JSONArray()
        items.forEach {
            array.put(JSONObject().put("en", it.en).put("ru", it.ru))
        }
        return array.toString()
    }

    fun decodeExpressionCards(raw: String?): List<ExpressionCard> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val en = obj.optString("en")
                if (en.isBlank()) null else ExpressionCard(en = en, ru = obj.optString("ru"))
            }
        }.getOrDefault(emptyList())
    }

    fun encodeStrings(items: List<String>): String = JSONArray(items).toString()

    fun decodeStrings(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                array.optString(index).takeIf { it.isNotBlank() }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeStructures(items: List<StructurePoint>): String {
        val array = JSONArray()
        items.forEach {
            array.put(JSONObject().put("form", it.form).put("example", it.example))
        }
        return array.toString()
    }

    fun decodeStructures(raw: String?): List<StructurePoint> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val form = obj.optString("form")
                if (form.isBlank()) null else StructurePoint(form, obj.optString("example"))
            }
        }.getOrDefault(emptyList())
    }

    fun encodeMistakes(items: List<CommonMistake>): String {
        val array = JSONArray()
        items.forEach {
            array.put(
                JSONObject()
                    .put("wrong", it.wrong)
                    .put("right", it.right)
                    .put("whyRu", it.whyRu),
            )
        }
        return array.toString()
    }

    fun decodeMistakes(raw: String?): List<CommonMistake> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val wrong = obj.optString("wrong")
                if (wrong.isBlank()) null else CommonMistake(
                    wrong = wrong,
                    right = obj.optString("right"),
                    whyRu = obj.optString("whyRu"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeStringMap(values: Map<String, String>): String {
        val json = JSONObject()
        values.forEach { (key, value) -> json.put(key, value) }
        return json.toString()
    }

    fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { key ->
                json.optString(key)
            }.filterValues { it.isNotBlank() }
        }.getOrDefault(emptyMap())
    }
}
