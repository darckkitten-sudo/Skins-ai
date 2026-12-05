package com.example.ai

import android.util.Log
import com.example.model.ClothingPattern
import com.example.model.ClothingTopType
import com.example.model.EyeStyleType
import com.example.model.FacialDetail
import com.example.model.HairStyleType
import com.example.model.ShoesStyle
import com.example.model.SkinModelType
import com.example.model.SkinSpecification
import com.example.model.SkinStyle
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

sealed interface AiAnalysisResult {
    data class Success(
        val spec: SkinSpecification,
        val rawJson: String,
        val modelUsed: String,
        val repaired: Boolean
    ) : AiAnalysisResult

    data class Error(
        val userMessageRu: String,
        val technicalMessage: String,
        val isRateLimit: Boolean = false
    ) : AiAnalysisResult
}

class GeminiAnalyzer {

    companion object {
        private const val TAG = "GeminiAnalyzer"
        // Verified supported Firebase AI Logic Gemini models
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }

    private val skinSchema: Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short Russian skin title, 2-4 words"),
            "model" to Schema.enumeration(
                values = listOf("classic", "slim"),
                description = "Minecraft arm geometry model"
            ),
            "outerLayer" to Schema.boolean(description = "Whether outer 3D overlay layer is enabled"),
            "palette" to Schema.array(
                items = Schema.string(description = "Hex color #RRGGBB"),
                description = "3 to 5 primary palette hex colors"
            ),
            "character" to Schema.obj(
                properties = mapOf(
                    "style" to Schema.enumeration(
                        values = SkinStyle.entries.map { it.id },
                        description = "Visual skin style"
                    ),
                    "genderPresentation" to Schema.enumeration(
                        values = listOf("neutral", "feminine", "masculine"),
                        description = "Character presentation"
                    ),
                    "skinTone" to Schema.string(description = "Hex skin tone color #RRGGBB"),
                    "facialDetail" to Schema.enumeration(
                        values = FacialDetail.entries.map { it.id },
                        description = "Optional facial feature: none, freckles, scar, mark"
                    ),
                    "hair" to Schema.obj(
                        properties = mapOf(
                            "color" to Schema.string(description = "Primary hair color #RRGGBB"),
                            "secondaryColor" to Schema.string(
                                description = "Optional secondary/split hair highlight #RRGGBB",
                                nullable = true
                            ),
                            "style" to Schema.enumeration(
                                values = HairStyleType.entries.map { it.id },
                                description = "Hair silhouette type"
                            ),
                            "details" to Schema.array(items = Schema.string())
                        ),
                        optionalProperties = listOf("secondaryColor", "details")
                    ),
                    "eyes" to Schema.obj(
                        properties = mapOf(
                            "color" to Schema.string(description = "Eye iris color #RRGGBB"),
                            "style" to Schema.string(description = "Eye rendering description"),
                            "eyeType" to Schema.enumeration(
                                values = EyeStyleType.entries.map { it.id },
                                description = "Pixel eye style"
                            )
                        )
                    ),
                    "clothing" to Schema.obj(
                        properties = mapOf(
                            "top" to Schema.string(description = "Top garment hex color #RRGGBB"),
                            "topType" to Schema.enumeration(
                                values = ClothingTopType.entries.map { it.id },
                                description = "Top garment type"
                            ),
                            "pattern" to Schema.enumeration(
                                values = ClothingPattern.entries.map { it.id },
                                description = "Garment surface pattern"
                            ),
                            "bottom" to Schema.string(description = "Pants/skirt hex color #RRGGBB"),
                            "accent" to Schema.string(description = "Accent/trim/neon color #RRGGBB"),
                            "shoes" to Schema.string(description = "Shoes hex color #RRGGBB"),
                            "shoesStyle" to Schema.enumeration(
                                values = ShoesStyle.entries.map { it.id },
                                description = "Footwear silhouette"
                            ),
                            "hasBelt" to Schema.boolean(),
                            "hasZipper" to Schema.boolean(),
                            "hasCollar" to Schema.boolean()
                        )
                    ),
                    "accessories" to Schema.array(
                        items = Schema.string(),
                        description = "Canonical tokens: crown, cat_ears, halo, wings, visor, headphones, hair_clip, scarf, horns, glasses, gloves, cape_clasp, backpack, bandana"
                    )
                ),
                optionalProperties = listOf("accessories", "facialDetail")
            )
        )
    )

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = skinSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(PromptBuilder.systemInstruction)
            }
        )

    private val primaryModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    suspend fun analyzeDescription(
        description: String,
        style: SkinStyle,
        modelType: SkinModelType,
        outerLayer: Boolean,
        preferredAccentHex: String? = null,
        variantSeed: Int = 0,
        onChunkProgress: (Int) -> Unit = {}
    ): AiAnalysisResult {
        val prompt = PromptBuilder.buildPrompt(
            description = description,
            style = style,
            modelType = modelType,
            outerLayer = outerLayer,
            preferredAccentHex = preferredAccentHex,
            variantSeed = variantSeed
        )

        return try {
            val (jsonText, modelUsed) = executeWithFailover(prompt, onChunkProgress)
            if (jsonText.isBlank()) {
                return AiAnalysisResult.Error(
                    userMessageRu = "Gemini вернул пустой ответ. Попробуйте уточнить описание или выберите локальный шаблон.",
                    technicalMessage = "Empty JSON response from $modelUsed"
                )
            }
            when (val validation = JsonValidator.parseAndValidate(
                rawJson = jsonText,
                fallbackStyle = style,
                fallbackModel = modelType,
                fallbackOuterLayer = outerLayer,
                rawDescription = description,
                variantSeed = variantSeed
            )) {
                is ValidationResult.Valid -> {
                    AiAnalysisResult.Success(
                        spec = validation.spec,
                        rawJson = JsonValidator.toJson(validation.spec),
                        modelUsed = modelUsed,
                        repaired = validation.repaired
                    )
                }
                is ValidationResult.Invalid -> {
                    AiAnalysisResult.Error(
                        userMessageRu = "Не удалось корректно разобрать структуру скина от ИИ. Повторите запрос или используйте локальный шаблон.",
                        technicalMessage = validation.reason
                    )
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini skin analysis timed out", e)
            AiAnalysisResult.Error(
                userMessageRu = "Превышено время ожидания ответа от Gemini. Проверьте сеть, повторите попытку или используйте локальный режим.",
                technicalMessage = e.localizedMessage ?: "Timeout"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "Gemini quota exceeded", e)
            AiAnalysisResult.Error(
                userMessageRu = "Достигнут лимит бесплатных запросов к Gemini. Подождите немного или используйте локальный шаблон.",
                technicalMessage = e.localizedMessage ?: "QuotaExceeded",
                isRateLimit = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Gemini skin analysis failed", e)
            val msg = e.localizedMessage.orEmpty()
            val isRate = "429" in msg || "quota" in msg.lowercase() || "rate" in msg.lowercase()
            val friendly = when {
                "app check" in msg.lowercase() || "403" in msg ->
                    "Ошибка проверки App Check (403). Убедитесь, что устройство подключено и конфигурация Firebase активна."
                isRate ->
                    "Слишком много запросов к ИИ. Подождите несколько секунд или переключитесь на локальный режим."
                "network" in msg.lowercase() || "unable to resolve host" in msg.lowercase() ->
                    "Нет подключения к интернету. Вы можете повторить попытку или сгенерировать скин локально."
                else ->
                    "Ошибка соединения с Gemini: ${msg.ifBlank { "неизвестный сбой" }}"
            }
            AiAnalysisResult.Error(
                userMessageRu = friendly,
                technicalMessage = msg,
                isRateLimit = isRate
            )
        }
    }

    private suspend fun executeWithFailover(
        prompt: String,
        onChunkProgress: (Int) -> Unit
    ): Pair<String, String> {
        try {
            val text = withTimeout(PRIMARY_TIMEOUT_MS) {
                collectStream(primaryModel, prompt, onChunkProgress)
            }
            return text to PRIMARY_MODEL
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient failure; falling back to $FALLBACK_MODEL", e)
        }

        val fallbackText = withTimeout(FALLBACK_TIMEOUT_MS) {
            collectStream(fallbackModel, prompt, onChunkProgress)
        }
        return fallbackText to FALLBACK_MODEL
    }

    private suspend fun collectStream(
        model: GenerativeModel,
        prompt: String,
        onChunkProgress: (Int) -> Unit
    ): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunkProgress(buffer.length)
            }
        }
        return buffer.toString()
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }
}
