package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.GratitudeEntry
import com.example.data.model.ManifestationGoal
import com.example.ui.viewmodel.VisionViewModel
import com.example.ui.viewmodel.WidgetState
import com.example.ui.viewmodel.YoutubePlayerState
import androidx.compose.ui.graphics.graphicsLayer
import java.text.SimpleDateFormat
import java.util.*

// Cosmic Color Palette definition
var CosmicBackground by mutableStateOf(Color(0xFF0E0C0A)) // Rich Minimal Dark Espresso
var CosmicSurface by mutableStateOf(Color(0xFF1A1613)) // Espresso Sand / Vintage Walnut
var CosmicSurfaceVariant by mutableStateOf(Color(0xFF2C2520)) // Warm Walnut Charcoal
var StardustGold by mutableStateOf(Color(0xFFD4AF37)) // Pure Imperial Champagne Gold
var SpiritualLavender by mutableStateOf(Color(0xFFD4C3B3)) // Cashmere / Muted Silk Linen
var CosmicPink by mutableStateOf(Color(0xFFD3A27F)) // Terracotta Sand
var CosmicAccentRadial by mutableStateOf(Color(0xFF261A12)) // Warm candle-glow backdrop
var CleanWhite by mutableStateOf(Color(0xFFFAF6EE)) // Fine classic warm ivory cream

object ThemeHelper {
    fun updateColors(bg: String, surf: String, surfVar: String, gold: String, lav: String, pink: String, radial: String? = null) {
        try {
            CosmicBackground = Color(android.graphics.Color.parseColor(bg))
            CosmicSurface = Color(android.graphics.Color.parseColor(surf))
            CosmicSurfaceVariant = Color(android.graphics.Color.parseColor(surfVar))
            StardustGold = Color(android.graphics.Color.parseColor(gold))
            SpiritualLavender = Color(android.graphics.Color.parseColor(lav))
            CosmicPink = Color(android.graphics.Color.parseColor(pink))
            if (radial != null) {
                CosmicAccentRadial = Color(android.graphics.Color.parseColor(radial))
            } else {
                // Auto compute beautiful glowing accent from the pink color
                try {
                    val pColor = android.graphics.Color.parseColor(pink)
                    val r = android.graphics.Color.red(pColor)
                    val g = android.graphics.Color.green(pColor)
                    val b = android.graphics.Color.blue(pColor)
                    CosmicAccentRadial = Color(
                        (r * 0.18f).toInt().coerceIn(0, 255),
                        (g * 0.18f).toInt().coerceIn(0, 255),
                        (b * 0.18f).toInt().coerceIn(0, 255)
                    )
                } catch (ex: Exception) {
                    CosmicAccentRadial = Color(0xFF261A12)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ThemeHelper", "Error updating theme colors", e)
        }
    }

    fun resetToDefault() {
        CosmicBackground = Color(0xFF0E0C0A)
        CosmicSurface = Color(0xFF1A1613)
        CosmicSurfaceVariant = Color(0xFF2C2520)
        StardustGold = Color(0xFFD4AF37)
        SpiritualLavender = Color(0xFFD4C3B3)
        CosmicPink = Color(0xFFD3A27F)
        CosmicAccentRadial = Color(0xFF261A12)
    }
}

data class PresetImage(val title: String, val url: String, val desc: String)

data class AppColorPalette(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val background: String,
    val surface: String,
    val surfaceVariant: String,
    val gold: String,
    val lavender: String,
    val pink: String,
    val radialAccent: String
)

val ALINEACION_PRESETS = listOf(
    PresetImage("Espiritualidad y Cósmico", "https://images.unsplash.com/photo-1519751138087-5bf79df62d5b?fit=crop&w=600&q=80", "Estrellas y Nebulosas"),
    PresetImage("Hogar de mis Sueños", "https://images.unsplash.com/photo-1513694203232-719a280e022f?fit=crop&w=600&q=80", "Espacio Cálido & Moderno"),
    PresetImage("Abundancia Cósmica", "https://images.unsplash.com/photo-1526304640581-d334cdbbf45e?fit=crop&w=600&q=80", "Energía y Libertad"),
    PresetImage("Salud y Yoga", "https://images.unsplash.com/photo-1506126613408-eca07ce68773?fit=crop&w=600&q=80", "Bienestar & Paz Interior"),
    PresetImage("Almas Afines & Amor", "https://images.unsplash.com/photo-1516589178581-6cd7833ae3b2?fit=crop&w=600&q=80", "Conexión Incondicional"),
    PresetImage("Crecimiento & Éxito", "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?fit=crop&w=600&q=80", "Cielo de Cristal de mi Negocio"),
    PresetImage("Aventuras del Alma", "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?fit=crop&w=600&q=80", "Expansión y Viajes"),
    PresetImage("Paz Mental", "https://images.unsplash.com/photo-1518241353330-0f7941c2d9b5?fit=crop&w=600&q=80", "Jardín Zen de Meditación")
)

val PINTEREST_AESTHETIC_IMAGES = listOf(
    PresetImage(
        "Mansión Heritage", 
        "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=600&q=80", 
        "Lujo clásico y jardines imperiales de oliva."
    ),
    PresetImage(
        "Roadster Clásico", 
        "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=600&q=80", 
        "Ruta otoñal dorada y viajes eternos de roadster."
    ),
    PresetImage(
        "Espresso en la Riviera", 
        "https://images.unsplash.com/photo-1541167760496-1628856ab772?auto=format&fit=crop&w=600&q=80", 
        "Firmeza del café fino, lectura mística y lino."
    ),
    PresetImage(
        "Velero de Alta Costura", 
        "https://images.unsplash.com/photo-1567899378494-47b22a2ae96a?auto=format&fit=crop&w=600&q=80", 
        "Brisa de verano infinito en la costa dorada."
    ),
    PresetImage(
        "Estudio de Caoba", 
        "https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&w=600&q=80", 
        "Sabiduría acumulada, cuero y finanzas de excelencia."
    ),
    PresetImage(
        "Reliquia de Oro", 
        "https://images.unsplash.com/photo-1512486130939-2c4f79935e4f?auto=format&fit=crop&w=600&q=80", 
        "Brillo sólido de oro de 18 quilates de abundancia."
    ),
    PresetImage(
        "Seda y Cashmere", 
        "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=600&q=80", 
        "Colores crema, lino fino y tranquilidad minimalista."
    ),
    PresetImage(
        "Cena de Luces Imperiales", 
        "https://images.unsplash.com/photo-1533777857889-4be7c70b33f7?auto=format&fit=crop&w=600&q=80", 
        "Reuniones íntimas de alto valor, risas y copas de cristal."
    )
)

fun getTranslatedImage(item: PresetImage, isEn: Boolean): PresetImage {
    if (!isEn) return item
    return when (item.title) {
        "Mansión Heritage" -> PresetImage("Heritage Mansion", item.url, "Classic luxury and olive-lined imperial gardens.")
        "Roadster Clásico" -> PresetImage("Classic Roadster", item.url, "Golden autumn routes and timeless roadster pathways.")
        "Espresso en la Riviera" -> PresetImage("Riviera Espresso", item.url, "The elegance of fine espresso, mystical readings, and linen.")
        "Velero de Alta Costura" -> PresetImage("Haute Sailing Yacht", item.url, "Breeze of endless summer on the golden coastline.")
        "Estudio de Caoba" -> PresetImage("Mahogany Sanctuary", item.url, "Accumulated wisdom, fine leather, and financial mastery.")
        "Reliquia de Oro" -> PresetImage("Golden Heirloom", item.url, "Solid sheen of 18-karat gold of pure abundance.")
        "Seda y Cashmere" -> PresetImage("Silk & Cashmere", item.url, "Cream tones, fine linen, and minimalist tranquility.")
        "Cena de Luces Imperiales" -> PresetImage("Imperial Candlelight Dinner", item.url, "High-character intimate gatherings, laughter, and crystal glassware.")
        else -> item
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(viewModel: VisionViewModel) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val gratitudes by viewModel.gratitudes.collectAsStateWithLifecycle()
    val widgetState by viewModel.widgetState.collectAsStateWithLifecycle()
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val youtubeState by viewModel.youtubeState.collectAsStateWithLifecycle()

    // Lifted: continuous application-wide subliminal flow background audio
    YoutubeBackgroundPlayer(state = youtubeState)

    var currentTab by remember { mutableStateOf(0) } // 0: Dashboard, 1: Vision Board, 2: Gratitude, 3: Profile
    var isAddingGoalDialogVisible by remember { mutableStateOf(false) }
    var selectedGoalForDetail by remember { mutableStateOf<ManifestationGoal?>(null) }
    var isAddingGratitudeDialogVisible by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = CosmicSurface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(if (currentTab == 0) Icons.Default.Dashboard else Icons.Outlined.Dashboard, contentDescription = "Dashboard") },
                    label = { Text(if (currentLang == "en") "Dashboard" else "Sintonía", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBackground,
                        selectedTextColor = SpiritualLavender,
                        indicatorColor = SpiritualLavender,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(if (currentTab == 1) Icons.Default.GridView else Icons.Outlined.GridView, contentDescription = "Vision Board") },
                    label = { Text("Vision Board", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBackground,
                        selectedTextColor = SpiritualLavender,
                        indicatorColor = SpiritualLavender,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(if (currentTab == 2) Icons.Default.Explore else Icons.Outlined.Explore, contentDescription = "Close to Me") },
                    label = { Text(if (currentLang == "en") "Close to Me" else "Cerca de Mí", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBackground,
                        selectedTextColor = SpiritualLavender,
                        indicatorColor = SpiritualLavender,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(if (currentTab == 3) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Diario") },
                    label = { Text(if (currentLang == "en") "Gratitude" else "Agradecer", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBackground,
                        selectedTextColor = SpiritualLavender,
                        indicatorColor = SpiritualLavender,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { currentTab = 4 },
                    icon = { Icon(if (currentTab == 4) Icons.Default.Person else Icons.Outlined.Person, contentDescription = "Perfil") },
                    label = { Text(if (currentLang == "en") "Account" else "Tu Cuenta", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBackground,
                        selectedTextColor = SpiritualLavender,
                        indicatorColor = SpiritualLavender,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        },
        containerColor = CosmicBackground
    ) { innerPadding ->
        // Standard edge-to-edge layout safe padding
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .drawBehind {
                    // Soft cosmic radial flow background
                    val gradient = Brush.radialGradient(
                        colors = listOf(CosmicAccentRadial, CosmicBackground),
                        center = Offset(size.width / 2, size.height / 3),
                        radius = size.width,
                        tileMode = TileMode.Clamp
                    )
                    drawRect(brush = gradient)
                }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (currentTab != 5) {
                    GlobalMiniPlayer(viewModel = viewModel)
                }
                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        0 -> DashboardScreen(
                            widgetState = widgetState,
                            goals = goals,
                            gratitudes = gratitudes,
                            onRefreshWidget = { viewModel.refreshHourlyWidget() },
                            onNavigateToVisionBoard = { currentTab = 1 },
                            onNavigateToGratitude = { currentTab = 3 },
                            onSelectGoalDetail = { selectedGoalForDetail = it },
                            viewModel = viewModel
                        )
                        1 -> VisionBoardScreen(
                            goals = goals,
                            onAddGoalClick = { isAddingGoalDialogVisible = true },
                            onGoalClick = { selectedGoalForDetail = it },
                            viewModel = viewModel
                        )
                        2 -> CloseToMeScreen(
                            viewModel = viewModel
                        )
                        3 -> GratitudeScreen(
                            gratitudes = gratitudes,
                            goals = goals,
                            onAddGratitudeClick = { isAddingGratitudeDialogVisible = true },
                            onDeleteGratitude = { viewModel.deleteGratitudeEntry(it) }
                        )
                        4 -> UserProfileScreen(
                            viewModel = viewModel
                        )
                        5 -> CelestialChatScreen(
                            viewModel = viewModel
                        )
                    }
                }
            }

            // Global Overlay loading spinner during AI calculations
            if (viewModel.isOperatingAI) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .padding(24.dp)
                            .widthIn(max = 320.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            CircularProgressIndicator(color = SpiritualLavender, strokeWidth = 4.dp)
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = if (currentLang == "en") "Tuning divine abundance..." else "Sintonizando abundancia divina...",
                                color = CleanWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (currentLang == "en")
                                    "Gemini is analyzing your vision board to create custom personal affirmations..."
                                else "Gemini está analizando tu vision board para formular afirmaciones sagradas en español...",
                                color = SpiritualLavender,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Circular cloud floating action button to switch to Celestial Chat!
            if (currentTab != 5) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    FloatingActionButton(
                        onClick = { currentTab = 5 },
                        containerColor = CosmicPink,
                        contentColor = CosmicBackground,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(56.dp)
                            .shadow(8.dp, CircleShape, clip = true)
                            .testTag("cloud_chat_floating_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = if (currentLang == "en") "Celestial AI Chat" else "Nubecita de Manifestación AI",
                            tint = CosmicBackground,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }

    // Modal dialogs
    if (isAddingGoalDialogVisible) {
        AddGoalDialog(
            onDismiss = { isAddingGoalDialogVisible = false },
            onConfirm = { title, desc, cat, imgUrl, date, time ->
                viewModel.addManifestationGoal(title, desc, cat, imgUrl, date, time) {
                    isAddingGoalDialogVisible = false
                }
            }
        )
    }

    if (selectedGoalForDetail != null) {
        GoalDetailDialog(
            goal = selectedGoalForDetail!!,
            onDismiss = { selectedGoalForDetail = null },
            onToggleAchieved = { active -> viewModel.updateGoalAchieved(selectedGoalForDetail!!, active) },
            onRegenerateAffirmation = { viewModel.regenerateAffirmation(selectedGoalForDetail!!) },
            onUpdateReminder = { time -> viewModel.updateGoalReminder(selectedGoalForDetail!!, time) },
            onDelete = {
                viewModel.deleteGoal(selectedGoalForDetail!!)
                selectedGoalForDetail = null
            }
        )
    }

    if (isAddingGratitudeDialogVisible) {
        AddGratitudeDialog(
            availableGoals = goals,
            onDismiss = { isAddingGratitudeDialogVisible = false },
            onConfirm = { content, linkedId, vibration ->
                viewModel.addGratitudeEntry(content, linkedId, vibration) {
                    isAddingGratitudeDialogVisible = false
                }
            }
        )
    }
}

// ======================== DASHBOARD SCREEN ========================
@Composable
fun DashboardScreen(
    widgetState: WidgetState,
    goals: List<ManifestationGoal>,
    gratitudes: List<GratitudeEntry>,
    onRefreshWidget: () -> Unit,
    onNavigateToVisionBoard: () -> Unit,
    onNavigateToGratitude: () -> Unit,
    onSelectGoalDetail: (ManifestationGoal) -> Unit,
    viewModel: VisionViewModel
) {
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isEn = currentLang == "en"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // App title header with beautiful spiritual subtext
        item {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildAnnotatedString {
                            append("My Life Vision ")
                            withStyle(
                                SpanStyle(
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Light,
                                    color = StardustGold
                                )
                            ) {
                                append("by Ash")
                            }
                        },
                        color = CleanWhite,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = if (isEn) "Co-creating your conscious reality ✨" else "Cocreando tu realidad consciente ✨",
                        color = SpiritualLavender,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Modern minimalist ES / EN Language pills switch
                    Row(
                        modifier = Modifier
                            .background(CosmicSurface, RoundedCornerShape(20.dp))
                            .border(0.5.dp, SpiritualLavender.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (!isEn) SpiritualLavender else Color.Transparent)
                                .clickable { viewModel.setLanguage("es") }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "ES",
                                color = if (!isEn) CosmicBackground else CleanWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isEn) SpiritualLavender else Color.Transparent)
                                .clickable { viewModel.setLanguage("en") }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "EN",
                                color = if (isEn) CosmicBackground else CleanWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Refresh alignment trigger
                    IconButton(
                        onClick = onRefreshWidget,
                        modifier = Modifier
                            .testTag("refresh_widget_header")
                            .background(CosmicSurface, CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = if (isEn) "Tune alignment" else "Sintonizar alineación",
                            tint = StardustGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 0. DIAS DE CONEXION & SINTONIA (DAYS CONNECTED COUNTER)
        item {
            val loginDays by viewModel.loginDaysCount.collectAsStateWithLifecycle()
            val visualizedToday by viewModel.visualizedToday.collectAsStateWithLifecycle()
            
            var activeIndex by remember { mutableStateOf(0) }
            val totalImages = PINTEREST_AESTHETIC_IMAGES.size
            
            // Auto-sliding loop
            LaunchedEffect(Unit) {
                while (true) {
                    kotlinx.coroutines.delay(3500)
                    activeIndex = (activeIndex + 1) % totalImages
                }
            }
            
            // Watch progress loader
            var focusProgress by remember { mutableStateOf(0f) }
            LaunchedEffect(visualizedToday) {
                if (!visualizedToday) {
                    focusProgress = 0f
                    val steps = 30
                    for (i in 1..steps) {
                        kotlinx.coroutines.delay(120)
                        focusProgress = i / steps.toFloat()
                    }
                    viewModel.completeVisualManifestation()
                } else {
                    focusProgress = 1.0f
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, StardustGold.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("days_connected_card")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(StardustGold.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = if (isEn) "Connection Days" else "Días de Conexión",
                                tint = StardustGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Persistence Loop" else "Lazo de Persistencia",
                                color = CleanWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEn) "Visually manifesting every single day" else "Manifestando visualmente todos los días",
                                color = SpiritualLavender.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }

                        // Beautiful circular golden badge with the days number
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(StardustGold.copy(alpha = 0.3f), Color.Transparent)
                                    ),
                                    CircleShape
                                )
                                .border(1.5.dp, StardustGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$loginDays",
                                color = StardustGold,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // PORTAL DE SINTONIZACIÓN VISUAL (Sliding Carousel)
                    Text(
                        text = if (isEn) "Reality Tuning Portal" else "Portal de Sintonización de Realidad",
                        color = StardustGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CosmicBackground)
                            .border(1.dp, StardustGold.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    ) {
                        val rawImage = PINTEREST_AESTHETIC_IMAGES[activeIndex]
                        val currentImage = getTranslatedImage(rawImage, isEn)
                        
                        AsyncImage(
                            model = currentImage.url,
                            contentDescription = currentImage.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Subtle dark overlay on top
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                        startY = 180f
                                    )
                                )
                        )

                        // Label info
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = if (isEn) "Focus: ${currentImage.title}" else "Enfoque: ${currentImage.title}",
                                color = CleanWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentImage.desc,
                                color = SpiritualLavender.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Top right batch indicating index
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CosmicBackground.copy(alpha = 0.7f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "${activeIndex + 1} / $totalImages",
                                color = StardustGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress Loader indicating that viewing images counts towards manifestation
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (visualizedToday) {
                                    if (isEn) "✨ VISION COMPLETED TODAY!" else "✨ ¡VISIÓN COMPLETADA HOY!"
                                } else {
                                    if (isEn) "👁️ Viewing images to manifest..." else "👁️ Mirando fotos para manifestar..."
                                },
                                color = if (visualizedToday) StardustGold else CleanWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(focusProgress * 100).toInt()}%",
                                color = if (visualizedToday) StardustGold else CosmicPink,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        LinearProgressIndicator(
                            progress = { focusProgress },
                            color = if (visualizedToday) StardustGold else CosmicPink,
                            trackColor = CosmicBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = if (visualizedToday) {
                                if (isEn) "Congratulations! You have solidified your mental alignment today. Your day is counted."
                                else "Felicidades. Has afianzado tu alineación mental de hoy. ¡Tu día ha sido sumado!"
                            } else {
                                if (isEn) "Focus on the images above to automatically log your persistence today."
                                else "Observa las imágenes fijamente para registrar automáticamente tu persistencia hoy."
                            },
                            color = SpiritualLavender.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            lineHeight = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress / Encouraging message
                    val encouragingMessage = if (isEn) {
                        when {
                            loginDays == 0 -> "Begin your alignment today to start manifesting."
                            loginDays == 1 -> "You have begun your alignment. Today is a crucial day to establish your new reality."
                            loginDays < 3 -> "You have $loginDays days of alignment. Each viewing tunes your magnetism and places you closer to your dreams."
                            loginDays < 7 -> "Excellent $loginDays days streak! You are cultivating Quiet Luxury discipline ✨."
                            loginDays < 21 -> "Spectacular! With $loginDays days of alignment, your subconscious now vibrates in complete abundance."
                            else -> "Congratulations! $loginDays days of imperial alignment. Your quantum reality is now settled."
                        }
                    } else {
                        when {
                            loginDays == 0 -> "Comienza tu sintonía hoy para iniciar tu manifestación."
                            loginDays == 1 -> "Has iniciado tu sintonía. Hoy es un día crucial para fundar tu nueva realidad hoy."
                            loginDays < 3 -> "Llevas $loginDays días de sintonía. Cada entrada afina tu magnetismo y te sitúa más cerca de tus sueños."
                            loginDays < 7 -> "¡Excelente sintonía de $loginDays días! Estás cultivando la disciplina del Lujo Silencioso ✨."
                            loginDays < 21 -> "Espectacular. Con $loginDays días de constancia, tu subconsciente ahora vibra en sintonía de abundancia."
                            else -> "¡Felicidades! $loginDays días de sintonía imperial. Tu alineación cuántica es ya una realidad."
                        }
                    }

                    Text(
                        text = encouragingMessage,
                        color = CleanWhite.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Milestone tracker with dynamic markers or stars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicSurfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val nextMilestoneText = if (isEn) {
                                when {
                                    loginDays < 3 -> "Next Milestone: 3 Days (First Sprouts)"
                                    loginDays < 7 -> "Next Milestone: 7 Days (Quiet Luxury)"
                                    loginDays < 21 -> "Next Milestone: 21 Days (Imperial Alignment)"
                                    else -> "Manifestation Palace Achieved!"
                                }
                            } else {
                                when {
                                    loginDays < 3 -> "Próximo Hito: 3 Días (Primeros Brotes)"
                                    loginDays < 7 -> "Próximo Hito: 7 Días (Lujo Silencioso)"
                                    loginDays < 21 -> "Próximo Hito: 21 Días (Alineación Imperial)"
                                    else -> "¡Palacio de Manifestación Alcanzado!"
                                }
                            }
                            Text(
                                text = nextMilestoneText,
                                color = StardustGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val stepsRemaining = when {
                                loginDays < 3 -> 3 - loginDays
                                loginDays < 7 -> 7 - loginDays
                                loginDays < 21 -> 21 - loginDays
                                else -> 0
                            }
                            val stepsText = if (stepsRemaining > 0) {
                                if (isEn) {
                                    "You are only $stepsRemaining day${if (stepsRemaining > 1) "s" else ""} away from your next threshold of cosmic power."
                                } else {
                                    "Estás a solo $stepsRemaining día${if (stepsRemaining > 1) "s" else ""} de tu próximo umbral de poder cósmico."
                                }
                            } else {
                                if (isEn) {
                                    "Enjoy your unbroken, continuous quantum alignment."
                                } else {
                                    "Disfruta de tu sintonía continua e inalterable."
                                }
                            }
                            Text(
                                text = stepsText,
                                color = SpiritualLavender,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Progress percentage
                        val progressPercent = when {
                            loginDays < 3 -> loginDays / 3f
                            loginDays < 7 -> loginDays / 7f
                            loginDays < 21 -> loginDays / 21f
                            else -> 1.0f
                        }
                        CircularProgressIndicator(
                            progress = { progressPercent },
                            color = StardustGold,
                            trackColor = CosmicBackground,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated entry action and reset action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.addMockLoginDay() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CosmicPink,
                                contentColor = CosmicBackground
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(38.dp)
                                .testTag("simulate_entry_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = if (isEn) "Simulate Day" else "Simular día",
                                modifier = Modifier.size(16.dp),
                                tint = CosmicBackground
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Simulate Entry" else "Simular Entrada",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = { viewModel.resetLoginDays() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SpiritualLavender),
                            border = BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("reset_entry_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = if (isEn) "Reset" else "Reiniciar",
                                modifier = Modifier.size(16.dp),
                                tint = SpiritualLavender
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Reset" else "Reiniciar",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // PINTEREST DYNAMIC TUNER CARD
        item {
            var boardInput by remember { mutableStateOf("") }
            val pinterestState by viewModel.pinterestState.collectAsStateWithLifecycle()

            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pinterest_tuner_card")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Dynamic Unified Aesthetic Color & Art Studio Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(CosmicPink.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Aesthetic Studio",
                                tint = CosmicPink,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isEn) "Theme & Aesthetics Studio" else "Estudio de Estética y Color",
                                color = CleanWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEn) "Elevate your app vibe with curated palettes" else "Eleva el estilo de tu app con paletas de autor",
                                color = SpiritualLavender.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Curated Designer Color Palettes List
                    Text(
                        text = if (isEn) "Designer Color Palettes:" else "Paletas de Colores de Autor:",
                        color = CosmicPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    val designerPalettes = listOf(
                        AppColorPalette("old_money", "Espresso Lujo", "Old Money Café", "#0E0C0A", "#1A1613", "#2C2520", "#D4AF37", "#D4C3B3", "#D3A27F", "#261A12"),
                        AppColorPalette("sage_zen", "Sage Zen", "Sage Botanical", "#0A0D0C", "#141A18", "#212B27", "#CAD2C5", "#A3B19B", "#84A98C", "#14251C"),
                        AppColorPalette("nordic_slate", "Gris Basalto", "Nordic Slate", "#0A0B0D", "#15181C", "#22272E", "#EAEAEA", "#9FB0C0", "#7D8D78", "#1A202A"),
                        AppColorPalette("desert_clay", "Tierra Arcilla", "Desert Oasis", "#100D0B", "#1B1612", "#2D231F", "#E7A977", "#E8C5AF", "#CF8F69", "#261610"),
                        AppColorPalette("celestial", "Noche Cósmica", "Celestial Velvet", "#07080E", "#10121F", "#1E2138", "#F6D365", "#A1A6C8", "#FDA085", "#191533"),
                        AppColorPalette("kyoto_lacquer", "Cerezo Kyoto", "Kyoto Minimalist", "#0B0909", "#161212", "#261F1F", "#DF8C8C", "#EADADA", "#B26969", "#261414")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        designerPalettes.forEach { palette ->
                            val isSelected = pinterestState.isConnected && pinterestState.boardName == (if (isEn) palette.nameEn else palette.nameEs)

                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isSelected) CosmicSurfaceVariant else CosmicSurfaceVariant.copy(alpha = 0.35f),
                                        RoundedCornerShape(20.dp)
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) CosmicPink else SpiritualLavender.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable {
                                        viewModel.applyColorPalette(
                                            bg = palette.background,
                                            surf = palette.surface,
                                            surfVar = palette.surfaceVariant,
                                            gold = palette.gold,
                                            lav = palette.lavender,
                                            pink = palette.pink,
                                            radial = palette.radialAccent,
                                            paletteName = if (isEn) palette.nameEn else palette.nameEs
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(CosmicPink, CircleShape)
                                        )
                                    }

                                    Text(
                                        text = if (isEn) palette.nameEn else palette.nameEs,
                                        color = if (isSelected) CleanWhite else CleanWhite.copy(alpha = 0.7f),
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy((-4).dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf(
                                            palette.background,
                                            palette.surfaceVariant,
                                            palette.gold,
                                            palette.pink
                                        ).forEach { hexColor ->
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .background(Color(android.graphics.Color.parseColor(hexColor)), CircleShape)
                                                    .border(0.5.dp, CleanWhite.copy(alpha = 0.4f), CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Pinterest Tuner alternative row divider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(SpiritualLavender.copy(alpha = 0.15f))
                        )
                        Text(
                            text = if (isEn) " OR TUNE WITH PINTEREST " else " O SINTONIZA CON PINTEREST ",
                            color = SpiritualLavender.copy(alpha = 0.5f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(SpiritualLavender.copy(alpha = 0.15f))
                        )
                    }

                    if (pinterestState.isConnected) {
                        // Connection success card status panel
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CosmicSurfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Status marker
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(StardustGold, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Tuned Style" else "Estilo Sintonizado",
                                    color = StardustGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = pinterestState.boardName,
                                    color = CleanWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            // Show circular theme palette samples
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    CosmicBackground,
                                    CosmicSurface,
                                    CosmicSurfaceVariant,
                                    StardustGold,
                                    SpiritualLavender,
                                    CosmicPink
                                ).forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(color, CircleShape)
                                            .border(0.5.dp, CleanWhite.copy(alpha = 0.5f), CircleShape)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Text Field input for Custom Pinterest Board Link or keywords
                    OutlinedTextField(
                        value = boardInput,
                        onValueChange = { boardInput = it },
                        placeholder = { 
                            Text(
                                if (isEn) "Board URL or theme (e.g., Sage Zen, Boho)" else "URL de tablero o tema (ej. Sage Zen, Boho)", 
                                color = CleanWhite.copy(alpha = 0.4f),
                                fontSize = 13.sp
                            ) 
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicPink,
                            unfocusedBorderColor = SpiritualLavender.copy(alpha = 0.4f),
                            focusedTextColor = CleanWhite,
                            unfocusedTextColor = CleanWhite,
                            focusedContainerColor = CosmicBackground.copy(alpha = 0.4f),
                            unfocusedContainerColor = CosmicBackground.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pinterest_url_input"),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            if (boardInput.isNotEmpty()) {
                                IconButton(onClick = { boardInput = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = if (isEn) "Clear" else "Limpiar", tint = Color.Gray)
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Dynamic presets row for instant 1-tap connection
                    Text(
                        if (isEn) "Trending Styles & Boards:" else "Tableros y Estilos de Tendencia:",
                        color = SpiritualLavender,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            (if (isEn) "💼 Old Money" else "💼 Old Money") to "Estilo Old Money Beige Cafes Lujo Silencioso",
                            (if (isEn) "☕ Espresso Coffee" else "☕ Espresso Café") to "Cafe Espresso Warm Sand Beige Desierto",
                            (if (isEn) "🎻 Dark Academia" else "🎻 Dark Academia") to "Dark Academia Madera Vintage Libros Cafes",
                            (if (isEn) "🌿 Sage Zen" else "🌿 Sage Zen") to "Verde Sage Flora Natural",
                            (if (isEn) "🍂 Terracotta" else "🍂 Terracota") to "Warm Terracota Boho Arena"
                        ).forEach { (label, query) ->
                            Box(
                                modifier = Modifier
                                    .background(CosmicSurfaceVariant, RoundedCornerShape(50.dp))
                                    .clickable {
                                        boardInput = query
                                        viewModel.connectToPinterestBoard(query)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = CleanWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Buttons Block (Sintonizar / Reset)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (boardInput.isNotEmpty()) {
                                    viewModel.connectToPinterestBoard(boardInput)
                                }
                            },
                            enabled = boardInput.isNotEmpty() && !pinterestState.isConnecting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CosmicPink,
                                contentColor = CosmicBackground,
                                disabledContainerColor = CosmicPink.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(46.dp)
                                .testTag("connect_pin_btn")
                        ) {
                            if (pinterestState.isConnecting) {
                                CircularProgressIndicator(
                                    color = CosmicBackground,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    if (isEn) "Tune Alchemy" else "Sintonizar Alquimia",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        if (pinterestState.isConnected) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.disconnectPinterest()
                                    boardInput = ""
                                },
                                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("reset_pin_btn")
                            ) {
                                Text(
                                    if (isEn) "Disconnect" else "Restablecer",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    // Display query errors elegantly
                    pinterestState.error?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = err,
                            color = Color.Red,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 1. HOURLY MANIFESTATION WIDGET
        item {
            Text(
                "Sintonizador de esta Hora",
                color = CleanWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hourly_affirmation_widget")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    // Image overlay
                    AsyncImage(
                        model = widgetState.imageUrl,
                        contentDescription = "Widget Vision Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                // Double shades to enforce typography contrast
                                drawRect(color = Color.Black.copy(alpha = 0.5f))
                            }
                    )

                    // Vertical bottom gradient
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, CosmicBackground.copy(alpha = 0.95f)),
                                    startY = 100f
                                )
                            )
                    )

                    // Top Info Row (Hour, Trigger)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val symbolText = when (widgetState.hour) {
                            in 5..11 -> "🌅 MAÑANA ALINEADA"
                            in 12..17 -> "☀️ ENFOQUE DE TARDE"
                            in 18..22 -> "🌌 PAZ DE ATARDECER"
                            else -> "🌙 MEDITACIÓN NOCTURNA"
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CosmicBackground.copy(alpha = 0.75f),
                            border = BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "$symbolText (${widgetState.hour}:00 h)",
                                color = SpiritualLavender,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        IconButton(
                            onClick = onRefreshWidget,
                            modifier = Modifier
                                .testTag("widget_sync_button")
                                .background(CosmicSurface.copy(alpha = 0.85f), CircleShape)
                                .size(36.dp)
                        ) {
                            if (widgetState.isLoading) {
                                CircularProgressIndicator(
                                    color = StardustGold,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = "Sincronizar Hora",
                                    tint = CleanWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Bottom Affirmation Title / Content
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Meta Vinculada:",
                            color = SpiritualLavender,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = widgetState.goalTitle,
                            color = CleanWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "“${widgetState.affirmation}”",
                            color = StardustGold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
            }
        }

        // 2. DAILY REMINDERS AND CHECKS CARD
        val reminders = goals.filter { it.dailyReminderTime != null && !it.isAchieved }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Visualizaciones Diarias (${reminders.size})",
                    color = CleanWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Ver Vision Board",
                    color = SpiritualLavender,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onNavigateToVisionBoard() }
                        .padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (reminders.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CosmicSurfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = "No alerts",
                            tint = SpiritualLavender,
                            modifier = Modifier.size(32.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "No hay recordatorios activos",
                                color = CleanWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Configura una hora en tus metas del Vision Board para recibir alertas conscientes.",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    reminders.forEach { goal ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            shape = RoundedCornerShape(16.dp),
                            onClick = { onSelectGoalDetail(goal) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = goal.imageUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = goal.title,
                                        color = CleanWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Alarm,
                                            contentDescription = "Alarma",
                                            tint = CosmicPink,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "Recordatorio diario: ${goal.dailyReminderTime}",
                                            color = CosmicPink,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CosmicSurfaceVariant
                                ) {
                                    Text(
                                        text = "Visualizar 🧘",
                                        color = SpiritualLavender,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. GRATITUDE PREVIEW CARD
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Tu Gratitud de Hoy",
                    color = CleanWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Ver Diario",
                    color = SpiritualLavender,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onNavigateToGratitude() }
                        .padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (gratitudes.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CosmicSurfaceVariant),
                    onClick = onNavigateToGratitude,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "No agradecido",
                            tint = SpiritualLavender,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Diario sin Sincronizar",
                            color = CleanWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Escribe tu primera bendición para sintonizar con tu abundancia.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                val latest = gratitudes.first()
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val format = SimpleDateFormat("dd MMMM, yyyy", Locale("es", "ES"))
                            val dateStr = format.format(Date(latest.timestamp))
                            Text(
                                text = "Última Bendición: $dateStr",
                                color = SpiritualLavender,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            // Vibration Level Badge
                            val vibrationText = when (latest.vibrationRating) {
                                1 -> "🧘 Paz"
                                2 -> "🌸 Armonía"
                                3 -> "❤️ Amor"
                                4 -> "✨ Gratitud"
                                else -> "💥 Abundancia"
                            }
                            Surface(
                                shape = CircleShape,
                                color = CosmicSurfaceVariant,
                            ) {
                                Text(
                                    text = vibrationText,
                                    color = StardustGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "“${latest.content}”",
                            color = CleanWhite,
                            fontSize = 14.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            lineHeight = 20.sp,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        // Checked linkage
                        val linked = latest.linkedGoalId?.let { linkId ->
                            goals.firstOrNull { it.id == linkId }
                        }
                        if (linked != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CosmicBackground,
                                border = BorderStroke(0.5.dp, SpiritualLavender.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Link,
                                        contentDescription = "linked goal",
                                        tint = SpiritualLavender,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Sincronizado con: ${linked.title}",
                                        color = SpiritualLavender,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. PINTEREST INSPIRATIONAL GRID
        item {
            var selectedAestheticImage by remember { mutableStateOf<PresetImage?>(null) }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Muro de Inspiración Pinterest",
                    color = CleanWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CosmicPink.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Warm Beige",
                        color = CosmicPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Toca las visiones para invocar decretos de abundancia imperial.",
                color = SpiritualLavender.copy(alpha = 0.7f),
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Let's draw a beautiful 2x2 or 3x2 grid of cards using simple rows of 2
            val chunkedImages = PINTEREST_AESTHETIC_IMAGES.chunked(2)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                chunkedImages.take(3).forEach { rowImages ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowImages.forEach { item ->
                            Card(
                                onClick = { selectedAestheticImage = item },
                                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                                border = BorderStroke(0.5.dp, StardustGold.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.95f)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    AsyncImage(
                                        model = item.url,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    // Soft golden bottom tint
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                                    startY = 120f
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            color = CleanWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Tocar para decreto",
                                            color = StardustGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        if (rowImages.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Standard dialog when an interactive Pinterest visual is selected
            selectedAestheticImage?.let { img ->
                val quote = when (img.title) {
                    "Mansión Heritage" -> "Atraigo una morada majestuosa que emana paz, herencia de sabios y belleza inalterable."
                    "Roadster Clásico" -> "Viajo por el mundo con sofisticación y ligereza, disfrutando los frutos de mi libertad financiera."
                    "Espresso en la Riviera" -> "Mi tiempo es sagrado, disfruto el ahora en abundancia de lujos y momentos de paz espiritual."
                    "Velero de Alta Costura" -> "Fluyo en un mar de opulencia divina, liderando mi destino con calma mística y abundancia infinita."
                    "Estudio de Caoba" -> "Declaro foco imperial e inteligencia divina para gestar proyectos que inspiran abundancia transgeneracional."
                    "Reliquia de Oro" -> "El oro, la riqueza y el bienestar material fluyen hacia mí sin cesar, multiplicando mi paz interior."
                    "Seda y Cashmere" -> "Mi cuerpo y mi mente visten calma real y suavidad de espíritu, elevando mi frecuencia cósmica de amor."
                    "Cena de Luces Imperiales" -> "Me rodeo de almas de alta vibración que potencian mi destino y celebran mi manifestación."
                    else -> "Decreto que la abundancia y la perfección se manifiestan hoy en cada rincón de mi existencia."
                }

                Dialog(onDismissRequest = { selectedAestheticImage = null }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                        border = BorderStroke(1.5.dp, StardustGold),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Header Icon
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(StardustGold.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Decreto de Sintonía",
                                    tint = StardustGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Decreto de Sintonía: ${img.title}",
                                color = CleanWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Loaded Aesthetic Image
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            ) {
                                AsyncImage(
                                    model = img.url,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Spiritual/Aesthetic quote text
                            Text(
                                text = "“$quote”",
                                color = StardustGold,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                lineHeight = 21.sp,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Afirmación grabada en tu subconsciente espiritual.",
                                color = SpiritualLavender.copy(alpha = 0.6f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = { selectedAestheticImage = null },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StardustGold,
                                    contentColor = CosmicBackground
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                            ) {
                                Text(
                                    "Hecho, Así Es ✨",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ======================== VISION BOARD SCREEN ========================
@Composable
fun YoutubeBackgroundPlayer(
    state: YoutubePlayerState
) {
    val context = LocalContext.current
    var lastMediaId by remember { mutableStateOf("") }
    var lastIsPlaying by remember { mutableStateOf(false) }

    val webView = remember {
        android.webkit.WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.domStorageEnabled = true
            settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/100.0.0.0 Safari/537.36"
            setBackgroundColor(0)
            webViewClient = android.webkit.WebViewClient()
        }
    }

    LaunchedEffect(state.currentMediaId, state.isPlaying, state.isPlaylist) {
        val embedUrl = if (state.isPlaylist) {
            "https://www.youtube.com/embed?listType=playlist&list=${state.currentMediaId}&enablejsapi=1&autoplay=1&mute=0&loop=1&playsinline=1"
        } else {
            "https://www.youtube.com/embed/${state.currentMediaId}?enablejsapi=1&autoplay=1&mute=0&loop=1&playsinline=1"
        }

        if (state.isPlaying) {
            if (lastMediaId != state.currentMediaId || !lastIsPlaying) {
                webView.loadUrl(embedUrl)
                lastMediaId = state.currentMediaId
                lastIsPlaying = true
            } else {
                webView.evaluateJavascript("document.querySelector('iframe')?.contentWindow?.postMessage('{\"event\":\"command\",\"func\":\"playVideo\",\"args\":\"\"}', '*');", null)
            }
        } else {
            if (lastIsPlaying) {
                webView.evaluateJavascript("document.querySelector('iframe')?.contentWindow?.postMessage('{\"event\":\"command\",\"func\":\"pauseVideo\",\"args\":\"\"}', '*');", null)
                webView.loadUrl("about:blank")
                lastIsPlaying = false
            }
        }
    }

    Box(modifier = Modifier.size(1.dp)) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun VisionBoardScreen(
    goals: List<ManifestationGoal>,
    onAddGoalClick: () -> Unit,
    onGoalClick: (ManifestationGoal) -> Unit,
    viewModel: VisionViewModel
) {
    var selectedCategoryFilter by remember { mutableStateOf("Todos") }
    val categories = listOf("Todos", "Hogar", "Abundancia", "Amor", "Salud", "Carrera", "Otros")
    val youtubeState by viewModel.youtubeState.collectAsStateWithLifecycle()
    val isEn = viewModel.currentLanguage.collectAsStateWithLifecycle().value == "en"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("vision_board_container")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = if (isEn) "Your Vision Board" else "Tu Vision Board",
                color = CleanWhite,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
            Text(
                text = if (isEn) "Swipe your collage, visualize and reprogram daily 🌟" else "Desliza tu collage, visualiza y reprograma diariamente 🌟",
                color = SpiritualLavender,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Collapsible Subliminal Soundscape controller deck
            var isPlayerExpanded by remember { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (youtubeState.isPlaying) CosmicPink.copy(alpha = 0.6f) else SpiritualLavender.copy(alpha = 0.15f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("youtube_subliminal_player_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isPlayerExpanded = !isPlayerExpanded }
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val infiniteTransition = rememberInfiniteTransition(label = "music_rotation")
                            val rotationAngle by infiniteTransition.animateFloat(
                                initialValue = 0f,
                                targetValue = 360f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(4000, easing = LinearEasing)
                                ),
                                label = "rotation"
                            )

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .graphicsLayer {
                                        if (youtubeState.isPlaying) {
                                            rotationZ = rotationAngle
                                        }
                                    }
                                    .background(
                                        if (youtubeState.isPlaying) CosmicPink.copy(alpha = 0.2f) else SpiritualLavender.copy(alpha = 0.15f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (youtubeState.isPlaying) Icons.Default.MusicNote else Icons.Default.Headset,
                                    contentDescription = "Soundscape status",
                                    tint = if (youtubeState.isPlaying) CosmicPink else SpiritualLavender,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = if (isEn) "Subliminal Soundscape" else "Audios Subliminales",
                                    color = CleanWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (youtubeState.isPlaying) {
                                        if (isEn) "Playing: ${youtubeState.titleEn}" else "Reproduciendo: ${youtubeState.titleEs}"
                                    } else {
                                        if (isEn) "Select a manifestation frequency" else "Selecciona una frecuencia de sintonía"
                                    },
                                    color = if (youtubeState.isPlaying) StardustGold else Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = if (youtubeState.isPlaying) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 200.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (youtubeState.isPlaying) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val animationSpec = infiniteRepeatable<Float>(
                                        animation = tween(600, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                    )
                                    val infiniteTransitionMini = rememberInfiniteTransition(label = "mini_eq")
                                    val h1 by infiniteTransitionMini.animateFloat(3f, 12f, animationSpec, "eq1")
                                    val h2 by infiniteTransitionMini.animateFloat(10f, 3f, animationSpec, "eq2")
                                    val h3 by infiniteTransitionMini.animateFloat(5f, 15f, animationSpec, "eq3")

                                    Box(modifier = Modifier.size(2.dp, h1.dp).background(CosmicPink, CircleShape))
                                    Box(modifier = Modifier.size(2.dp, h2.dp).background(StardustGold, CircleShape))
                                    Box(modifier = Modifier.size(2.dp, h3.dp).background(SpiritualLavender, CircleShape))
                                }
                            }

                            IconButton(
                                onClick = {
                                    viewModel.togglePlay()
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        if (youtubeState.isPlaying) CosmicPink.copy(alpha = 0.2f) else SpiritualLavender.copy(alpha = 0.1f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = if (youtubeState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Quick Toggle Play",
                                    tint = if (youtubeState.isPlaying) CosmicPink else CleanWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Icon(
                                imageVector = if (isPlayerExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                contentDescription = "Expand Soundscape Panel",
                                tint = SpiritualLavender
                            )
                        }
                    }

                    if (isPlayerExpanded) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Divider(color = SpiritualLavender.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (isEn) "QUANTUM AURA VIBE VISUALIZER" else "VISUALIZADOR DE SINTONÍA DE AURA",
                            color = StardustGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .background(CosmicBackground.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp)
                        ) {
                            val animationSpec = infiniteRepeatable<Float>(
                                animation = tween(1200, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            )
                            val infiniteTransitionAura = rememberInfiniteTransition(label = "aura_transition")
                            val h1 by infiniteTransitionAura.animateFloat(10f, 40f, animationSpec, "aura1")
                            val h2 by infiniteTransitionAura.animateFloat(25f, 8f, animationSpec, "aura2")
                            val h3 by infiniteTransitionAura.animateFloat(5f, 35f, animationSpec, "aura3")
                            val h4 by infiniteTransitionAura.animateFloat(30f, 15f, animationSpec, "aura4")
                            val h5 by infiniteTransitionAura.animateFloat(12f, 38f, animationSpec, "aura5")
                            val h6 by infiniteTransitionAura.animateFloat(20f, 10f, animationSpec, "aura6")

                            val activeColor = CosmicPink
                            val idleColor = SpiritualLavender.copy(alpha = 0.3f)

                            for (i in 0..5) {
                                val currentHeight = when(i) {
                                    0 -> h1
                                    1 -> h2
                                    2 -> h3
                                    3 -> h4
                                    4 -> h5
                                    else -> h6
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 3.dp)
                                        .height(if (youtubeState.isPlaying) currentHeight.dp else 4.dp)
                                        .background(
                                            if (youtubeState.isPlaying) {
                                                when(i) {
                                                    0, 5 -> activeColor.copy(alpha = 0.7f)
                                                    1, 4 -> StardustGold
                                                    else -> SpiritualLavender
                                                }
                                            } else idleColor,
                                            CircleShape
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = if (isEn) "Curated Soundscape Presets:" else "Preajustes de Sintonía Cósmica:",
                            color = CosmicPink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        val playerPresets = listOf(
                            Triple("W_HMyYVNo7w", "Theta 432Hz", if (isEn) "Quantum manifestation" else "Conexión cuántica"),
                            Triple("v_b2wG4iUvI", "Miracles 528Hz", if (isEn) "DNA Transformation" else "Milagros sagrados"),
                            Triple("3Zz8m-5sC7c", "Abundance Affs", if (isEn) "Subconscious wealth" else "Riqueza subconsciente"),
                            Triple("Wn_g7A_9M78", "Cosmic Peace", if (isEn) "Deep zen vibe" else "Paz astral zen")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            playerPresets.forEach { (videoId, title, desc) ->
                                val isActive = youtubeState.currentMediaId == videoId && !youtubeState.isPlaylist

                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isActive) CosmicSurfaceVariant else CosmicSurfaceVariant.copy(alpha = 0.35f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isActive) CosmicPink else SpiritualLavender.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            viewModel.playTrack(
                                                mediaId = videoId,
                                                isPlaylist = false,
                                                titleEs = title,
                                                titleEn = title
                                            )
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .widthIn(max = 140.dp)
                                ) {
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isActive) {
                                                Box(modifier = Modifier.size(6.dp).background(CosmicPink, CircleShape))
                                            }
                                            Text(
                                                text = title,
                                                color = if (isActive) CleanWhite else CleanWhite.copy(alpha = 0.7f),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = desc,
                                            color = SpiritualLavender.copy(alpha = 0.6f),
                                            fontSize = 9.sp,
                                            lineHeight = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = youtubeState.urlInput,
                                onValueChange = { viewModel.updateUrlInput(it) },
                                placeholder = {
                                    Text(
                                        if (isEn) "Paste YouTube Playlists or Video link..." else "Pega enlace de Playlists o Video...",
                                        color = CleanWhite.copy(alpha = 0.4f),
                                        fontSize = 11.sp
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CosmicPink,
                                    unfocusedBorderColor = SpiritualLavender.copy(alpha = 0.3f),
                                    focusedTextColor = CleanWhite,
                                    unfocusedTextColor = CleanWhite,
                                    focusedContainerColor = CosmicBackground.copy(alpha = 0.5f),
                                    unfocusedContainerColor = CosmicBackground.copy(alpha = 0.5f)
                                ),
                                trailingIcon = {
                                    if (youtubeState.urlInput.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.updateUrlInput("") }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Limpiar enlace",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    viewModel.submitCustomUrl()
                                },
                                enabled = youtubeState.urlInput.isNotEmpty(),
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        if (youtubeState.urlInput.isNotEmpty()) CosmicPink else SpiritualLavender.copy(alpha = 0.1f),
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = "Play custom URL",
                                    tint = if (youtubeState.urlInput.isNotEmpty()) CosmicBackground else Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }

            // Category filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategoryFilter == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategoryFilter = category },
                        label = { Text(category, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CosmicSurface,
                            labelColor = Color.Gray,
                            selectedContainerColor = SpiritualLavender,
                            selectedLabelColor = CosmicBackground
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = CosmicSurfaceVariant,
                            selectedBorderColor = SpiritualLavender,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            // Filtering goals
            val filteredGoals = if (selectedCategoryFilter == "Todos") {
                goals
            } else {
                goals.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
            }

            if (filteredGoals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "No visions",
                            tint = SpiritualLavender.copy(alpha = 0.6f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Tu Vision Board está en blanco",
                            color = CleanWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "No has agregado manifestaciones para la categoría: $selectedCategoryFilter. Pulsa el botón flotante rosa para agregar tu primer deseo.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            } else {
                // Cascading dual-column pinterest catalog
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredGoals) { goal ->
                        VisionBoardCard(goal = goal, onClick = { onGoalClick(goal) })
                    }
                }
            }
        }

        // Floating action button
        FloatingActionButton(
            onClick = onAddGoalClick,
            containerColor = CosmicPink,
            contentColor = CleanWhite,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_manifestation_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Agregar Visión",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisionBoardCard(
    goal: ManifestationGoal,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("manifestation_card_${goal.id}")
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                AsyncImage(
                    model = goal.imageUrl,
                    contentDescription = goal.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                )

                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Category Tag
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CosmicSurfaceVariant,
                        border = BorderStroke(0.5.dp, SpiritualLavender.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = goal.category.uppercase(),
                            color = SpiritualLavender,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = goal.title,
                        color = CleanWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        minLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    if (goal.dailyReminderTime != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = "Alarm symbol",
                                tint = Color.Gray,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = goal.dailyReminderTime,
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Achieved Gold Indicator Overlay
            if (goal.isAchieved) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(2.dp, StardustGold, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(StardustGold, CircleShape)
                                .size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Manifested check",
                                tint = CosmicBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "¡MANIFESTADO! 🎉",
                            color = StardustGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ======================== GRATITUDE SCREEN ========================
@Composable
fun GratitudeScreen(
    gratitudes: List<GratitudeEntry>,
    goals: List<ManifestationGoal>,
    onAddGratitudeClick: () -> Unit,
    onDeleteGratitude: (GratitudeEntry) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("gratitude_screen_container")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Diario de Gratitud",
                color = CleanWhite,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
            Text(
                text = "Sincroniza tus bendiciones con tus visiones y eleva tu frecuencia 🧘",
                color = SpiritualLavender,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (gratitudes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "No bendiciones",
                            tint = CosmicPink.copy(alpha = 0.6f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Tu Diario Cósmico está esperando",
                            color = CleanWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Agradecer diariamente le señala al universo que ya posees la vibración de tus metas. Pulsa el botón rosa de abajo para registrar tu primera gratitud.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(gratitudes) { entry ->
                        GratitudeCard(
                            entry = entry,
                            associatedGoal = goals.firstOrNull { it.id == entry.linkedGoalId },
                            onDelete = { onDeleteGratitude(entry) }
                        )
                    }
                }
            }
        }

        // Floating action button
        FloatingActionButton(
            onClick = onAddGratitudeClick,
            containerColor = CosmicPink,
            contentColor = CleanWhite,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_gratitude_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Create,
                contentDescription = "Añadir Gratitud",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun GratitudeCard(
    entry: GratitudeEntry,
    associatedGoal: ManifestationGoal?,
    onDelete: () -> Unit
) {
    var showDeleteButton by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.5.dp, CosmicSurfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDeleteButton = !showDeleteButton }
            .testTag("gratitude_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Formatting date
                val format = SimpleDateFormat("dd MMMM, h:mm a", Locale("es", "ES"))
                val timeStr = format.format(Date(entry.timestamp))

                Text(
                    text = timeStr,
                    color = SpiritualLavender,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                // Vibration Icon Badge
                val (vibEmoji, vibColor, vibTag) = when (entry.vibrationRating) {
                    1 -> Triple("🧘", Color(0xFF8CE8FF), "Paz")
                    2 -> Triple("🌸", Color(0xFFFFB3FD), "Armonía")
                    3 -> Triple("❤️", Color(0xFFFF8595), "Amor")
                    4 -> Triple("✨", Color(0xFFFFE073), "Gratitud")
                    else -> Triple("💥", Color(0xFFFF9E73), "Abundancia")
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CosmicSurfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = vibEmoji, fontSize = 11.sp)
                        Text(text = vibTag, color = vibColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                text = "“${entry.content}”",
                color = CleanWhite,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium
            )

            // Associated manifestation goal
            if (associatedGoal != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CosmicSurfaceVariant, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = associatedGoal.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        text = "Vínculo Sincronizado: ${associatedGoal.title}",
                        color = StardustGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(visible = showDeleteButton) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicPink.copy(alpha = 0.15f), contentColor = CosmicPink),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("delete_gratitude_button")
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Eliminar de mi diario", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ======================== DIALOGS ========================

// 1. ADD SUEÑO/MANIFESTATION DIALOG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Hogar") }
    var selectedImageUrl by remember { mutableStateOf(ALINEACION_PRESETS.first().url) }
    var targetDateText by remember { mutableStateOf("") }
    var reminderTimeText by remember { mutableStateOf("") }

    val categories = listOf("Hogar", "Abundancia", "Amor", "Salud", "Carrera", "Otros")
    var hasCustomUrl by remember { mutableStateOf(false) }
    var customUrlText by remember { mutableStateOf("") }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("add_goal_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Alinear Nueva Visión ✨",
                    color = CleanWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // Goal name
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("¿Qué deseas manifestar?", color = SpiritualLavender) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CleanWhite,
                        unfocusedTextColor = CleanWhite,
                        focusedBorderColor = SpiritualLavender,
                        unfocusedBorderColor = CosmicSurfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_goal_title")
                )

                // Description details
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Escríbelo en presente, lleno de detalle...", color = SpiritualLavender) },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CleanWhite,
                        unfocusedTextColor = CleanWhite,
                        focusedBorderColor = SpiritualLavender,
                        unfocusedBorderColor = CosmicSurfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_goal_description")
                )

                // Category Grid Selector
                Text("Categoría Cósmica", color = CleanWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSel = category == cat
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) SpiritualLavender else CosmicSurfaceVariant,
                            border = BorderStroke(0.5.dp, SpiritualLavender.copy(alpha = 0.4f)),
                            modifier = Modifier.clickable { category = cat }
                        ) {
                            Text(
                                text = cat,
                                color = if (isSel) CosmicBackground else CleanWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Image Template selector (Pinterest Collages)
                Text("Previsualizaciones de Pinterest", color = CleanWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ALINEACION_PRESETS.forEach { preset ->
                        val isCurr = selectedImageUrl == preset.url && !hasCustomUrl
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isCurr) 3.dp else 1.dp,
                                    color = if (isCurr) StardustGold else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedImageUrl = preset.url
                                    hasCustomUrl = false
                                }
                        ) {
                            AsyncImage(
                                model = preset.url,
                                contentDescription = preset.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(Color.Black.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    preset.title.take(8),
                                    color = CleanWhite,
                                    fontSize = 8.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Custom URL Switch
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.clickable { hasCustomUrl = !hasCustomUrl }
                ) {
                    Checkbox(
                        checked = hasCustomUrl,
                        onCheckedChange = { hasCustomUrl = it },
                        colors = CheckboxDefaults.colors(checkedColor = CosmicPink)
                    )
                    Text("Usar enlace PIN de Pinterest personalizado", color = CleanWhite, fontSize = 12.sp)
                }

                if (hasCustomUrl) {
                    OutlinedTextField(
                        value = customUrlText,
                        onValueChange = { customUrlText = it },
                        label = { Text("Pega el enlace de la imagen (.png, .jpg)...", color = SpiritualLavender) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CleanWhite,
                            unfocusedTextColor = CleanWhite,
                            focusedBorderColor = SpiritualLavender,
                            unfocusedBorderColor = CosmicSurfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_url_input")
                    )
                }

                // Targets and reminders row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Target date field
                    OutlinedTextField(
                        value = targetDateText,
                        onValueChange = { targetDateText = it },
                        label = { Text("Fecha Meta YYYY-MM-DD", color = SpiritualLavender) },
                        singleLine = true,
                        placeholder = { Text("2027-12-31", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CleanWhite,
                            unfocusedTextColor = CleanWhite,
                            focusedBorderColor = SpiritualLavender,
                            unfocusedBorderColor = CosmicSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_target_date")
                    )

                    // Reminder hour field
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.CenterVertically)
                    ) {
                        Button(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, hr, min ->
                                        reminderTimeText = String.format("%02d:%02d", hr, min)
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    true
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("select_reminder_time")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Alineación:", color = SpiritualLavender, fontSize = 10.sp)
                                Text(
                                    text = if (reminderTimeText.isEmpty()) "Hora Remota ⏰" else "⏰ $reminderTimeText h",
                                    color = CleanWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Soltar", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (title.isNotEmpty()) {
                                val url = if (hasCustomUrl && customUrlText.isNotEmpty()) customUrlText else selectedImageUrl
                                val date = if (targetDateText.isNotEmpty()) targetDateText else "2027-12-31"
                                val time = if (reminderTimeText.isNotEmpty()) reminderTimeText else null
                                onConfirm(title, desc, category, url, date, time)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicPink),
                        shape = RoundedCornerShape(12.dp),
                        enabled = title.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_add_goal_button")
                    ) {
                        Text("Manifestar", fontWeight = FontWeight.Bold, color = CleanWhite)
                    }
                }
            }
        }
    }
}

// 2. DETALLE SUEÑO DIALOG
@Composable
fun GoalDetailDialog(
    goal: ManifestationGoal,
    onDismiss: () -> Unit,
    onToggleAchieved: (Boolean) -> Unit,
    onRegenerateAffirmation: () -> Unit,
    onUpdateReminder: (String?) -> Unit,
    onDelete: () -> Unit
) {
    var isAchieved by remember { mutableStateOf(goal.isAchieved) }
    var configuredReminder by remember { mutableStateOf<String?>(goal.dailyReminderTime) }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("goal_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Large styled Header Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = goal.imageUrl,
                        contentDescription = "Details visualization image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                )
                            )
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CosmicPink,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = goal.category.uppercase(),
                            color = CleanWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = "Meta: ${goal.targetDate}",
                        color = StardustGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    )
                }

                // Title and description
                Text(
                    text = goal.title,
                    color = CleanWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 28.sp
                )

                Text(
                    text = goal.description,
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                // Divider line
                HorizontalDivider(color = CosmicSurfaceVariant, thickness = 1.dp)

                // AI Generated Affirmation Card with regeneration trigger
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CosmicSurfaceVariant, RoundedCornerShape(16.dp))
                        .border(1.dp, SpiritualLavender.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Star",
                                tint = StardustGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Afirmación de Manifestación (Gemini)",
                                color = SpiritualLavender,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        IconButton(
                            onClick = onRegenerateAffirmation,
                            modifier = Modifier
                                .testTag("regenerate_ai_affirmation")
                                .size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = "Regenarar con IA",
                                tint = StardustGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = "“${goal.customAffirmation}”",
                        color = StardustGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Achieved Manifested Toggle Frame
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CosmicSurfaceVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🎉", fontSize = 20.sp)
                        Column {
                            Text("¿Sintonizado / Manifestado?", color = CleanWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Maquetar como cumplido con destellos de oro", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = isAchieved,
                        onCheckedChange = {
                            isAchieved = it
                            onToggleAchieved(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = StardustGold,
                            checkedTrackColor = CosmicPink
                        )
                    )
                }

                // Daily reminder alert config
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CosmicSurfaceVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Recordación Diaria ⏰", color = CleanWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (configuredReminder != null) "Vibración pactada a las $configuredReminder h" else "Desactivado",
                            color = if (configuredReminder != null) CosmicPink else Color.Gray,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (configuredReminder != null) {
                            IconButton(onClick = {
                                configuredReminder = null
                                onUpdateReminder(null)
                            }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Disable reminder", tint = Color.LightGray)
                            }
                        }

                        Button(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, hr, min ->
                                        val formatted = String.format("%02d:%02d", hr, min)
                                        configuredReminder = formatted
                                        onUpdateReminder(formatted)
                                    },
                                    12, 0, true
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicSurface),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (configuredReminder == null) "Habilitar" else "Editar", fontSize = 11.sp)
                        }
                    }
                }

                // Delete or close boundaries
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .testTag("delete_vision_button")
                            .background(Color.Red.copy(alpha = 0.15f), CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = SpiritualLavender, contentColor = CosmicBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("close_detail_button")
                    ) {
                        Text("Cerrar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 3. ADD DIARIO DE GRATITUD DIALOG
@Composable
fun AddGratitudeDialog(
    availableGoals: List<ManifestationGoal>,
    onDismiss: () -> Unit,
    onConfirm: (String, Int?, Int) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var selectedLinkedGoalId by remember { mutableStateOf<Int?>(null) }
    var vibrationRating by remember { mutableStateOf(3) } // 1 to 5 values

    // Expand dropdown state
    var showGoalDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("add_gratitude_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Anotar en mi Diario Cósmico 🌸",
                    color = CleanWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // Gratitude expression input
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("¿Qué gran bendición agradeces hoy?", color = SpiritualLavender) },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CleanWhite,
                        unfocusedTextColor = CleanWhite,
                        focusedBorderColor = SpiritualLavender,
                        unfocusedBorderColor = CosmicSurfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_gratitude_content")
                )

                // Vibration choice
                Text(
                    text = "Frecuencia de Vibración",
                    color = CleanWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val vibrationSettings = listOf(
                        1 to "🧘 Paz",
                        2 to "🌸 Arm.",
                        3 to "❤️ Amor",
                        4 to "✨ Grat.",
                        5 to "💥 Abund."
                    )

                    vibrationSettings.forEach { (rating, text) ->
                        val isCurr = vibrationRating == rating
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCurr) StardustGold else CosmicSurfaceVariant,
                            border = BorderStroke(0.5.dp, StardustGold.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clickable { vibrationRating = rating }
                                .weight(1f)
                                .padding(2.dp)
                        ) {
                            Text(
                                text = text,
                                color = if (isCurr) CosmicBackground else CleanWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                // Linking vision target option selection
                Text(
                    text = "Sincronizar con un Sueño del Vision Board (Opcional)",
                    color = CleanWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                if (availableGoals.isEmpty()) {
                    Text(
                        "No tienes metas activas aún. Tu gratitud flotará de forma libre ✨",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                } else {
                    val currentlySelected = availableGoals.firstOrNull { it.id == selectedLinkedGoalId }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showGoalDropdown = !showGoalDropdown },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentlySelected?.title ?: "Ningún Sueño (Gratitud Libre)",
                                    color = if (currentlySelected != null) StardustGold else Color.LightGray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = if (showGoalDropdown) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = SpiritualLavender
                                )
                            }
                        }

                        if (showGoalDropdown) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CosmicSurface,
                                border = BorderStroke(1.dp, CosmicSurfaceVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 44.dp)
                                    .border(1.dp, CosmicSurfaceVariant, RoundedCornerShape(12.dp))
                                    .align(Alignment.TopStart)
                                    .zIndex(10f)
                            ) {
                                Column(modifier = Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState())) {
                                    // Option to clear/none
                                    Text(
                                        text = "Ninguno (Gratitud Libre)",
                                        color = Color.LightGray,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedLinkedGoalId = null
                                                showGoalDropdown = false
                                            }
                                            .padding(12.dp)
                                    )
                                    HorizontalDivider(color = CosmicSurfaceVariant)

                                    availableGoals.forEach { goal ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedLinkedGoalId = goal.id
                                                    showGoalDropdown = false
                                                }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            AsyncImage(
                                                model = goal.imageUrl,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                            Text(
                                                text = goal.title,
                                                color = CleanWhite,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        HorizontalDivider(color = CosmicSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (content.isNotEmpty()) {
                                onConfirm(content, selectedLinkedGoalId, vibrationRating)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicPink),
                        enabled = content.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_add_gratitude_button")
                    ) {
                        Text("Registrar", fontWeight = FontWeight.Bold, color = CleanWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun UserProfileScreen(viewModel: com.example.ui.viewmodel.VisionViewModel) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isEn = viewModel.currentLanguage.collectAsStateWithLifecycle().value == "en"
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    
    // Local dialog edit state
    var isEditDialogExpanded by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editBio by remember { mutableStateOf("") }
    var editStyle by remember { mutableStateOf("") }
    var editStyleSample by remember { mutableStateOf("") }

    // Local state to add image
    var isAddImageDialogExpanded by remember { mutableStateOf(false) }
    var newImageUrl by remember { mutableStateOf("") }

    val presetImages = listOf(
        "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?fit=crop&w=600&q=80",
        "https://images.unsplash.com/photo-1502082553048-f009c37129b9?fit=crop&w=600&q=80",
        "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?fit=crop&w=600&q=80",
        "https://images.unsplash.com/photo-1534447677768-be436bb09401?fit=crop&w=600&q=80",
        "https://images.unsplash.com/photo-1519681393784-d120267933ba?fit=crop&w=600&q=80"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("user_profile_screen_container")
    ) {
        // Upper Title block
        Text(
            text = if (isEn) "Your Cosmic Account" else "Tu Cuenta Cósmica",
            color = CleanWhite,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )
        Text(
            text = if (isEn) "Sync your style, gallery and check your alignment with Gemini" else "Sincroniza tu estilo, galería personal y recibe consejos de Gemini",
            color = SpiritualLavender,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Profile Detail Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Avatar using first image from gallery or a nice default gradient
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(CosmicPink, StardustGold))),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileState.personalImages.isNotEmpty()) {
                            AsyncImage(
                                model = profileState.personalImages.first(),
                                contentDescription = "Profile picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = profileState.name.take(1).uppercase(),
                                color = CosmicBackground,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profileState.name,
                            color = CleanWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEn) "Vibe: ${profileState.languageStyle}" else "Sintonía: ${profileState.languageStyle}",
                            color = CosmicPink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Edit Profile button
                    IconButton(
                        onClick = {
                            editName = profileState.name
                            editBio = profileState.bio
                            editStyle = profileState.languageStyle
                            editStyleSample = profileState.customStyleSample
                            isEditDialogExpanded = true
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(SpiritualLavender.copy(alpha = 0.12f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = CleanWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = SpiritualLavender.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isEn) "MANIFESTATION INTENT" else "PROPÓSITO DE MANIFESTACIÓN",
                    color = StardustGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "\"${profileState.bio}\"",
                    color = CleanWhite.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isEn) "MY PERSONAL LANGUAGE STYLE" else "MI ESTILO DE LENGUAJE PERSONAL",
                    color = SpiritualLavender,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = profileState.customStyleSample,
                    color = CleanWhite.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Section: Personal Manifestation Images Card list
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Text(
                text = if (isEn) "Manifestation Pictures" else "Mis Imágenes de Manifestación",
                color = CleanWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = {
                    newImageUrl = ""
                    isAddImageDialogExpanded = true
                },
                modifier = Modifier
                    .size(36.dp)
                    .background(CosmicPink.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar imagen",
                    tint = CosmicPink,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (profileState.personalImages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .background(CosmicSurface.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .border(BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.1f)), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isEn) "No custom images added. Tap '+' to add yours!" else "Sin imágenes agregadas. ¡Toca '+' para agregar tus visiones!",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        } else {
            // Horizontal scroll row to display personal manifestation pictures
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                profileState.personalImages.forEach { imageUrl ->
                    Box(
                        modifier = Modifier
                            .size(115.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.15f)), RoundedCornerShape(18.dp))
                    ) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Personal manifestation dream image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Trash button overlays in the corner
                        IconButton(
                            onClick = { viewModel.removePersonalImage(imageUrl) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(28.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar de galería",
                                tint = Color.LightGray,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Gemini AI Alignment Coach Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, CosmicPink.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(CosmicPink.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI alignments",
                            tint = CosmicPink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isEn) "Gemini Aligned Partner" else "Alineador Cuántico Gemini AI",
                            color = CleanWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEn) "Communicates in your exact personal style!" else "¡Se comunica con tu mismo estilo literal!",
                            color = StardustGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (profileState.aiAlignmentAdvice.isNotEmpty()) {
                    Text(
                        text = profileState.aiAlignmentAdvice,
                        color = CleanWhite.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier
                            .background(CosmicBackground.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicBackground.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isEn) "Tap below to let Gemini analyze your alignment and learn your speech tone!" else "Toca el botón inferior para que Gemini aprenda tu tono y analice tu nivel de sintonía cósmica.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.generateAiAlignmentAdvice() },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicPink),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !profileState.isAnalyzing,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("gemini_alignment_coach_button")
                ) {
                    if (profileState.isAnalyzing) {
                        CircularProgressIndicator(
                            color = CosmicBackground,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEn) "Quantum Reading Aura..." else "Leyendo Frecuencias...",
                            color = CosmicBackground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Synthesize advice",
                            tint = CosmicBackground,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEn) "Analyze My Alignment & Style" else "Analizar mi Sintonía y Estilo",
                            color = CosmicBackground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Card section: Account Management Modifications
        Text(
            text = if (isEn) "Account settings" else "Ajustes de la cuenta",
            color = CleanWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Change language direct action row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = "Language", tint = SpiritualLavender)
                        Text(
                            text = if (isEn) "English interface active" else "Idioma de la interfaz",
                            color = CleanWhite,
                            fontSize = 13.sp
                        )
                    }

                    Switch(
                        checked = !isEn,
                        onCheckedChange = { isSpanish ->
                            viewModel.setLanguage(if (isSpanish) "es" else "en")
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CosmicPink,
                            checkedTrackColor = CosmicPink.copy(alpha = 0.4f),
                            uncheckedThumbColor = SpiritualLavender,
                            uncheckedTrackColor = SpiritualLavender.copy(alpha = 0.3f)
                        )
                    )
                }

                HorizontalDivider(color = SpiritualLavender.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 4.dp))

                // Track mock stats toggle / reset login action
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.RestartAlt, contentDescription = "Reset data", tint = SpiritualLavender)
                        Column {
                            Text(
                                text = if (isEn) "Reset stats" else "Restablecer historial",
                                color = CleanWhite,
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (isEn) "Clears check-in count safely" else "Reinicia días de visión y aura",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.resetLoginDays() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = if (isEn) "Reset" else "Reiniciar",
                            color = Color.Red,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(color = SpiritualLavender.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 4.dp))

                // Developer actions mockup values
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Timeline, contentDescription = "Add day", tint = SpiritualLavender)
                        Column {
                            Text(
                                text = if (isEn) "Fulfill mock active day" else "Simular día de sintonía",
                                color = CleanWhite,
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (isEn) "Increments metrics streak" else "Aumenta la racha diaria de inmediato",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.addMockLoginDay() },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = "+1 Día",
                            color = CleanWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Modal dialog for EDIT PROFILE
    if (isEditDialogExpanded) {
        AlertDialog(
            onDismissRequest = { isEditDialogExpanded = false },
            containerColor = CosmicSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = if (isEn) "Update Account details" else "Modificar Cuenta Cósmica",
                    color = CleanWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text(if (isEn) "Display Name" else "Nombre para mostrar", color = SpiritualLavender) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicPink,
                            unfocusedBorderColor = SpiritualLavender.copy(alpha = 0.3f),
                            focusedTextColor = CleanWhite,
                            unfocusedTextColor = CleanWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text(if (isEn) "Overall Manifestation" else "Propósito a Manifestar", color = SpiritualLavender) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicPink,
                            unfocusedBorderColor = SpiritualLavender.copy(alpha = 0.3f),
                            focusedTextColor = CleanWhite,
                            unfocusedTextColor = CleanWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Styles select buttons
                    Column {
                        Text(
                            text = if (isEn) "Communication Tone / Language style:" else "Estilo de Copiloto / Tono:",
                            color = CosmicPink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                        ) {
                            listOf("Místico y Elevado", "Científico", "Poético", "Directo", "Personalizado").forEach { tone ->
                                val isSelected = editStyle == tone
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) CosmicPink else CosmicSurfaceVariant,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            editStyle = tone
                                            when(tone) {
                                                "Místico y Elevado" -> editStyleSample = "Decreto en presente, agradezco cada milagro cuántico, abro mis brazos con fe cósmica y luz."
                                                "Científico" -> editStyleSample = "Sintonía de frecuencias cerebrales ondas theta. Enfoque neuroplástico, reprogramación cognitiva empírica y coherencia cardíaca."
                                                "Poético" -> editStyleSample = "Soy agua del río celestial recibiendo el susurro dorado de las estrellas. Atesoro el latido de la creación en mi alma."
                                                "Directo" -> editStyleSample = "Tengo metas caras y las voy a conseguir hoy. Sencillo, pragmático, enfocado, audaz y sumamente exitoso."
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = tone,
                                        color = if (isSelected) CosmicBackground else CleanWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editStyleSample,
                        onValueChange = { editStyleSample = it },
                        label = { Text(if (isEn) "Speak like this (Tono de guía)" else "Patrón de Lenguaje (Sé breve o escribe tu frase)", color = SpiritualLavender) },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicPink,
                            unfocusedBorderColor = SpiritualLavender.copy(alpha = 0.3f),
                            focusedTextColor = CleanWhite,
                            unfocusedTextColor = CleanWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank() && editBio.isNotBlank()) {
                            viewModel.updateProfile(
                                name = editName,
                                bio = editBio,
                                langStyle = editStyle,
                                customStyleSample = editStyleSample
                            )
                            isEditDialogExpanded = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicPink)
                ) {
                    Text(text = if (isEn) "Save Changes" else "Guardar Cambios", color = CosmicBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isEditDialogExpanded = false }) {
                    Text(text = if (isEn) "Cancel" else "Cancelar", color = SpiritualLavender)
                }
            }
        )
    }

    // Modal dialog for ADD IMAGE
    if (isAddImageDialogExpanded) {
        AlertDialog(
            onDismissRequest = { isAddImageDialogExpanded = false },
            containerColor = CosmicSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = if (isEn) "Add Vision Image" else "Cargar Imagen de Visión",
                    color = CleanWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isEn) "Paste an Unsplash or web address below, or choose a beautiful aesthetic universe preset:" else "Pega una dirección web libre (Unsplash, etc.) o haz clic para seleccionar uno de nuestros majestuosos preajustes cósmicos:",
                        color = SpiritualLavender,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    OutlinedTextField(
                        value = newImageUrl,
                        onValueChange = { newImageUrl = it },
                        placeholder = { Text("https://example.com/photo.jpg", color = Color.Gray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicPink,
                            unfocusedBorderColor = SpiritualLavender.copy(alpha = 0.3f),
                            focusedTextColor = CleanWhite,
                            unfocusedTextColor = CleanWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Presets container
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    ) {
                        presetImages.forEachIndexed { idx, url ->
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (newImageUrl == url) 2.dp else 1.dp,
                                        color = if (newImageUrl == url) CosmicPink else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { newImageUrl = url }
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Cosmic preset Option $idx",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newImageUrl.isNotBlank()) {
                            viewModel.addPersonalImage(newImageUrl)
                            isAddImageDialogExpanded = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicPink)
                ) {
                    Text(text = if (isEn) "Add" else "Añadir Visión", color = CosmicBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddImageDialogExpanded = false }) {
                    Text(text = if (isEn) "Cancel" else "Cancelar", color = SpiritualLavender)
                }
            }
        )
    }
}

@Composable
fun CloseToMeScreen(viewModel: com.example.ui.viewmodel.VisionViewModel) {
    val closeToMeState by viewModel.closeToMeState.collectAsStateWithLifecycle()
    val isEn = viewModel.currentLanguage.collectAsStateWithLifecycle().value == "en"
    var cityInput by remember { mutableStateOf(closeToMeState.selectedCity) }
    
    // Automatically fetch if recommendations are empty
    LaunchedEffect(Unit) {
        if (closeToMeState.recommendations.isEmpty()) {
            viewModel.generateCloseToMePlans()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("close_to_me_screen_container")
    ) {
        // Title
        Text(
            text = if (isEn) "Close to Me" else "Cerca de Mí",
            color = CleanWhite,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )
        Text(
            text = if (isEn) "Find real-world spots, plans and routines in your area that resonate with your Vision Board."
                   else "Encuentra cafeterías, estudios, planes prácticos y rutinas cerca de ti que resuenen con tu Vision Board.",
            color = SpiritualLavender,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // City Search Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isEn) "SET YOUR CURRENT LOCATION / CITY" else "ESTABLECE TU UBICACIÓN / CIUDAD",
                    color = StardustGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = cityInput,
                        onValueChange = { 
                            cityInput = it
                            viewModel.changeCloseToMeCity(it)
                        },
                        placeholder = { Text(text = "Ej: Madrid, Miami, Bogotá...", color = Color.Gray, fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicPink,
                            unfocusedBorderColor = SpiritualLavender.copy(alpha = 0.2f),
                            focusedTextColor = CleanWhite,
                            unfocusedTextColor = CleanWhite
                        ),
                        modifier = Modifier.weight(1f).height(54.dp)
                    )

                    Button(
                        onClick = { viewModel.generateCloseToMePlans() },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicPink),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(54.dp),
                        enabled = !closeToMeState.isLoading
                    ) {
                        if (closeToMeState.isLoading) {
                            CircularProgressIndicator(color = CosmicBackground, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = CosmicBackground)
                        }
                    }
                }
            }
        }

        // Recommendations List Section
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        ) {
            Text(
                text = if (isEn) "High Frequency Alignment Plans" else "Planes de Sintonía Frecuencial",
                color = CleanWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(imageVector = Icons.Default.Explore, contentDescription = "Explore Vibe", tint = CosmicPink, modifier = Modifier.size(18.dp))
        }

        if (closeToMeState.isLoading && closeToMeState.recommendations.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = CosmicPink, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEn) "Consulting celestial location coordinates..." else "Consultando coordenadas celestiales locales...",
                        color = SpiritualLavender,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            if (closeToMeState.error != null) {
                Text(
                    text = closeToMeState.error ?: "",
                    color = StardustGold.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                closeToMeState.recommendations.forEach { plan ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val icon = when (plan.recommendationType) {
                                        "Lugar" -> Icons.Default.Place
                                        "Rutina" -> Icons.Default.DirectionsWalk
                                        else -> Icons.Default.Stars
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(CosmicPink.copy(alpha = 0.15f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = plan.recommendationType,
                                            tint = CosmicPink,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = plan.recommendationType.uppercase(),
                                        color = CosmicPink,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(StardustGold.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = plan.energyRating,
                                        color = StardustGold,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = plan.title,
                                color = CleanWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = plan.description,
                                color = CleanWhite.copy(alpha = 0.75f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(36.dp))
    }
}

@Composable
fun CelestialChatScreen(viewModel: com.example.ui.viewmodel.VisionViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val isEn = viewModel.currentLanguage.collectAsStateWithLifecycle().value == "en"
    
    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Initialize chat if empty
    LaunchedEffect(Unit) {
        viewModel.initChatIfEmpty()
    }

    // Scroll automatically to bottom when messages list size changes
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("celestial_chat_screen_container")
    ) {
        // Custom Cosmic Header with clear button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(CosmicPink.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = "Cloud AI Chat",
                        tint = CosmicPink,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isEn) "Celestial Cloud Help" else "Guía Estelar de las Nubes",
                        color = CleanWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isEn) "Co-creative law of attraction partner" else "Sintonizadora cuántica de intenciones",
                        color = SpiritualLavender,
                        fontSize = 11.sp
                    )
                }
            }

            IconButton(
                onClick = { viewModel.clearChat() },
                modifier = Modifier
                    .size(36.dp)
                    .background(CosmicSurfaceVariant, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Limpiar chat",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        HorizontalDivider(color = SpiritualLavender.copy(alpha = 0.1f))

        // Quick action presets row
        val presets = if (isEn) {
            listOf("💡 Manifest faster", "✨ Today's affirmation", "🧘 Daily routine idea")
        } else {
            listOf("💡 Manifestar más rápido", "✨ Afirmación de hoy", "🧘 Rutina del día")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 10.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { preset ->
                Box(
                    modifier = Modifier
                        .background(CosmicSurface, RoundedCornerShape(12.dp))
                        .border(BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.1f)), RoundedCornerShape(12.dp))
                        .clickable {
                            val questionText = when (preset) {
                                "💡 Manifest faster", "💡 Manifestar más rápido" -> {
                                    if (isEn) "Tell me beautiful ideas to materialize my Pinterest Vision Board goals much faster!"
                                    else "¡Dame ideas hermosas para materializar las metas de mi Vision Board de Pinterest mucho más rápido!"
                                }
                                "✨ Today's affirmation", "✨ Afirmación de hoy" -> {
                                    if (isEn) "Give me a custom daily decree that reflects my current bio and profile style."
                                    else "Dame un decreto diario y personalizado según mi propósito y estilo."
                                }
                                else -> {
                                    if (isEn) "Suggest a high-frequency morning or evening routine aligned with my current goals."
                                    else "Sugiéreme una rutina de alta frecuencia alineada con mis metas activas."
                                }
                            }
                            viewModel.sendChatMessage(questionText)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = preset,
                        color = CleanWhite.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Message List Scroll
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(chatMessages) { message ->
                val alignEnd = message.isUser
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
                ) {
                    if (!alignEnd) {
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp, top = 4.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(CosmicPink, StardustGold))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = "AI Companion",
                                tint = CosmicBackground,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (alignEnd) CosmicPink else CosmicSurface
                        ),
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (alignEnd) 16.dp else 4.dp,
                            bottomEnd = if (alignEnd) 4.dp else 16.dp
                        ),
                        border = if (alignEnd) null else BorderStroke(1.dp, SpiritualLavender.copy(alpha = 0.1f)),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = message.text,
                                color = if (alignEnd) CosmicBackground else CleanWhite,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(CosmicPink, StardustGold))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = "AI Companion",
                                tint = CosmicBackground,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.widthIn(max = 100.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = CosmicPink,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "...", color = SpiritualLavender, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Send Input Section
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(CosmicSurface)
                .navigationBarsPadding()
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = {
                    Text(
                        text = if (isEn) "Ask Celestial Cloud..." else "Consúltale a la Nube cuántica...",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CosmicPink,
                    unfocusedBorderColor = SpiritualLavender.copy(alpha = 0.15f),
                    focusedTextColor = CleanWhite,
                    unfocusedTextColor = CleanWhite
                ),
                modifier = Modifier.weight(1f).heightIn(max = 100.dp)
            )

            IconButton(
                onClick = {
                    if (textInput.isNotBlank()) {
                        viewModel.sendChatMessage(textInput)
                        textInput = ""
                    }
                },
                enabled = !isChatLoading,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isChatLoading) Color.Gray.copy(alpha = 0.3f) else CosmicPink)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = CosmicBackground,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun GlobalMiniPlayer(viewModel: com.example.ui.viewmodel.VisionViewModel) {
    val youtubeState by viewModel.youtubeState.collectAsStateWithLifecycle()
    val isEn = viewModel.currentLanguage.collectAsStateWithLifecycle().value == "en"
    var showTrackChooser by remember { mutableStateOf(false) }

    val playerPresets = listOf(
        Triple("W_HMyYVNo7w", "Theta 432Hz", if (isEn) "Quantum connection" else "Conexión cuántica"),
        Triple("v_b2wG4iUvI", "Miracles 528Hz", if (isEn) "Sacred miracles" else "Milagros sagrados"),
        Triple("3Zz8m-5sC7c", "Abundance Affs", if (isEn) "Subconscious wealth" else "Riqueza subconsciente"),
        Triple("Wn_g7A_9M78", "Cosmic Peace", if (isEn) "Deep zen vibe" else "Paz astral zen")
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = CosmicSurface.copy(alpha = 0.95f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (youtubeState.isPlaying) CosmicPink.copy(alpha = 0.40f) else SpiritualLavender.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .testTag("global_mini_player_card")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Left Part: Status & Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(if (youtubeState.isPlaying) CosmicPink.copy(alpha = 0.15f) else SpiritualLavender.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (youtubeState.isPlaying) Icons.Default.MusicNote else Icons.Default.MusicOff,
                            contentDescription = "Music State",
                            tint = if (youtubeState.isPlaying) CosmicPink else SpiritualLavender,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(modifier = Modifier.widthIn(max = 160.dp)) {
                        Text(
                            text = if (youtubeState.isPlaying) {
                                if (isEn) "Playing: ${youtubeState.titleEn}" else "Sonando: ${youtubeState.titleEs}"
                            } else {
                                if (isEn) "Subliminal Frequency" else "Frecuencia Subliminal"
                            },
                            color = CleanWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (youtubeState.isPlaying) {
                                if (isEn) "Reprogramming energy..." else "Reprogramando energía..."
                            } else {
                                if (isEn) "Activate manifestation sound" else "Activa audio dándole play"
                            },
                            color = SpiritualLavender.copy(alpha = 0.65f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right Part: Play/Pause and Options Toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { showTrackChooser = !showTrackChooser },
                        modifier = Modifier.size(32.dp).background(CosmicSurfaceVariant.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = "Choose Track",
                            tint = StardustGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (youtubeState.isPlaying) {
                                viewModel.setPlaying(false)
                            } else {
                                if (youtubeState.currentMediaId.isEmpty()) {
                                    // Default Play
                                    viewModel.playTrack("W_HMyYVNo7w", false, "Theta 432Hz", "Theta 432Hz")
                                } else {
                                    viewModel.setPlaying(true)
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (youtubeState.isPlaying) CosmicPink else CosmicPink.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (youtubeState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play Control",
                            tint = if (youtubeState.isPlaying) CosmicBackground else CleanWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Expandable Track Chooser Selection Cards
            AnimatedVisibility(
                visible = showTrackChooser,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = SpiritualLavender.copy(alpha = 0.08f), modifier = Modifier.padding(bottom = 8.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        playerPresets.forEach { (videoId, title, desc) ->
                            val isActive = youtubeState.currentMediaId == videoId
                            
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isActive) CosmicSurfaceVariant else CosmicSurfaceVariant.copy(alpha = 0.3f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) CosmicPink else SpiritualLavender.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.playTrack(videoId, false, title, title)
                                        showTrackChooser = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Column {
                                    Text(
                                        text = title,
                                        color = if (isActive) CosmicPink else CleanWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = desc,
                                        color = SpiritualLavender.copy(alpha = 0.5f),
                                        fontSize = 8.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

