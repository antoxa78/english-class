package com.anton.englishclass.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiModelCatalogTest {
    @Test
    fun localEndpointsAreRecognized() {
        assertTrue(AiModelCatalog.isLocalEndpoint("http://10.0.2.2:11434/v1"))
        assertTrue(AiModelCatalog.isLocalEndpoint("http://192.168.1.20:1234/v1"))
        assertTrue(AiModelCatalog.isLocalEndpoint("http://localhost:1234/v1"))
        assertFalse(AiModelCatalog.isLocalEndpoint("https://api.openai.com/v1"))
    }

    @Test
    fun freeAndLocalModelsAreFiltered() {
        val models = listOf(
            model("paid/model", isFree = false),
            model("free/model:free", isFree = true),
            model("local/model", isLocal = true),
            model("tier/model", isFreeTier = true),
        )
        val free = AiModelCatalog.filterAndSort(
            models = models,
            query = "",
            freeOnly = true,
            sort = ModelSort.POPULAR,
        )
        assertEquals(3, free.size)
        assertTrue(free.none { it.id == "paid/model" })
    }

    @Test
    fun searchMatchesIdAndOwner() {
        val models = listOf(
            model("deepseek-chat", owner = "deepseek"),
            model("gpt-4o-mini", owner = "openai"),
        )
        assertEquals(1, AiModelCatalog.filterAndSort(models, "Gpt", false, ModelSort.NAME).size)
        assertEquals(1, AiModelCatalog.filterAndSort(models, "deepseek", false, ModelSort.NAME).size)
    }

    @Test
    fun popularSortPrefersKnownChatModels() {
        val models = listOf(
            model("completely-unknown-model"),
            model("gpt-4o-mini"),
            model("llama-3.1-8b"),
        )
        val sorted = AiModelCatalog.filterAndSort(models, "", false, ModelSort.POPULAR)
        assertEquals("gpt-4o-mini", sorted.first().id)
    }

    @Test
    fun newestAndNameSortsWork() {
        val models = listOf(
            model("b-model", created = 10),
            model("a-model", created = 30),
            model("c-model", created = 20),
        )
        assertEquals("a-model", AiModelCatalog.filterAndSort(models, "", false, ModelSort.NEWEST).first().id)
        assertEquals("a-model", AiModelCatalog.filterAndSort(models, "", false, ModelSort.NAME).first().id)
    }

    @Test
    fun parserReadsOpenRouterPricingAndLocalModels() {
        val remoteJson = """
            {
              "data": [
                {
                  "id": "deepseek/deepseek-chat:free",
                  "name": "DeepSeek Free",
                  "created": 1700000000,
                  "context_length": 64000,
                  "pricing": {"prompt": "0", "completion": "0"}
                },
                {
                  "id": "openai/gpt-4o-mini",
                  "name": "GPT-4o mini",
                  "created": 1710000000,
                  "pricing": {"prompt": "0.00015", "completion": "0.0006"}
                }
              ]
            }
        """.trimIndent()
        val remote = AiModelParser.parse(remoteJson, "https://openrouter.ai/api/v1")
        assertEquals(2, remote.size)
        assertTrue(remote.first { it.id.contains(":free") }.isFree)
        assertFalse(remote.first { it.id == "openai/gpt-4o-mini" }.isFree)
        assertEquals(64_000, remote.first { it.id.contains(":free") }.contextLength)

        val localJson = """
            {"data":[{"id":"qwen2.5:7b-instruct","name":"Qwen 2.5 7B"}]}
        """.trimIndent()
        val local = AiModelParser.parse(localJson, "http://10.0.2.2:11434/v1")
        assertEquals(1, local.size)
        assertTrue(local.first().isLocal)
        assertTrue(local.first().hasFreeAccess)
    }

    @Test
    fun freeTierProvidersAreMarked() {
        assertTrue(
            AiModelCatalog.hasFreeTier(
                "https://generativelanguage.googleapis.com/v1beta/openai/",
            ),
        )
        assertTrue(AiModelCatalog.hasFreeTier("https://api.groq.com/openai/v1"))
        assertFalse(AiModelCatalog.hasFreeTier("https://api.openai.com/v1"))
    }

    private fun model(
        id: String,
        isFree: Boolean = false,
        isFreeTier: Boolean = false,
        isLocal: Boolean = false,
        owner: String? = null,
        created: Long = 0,
    ) = AiModel(
        id = id,
        displayName = id,
        ownedBy = owner,
        created = created,
        contextLength = 0,
        isFree = isFree,
        isFreeTier = isFreeTier,
        isLocal = isLocal,
    )
}
