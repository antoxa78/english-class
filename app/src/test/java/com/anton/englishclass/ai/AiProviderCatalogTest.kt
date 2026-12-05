package com.anton.englishclass.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiProviderCatalogTest {
    @Test
    fun allSupportedProvidersArePresent() {
        val types = AiProviderCatalog.presets.map { it.type }.toSet()
        assertEquals(
            setOf(
                AiProviderType.OPENAI,
                AiProviderType.OPENROUTER,
                AiProviderType.GEMINI,
                AiProviderType.GROQ,
                AiProviderType.OLLAMA,
                AiProviderType.LM_STUDIO,
                AiProviderType.CUSTOM,
            ),
            types,
        )
    }

    @Test
    fun detectsProviderFromEndpoint() {
        assertEquals(
            AiProviderType.OPENAI,
            AiProviderCatalog.detect("https://api.openai.com/v1"),
        )
        assertEquals(
            AiProviderType.OPENROUTER,
            AiProviderCatalog.detect("https://openrouter.ai/api/v1"),
        )
        assertEquals(
            AiProviderType.GEMINI,
            AiProviderCatalog.detect(
                "https://generativelanguage.googleapis.com/v1beta/openai/",
            ),
        )
        assertEquals(
            AiProviderType.GROQ,
            AiProviderCatalog.detect("https://api.groq.com/openai/v1"),
        )
        assertEquals(
            AiProviderType.OLLAMA,
            AiProviderCatalog.detect("http://10.0.2.2:11434/v1"),
        )
        assertEquals(
            AiProviderType.LM_STUDIO,
            AiProviderCatalog.detect("http://192.168.1.30:1234/v1"),
        )
        assertEquals(
            AiProviderType.CUSTOM,
            AiProviderCatalog.detect("https://example.com/v1"),
        )
    }

    @Test
    fun freeCapabilitiesAreExplicit() {
        val openRouter = AiProviderCatalog.byType(AiProviderType.OPENROUTER)
        val ollama = AiProviderCatalog.byType(AiProviderType.OLLAMA)
        val openAi = AiProviderCatalog.byType(AiProviderType.OPENAI)
        assertNotNull(openRouter)
        assertNotNull(ollama)
        assertNotNull(openAi)
        assertEquals(AiProviderCost.FREE_MODELS, openRouter!!.cost)
        assertEquals(AiProviderCost.FREE_LOCAL, ollama!!.cost)
        assertEquals(AiProviderCost.PAID, openAi!!.cost)
        assertFalse(openAi.requiresKey.not())
        assertFalse(ollama.requiresKey)
        assertTrue(AiProviderCatalog.isFreeCapable(AiProviderType.GEMINI))
        assertFalse(AiProviderCatalog.isFreeCapable(AiProviderType.OPENAI))
    }

    @Test
    fun openRouterDoesNotSetAnImplicitPaidModel() {
        assertEquals(
            "",
            AiProviderCatalog.byType(AiProviderType.OPENROUTER)?.defaultModel,
        )
    }
}
