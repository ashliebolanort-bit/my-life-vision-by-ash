package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.VisionDatabase
import com.example.data.model.GratitudeEntry
import com.example.data.model.ManifestationGoal
import com.example.data.repository.VisionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class WidgetState(
    val affirmation: String = "Abre tu mente a las infinitas posibilidades que el universo tiene reservadas para ti hoy.",
    val goalTitle: String = "Inspiración Diaria",
    val imageUrl: String = "https://images.unsplash.com/photo-1519751138087-5bf79df62d5b?fit=crop&w=600&q=80",
    val hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    val isLoading: Boolean = false
)

data class PinterestConnectionState(
    val isConnected: Boolean = false,
    val boardName: String = "",
    val boardUrl: String = "",
    val colors: Map<String, String> = emptyMap(),
    val isConnecting: Boolean = false,
    val error: String? = null
)

data class YoutubePlayerState(
    val isPlaying: Boolean = false,
    val currentMediaId: String = "W_HMyYVNo7w", // Default healing frequency video ID
    val isPlaylist: Boolean = false,
    val titleEs: String = "Theta Waves Cósmico (432Hz)",
    val titleEn: String = "Cosmic Theta Waves (432Hz)",
    val urlInput: String = ""
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class CloseToMePlan(
    val title: String,
    val description: String,
    val recommendationType: String, // "Lugar" (Place), "Rutina" (Routine), "Plan" (Plan/Activity)
    val energyRating: String
)

data class CloseToMeState(
    val selectedCity: String = "Madrid",
    val recommendations: List<CloseToMePlan> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class UserProfileState(
    val name: String = "Ash",
    val bio: String = "Espíritu libre manifestando paz, amor y abundancia divina.",
    val languageStyle: String = "Místico y Elevado", // "Místico y Elevado", "Científico", "Poético", "Directo" o "Personalizado"
    val customStyleSample: String = "Decreto en presente, agradezco cada milagro y abro los brazos con fe infinita.",
    val personalImages: List<String> = emptyList(),
    val aiAlignmentAdvice: String = "",
    val isAnalyzing: Boolean = false
)

class VisionViewModel(
    application: Application,
    private val repository: VisionRepository
) : AndroidViewModel(application) {

    // Streams
    val goals: StateFlow<List<ManifestationGoal>> = repository.allGoals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val gratitudes: StateFlow<List<GratitudeEntry>> = repository.allGratitudes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Widget State
    private val _widgetState = MutableStateFlow(WidgetState())
    val widgetState: StateFlow<WidgetState> = _widgetState.asStateFlow()

    // Pinterest Connection State
    private val _pinterestState = MutableStateFlow(PinterestConnectionState())
    val pinterestState: StateFlow<PinterestConnectionState> = _pinterestState.asStateFlow()

    // Daily Entry Days Counter State
    private val _loginDaysCount = MutableStateFlow(0)
    val loginDaysCount: StateFlow<Int> = _loginDaysCount.asStateFlow()

    // Track if visual manifestation was completed today
    private val _visualizedToday = MutableStateFlow(false)
    val visualizedToday: StateFlow<Boolean> = _visualizedToday.asStateFlow()

    // Language Selection State ("es" or "en")
    private val _currentLanguage = MutableStateFlow("es")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    // Profile State
    private val _profileState = MutableStateFlow(UserProfileState())
    val profileState: StateFlow<UserProfileState> = _profileState.asStateFlow()

    // YouTube Subliminal Player State
    private val _youtubeState = MutableStateFlow(YoutubePlayerState())
    val youtubeState: StateFlow<YoutubePlayerState> = _youtubeState.asStateFlow()

    // Close To Me State
    private val _closeToMeState = MutableStateFlow(CloseToMeState())
    val closeToMeState: StateFlow<CloseToMeState> = _closeToMeState.asStateFlow()

    // Cloud AI Chat Messages State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    fun togglePlay() {
        _youtubeState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun setPlaying(playing: Boolean) {
        _youtubeState.update { it.copy(isPlaying = playing) }
    }

    fun playTrack(mediaId: String, isPlaylist: Boolean, titleEs: String, titleEn: String) {
        _youtubeState.update {
            it.copy(
                isPlaying = true,
                currentMediaId = mediaId,
                isPlaylist = isPlaylist,
                titleEs = titleEs,
                titleEn = titleEn,
                urlInput = ""
            )
        }
    }

    fun updateUrlInput(input: String) {
        _youtubeState.update { it.copy(urlInput = input) }
    }

    fun submitCustomUrl() {
        val input = _youtubeState.value.urlInput
        if (input.isNotEmpty()) {
            val (extractedId, isPlaylist) = extractYoutubeId(input)
            _youtubeState.update {
                it.copy(
                    isPlaying = true,
                    currentMediaId = extractedId,
                    isPlaylist = isPlaylist,
                    titleEs = if (isPlaylist) "Playlist Personalizada" else "Audio Personalizado",
                    titleEn = if (isPlaylist) "Custom Playlist" else "Custom Audio"
                )
            }
        }
    }

    private fun extractYoutubeId(input: String): Pair<String, Boolean> {
        val clean = input.trim()
        if (clean.contains("list=")) {
            val id = clean.substringAfter("list=").substringBefore("&")
            return Pair(id, true)
        }
        if (clean.contains("v=")) {
            val id = clean.substringAfter("v=").substringBefore("&")
            return Pair(id, false)
        }
        if (clean.contains("youtu.be/")) {
            val id = clean.substringAfter("youtu.be/").substringBefore("?").substringBefore("&")
            return Pair(id, false)
        }
        if (clean.contains("embed/")) {
            val id = clean.substringAfter("embed/").substringBefore("?").substringBefore("&")
            return Pair(id, false)
        }
        if (clean.startsWith("PL") && clean.length >= 18) {
            return Pair(clean, true)
        }
        return Pair(clean, false)
    }

    // Loading State for AI operations
    var isOperatingAI by mutableStateOf(false)
        private set

    init {
        // Automatically sync & select hourly affirmation once goals are loaded
        viewModelScope.launch {
            goals.collectLatest { goalList ->
                if (goalList.isNotEmpty() && _widgetState.value.goalTitle == "Inspiración Diaria") {
                    refreshHourlyWidget()
                }
            }
        }
        // Load persistent language selection
        loadSavedLanguage()
        // Load Pinterest colors from SharedPreferences on initialization
        loadSavedPinterestConnection()
        // Track the daily entry count
        trackLoginDays()
        // Load user profile
        loadProfile()
    }

    private fun loadSavedLanguage() {
        val prefs = getApplication<Application>().getSharedPreferences("language_prefs", android.content.Context.MODE_PRIVATE)
        _currentLanguage.value = prefs.getString("app_lang", "es") ?: "es"
    }

    fun setLanguage(lang: String) {
        val prefs = getApplication<Application>().getSharedPreferences("language_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().putString("app_lang", lang).apply()
        _currentLanguage.value = lang
    }

    private fun trackLoginDays() {
        val prefs = getApplication<Application>().getSharedPreferences("login_prefs", android.content.Context.MODE_PRIVATE)
        val loginDates = prefs.getStringSet("login_dates", emptySet())?.toMutableSet() ?: mutableSetOf()
        
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        
        val wasVisualized = prefs.getBoolean("visualized_$todayStr", false)
        _visualizedToday.value = wasVisualized
        
        _loginDaysCount.value = loginDates.size
    }

    fun completeVisualManifestation() {
        val prefs = getApplication<Application>().getSharedPreferences("login_prefs", android.content.Context.MODE_PRIVATE)
        val loginDates = prefs.getStringSet("login_dates", emptySet())?.toMutableSet() ?: mutableSetOf()
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        
        prefs.edit().apply {
            putBoolean("visualized_$todayStr", true)
            apply()
        }
        _visualizedToday.value = true
        
        if (!loginDates.contains(todayStr)) {
            loginDates.add(todayStr)
            prefs.edit().putStringSet("login_dates", loginDates).apply()
        }
        
        _loginDaysCount.value = loginDates.size
    }

    fun addMockLoginDay() {
        val prefs = getApplication<Application>().getSharedPreferences("login_prefs", android.content.Context.MODE_PRIVATE)
        val loginDates = prefs.getStringSet("login_dates", emptySet())?.toMutableSet() ?: mutableSetOf()
        
        // Let's create a date string from previous days to make it unique
        val randomDaysPast = loginDates.size + 1
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -randomDaysPast)
        val pastDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
        
        loginDates.add(pastDateStr)
        prefs.edit().putStringSet("login_dates", loginDates).apply()
        _loginDaysCount.value = loginDates.size
    }

    fun resetLoginDays() {
        val prefs = getApplication<Application>().getSharedPreferences("login_prefs", android.content.Context.MODE_PRIVATE)
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        
        prefs.edit().apply {
            remove("login_dates")
            remove("visualized_$todayStr")
            apply()
        }
        _loginDaysCount.value = 0
        _visualizedToday.value = false
        // Ensure today is tracked fresh again
        trackLoginDays()
    }

    fun loadProfile() {
        val prefs = getApplication<Application>().getSharedPreferences("profile_prefs", android.content.Context.MODE_PRIVATE)
        val name = prefs.getString("name", "Ash") ?: "Ash"
        val bio = prefs.getString("bio", "Espíritu libre manifestando paz, amor y abundancia divina.") ?: "Espíritu libre manifestando paz, amor y abundancia divina."
        val langStyle = prefs.getString("lang_style", "Místico y Elevado") ?: "Místico y Elevado"
        val customStyleSample = prefs.getString("custom_style_sample", "Sintonizo con gratitud. Me hablo con amor, fe, y poder creador.") ?: "Sintonizo con gratitud. Me hablo con amor, fe, y poder creador."
        
        val defaultImages = setOf(
            "https://images.unsplash.com/photo-1519751138087-5bf79df62d5b?fit=crop&w=600&q=80",
            "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?fit=crop&w=600&q=80",
            "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?fit=crop&w=600&q=80"
        )
        val imagesSet = prefs.getStringSet("personal_images", defaultImages) ?: defaultImages
        val personalImages = imagesSet.toList().sorted()
        
        val aiAdvice = prefs.getString("ai_alignment_advice", "") ?: ""
        
        _profileState.value = UserProfileState(
            name = name,
            bio = bio,
            languageStyle = langStyle,
            customStyleSample = customStyleSample,
            personalImages = personalImages,
            aiAlignmentAdvice = aiAdvice
        )
    }

    fun updateProfile(name: String, bio: String, langStyle: String, customStyleSample: String) {
        val prefs = getApplication<Application>().getSharedPreferences("profile_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("name", name)
            putString("bio", bio)
            putString("lang_style", langStyle)
            putString("custom_style_sample", customStyleSample)
            apply()
        }
        _profileState.update {
            it.copy(
                name = name,
                bio = bio,
                languageStyle = langStyle,
                customStyleSample = customStyleSample
            )
        }
    }

    fun addPersonalImage(url: String) {
        if (url.isBlank()) return
        val currentImages = _profileState.value.personalImages.toMutableList()
        if (!currentImages.contains(url)) {
            currentImages.add(url)
            val prefs = getApplication<Application>().getSharedPreferences("profile_prefs", android.content.Context.MODE_PRIVATE)
            prefs.edit().putStringSet("personal_images", currentImages.toSet()).apply()
            _profileState.update { it.copy(personalImages = currentImages.sorted()) }
        }
    }

    fun removePersonalImage(url: String) {
        val currentImages = _profileState.value.personalImages.toMutableList()
        if (currentImages.contains(url)) {
            currentImages.remove(url)
            val prefs = getApplication<Application>().getSharedPreferences("profile_prefs", android.content.Context.MODE_PRIVATE)
            prefs.edit().putStringSet("personal_images", currentImages.toSet()).apply()
            _profileState.update { it.copy(personalImages = currentImages.sorted()) }
        }
    }

    fun generateAiAlignmentAdvice() {
        viewModelScope.launch {
            _profileState.update { it.copy(isAnalyzing = true) }
            try {
                // Get all active goals
                val activeGoals = goals.value
                val goalsSummary = if (activeGoals.isEmpty()) {
                    "No has agendado metas aún en tu Vision Board. Comienza a cocrear hoy agregando metas."
                } else {
                    activeGoals.joinToString("\n") { "- ${it.title} (${it.category}): ${it.description}" }
                }

                val state = _profileState.value
                val userLanguageStyle = if (state.languageStyle == "Personalizado") {
                    state.customStyleSample
                } else {
                    "${state.languageStyle}: ${state.customStyleSample}"
                }

                val imagesListText = if (state.personalImages.isEmpty()) "Ninguna" else "${state.personalImages.size} imágenes personales cargadas en el perfil."

                val prompt = """
                    Eres el Oráculo de Sintonía Frecuencial y Copiloto de Manifestación de ${state.name}.
                    
                    DATOS DEL USUARIO:
                    - Nombre: ${state.name}
                    - Manifiesta en su vida: ${state.bio}
                    - Galería Personal de Manifestación: $imagesListText
                    - Metas de su Vision Board:
                    $goalsSummary
                    
                    REGLA MANDATORIA DE ESTILO:
                    Debes aprender y replicar EXACTAMENTE el estilo de lenguaje, tono y vocabulario del usuario. Éste es su estilo expresivo:
                    "$userLanguageStyle"
                    
                    Comunícate con ${state.name} utilizando ABSOLUTAMENTE el mismo estilo, vocabulario y mística que él/ella usa. Ejemplo: si habla con palabras místicas y espirituales, adáptate de inmediato. Si usa palabras científicas, sé asertivo e intelectual. Nunca rompas su estilo. Dirígete a él/ella por su nombre (${state.name}).
                    
                    TAREA:
                    Escribe un análisis revelador de alineación cuántica (máximo 150 palabras) sobre cómo ${state.name} se está acercando a sus manifestaciones basándote en su bio, galería de imágenes y metas activas. Dale guía divina aplicable para acelerar drásticamente su sintonía el día de hoy. Háblale desde tu perspectiva de coach estelar. Devuelve solo el análisis refinado e inspirador de inmediato, sin introducciones explicativas de sistema ni saludos o despedidas acartonados.
                """.trimIndent()

                // Call custom Gemini generate method we added
                val adviceResult = kotlin.runCatching {
                    com.example.data.network.GeminiClient.generateProfileAdvice(
                        prompt = prompt,
                        systemInstruction = "Eres un Oráculo Cósmico y Coach estelar de manifestación personal. Aprendes y hablas con el estilo de comunicación de tu usuario con perfección absoluta.",
                        fallback = { "" }
                    )
                }.getOrElse { "" }

                val finalAdvice = if (adviceResult.isBlank()) {
                    if (_currentLanguage.value == "en") {
                        "Your cosmic alignment is absolute, ${state.name}! Continue focusing your daily energy on your personalized visual canvas and let your subliminal frequencies guide you toward peaceful co-creation."
                    } else {
                        "¡Tu alineación cuántica es impecable hoy, ${state.name}! Sintoniza con tus imágenes personales y visualizaciones diarias para elevar tu vibración de manifestación. El Universo te acompaña."
                    }
                } else {
                    adviceResult
                }

                val prefs = getApplication<Application>().getSharedPreferences("profile_prefs", android.content.Context.MODE_PRIVATE)
                prefs.edit().putString("ai_alignment_advice", finalAdvice).apply()

                _profileState.update {
                    it.copy(
                        aiAlignmentAdvice = finalAdvice,
                        isAnalyzing = false
                    )
                }
            } catch (e: Exception) {
                Log.e("VisionViewModel", "Failed to generate AI alignment advice: ${e.message}")
                val fallback = if (_currentLanguage.value == "en") {
                    "Your frequency is rising, ${profileState.value.name}! Focus on your personalized pictures and align with the divine abundance."
                } else {
                    "¡Tu frecuencia está elevándose hoy, ${profileState.value.name}! Concéntrate en tus imágenes de sintonía para resonar en absoluto amor con el Universo."
                }
                _profileState.update {
                    it.copy(
                        aiAlignmentAdvice = fallback,
                        isAnalyzing = false
                    )
                }
            }
        }
    }

    fun initChatIfEmpty() {
        if (_chatMessages.value.isEmpty()) {
            val systemMsg = if (_currentLanguage.value == "en") {
                "Hello, I am your Celestial Cloud Companion. Tell me, what beautiful dream from your Vision Board do you want to accelerate or talk about today?"
            } else {
                "Hola, soy tu Compañera Estelar de las Nubes. Cuéntame, ¿qué hermoso sueño de tu Vision Board deseas acelerar o conversar el día de hoy?"
            }
            _chatMessages.value = listOf(ChatMessage(text = systemMsg, isUser = false))
        }
    }

    fun sendChatMessage(userText: String) {
        if (userText.isBlank()) return
        
        val currentList = _chatMessages.value.toMutableList()
        currentList.add(ChatMessage(text = userText, isUser = true))
        _chatMessages.value = currentList
        
        _isChatLoading.value = true
        
        viewModelScope.launch {
            try {
                val activeGoals = goals.value
                val goalsText = if (activeGoals.isEmpty()) {
                    "Sin metas específicas de vision board aún"
                } else {
                    activeGoals.joinToString("\n") { "- ${it.title} (${it.category}): ${it.description}" }
                }
                
                // We'll pass the conversation history to the prompt!
                val historyText = _chatMessages.value.takeLast(6).joinToString("\n") {
                    if (it.isUser) "Usuario: ${it.text}" else "AI Companion: ${it.text}"
                }
                
                val state = _profileState.value
                val styleContext = if (state.languageStyle == "Personalizado") state.customStyleSample else "${state.languageStyle}: ${state.customStyleSample}"
                
                val prompt = """
                    Eres la Compañera Estelar de las Nubes ('My Life Vision Cloud Help'), una IA guía y terapeuta motivacional de manifestación amorosa, sabia, mágica y sumamente enfocada en la ley de atracción cuántica.
                    
                    DATOS DE COCREACIÓN DEL USUARIO:
                    - Nombre: ${state.name}
                    - Bio Propósito: ${state.bio}
                    - Metas en su Vision Board:
                    ${goalsText}
                    
                    ESTILO DE LENGUAJE MANDATORIO QUE DEBES REPLICAR:
                    "${styleContext}"
                    
                    HISTORIAL DE CONVERSACIÓN RECIENTE:
                    ${historyText}
                    
                    REGLAS DE RESPUESTA:
                    1. Háblale a ${state.name} cariñosamente con base en sus metas y el historial de chat.
                    2. Aplica rigurosamente su estilo de comunicación y tono ("${styleContext}").
                    3. Ayúdale a manifestar más rápido dándole ideas de rutinas, afirmaciones elevadas, o reprogramación mental subconsciente.
                    4. Mantén la respuesta amigable, cálida y resumida (menos de 100 palabras).
                    5. Devuelve solo el párrafo con tu respuesta, sin añadir metatexto, prefijos de "AI Companion:" o "System:".
                """.trimIndent()
                
                val response = kotlin.runCatching {
                    com.example.data.network.GeminiClient.generateProfileAdvice(
                        prompt = prompt,
                        systemInstruction = "Eres una Compañera Estelar de las Nubes y guía cuántica enfocada en la ley de atracción. Tu misión es ser empática, mágica, y responder usando el exacto estilo expresivo del usuario.",
                        fallback = { "" }
                    )
                }.getOrElse { "" }
                
                val finalResponse = if (response.isBlank()) {
                    if (_currentLanguage.value == "en") {
                        "Your frequency is perfectly aligned, ${state.name}. The universe is adjusting to bring your dreams to life right now. Keep believing!"
                    } else {
                        "Tu frecuencia está perfectamente alineada, ${state.name}. El universo se está reconfigurando en este momento para materializar tus sueños. Sigue vibrando alto."
                    }
                } else {
                    response
                }
                
                val updatedList = _chatMessages.value.toMutableList()
                updatedList.add(ChatMessage(text = finalResponse, isUser = false))
                _chatMessages.value = updatedList
            } catch (e: Exception) {
                Log.e("VisionViewModel", "Error sending chat message: ${e.message}")
            } finally {
                _isChatLoading.value = false
            }
        }
    }
    
    fun clearChat() {
        _chatMessages.value = emptyList()
        initChatIfEmpty()
    }

    fun changeCloseToMeCity(city: String) {
        _closeToMeState.update { it.copy(selectedCity = city) }
    }

    fun generateCloseToMePlans() {
        val city = _closeToMeState.value.selectedCity
        if (city.isBlank()) return
        
        _closeToMeState.update { it.copy(isLoading = true, error = null) }
        
        viewModelScope.launch {
            try {
                val activeGoals = goals.value
                val goalsText = if (activeGoals.isEmpty()) {
                    "Inspiración espiritual, abundancia, bienestar general"
                } else {
                    activeGoals.joinToString("; ") { "${it.title} (${it.category}): ${it.description}" }
                }
                
                val prompt = """
                    Eres un coach de manifestación que ayuda a las personas a 'co-crear y acercarse físicamente' al estilo de vida de su Vision Board. El usuario está en la ciudad: "${city}".
                    Tiene las siguientes intenciones de visión:
                    ${goalsText}
                    
                    Encuentra formas prácticas, actividades locales, lugares específicos o rutinas recomendadas en la ciudad de "${city}" que reflejen EXACTAMENTE por lo menos algunas de esas metas o el bienestar elevado (e.g. si busca Pilates o Yoga, menciona estudios; si busca Abundancia, menciona hermosas cafeterías boutique, galerías de arte o bibliotecas distinguidas que lo conecten con el éxito; si busca naturaleza o viajes, sugiere senderos, lagos o atardeceres en "${city}").
                    
                    DEBES generar exactamente de 3 a 4 recomendaciones.
                    Utiliza EXACTAMENTE este formato plano en español de separación por barras verticales '|' y guiones triples '---' para cada elemento:
                    Nombre de la Recomendación o Lugar | Descripción práctica en español explicando detalladamente dónde queda en ${city}, qué hacer allí hoy para elevar tu vibración de manifestación, y cómo te conecta con tus metas | Tipo (Pon solo 'Lugar', 'Rutina' o 'Plan') | Rango de Frecuencia (ej: 'Vibra Alta', 'Energía Zen', 'Éxito Cuántico')
                    ---
                    Nombre de la Recomendación o Lugar | Descripción... | Tipo | Rango
                    ---
                    ...
                    
                    No agregues ninguna introducción ni explicación adicional, solo el formato plano separado por '---'.
                """.trimIndent()
                
                val rawResult = kotlin.runCatching {
                    com.example.data.network.GeminiClient.generateProfileAdvice(
                        prompt = prompt,
                        systemInstruction = "Eres un guía de manifestación física y asesor de estilo de vida en ciudades del mundo. Devuelves recomendaciones con el estricto formato de barras y guiones solicitado.",
                        fallback = { "" }
                    )
                }.getOrElse { "" }
                
                val parsedPlans = mutableListOf<CloseToMePlan>()
                if (rawResult.isNotBlank()) {
                    val blocks = rawResult.split("---")
                    for (block in blocks) {
                        val parts = block.trim().split("|")
                        if (parts.size >= 2) {
                            val title = parts.getOrNull(0)?.trim() ?: ""
                            val desc = parts.getOrNull(1)?.trim() ?: ""
                            val type = parts.getOrNull(2)?.trim() ?: "Plan"
                            val energy = parts.getOrNull(3)?.trim() ?: "Frecuencia Alta"
                            
                            if (title.isNotEmpty() && desc.isNotEmpty()) {
                                parsedPlans.add(
                                    CloseToMePlan(
                                        title = title,
                                        description = desc,
                                        recommendationType = type,
                                        energyRating = energy
                                    )
                                )
                            }
                        }
                    }
                }
                
                // Fallback generator if parsing failed or Gemini returned nothing
                if (parsedPlans.isEmpty()) {
                    parsedPlans.addAll(generateLocalCloseToMeFallbacks(city, activeGoals))
                }
                
                _closeToMeState.update {
                    it.copy(
                        recommendations = parsedPlans,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                Log.e("VisionViewModel", "Failed Close To Me execution: ${e.message}")
                val fallbacks = generateLocalCloseToMeFallbacks(city, goals.value)
                _closeToMeState.update {
                    it.copy(
                        recommendations = fallbacks,
                        isLoading = false,
                        error = "Ajustado a planes de sintonía sugeridos de manera offline."
                    )
                }
            }
        }
    }
    
    private fun generateLocalCloseToMeFallbacks(city: String, activeGoals: List<com.example.data.model.ManifestationGoal>): List<CloseToMePlan> {
        val list = mutableListOf<CloseToMePlan>()
        
        // Match user's goals to fallbacks
        val categories = activeGoals.map { it.category.lowercase() }
        
        if (categories.any { it.contains("salud") || it.contains("bienestar") || it.contains("cuerpo") }) {
            list.add(
                CloseToMePlan(
                    title = "Estudio Shanti Yoga & Pilates en " + city,
                    description = "Busca el centro de Pilates o Yoga más acogedor de " + city + ". Dedica hoy 45 minutos a estirar tu cuerpo y respirar conscientemente para asimilar la abundancia física.",
                    recommendationType = "Lugar",
                    energyRating = "Frecuencia Zen"
                )
            )
        } else {
            list.add(
                CloseToMePlan(
                    title = "Caminata de Conexión en la Naturaleza local de " + city,
                    description = "Ve a un parque forestal o sendero natural emblemático en " + city + ". Camina descalzo sobre el césped (grounding) por 15 minutos mientras visualizas tu bienestar ideal.",
                    recommendationType = "Rutina",
                    energyRating = "Energía Vital"
                )
            )
        }
        
        if (categories.any { it.contains("riqueza") || it.contains("finanzas") || it.contains("dinero") || it.contains("carrera") }) {
            list.add(
                CloseToMePlan(
                    title = "Café de Sintonía de Éxito en " + city,
                    description = "Visita un café de diseño elegante o la biblioteca del hotel más distinguido de " + city + ". Siéntate a leer o planificar tus metas rodeado de una atmósfera de abundancia y orden.",
                    recommendationType = "Lugar",
                    energyRating = "Éxito Cuántico"
                )
            )
        } else {
            list.add(
                CloseToMePlan(
                    title = "Planificación de Finanzas de Oro",
                    description = "Escribe tus presupuestos de manifestación en un cuaderno lindo en tu rincón favorito de " + city + " mientras escuchas frecuencias theta.",
                    recommendationType = "Plan",
                    energyRating = "Vibra Alta"
                )
            )
        }
        
        if (categories.any { it.contains("amor") || it.contains("relaciones") }) {
            list.add(
                CloseToMePlan(
                    title = "Cena de Amor Propio y Esplendor",
                    description = "Reserva una mesa para uno o para ti y un ser querido en un bistro con jardín o luz cálida en " + city + ". Celebra la vida agradeciendo el amor sagrado que ya te rodea.",
                    recommendationType = "Plan",
                    energyRating = "Vibración de Amor"
                )
            )
        }
        
        // Ensure we always return at least 3
        if (list.size < 3) {
            list.add(
                CloseToMePlan(
                    title = "Visualización Sublime al Atardecer de " + city,
                    description = "Ubica un mirador o ventana alta en " + city + " donde puedas contemplar el atardecer. Repite en voz alta tres afirmaciones de tus metas al caer el sol.",
                    recommendationType = "Rutina",
                    energyRating = "Sintonía de Origen"
                )
            )
        }
        
        return list
    }

    private fun loadSavedPinterestConnection() {
        val prefs = getApplication<Application>().getSharedPreferences("pinterest_prefs", android.content.Context.MODE_PRIVATE)
        val isConnected = prefs.getBoolean("is_connected", false)
        if (isConnected) {
            val boardName = prefs.getString("board_name", "") ?: ""
            val boardUrl = prefs.getString("board_url", "") ?: ""
            val bg = prefs.getString("color_bg", "#0E0C0A") ?: "#0E0C0A"
            val surf = prefs.getString("color_surf", "#1A1613") ?: "#1A1613"
            val surfVar = prefs.getString("color_surf_var", "#2C2520") ?: "#2C2520"
            val gold = prefs.getString("color_gold", "#D4AF37") ?: "#D4AF37"
            val lav = prefs.getString("color_lav", "#D4C3B3") ?: "#D4C3B3"
            val pink = prefs.getString("color_pink", "#D3A27F") ?: "#D3A27F"
            val radial = prefs.getString("color_radial", "#261A12") ?: "#261A12"

            _pinterestState.value = PinterestConnectionState(
                isConnected = true,
                boardName = boardName,
                boardUrl = boardUrl,
                colors = mapOf(
                    "background" to bg,
                    "surface" to surf,
                    "surfaceVariant" to surfVar,
                    "gold" to gold,
                    "lavender" to lav,
                    "pink" to pink,
                    "radial" to radial
                )
            )
            // Apply colors instantly
            com.example.ui.screens.ThemeHelper.updateColors(bg, surf, surfVar, gold, lav, pink, radial)
        }
    }

    fun applyColorPalette(bg: String, surf: String, surfVar: String, gold: String, lav: String, pink: String, radial: String, paletteName: String) {
        val prefs = getApplication<Application>().getSharedPreferences("pinterest_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("is_connected", true)
            putString("board_name", paletteName)
            putString("board_url", "Preset Palette")
            putString("color_bg", bg)
            putString("color_surf", surf)
            putString("color_surf_var", surfVar)
            putString("color_gold", gold)
            putString("color_lav", lav)
            putString("color_pink", pink)
            putString("color_radial", radial)
            apply()
        }
        _pinterestState.update {
            PinterestConnectionState(
                isConnected = true,
                boardName = paletteName,
                boardUrl = "Preset Palette",
                colors = mapOf(
                    "background" to bg,
                    "surface" to surf,
                    "surfaceVariant" to surfVar,
                    "gold" to gold,
                    "lavender" to lav,
                    "pink" to pink,
                    "radial" to radial
                ),
                isConnecting = false
            )
        }
        com.example.ui.screens.ThemeHelper.updateColors(bg, surf, surfVar, gold, lav, pink, radial)
    }

    fun connectToPinterestBoard(boardQuery: String) {
        viewModelScope.launch {
            _pinterestState.update { it.copy(isConnecting = true, error = null) }
            try {
                // Call Gemini via GeminiClient to extract colors based on board name/feeling
                val colorPalette = com.example.data.network.GeminiClient.generatePinterestColors(boardQuery)
                
                // Save to Preferences
                val prefs = getApplication<Application>().getSharedPreferences("pinterest_prefs", android.content.Context.MODE_PRIVATE)
                val boardNameClean = if (boardQuery.startsWith("http")) {
                    val part = boardQuery.trimEnd('/').substringAfterLast("/")
                    if (part.isNotEmpty()) part.replace("-", " ").replace("_", " ").split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } } else boardQuery
                } else {
                    boardQuery
                }

                prefs.edit().apply {
                    putBoolean("is_connected", true)
                    putString("board_name", boardNameClean)
                    putString("board_url", boardQuery)
                    putString("color_bg", colorPalette["background"])
                    putString("color_surf", colorPalette["surface"])
                    putString("color_surf_var", colorPalette["surfaceVariant"])
                    putString("color_gold", colorPalette["gold"])
                    putString("color_lav", colorPalette["lavender"])
                    putString("color_pink", colorPalette["pink"])
                    remove("color_radial") // let auto-calculate trigger or compute dynamically
                    apply()
                }

                _pinterestState.update {
                    PinterestConnectionState(
                        isConnected = true,
                        boardName = boardNameClean,
                        boardUrl = boardQuery,
                        colors = colorPalette,
                        isConnecting = false
                    )
                }

                // Apply colors to global state (auto-calculate radial background)
                com.example.ui.screens.ThemeHelper.updateColors(
                    colorPalette["background"] ?: "#0E0C0A",
                    colorPalette["surface"] ?: "#1A1613",
                    colorPalette["surfaceVariant"] ?: "#2C2520",
                    colorPalette["gold"] ?: "#D4AF37",
                    colorPalette["lavender"] ?: "#D4C3B3",
                    colorPalette["pink"] ?: "#D3A27F",
                    null
                )

            } catch (e: Exception) {
                _pinterestState.update { it.copy(isConnecting = false, error = "Error al conectar: ${e.message}") }
            }
        }
    }

    fun disconnectPinterest() {
        val prefs = getApplication<Application>().getSharedPreferences("pinterest_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().apply()

        _pinterestState.value = PinterestConnectionState()
        com.example.ui.screens.ThemeHelper.resetToDefault()
    }

    /**
     * Refreshes the hour/image manifestation widget.
     * Selects a goal based on the current hour (ensuring a rotation across active goals)
     * and generates/retrieves an inspiring dynamic affirmation.
     */
    fun refreshHourlyWidget() {
        viewModelScope.launch {
            _widgetState.update { it.copy(isLoading = true) }
            val currentGoals = goals.value
            val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

            if (currentGoals.isEmpty()) {
                _widgetState.update {
                    WidgetState(
                        affirmation = "Agradezco profundamente la oportunidad de crear la vida de mis sueños a partir de hoy.",
                        goalTitle = "Sintonía de Origen",
                        imageUrl = "https://images.unsplash.com/photo-1519751138087-5bf79df62d5b?fit=crop&w=600&q=80",
                        hour = currentHour,
                        isLoading = false
                    )
                }
                return@launch
            }

            // Consistent index rotation by hour
            val selectedGoalIndex = (currentHour + currentGoals.size) % currentGoals.size
            val selectedGoal = currentGoals[selectedGoalIndex]

            try {
                // Request hour & image tailored affirmation
                val hourlyAffirmation = repository.getHourlyAffirmationForGoal(selectedGoal, currentHour)
                _widgetState.update {
                    WidgetState(
                        affirmation = hourlyAffirmation,
                        goalTitle = selectedGoal.title,
                        imageUrl = selectedGoal.imageUrl,
                        hour = currentHour,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                // Instantly fall back to standard affirmation if network error
                _widgetState.update {
                    WidgetState(
                        affirmation = selectedGoal.customAffirmation,
                        goalTitle = selectedGoal.title,
                        imageUrl = selectedGoal.imageUrl,
                        hour = currentHour,
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Manifestation Board CRUD
     */
    fun addManifestationGoal(
        title: String,
        description: String,
        category: String,
        imageUrl: String,
        targetDate: String,
        reminderTime: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isOperatingAI = true
            try {
                repository.addNewGoal(
                    title = title,
                    description = description,
                    category = category,
                    imageUrl = imageUrl,
                    targetDate = targetDate,
                    reminderTime = reminderTime
                )
                refreshHourlyWidget()
                onSuccess()
            } catch (e: Exception) {
                Log.e("VisionViewModel", "Failed to add manifestation goal: ${e.message}")
            } finally {
                isOperatingAI = false
            }
        }
    }

    fun updateGoalAchieved(goal: ManifestationGoal, isAchieved: Boolean) {
        viewModelScope.launch {
            repository.updateGoal(goal.copy(isAchieved = isAchieved))
        }
    }

    fun regenerateAffirmation(goal: ManifestationGoal) {
        viewModelScope.launch {
            isOperatingAI = true
            try {
                repository.regenerateGoalAffirmation(goal)
                refreshHourlyWidget()
            } catch (e: Exception) {
                Log.e("VisionViewModel", "Failed to regenerate: ${e.message}")
            } finally {
                isOperatingAI = false
            }
        }
    }

    fun deleteGoal(goal: ManifestationGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            refreshHourlyWidget()
        }
    }

    fun updateGoalReminder(goal: ManifestationGoal, reminderTime: String?) {
        viewModelScope.launch {
            repository.updateGoal(goal.copy(dailyReminderTime = reminderTime))
        }
    }

    /**
     * Gratitude Journal CRUD
     */
    fun addGratitudeEntry(content: String, linkedGoalId: Int?, vibration: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.addGratitudeEntry(content, linkedGoalId, vibration)
                onSuccess()
            } catch (e: Exception) {
                Log.e("VisionViewModel", "Failed to insert gratitude: ${e.message}")
            }
        }
    }

    fun deleteGratitudeEntry(entry: GratitudeEntry) {
        viewModelScope.launch {
            repository.deleteGratitudeEntry(entry)
        }
    }

    // Factory Provider
    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = VisionDatabase.getDatabase(application)
                    val repository = VisionRepository(db.visionDao())
                    return VisionViewModel(application, repository) as T
                }
            }
        }
    }
}
