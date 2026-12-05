package com.anton.englishclass.ai

enum class AiProviderType {
    OPENAI,
    OPENROUTER,
    GEMINI,
    GROQ,
    OLLAMA,
    LM_STUDIO,
    CUSTOM,
}

enum class AiProviderCost {
    PAID,
    FREE_TIER,
    FREE_MODELS,
    FREE_LOCAL,
    CUSTOM,
}

data class AiProviderPreset(
    val type: AiProviderType,
    val displayName: String,
    val endpoint: String,
    val defaultModel: String,
    val requiresKey: Boolean,
    val cost: AiProviderCost,
    val noteKey: String,
)

object AiProviderCatalog {
    val presets: List<AiProviderPreset> = listOf(
        AiProviderPreset(
            type = AiProviderType.OPENAI,
            displayName = "OpenAI",
            endpoint = "https://api.openai.com/v1",
            defaultModel = "gpt-4o-mini",
            requiresKey = true,
            cost = AiProviderCost.PAID,
            noteKey = "openai",
        ),
        AiProviderPreset(
            type = AiProviderType.OPENROUTER,
            displayName = "OpenRouter",
            endpoint = "https://openrouter.ai/api/v1",
            defaultModel = "",
            requiresKey = true,
            cost = AiProviderCost.FREE_MODELS,
            noteKey = "openrouter",
        ),
        AiProviderPreset(
            type = AiProviderType.GEMINI,
            displayName = "Google Gemini",
            endpoint = "https://generativelanguage.googleapis.com/v1beta/openai/",
            defaultModel = "gemini-2.0-flash",
            requiresKey = true,
            cost = AiProviderCost.FREE_TIER,
            noteKey = "gemini",
        ),
        AiProviderPreset(
            type = AiProviderType.GROQ,
            displayName = "Groq",
            endpoint = "https://api.groq.com/openai/v1",
            defaultModel = "llama-3.3-70b-versatile",
            requiresKey = true,
            cost = AiProviderCost.FREE_TIER,
            noteKey = "groq",
        ),
        AiProviderPreset(
            type = AiProviderType.OLLAMA,
            displayName = "Ollama (local)",
            endpoint = "http://10.0.2.2:11434/v1",
            defaultModel = "qwen2.5:7b-instruct",
            requiresKey = false,
            cost = AiProviderCost.FREE_LOCAL,
            noteKey = "ollama",
        ),
        AiProviderPreset(
            type = AiProviderType.LM_STUDIO,
            displayName = "LM Studio (local)",
            endpoint = "http://10.0.2.2:1234/v1",
            defaultModel = "local-model",
            requiresKey = false,
            cost = AiProviderCost.FREE_LOCAL,
            noteKey = "lmstudio",
        ),
        AiProviderPreset(
            type = AiProviderType.CUSTOM,
            displayName = "Custom",
            endpoint = "",
            defaultModel = "",
            requiresKey = false,
            cost = AiProviderCost.CUSTOM,
            noteKey = "custom",
        ),
    )

    fun byType(type: AiProviderType): AiProviderPreset? =
        presets.firstOrNull { it.type == type }

    fun detect(endpoint: String): AiProviderType {
        val value = endpoint.lowercase()
        return when {
            value.isBlank() -> AiProviderType.CUSTOM
            value.contains("openrouter.ai") -> AiProviderType.OPENROUTER
            value.contains("generativelanguage.googleapis.com") -> AiProviderType.GEMINI
            value.contains("api.groq.com") -> AiProviderType.GROQ
            value.contains("11434") -> AiProviderType.OLLAMA
            value.contains("1234") && AiModelCatalog.isLocalEndpoint(endpoint) -> AiProviderType.LM_STUDIO
            value.contains("api.openai.com") -> AiProviderType.OPENAI
            AiModelCatalog.isLocalEndpoint(endpoint) -> AiProviderType.OLLAMA
            else -> AiProviderType.CUSTOM
        }
    }

    fun isFreeCapable(type: AiProviderType): Boolean {
        val preset = byType(type) ?: return false
        return preset.cost != AiProviderCost.PAID
    }
}
