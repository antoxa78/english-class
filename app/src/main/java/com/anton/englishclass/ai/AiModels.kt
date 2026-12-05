package com.anton.englishclass.ai

import org.json.JSONObject
import java.net.URI

enum class ModelSort { POPULAR, NEWEST, NAME }

data class AiModel(
    val id: String,
    val displayName: String,
    val ownedBy: String?,
    val created: Long,
    val contextLength: Int,
    val isFree: Boolean,
    val isFreeTier: Boolean,
    val isLocal: Boolean,
) {
    val hasFreeAccess: Boolean get() = isFree || isFreeTier || isLocal
    val popularityScore: Int get() = AiModelCatalog.popularityScore(id)
}

object AiModelCatalog {
    /**
     * This is an offline recommendation score, not live provider usage data.
     * The UI states this explicitly next to the sort options.
     */
    fun popularityScore(modelId: String): Int {
        val id = modelId.lowercase()
        var score = 0
        val known = listOf(
            "gpt-4o-mini" to 98,
            "gpt-4.1-mini" to 96,
            "gpt-4.1" to 92,
            "gpt-4o" to 90,
            "gemini-2.5-flash" to 95,
            "gemini-2.0-flash" to 92,
            "gemini-1.5-flash" to 82,
            "claude-3-5-haiku" to 90,
            "claude-3-7-sonnet" to 88,
            "claude-sonnet-4" to 94,
            "llama-3.3-70b" to 86,
            "llama-3.1-8b" to 82,
            "deepseek-chat" to 87,
            "deepseek-r1" to 85,
            "qwen2.5" to 84,
            "qwen3" to 86,
            "mistral-small" to 78,
            "mixtral" to 70,
        )
        known.forEach { (fragment, weight) ->
            if (id.contains(fragment)) score = maxOf(score, weight)
        }
        if (score == 0 && id.contains("llama")) score = 45
        if (score == 0 && id.contains("qwen")) score = 44
        if (score == 0 && id.contains("gemma")) score = 40
        if (id.endsWith(":free") || id.contains("free")) score -= 6
        return score
    }

    fun filterAndSort(
        models: List<AiModel>,
        query: String,
        freeOnly: Boolean,
        sort: ModelSort,
    ): List<AiModel> {
        val normalized = query.trim().lowercase()
        val filtered = models.filter { model ->
            (!freeOnly || model.hasFreeAccess) &&
                (normalized.isBlank() ||
                    model.id.lowercase().contains(normalized) ||
                    model.displayName.lowercase().contains(normalized) ||
                    model.ownedBy?.lowercase()?.contains(normalized) == true)
        }
        return when (sort) {
            ModelSort.POPULAR -> filtered.sortedWith(
                compareByDescending<AiModel> { it.popularityScore }
                    .thenBy { it.id.lowercase() },
            )
            ModelSort.NEWEST -> filtered.sortedWith(
                compareByDescending<AiModel> { it.created }
                    .thenBy { it.id.lowercase() },
            )
            ModelSort.NAME -> filtered.sortedBy { it.id.lowercase() }
        }
    }

    fun isLocalEndpoint(endpoint: String): Boolean {
        val host = runCatching { URI(endpoint.trim()).host }.getOrNull()?.lowercase() ?: return false
        return host == "localhost" ||
            host == "127.0.0.1" ||
            host == "10.0.2.2" ||
            host == "::1" ||
            host.startsWith("192.168.") ||
            host.startsWith("10.") ||
            Regex("^172\\.(1[6-9]|2[0-9]|3[01])\\.").containsMatchIn(host) ||
            host.endsWith(".local")
    }

    fun hasFreeTier(endpoint: String): Boolean {
        val host = runCatching { URI(endpoint.trim()).host }.getOrNull()?.lowercase() ?: return false
        return host.contains("generativelanguage.googleapis.com") ||
            host.contains("api.groq.com")
    }
}

/**
 * Defensive parser for OpenAI-compatible /models responses, including
 * OpenRouter's pricing metadata when it is present.
 */
object AiModelParser {
    fun parse(raw: String, endpoint: String): List<AiModel> {
        return runCatching {
            val root = JSONObject(raw)
            val array = root.optJSONArray("data") ?: root.optJSONArray("models") ?: return emptyList()
            val local = AiModelCatalog.isLocalEndpoint(endpoint)
            val freeTier = AiModelCatalog.hasFreeTier(endpoint)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val id = obj.optString("id").trim()
                if (id.isBlank()) return@mapNotNull null
                val pricing = obj.optJSONObject("pricing")
                val promptPrice = pricing?.optString("prompt")?.toDoubleOrNull()
                val completionPrice = pricing?.optString("completion")?.toDoubleOrNull()
                val zeroPrice = promptPrice != null && completionPrice != null &&
                    promptPrice <= 0.0 && completionPrice <= 0.0
                val freeById = id.lowercase().contains("free")
                val context = obj.optInt("context_length", 0)
                    .takeIf { it > 0 }
                    ?: obj.optJSONObject("top_provider")?.optInt("context_length", 0)
                    ?: 0
                AiModel(
                    id = id,
                    displayName = obj.optString("name").trim().ifBlank { id },
                    ownedBy = obj.optString("owned_by").trim().ifBlank { null },
                    created = obj.optLong("created", 0L),
                    contextLength = context,
                    isFree = freeById || zeroPrice,
                    isFreeTier = freeTier,
                    isLocal = local,
                )
            }.distinctBy { it.id }
        }.getOrDefault(emptyList())
    }
}
