package com.example.data.network

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    // OkHttp Client configured with 60s timeouts as mandated by the Gemini skill guidelines
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    /**
     * Reusable REST API dynamic caller for Gemini 3.5 Flash
     */
    private suspend fun callGemini(prompt: String, fallback: () -> String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key matches placeholder or is empty. Using high-quality local generator.")
            return@withContext fallback()
        }

        try {
            // Build direct REST API request payload
            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                }
                put("contents", contentsArray)
                
                // Add system instructions for a warm, mystical, encouraging life visual therapist
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "Eres un coach de manifestación espiritual y vision board llamado 'My Life Vision'. Creas afirmaciones increíblemente poéticas, realistas pero elevadas, en español, enfocadas en la abundancia, la gratitud y la cocreación consciente.")
                        })
                    })
                })
            }

            val requestBody = requestJson.toString().toRequestBody(JSON_MEDIA_TYPE)
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "API call failed with response code: ${response.code}. Using fallback.")
                    return@withContext fallback()
                }

                val bodyString = response.body?.string() ?: return@withContext fallback()
                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val contentObj = candidates.getJSONObject(0).optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        var text = parts.getJSONObject(0).optString("text")
                        // Clean quotes and spaces
                        text = text.trim().removeSurrounding("\"").removeSurrounding("'")
                        if (text.isNotEmpty()) {
                            return@withContext text
                        }
                    }
                }
                fallback()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during callGemini: ${e.message}. Using fallback.", e)
            fallback()
        }
    }

    /**
     * Dedicated REST API dynamic caller for customizable profile alignment advice
     */
    suspend fun generateProfileAdvice(
        prompt: String,
        systemInstruction: String,
        fallback: () -> String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key matches placeholder or is empty. Using high-quality local generator.")
            return@withContext fallback()
        }

        try {
            // Build direct REST API request payload
            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                }
                put("contents", contentsArray)
                
                // Add custom user learned system Instruction
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemInstruction)
                        })
                    })
                })
            }

            val requestBody = requestJson.toString().toRequestBody(JSON_MEDIA_TYPE)
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "API call failed with response code: ${response.code}. Using fallback.")
                    return@withContext fallback()
                }

                val bodyString = response.body?.string() ?: return@withContext fallback()
                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val contentObj = candidates.getJSONObject(0).optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        var text = parts.getJSONObject(0).optString("text")
                        // Clean quotes and spaces
                        text = text.trim().removeSurrounding("\"").removeSurrounding("'")
                        if (text.isNotEmpty()) {
                            return@withContext text
                        }
                    }
                }
                fallback()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during generateProfileAdvice: ${e.message}. Using fallback.", e)
            fallback()
        }
    }

    /**
     * Generates a tailored manifestation affirmation
     */
    suspend fun generateAffirmationForGoal(
        title: String,
        description: String,
        category: String
    ): String {
        val prompt = "Escribe una afirmación de manifestación corta, poderosa e inspiradora en primera persona (máximo 12 palabras) en español basada en mi meta: Título: '$title', Descripción: '$description', Categoría: '$category'. Debe transmitir gratitud absoluta como si ya fuera una realidad en mi presente (ej: 'Agradezco y disfruto...'). Devuelve exclusivamente la frase sin introducciones ni comillas."
        return callGemini(prompt) {
            getLocalAffirmationFallback(category, title)
        }
    }

    /**
     * Generates an hourly manifestation check-in affirmation based on the goal and current hour
     */
    suspend fun generateHourlyAffirmation(
        title: String,
        description: String,
        category: String,
        hour: Int
    ): String {
        val timeContext = when (hour) {
            in 5..11 -> "la mañana (enfoque, energía radiante, gratitud por un nuevo día de acción)"
            in 12..17 -> "la tarde (persistencia, alineación con mis objetivos, abundancia fluyendo en mi trabajo)"
            in 18..22 -> "el atardecer/noche (paz interior, rendición consciente, agradecimiento por lo atraído)"
            else -> "la madrugada (sueño profundo, regeneración cósmica, reprogramación de mi subconsciente)"
        }
        val prompt = "Genera una afirmación positiva adaptada a esta hora ($hour:00, que corresponde a $timeContext) inspirada en mi meta de mi Vision Board de Pinterest: '$title' ($description). Hazla cortísima (máximo 10 palabras) en primera persona y en español. Devuelve únicamente la afirmación, sin saludos."
        return callGemini(prompt) {
            getLocalHourlyFallback(category, title, hour)
        }
    }

    // --- High-Quality Local Fallback Generators ---

    private fun getLocalAffirmationFallback(category: String, title: String): String {
        val cleanTitle = if (title.length > 30) "${title.take(30)}..." else title
        return when (category.lowercase()) {
            "salud", "bienestar", "cuerpo" -> "Siento el bienestar absoluto fluir por cada célula de mi ser, logrando: $cleanTitle."
            "riqueza", "finanzas", "dinero" -> "Atraigo la abundancia infinita, agradeciendo que mi meta '$cleanTitle' se manifieste en abundancia."
            "amor", "relaciones" -> "Me rodeo de amor incondicional y celebro con gratitud la manifestación de: $cleanTitle."
            "carrera", "trabajo", "estudio" -> "Abro las puertas del éxito y el crecimiento alineado, materializando ya '$cleanTitle'."
            "hogar", "viajes", "estilo de vida" -> "Agradezco el espacio sagrado y las vivencias de paz que me ofrece '$cleanTitle'."
            else -> "Soy un imán para mis sueños; recibo con gratitud absoluta la abundancia de '$cleanTitle' hoy."
        }
    }

    private fun getLocalHourlyFallback(category: String, title: String, hour: Int): String {
        val cleanTitle = if (title.length > 20) "${title.take(20)}..." else title
        return when (hour) {
            in 5..11 -> {
                // Morning - Activating energy
                when (category.lowercase()) {
                    "salud" -> "Comienzo el día con fuerza y gratitud para consolidar mi bienestar."
                    "riqueza" -> "Hoy despierto mi poder ilimitado de atraer prosperidad para '$cleanTitle'."
                    else -> "Hoy actúo con plena convicción de que mi meta '$cleanTitle' ya está en camino."
                }
            }
            in 12..17 -> {
                // Afternoon - Focus
                when (category.lowercase()) {
                    "riqueza", "carrera" -> "Cada una de mis decisiones laborales expande mi flujo de abundancia."
                    "salud" -> "Nutro mi cuerpo y mi mente en este momento, manteniendo mi enfoque en mi bienestar."
                    else -> "Mi enfoque es inquebrantable; sintonizo con la vibración de mi meta '$cleanTitle'."
                }
            }
            in 18..22 -> {
                // Evening - Peaceful release
                when (category.lowercase()) {
                    "amor", "relaciones" -> "Agradezco el amor compartido hoy y descanso en la paz de mi corazón."
                    else -> "Agradezco los avances de hoy; me permito soltar sabiendo que '$cleanTitle' es un hecho."
                }
            }
            else -> {
                // Night - Subconscious programming
                "Mi mente subconsciente se reprograma en paz con la visión divina de '$cleanTitle'."
            }
        }
    }

    /**
     * Pinterest board analyzer to generate beautiful matching Material Design 3 palettes.
     */
    suspend fun generatePinterestColors(boardQuery: String): Map<String, String> {
        val prompt = Companion.createPinterestPrompt(boardQuery)

        val jsonResponse = callGemini(prompt) {
            // Empty string triggers local beautiful keyword-based fallback picker
            ""
        }

        return try {
            // Clean up possible Markdown code-block indicators if generated
            val cleaned = jsonResponse.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val json = JSONObject(cleaned)
            val result = mutableMapOf<String, String>()
            val keys = listOf("background", "surface", "surfaceVariant", "gold", "lavender", "pink")
            for (key in keys) {
                var hexVal = json.getString(key).trim()
                if (!hexVal.startsWith("#")) {
                    hexVal = "#$hexVal"
                }
                result[key] = hexVal
            }
            result
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse Gemini dynamic colors: '${e.message}'. Falling back locally.", e)
            getPinterestColorsLocalFallback(boardQuery)
        }
    }

    private fun getPinterestColorsLocalFallback(query: String): Map<String, String> {
        val q = query.lowercase()
        return when {
            q.contains("sage") || q.contains("verde") || q.contains("plant") || q.contains("yoga") || q.contains("nature") || q.contains("salud") || q.contains("paz") -> {
                // Sacred Sage & Healing Mint Preset
                mapOf(
                    "background" to "#0D1410",
                    "surface" to "#16221B",
                    "surfaceVariant" to "#213328",
                    "gold" to "#C5E1A5",
                    "lavender" to "#A2D2FF",
                    "pink" to "#81C784"
                )
            }
            q.contains("peach") || q.contains("terracotta") || q.contains("boho") || q.contains("warm") || q.contains("sol") || q.contains("arena") -> {
                // Earthy Terracotta & Rose Aura Preset
                mapOf(
                    "background" to "#160C08",
                    "surface" to "#261611",
                    "surfaceVariant" to "#38211A",
                    "gold" to "#FFD1A9",
                    "lavender" to "#E0A899",
                    "pink" to "#D37B5C"
                )
            }
            q.contains("cyberpunk") || q.contains("neon") || q.contains("synth") || q.contains("futuro") || q.contains("gaming") -> {
                // Cosmic Electric Cyber Midnight Preset
                mapOf(
                    "background" to "#04010C",
                    "surface" to "#0F031E",
                    "surfaceVariant" to "#1C0A33",
                    "gold" to "#00F5FF",
                    "lavender" to "#DF00C6",
                    "pink" to "#FF0077"
                )
            }
            q.contains("amor") || q.contains("rose") || q.contains("pink") || q.contains("cozy") || q.contains("self") || q.contains("romance") -> {
                // Blushing Rose & Aura Quartz Preset
                mapOf(
                    "background" to "#190D14",
                    "surface" to "#2B1622",
                    "surfaceVariant" to "#3D2030",
                    "gold" to "#FFEBEF",
                    "lavender" to "#F1B4CE",
                    "pink" to "#E06698"
                )
            }
            q.contains("ocean") || q.contains("mar") || q.contains("blue") || q.contains("water") -> {
                // Abundancia de Agua y Sintonía Azul Celeste
                mapOf(
                    "background" to "#050B14",
                    "surface" to "#0F1A2B",
                    "surfaceVariant" to "#17273D",
                    "gold" to "#90E0EF",
                    "lavender" to "#00B4D8",
                    "pink" to "#CAF0F8"
                )
            }
            else -> {
                // Classical Old Money Default Tasteful Palette (Beige, Brown & Brass Gold)
                mapOf(
                    "background" to "#1A120B",
                    "surface" to "#3C2A21",
                    "surfaceVariant" to "#4F392B",
                    "gold" to "#D4AF37",
                    "lavender" to "#D4C3B3",
                    "pink" to "#D3A27F"
                )
            }
        }
    }

    private object Companion {
        fun createPinterestPrompt(boardQuery: String): String {
            return """
                Analiza el concepto, emociones y atmósfera de este tablero o estilo visual de Pinterest: '$boardQuery'.
                Basándote en esto, crea una paleta de colores cohesiva, sofisticada y de excelente contraste basada en la gama de beiges, cafés, maderas clásicas y el refinamiento "Old Money" de lujo silencioso.
                Si el usuario especifica colores o tonos diferentes (luz, oscuridad, cyberpunk, sage), adáptalo de forma armonizada e impecable.
                Genera exactamente 6 colores hexadecimales para la aplicación:
                - 'background': Fondo principal de la app (un tono místico café espresso ultra profundo o beige sofisticado de gran contraste, e.g., #1A120B).
                - 'surface': Superficie de tarjetas secundaria, armonizada y distinguida.
                - 'surfaceVariant': Tercera capa de superficie para bordes, chips o separadores.
                - 'gold': Color acento primario radiante (e.g., oro imperial clásico, latón pulido, oro de 18k #D4AF37).
                - 'lavender': Tono complementario secundario (e.g., cachemira suave, camel, lino beige #D4C3B3).
                - 'pink': Color vibrante de llamado a la acción (e.g., terracota toscana, arena champaña brillante #D3A27F).
                
                Devuelve únicamente un objeto JSON plano exactamente como este ejemplo (sin formato markdown y sin comillas o texto adicional):
                {"background":"#1A120B","surface":"#3C2A21","surfaceVariant":"#4F392B","gold":"#D4AF37","lavender":"#D4C3B3","pink":"#D3A27F"}
            """.trimIndent()
        }
    }
}
