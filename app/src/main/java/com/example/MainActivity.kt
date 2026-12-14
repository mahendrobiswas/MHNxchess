package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.sin

// Message class representation
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String, // "user" or "cosmo"
    val text: String,
    val timestamp: String
)

// Dynamic Star representing interstellar particle field
data class CosmicStar(
    val xPct: Float,    // percentage-based for universal scaling
    val yPct: Float,
    val baseRadius: Float,
    val twinkleSpeed: Float,
    val baseAlpha: Float
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = DeepSpaceBlack
                ) { innerPadding ->
                    CosmoAppHost(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CosmoAppHost(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // 1. Loader & Initialization states
    var loadingProgress by remember { mutableStateOf(0.0f) }
    var loadingText by remember { mutableStateOf("Initializing interstellar telemetry...") }
    var isLoaded by remember { mutableStateOf(false) }

    // 2. Main Workspace fields
    var activeTab by remember { mutableStateOf("chat") } // "chat", "lab", "vitals"
    val chatMessages = remember { mutableStateListOf<ChatMessage>() }
    var promptInText by remember { mutableStateOf("") }
    var isResponding by remember { mutableStateOf(false) }
    var temperatureSetting by remember { mutableStateOf(0.7f) }
    var totalRequestsMade by remember { mutableStateOf(0) }
    var averageLatencyMs by remember { mutableStateOf(0L) }

    // Initialize loaded list with welcome greeting
    LaunchedEffect(Unit) {
        if (chatMessages.isEmpty()) {
            chatMessages.add(
                ChatMessage(
                    sender = "cosmo",
                    text = "🌌 Welcome to CosmoAI Workspace, pilot! I am your celestial synaptic assistant. Request intelligence, cosmic narratives, code assistance, or select an experiment in the Creative Lab above! \n\n(বাংলাতেও কথা বলতে পারি, যা চান আমাকে জিজ্ঞাসা করুন!)",
                    timestamp = getFormattedTime()
                )
            )
        }
    }

    // 1. Loading Telemetry Logic (Milestones)
    LaunchedEffect(Unit) {
        val milestones = listOf(
            0.0f to "🌌 Synchronizing orbital telemetry...",
            0.2f to "🧠 Calibrating synaptic AI neural nodes...",
            0.4f to "📡 Directing handshake credentials toward Gemini core...",
            0.65f to "💫 Mapping cosmic responsive UI layout components...",
            0.85f to "🛰️ Injecting secret API headers with safety filters...",
            0.98f to "✨ Engine ignition successful. System is ready!"
        )

        for (milestone in milestones) {
            val startVal = loadingProgress
            val targetVal = milestone.first
            loadingText = milestone.second
            // Animate transition smoothly
            val steps = 15
            for (i in 1..steps) {
                loadingProgress = startVal + (targetVal - startVal) * (i.toFloat() / steps)
                delay(30)
            }
            delay(150)
        }
        loadingProgress = 1.0f
        delay(400)
        isLoaded = true
    }

    // 2. High-Performance Twisted Particle Starfield Background
    val starsSequence = remember {
        List(70) {
            CosmicStar(
                xPct = java.util.Random().nextFloat(),
                yPct = java.util.Random().nextFloat(),
                baseRadius = 1f + java.util.Random().nextFloat() * 2f,
                twinkleSpeed = 0.5f + java.util.Random().nextFloat() * 1.5f,
                baseAlpha = 0.2f + java.util.Random().nextFloat() * 0.7f
            )
        }
    }

    // Custom tick controller for glowing/twinkling background
    var starTimeStep by remember { mutableStateOf(0f) }
    LaunchedEffect(key1 = isLoaded) {
        while (true) {
            starTimeStep += 0.05f
            delay(50)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSpaceBlack)
            .drawBehind {
                // Drawing continuous glowing particle starfield
                starsSequence.forEach { star ->
                    val x = star.xPct * size.width
                    val y = star.yPct * size.height
                    val sinIntensity = sin(starTimeStep * star.twinkleSpeed + star.xPct * 100)
                    val currentAlpha = (star.baseAlpha * (0.4f + 0.6f * sinIntensity)).coerceIn(0.1f, 1.0f)
                    val starColor = if (star.twinkleSpeed > 1.2f) NeonCyan else StarryWhite

                    drawCircle(
                        color = starColor.copy(alpha = currentAlpha),
                        radius = star.baseRadius,
                        center = Offset(x, y)
                    )
                }
            }
    ) {

        // --- ANIMATED LOADING OVERLAY SCREEN ---
        AnimatedVisibility(
            visible = !isLoaded,
            enter = fadeIn(),
            exit = shrinkOut(animationSpec = tween(600)) + fadeOut(animationSpec = tween(500))
        ) {
            CosmicLoadingScreen(
                progress = loadingProgress,
                statusText = loadingText,
                onSkip = { isLoaded = true }
            )
        }

        // --- MAIN WORKSPACE VIEW HUB ---
        AnimatedVisibility(
            visible = isLoaded,
            enter = fadeIn(animationSpec = tween(600, delayMillis = 100)) + scaleIn(initialScale = 0.95f),
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Cosmo Workspace Header Block
                CosmoHeaderBlock(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )

                // High-End Tab Selection Pill Matrix
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(DarkBorderIndigo.copy(alpha = 0.4f))
                        .border(1.dp, DarkBorderIndigo, RoundedCornerShape(32.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val tabs = listOf(
                        Triple("chat", "Chat Terminal", Icons.Default.ChatBubble),
                        Triple("lab", "Spark Lab", Icons.Default.Science),
                        Triple("vitals", "Cosmo Vitals", Icons.Default.DeviceHub)
                    )

                    tabs.forEach { tab ->
                        val isSelected = activeTab == tab.first
                        val bgBrush = if (isSelected) {
                            Brush.horizontalGradient(listOf(NeonCyan, ElectricPink))
                        } else {
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(bgBrush)
                                .clickable { activeTab = tab.first }
                                .testTag("tab_${tab.first}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = tab.third,
                                    contentDescription = tab.second,
                                    tint = if (isSelected) DeepSpaceBlack else CelestialSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.second,
                                    color = if (isSelected) DeepSpaceBlack else CelestialSlate,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Divider(
                    color = DarkBorderIndigo.copy(alpha = 0.5f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                // SWITCH ACTIVE COMPOSABLES DYNAMICALLY
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (activeTab) {
                        "chat" -> {
                            ChatTerminalContent(
                                messages = chatMessages,
                                promptValue = promptInText,
                                isResponding = isResponding,
                                onPromptChange = { promptInText = it },
                                onClear = {
                                    chatMessages.clear()
                                    chatMessages.add(
                                        ChatMessage(
                                            sender = "cosmo",
                                            text = "🌌 System terminals cleared. Awaiting coordinates, pilot!",
                                            timestamp = getFormattedTime()
                                        )
                                    )
                                },
                                onSend = { prompt ->
                                    if (prompt.trim().isNotEmpty()) {
                                        val userText = prompt.trim()
                                        promptInText = ""
                                        chatMessages.add(
                                            ChatMessage(
                                                sender = "user",
                                                text = userText,
                                                timestamp = getFormattedTime()
                                            )
                                        )
                                        isResponding = true

                                        coroutineScope.launch {
                                            val startTime = System.currentTimeMillis()
                                            val aiResult = makeGeminiCall(userText, temperatureSetting)
                                            val duration = System.currentTimeMillis() - startTime

                                            // Update Statistics
                                            totalRequestsMade++
                                            averageLatencyMs = if (averageLatencyMs == 0L) duration else (averageLatencyMs + duration) / 2

                                            chatMessages.add(
                                                ChatMessage(
                                                    sender = "cosmo",
                                                    text = aiResult,
                                                    timestamp = getFormattedTime()
                                                )
                                            )
                                            isResponding = false
                                        }
                                    }
                                }
                            )
                        }
                        "lab" -> {
                            SparkLabContent(
                                onNavigateWithPrompt = { selectedPrompt ->
                                    promptInText = selectedPrompt
                                    activeTab = "chat"
                                }
                            )
                        }
                        "vitals" -> {
                            VitalsDashboardContent(
                                requestsCount = totalRequestsMade,
                                latency = averageLatencyMs,
                                temperature = temperatureSetting,
                                onTemperatureChange = { temperatureSetting = it }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// --- "MARATTOK SUNDOR" CUSTOM LOADING SCREEN ---
// ==========================================
@Composable
fun CosmicLoadingScreen(
    progress: Float,
    statusText: String,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "core_orbit")

    // Dynamic rotation and speed scaling
    val rotateAngle1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "orbit_cyan"
    )

    val rotateAngle2 by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "orbit_pink"
    )

    val pulsingScale by infiniteTransition.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF030206),
                        Color(0xFF080614),
                        Color(0xFF0D0A26)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Star particle layout inside the loader specifically
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw radial central glow behind loading elements
            drawCircle(
                color = NeonCyan.copy(alpha = 0.08f * pulsingScale),
                radius = 350f,
                center = center
            )
            drawCircle(
                color = ElectricPink.copy(alpha = 0.06f * pulsingScale),
                radius = 550f,
                center = center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // High-end glowing orbital structure representing Gemini synaptic nodes
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .scale(pulsingScale),
                contentAlignment = Alignment.Center
            ) {
                // Cyan Outer Arc
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(rotateAngle1)
                ) {
                    drawArc(
                        color = NeonCyan,
                        startAngle = 0f,
                        sweepAngle = 100f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx())
                    )
                    drawArc(
                        color = NeonCyan.copy(alpha = 0.2f),
                        startAngle = 100f,
                        sweepAngle = 260f,
                        useCenter = false,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Electric Pink Middle Arc
                Canvas(
                    modifier = Modifier
                        .fillMaxSize(0.78f)
                        .rotate(rotateAngle2)
                ) {
                    drawArc(
                        color = ElectricPink,
                        startAngle = 180f,
                        sweepAngle = 120f,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawArc(
                        color = ElectricPink.copy(alpha = 0.2f),
                        startAngle = 300f,
                        sweepAngle = 240f,
                        useCenter = false,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                // Glowing Solid Sphere representing Core
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NeonCyan, ElectricPink)
                            )
                        )
                        .border(1.dp, StarryWhite.copy(alpha = 0.6f), RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Cosmic Core Spark",
                        tint = DeepSpaceBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // App Title and Sub-title with modern styled typography
            Text(
                text = "COSMOAI",
                color = StarryWhite,
                fontSize = 28.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                style = TextStyle(
                    shadow = Shadow(
                        color = NeonCyan.copy(alpha = 0.8f),
                        offset = Offset(0f, 0f),
                        blurRadius = 15f
                    )
                ),
                letterSpacing = 6.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "গ্যালাকটিক এআই হাব ও ওয়ার্কস্পেস",
                color = CelestialSlate,
                fontSize = 11.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Progress bar loaded dynamically
            Row(
                modifier = Modifier
                    .width(220.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkBorderIndigo.copy(alpha = 0.5f))
                    .border(0.5.dp, DarkBorderIndigo, RoundedCornerShape(10.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(NeonCyan, ElectricPink)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Loading state texts with typing logs
            Text(
                text = statusText,
                color = NeonCyan,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.height(35.dp)
            )

            Text(
                text = "${(progress * 100).toInt()}% READY",
                color = CelestialSlate,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Subdued option to enter workspace instantly
            TextButton(
                onClick = onSkip,
                colors = ButtonDefaults.textButtonColors(contentColor = CelestialSlate.copy(alpha = 0.4f)),
                modifier = Modifier.testTag("skip_telemetry")
            ) {
                Text(
                    text = "SKIP TELEMETRY >>",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// --- COSMOAI HEADER CARD ---
@Composable
fun CosmoHeaderBlock(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicIndigo.copy(alpha = 0.6f))
            .border(
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(DarkBorderIndigo, NeonCyan.copy(alpha = 0.2f)))
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(NeonCyan.copy(alpha = 0.2f), ElectricPink.copy(alpha = 0.1f))
                        )
                    )
                    .border(0.5.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Sparkles,
                    contentDescription = "Logo",
                    tint = NeonCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "COSMOAI",
                    color = StarryWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF00E676))
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Gemini Core: Active",
                        color = CelestialSlate,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // Action system badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(32.dp))
                .background(DarkBorderIndigo.copy(alpha = 0.7f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "v3.5-flash",
                color = NeonCyan,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================
// --- TAB 1: CHAT TERMINAL MODULE ---
// ==========================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatTerminalContent(
    messages: List<ChatMessage>,
    promptValue: String,
    isResponding: Boolean,
    onPromptChange: (String) -> Unit,
    onClear: () -> Unit,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val context = LocalContext.current

    // Auto scroll down to newest message
    LaunchedEffect(messages.size, isResponding) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        // List of Message Nodes
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(messages) { index, msg ->
                ChatBubbleNode(
                    msg = msg,
                    onCopyToClipboard = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("CosmoAI Prompt Output", msg.text)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied content to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("chat_item_$index")
                )
            }

            if (isResponding) {
                item {
                    // Pulsing Aurora Loading indicator for AI feedback
                    ThinkingIndicatorNode()
                }
            }
        }

        // Preset Coordinates chips for seamless queries
        PresetPromptChipsRow(
            onPresetClick = onPromptChange
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Custom glassmorphic input dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CosmicIndigo.copy(alpha = 0.8f))
                .border(1.dp, DarkBorderIndigo, RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Delete configuration button
            IconButton(
                onClick = onClear,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .testTag("clear_terminal")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Clear terminals",
                    tint = ElectricPink,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Main typography prompt node
            TextField(
                value = promptValue,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        text = "Coordinate system query...",
                        color = CelestialSlate.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedTextColor = StarryWhite,
                    unfocusedTextColor = StarryWhite,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                textStyle = TextStyle(
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif
                ),
                singleLine = false,
                maxLines = 4
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Glowing send button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(NeonCyan, ElectricPink)
                        )
                    )
                    .clickable {
                        onSend(promptValue)
                    }
                    .testTag("submit_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NearMe,
                    contentDescription = "Transmit prompt",
                    tint = DeepSpaceBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ChatBubbleNode(
    msg: ChatMessage,
    onCopyToClipboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUser = msg.sender == "user"

    val alignment = if (isUser) Alignment.End else Alignment.Start
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
    }

    val containerBrush = if (isUser) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xCB00E5FF),
                Color(0xCB0F172A)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                CosmicIndigo,
                DarkBorderIndigo.copy(alpha = 0.4f)
            )
        )
    }

    val borderStroke = if (isUser) {
        BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f))
    } else {
        BorderStroke(1.dp, DarkBorderIndigo)
    }

    val senderName = if (isUser) "PILOT (YOU)" else "COSMOAI CONTROL"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalAlignment = alignment
    ) {
        // Bubble label
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 3.dp)
        ) {
            Icon(
                imageVector = if (isUser) Icons.Default.Person else Icons.Default.SupportAgent,
                contentDescription = null,
                tint = if (isUser) NeonCyan else ElectricPink,
                modifier = Modifier.size(10.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$senderName • ${msg.timestamp}",
                color = CelestialSlate,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        // The actual card content
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(containerBrush)
                .border(borderStroke, shape)
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = msg.text,
                    color = StarryWhite,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontFamily = FontFamily.SansSerif
                )

                Spacer(modifier = Modifier.height(8.dp))

                Divider(color = DarkBorderIndigo.copy(alpha = 0.4f), thickness = 0.5.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCopyToClipboard,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy text",
                                tint = NeonCyan.copy(alpha = 0.7f),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "Copy",
                                color = NeonCyan.copy(alpha = 0.7f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThinkingIndicatorNode() {
    val transition = rememberInfiniteTransition(label = "pulse_bubbles")
    val dot1Scale by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 0), RepeatMode.Reverse), label = "d1"
    )
    val dot2Scale by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 150), RepeatMode.Reverse), label = "d2"
    )
    val dot3Scale by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 300), RepeatMode.Reverse), label = "d3"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Column {
            Text(
                text = "COSMOAI IS DECODING...",
                color = NeonCyan,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp))
                    .background(CosmicIndigo.copy(alpha = 0.7f))
                    .border(1.dp, DarkBorderIndigo, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(7.dp).scale(dot1Scale).clip(RoundedCornerShape(4.dp)).background(NeonCyan))
                Spacer(modifier = Modifier.width(6.dp))
                Box(modifier = Modifier.size(7.dp).scale(dot2Scale).clip(RoundedCornerShape(4.dp)).background(ElectricPink))
                Spacer(modifier = Modifier.width(6.dp))
                Box(modifier = Modifier.size(7.dp).scale(dot3Scale).clip(RoundedCornerShape(4.dp)).background(StarryWhite))
            }
        }
    }
}

@Composable
fun PresetPromptChipsRow(
    onPresetClick: (String) -> Unit
) {
    val presets = listOf(
        "🌌 Sci-Fi story of an AI pilot in space" to "Develop an ultra scifi storyline of a pilot guided by synthetic nebula core Cosmo AI.",
        "🇧🇩 চমৎকার বাংলা কবিতা" to "একটি মনোরম বাংলা কবিতা লেখো যা রাতের আকাশ, তারা এবং সৃষ্টির মহিমা প্রকাশ করে।",
        "💻 Big O complexities" to "Help me understand Big O complexity using a fun celestial galaxy analogy.",
        "🔮 Daily Aura booster" to "Give me an energetic positive affirmation with an abstract constellation advice."
    )

    Text(
        text = "POPULAR DECEPTORS",
        color = CelestialSlate.copy(alpha = 0.7f),
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp, top = 8.dp)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        presets.forEachIndexed { i, preset ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkBorderIndigo.copy(alpha = 0.5f))
                    .border(0.5.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clickable { onPresetClick(preset.second) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("preset_chip_$i")
            ) {
                Text(
                    text = preset.first,
                    color = StarryWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


// ==========================================
// --- TAB 2: SPARK DESIGN LAB MODULE ---
// ==========================================
@Composable
fun SparkLabContent(
    onNavigateWithPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "SPARK LAB STATIONS",
            color = StarryWhite,
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 12.dp)
        )

        Text(
            text = "Initiate instant sub-routines with tailor-made stellar prompts.",
            color = CelestialSlate,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val labs = listOf(
            Triple(
                "🌌 COGNITIVE LORE WEAVER",
                "Create highly immersive futuristic space narratives, star systems, and interactive deep-science scenarios.",
                "Create an epic sci-fi universe lore about a massive spaceship searching for the coordinates of 'Sol-9' guided by CosmoAI. Write a 200-word spectacular scenario with interactive paths."
            ),
            Triple(
                "🎨 KOBITA KUTIR (বাংলা কবিতা কুটির)",
                "Generate beautiful rhymes, lyrics, and deep emotional poetry written in elegant native Bengali.",
                "মহাবিশ্ব, সাইবারপাঙ্ক ভবিষ্যৎ এবং মানুষের অন্তরের অনুভূতিগুলো ফুটিয়ে তুলে একটি অসাধারণ ৪ পর্বের ছন্দময় বাংলা কবিতা লেখো।"
            ),
            Triple(
                "🧠 SYNAPTIC CODE ALCHEMIST",
                "Decompile complex code, optimize systems, write custom coroutines, and resolve Android compile bugs instantly.",
                "Analyze and show how to build a custom particle manager flow in Jetpack Compose to render realistic celestial blackholes efficiently. Provide a step-by-step mathematical blueprint."
            ),
            Triple(
                "☄️ EXISTENTIAL COMPASS",
                "Consult the stars with philosophical theories, stellar wisdoms, and deep space perspectives.",
                "Give me a deep, thoughtful, philosophical contemplation comparing human consciousness with the massive expansion of the Andromeda galaxy. Let it be heartwarming, scientific, and poetic."
            ),
            Triple(
                "🔮 COSMIC AURA READINGS",
                "Enter your current space frequency (e.g. tired, excited, lost) and receive an orbital energy alignment chart.",
                "Generate a deep mystical Aura alignment reading for someone feeling slightly overwhelmed but highly determined right now. Guide them using planetary movements and modern mindfulness."
            )
        )

        labs.forEachIndexed { idx, lab ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onNavigateWithPrompt(lab.third) }
                    .testTag("lab_card_$idx"),
                colors = CardDefaults.cardColors(containerColor = CosmicIndigo.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, DarkBorderIndigo)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lab.first,
                            color = NeonCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )

                        Icon(
                            imageVector = Icons.Default.Launch,
                            contentDescription = "Open",
                            tint = NeonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = lab.second,
                        color = StarryWhite.copy(alpha = 0.82f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "CLICK TO FIRE RIPPLE >>",
                        color = ElectricPink,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}


// ==========================================
// --- TAB 3: COSMO VITALS TELEMETRY ---
// ==========================================
@Composable
fun VitalsDashboardContent(
    requestsCount: Int,
    latency: Long,
    temperature: Float,
    onTemperatureChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "COSMO SYSTEM VITALS",
            color = StarryWhite,
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 12.dp)
        )

        Text(
            text = "Real-time telemetry and parameters of the Gemini application node.",
            color = CelestialSlate,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Telemetry grid parameters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VitalStatCard(
                title = "TOTAL REQUESTS",
                value = requestsCount.toString(),
                icon = Icons.Default.Troubleshoot,
                tint = NeonCyan,
                modifier = Modifier.weight(1f)
            )

            VitalStatCard(
                title = "AVG LATENCY",
                value = if (latency == 0L) "N/A" else "${latency}ms",
                icon = Icons.Default.Speed,
                tint = ElectricPink,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VitalStatCard(
                title = "CORE ENGINE",
                value = "Gemini 3.5",
                icon = Icons.Default.Memory,
                tint = StarryWhite,
                modifier = Modifier.weight(1f)
            )

            VitalStatCard(
                title = "SECRET STATUS",
                value = "CONFIGURED",
                icon = Icons.Default.Lock,
                tint = Color(0xFF00E676),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Dynamic Temperature Tuning panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CosmicIndigo.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, DarkBorderIndigo)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Tuner",
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SYNAPTIC CREATIVITY TEMP",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Controls random parameters of response nodes. Higher value brings wild cosmic imaginations; lower value brings factual galactic records.",
                    color = CelestialSlate,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Steady (0.1)",
                        color = StarryWhite,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Slider(
                        value = temperature,
                        onValueChange = onTemperatureChange,
                        valueRange = 0.1f..1.5f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricPink,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = DarkBorderIndigo
                        )
                    )

                    Text(
                        text = "Chaotic (1.5)",
                        color = StarryWhite,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Text(
                    text = "CURRENT VALUE: ${String.format(Locale.US, "%.2f", temperature)}",
                    color = ElectricPink,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security warning required for Option B deployment
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0x19FF1744)),
            border = BorderStroke(1.dp, Color(0x33FF1744))
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Alert",
                        tint = Color(0xFFFF1744),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SECURITY HANDSHAKE NOTICE",
                        color = Color(0xFFFF1744),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CosmoAI executes tasks utilizing Direct REST API prototyping protocols. The API key is injected server-side by AI Studio securely. For public production builds, migrate secrets strictly to production-facing Google Cloud or Firebase AI App Check.",
                    color = StarryWhite.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun VitalStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CosmicIndigo.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, DarkBorderIndigo)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    color = CelestialSlate,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                color = StarryWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}


// ==========================================
// --- UTILITY DATA FETCH ENGINE (GEMINI REST) ---
// ==========================================
suspend fun makeGeminiCall(promptText: String, temperature: Float): String = withContext(Dispatchers.IO) {
    val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val root = JSONObject().apply {
        // Add direct generate payload
        put("contents", JSONArray().apply {
            put(JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", promptText)
                    })
                })
            })
        })

        // Incorporate Temperature Setting
        put("generationConfig", JSONObject().apply {
            put("temperature", temperature)
        })

        // Enhance instruction constraints in System
        put("systemInstruction", JSONObject().apply {
            put("parts", JSONArray().apply {
                put(JSONObject().apply {
                    put("text", "You are CosmoAI, an intelligent cosmic workspace computer. Keep responses stellar, exciting, poetic but accurate. When Bengali is used, answer carefully with highly poetic, warm, refined Bengali words.")
                })
            })
        })
    }

    val requestBody = root.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
    
    // Injected by API secrets configuration in gradle secret plugin wrapper values
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext "🚨 CONNECTION TELEMETRY FAILURE: GEMINI_API_KEY could not be read. Please make sure to enter a valid secret key inside the AI Studio 'Secrets' panel sidebar first to start transmissions."
    }

    val finalUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
    val req = Request.Builder()
        .url(finalUrl)
        .post(requestBody)
        .build()

    try {
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) {
                return@withContext "🚨 TELEMETRY CORE DROPPED [CODE ${res.code}]: \n${res.body?.string() ?: "Empty body response received."}"
            }

            val bodyText = res.body?.string() ?: return@withContext "🚨 Telemetry body was empty."
            val resObj = JSONObject(bodyText)
            val candidates = resObj.optJSONArray("candidates") ?: return@withContext "🚨 Core yielded zero candidate responses."
            if (candidates.length() == 0) return@withContext "🚨 Core yielded an empty array."

            val firstCand = candidates.getJSONObject(0)
            val contentObj = firstCand.optJSONObject("content") ?: return@withContext "🚨 Core content was absent."
            val partsArr = contentObj.optJSONArray("parts") ?: return@withContext "🚨 Core parts were absent."
            if (partsArr.length() == 0) return@withContext "🚨 Core parts array was empty."

            partsArr.getJSONObject(0).optString("text", "🚨 Core response didn't specify text.")
        }
    } catch (e: Exception) {
        "🚨 ORBIT CONNECTION INTERLOCK BROKEN: ${e.message ?: "Check your device's cellular/WiFi connectivity and retry."}"
    }
}

// System Time formatter convenience tool
fun getFormattedTime(): String {
    return SimpleDateFormat("HH:mm:ss 'UTC'", Locale.US).format(Date())
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSpaceBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Greeting, $name!",
                color = StarryWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Establishing connection to CosmoAI Control System...",
                color = CelestialSlate,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
        }
    }
}
