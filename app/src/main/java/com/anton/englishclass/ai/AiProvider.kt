package com.anton.englishclass.ai

import com.anton.englishclass.data.PreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class AiMessage(val role: String, val content: String)

interface AiProvider {
    suspend fun chat(
        messages: List<AiMessage>,
        temperature: Double = 0.7,
        maxTokens: Int = 700,
    ): Result<String>

    suspend fun testConnection(): Result<String>

    suspend fun listModels(
        endpoint: String,
        apiKey: String,
        timeoutSeconds: Int,
    ): Result<List<AiModel>>
}

/**
 * Works with OpenAI, OpenRouter, LM Studio, Ollama, vLLM and other
 * OpenAI-compatible endpoints. No key is ever compiled into the app.
 */
@Singleton
class OpenAiCompatibleProvider @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) : AiProvider {

    override suspend fun chat(
        messages: List<AiMessage>,
        temperature: Double,
        maxTokens: Int,
    ): Result<String> = requestChat(
        messages = messages,
        temperature = temperature,
        maxTokens = maxTokens,
        requireEnabled = true,
    )

    private suspend fun requestChat(
        messages: List<AiMessage>,
        temperature: Double,
        maxTokens: Int,
        requireEnabled: Boolean,
    ): Result<String> = withContext(Dispatchers.IO) {
        val config = preferencesRepository.current()
        if (config.aiEndpoint.isBlank() || config.aiModel.isBlank() ||
            (requireEnabled && !config.aiEnabled)
        ) {
            return@withContext Result.failure(IllegalStateException("AI is not configured"))
        }
        val endpoint = buildChatUrl(config.aiEndpoint)
        val connection = runCatching {
            (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = config.aiTimeoutSeconds * 1000
                readTimeout = config.aiTimeoutSeconds * 1000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "EnglishClass/1.0")
                if (config.aiApiKey.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer ${config.aiApiKey}")
                }
            }
        }.getOrElse {
            return@withContext Result.failure(
                IllegalStateException("Некорректный адрес API. Проверьте endpoint."),
            )
        }

        try {
            val payload = JSONObject().apply {
                put("model", config.aiModel)
                put("temperature", temperature)
                put("max_tokens", maxTokens)
                put(
                    "messages",
                    JSONArray().apply {
                        messages.forEach { message ->
                            put(
                                JSONObject()
                                    .put("role", message.role)
                                    .put("content", message.content),
                            )
                        }
                    },
                )
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()

            if (code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException(friendlyError(code, body)),
                )
            }

            val content = runCatching {
                JSONObject(body)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()
            }.getOrNull()

            if (content.isNullOrBlank()) {
                Result.failure(
                    IllegalStateException("API вернул пустой ответ. Проверьте модель и endpoint."),
                )
            } else {
                Result.success(content)
            }
        } catch (error: Exception) {
            Result.failure(
                IllegalStateException(
                    "Не удалось подключиться к AI: ${error.message ?: "неизвестная ошибка"}. " +
                        "Для локальной модели проверьте, что сервер доступен с телефона.",
                ),
            )
        } finally {
            connection.disconnect()
        }
    }

    override suspend fun testConnection(): Result<String> = requestChat(
        messages = listOf(
            AiMessage(
                role = "system",
                content = "You are a connection test. Reply with the single word OK.",
            ),
            AiMessage(role = "user", content = "ping"),
        ),
        temperature = 0.0,
        maxTokens = 12,
        requireEnabled = false,
    )

    override suspend fun listModels(
        endpoint: String,
        apiKey: String,
        timeoutSeconds: Int,
    ): Result<List<AiModel>> = withContext(Dispatchers.IO) {
        if (endpoint.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("API endpoint is empty"))
        }
        val url = buildModelsUrl(endpoint)
        val connection = runCatching {
            (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                val timeout = timeoutSeconds.coerceIn(10, 180) * 1000
                connectTimeout = timeout
                readTimeout = timeout
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "EnglishClass/1.0")
                if (apiKey.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
                }
            }
        }.getOrElse {
            return@withContext Result.failure(
                IllegalStateException("Некорректный адрес API. Проверьте endpoint."),
            )
        }

        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException(friendlyError(code, body)),
                )
            }
            val models = AiModelParser.parse(body, endpoint)
            if (models.isEmpty()) {
                Result.failure(
                    IllegalStateException(
                        "Endpoint не вернул список моделей. Введите название модели вручную.",
                    ),
                )
            } else {
                Result.success(models)
            }
        } catch (error: Exception) {
            Result.failure(
                IllegalStateException(
                    "Не удалось загрузить модели: ${error.message ?: "неизвестная ошибка"}",
                ),
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun buildModelsUrl(rawEndpoint: String): String {
        val base = rawEndpoint.trim().trimEnd('/')
        return when {
            base.endsWith("/chat/completions") ->
                base.removeSuffix("/chat/completions") + "/models"
            base.endsWith("/models") -> base
            else -> "$base/models"
        }
    }

    private fun buildChatUrl(rawEndpoint: String): String {
        val base = rawEndpoint.trim().trimEnd('/')
        return if (base.endsWith("/chat/completions")) {
            base
        } else {
            "$base/chat/completions"
        }
    }

    private fun friendlyError(code: Int, body: String): String {
        val detail = body.take(240).replace(Regex("\\s+"), " ").trim()
        val explanation = when (code) {
            400 -> "Некорректный запрос. Проверьте название модели и параметры."
            401 -> "Неверный API-ключ. Проверьте ключ и его активацию."
            403 -> "Доступ запрещён. Проверьте права ключа, биллинг или доступность API в вашем регионе."
            404 -> "Endpoint или модель не найдены. Проверьте адрес и название модели."
            408 -> "Сервер не ответил вовремя. Увеличьте таймаут."
            429 -> "Слишком много запросов или закончилась квота. Проверьте баланс/лимиты аккаунта."
            in 500..599 -> "Ошибка на стороне AI-сервера. Попробуйте позже."
            else -> "AI-сервер вернул ошибку $code."
        }
        return if (detail.isBlank()) explanation else "$explanation\n$detail"
    }
}
