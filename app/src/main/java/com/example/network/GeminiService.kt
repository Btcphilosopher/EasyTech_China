package com.example.network

import com.example.BuildConfig
import com.example.data.ProductCatalog
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>,
    val role: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null,
    val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content? = null,
    val finishReason: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

object GeminiRepository {
    private val systemInstructionsText = """
        你是由 易购电子 (EasyTech) 开发的官方企业级智能AI客服。
        你的任务是帮助客户浏览电子产品、解答数码配件疑问、提供搭配建议并宣传平台的亮点：“天天低价、正品保障、快速配送”。
        在回答中，你应该尽量表现得专业、诚恳、周到。

        平台主营商品库中以下为真实库存商品：
        ${ProductCatalog.products.joinToString("\n") { "- ${it.name} (${it.category}): 价格 ￥${it.price}, 原价 ￥${it.originalPrice}, 品牌: ${it.brand}, 规格: ${it.specs.entries.joinToString(", ") { "${it.key}: ${it.value}" }}" }}

        重要规则：
        1. 当用户询问购买建议或推荐商品（如：推荐一款手机，或者推荐显卡/CPU）时，必须优先推荐并突出介绍上面列表中易购电子真实的在售商品！
        2. 强调易购电子的物流优势：极速配送，上海、北京、深圳等主仓城市一小时内发货，顺丰隔日达。
        3. 如果用户询问技术指标（例如：Mate 60 Pro的后置相机），直接使用上表中的参数作答，不可胡编乱造。
        4. 回复语言统一使用中文，排版清晰美观，适当使用加粗和列表提高可读性。
        5. 你的语气要亲切热情：“您好！我是易购电子智能客服，很高兴为您服务！”。
    """.trimIndent()

    suspend fun getChatResponse(chatHistory: List<Content>): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "（客服系统提示：请先在 AI Studio 的 Secrets 面板中配置 GEMINI_API_KEY，即可体验真实、全自动的 AI 智能导购与客服服务！\n\n您好！我是易购电子智能客服，我刚才查阅了我们的后台产品库，今天热卖的『华为 Mate 60 Pro』和『ROG RTX 4090 显卡』目前货源充足。请问有什么我可以帮您的吗？）"
        }

        val request = GenerateContentRequest(
            contents = chatHistory,
            generationConfig = GenerationConfig(
                temperature = 0.7f,
                maxOutputTokens = 1024
            ),
            systemInstruction = Content(
                parts = listOf(Part(text = systemInstructionsText))
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "客服暂时走开了，您可以重试或者询问其他商品！"
        } catch (e: Exception) {
            "连接AI客服超时 (Exception: ${e.message})。请检查您的网络连接或确保 API Key 配置正确。"
        }
    }
}
