package com.jhainusa.comm

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Surface
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.jhainusa.comm.ui.theme.CommTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.nio.ByteBuffer
import kotlin.math.abs
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.jhainusa.comm.ui.VideoRecordingScreen
import com.jhainusa.comm.ui.WaitingScreen
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.util.Locale
import java.util.concurrent.TimeUnit

@Serializable
data class FillerWordTimestamp(
    val word: String,
    val timestamp_seconds: Double
)

@Serializable
data class AnnotatedWord(
    val text: String,
    val annotation: String? = null // "PAUSE", "EMPHASIS", "RISE"
)

@Serializable
data class CoachFeedback(
    val filler_words_score: Int,
    val filler_word_count: Int,
    val filler_words_details: List<FillerWordTimestamp> = emptyList(),
    val pace_score: Int,
    val estimated_wpm: Int,
    val voice_modulation_score: Int,
    val pronunciation_score: Int,
    val volume_consistency_score: Int,
    val eye_contact_score: Int,
    val posture_score: Int,
    val hand_gesture_score: Int,
    val facial_expression_score: Int,
    val grammar_score: Int,
    val vocabulary_score: Int,
    val clarity_score: Int,
    val storytelling_score: Int,
    val framework_usage_score: Int,
    val framework_detected: String,
    val opening_strength: Int,
    val closing_strength: Int,
    val overall_score: Int,
    val top_3_improvements: List<String>,
    val what_went_well: List<String>,
    val biggest_weakness: String,
    val coach_message: String,
    val improved_transcript: List<AnnotatedWord> = emptyList()
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CommTheme {
                val mainNavController = rememberNavController()
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    NavHost(
                        navController = mainNavController,
                        modifier = Modifier,
                        startDestination = "AppNavigation",
                    ) {
                        composable("Waiting Screen") {
                            WaitingScreen(mainNavController)
                        }
                        composable("VideoRecodingScreen") {
                            VideoRecordingScreen(mainNavController)
                        }
                        composable("AppNavigation") {
                            AppNavigation(mainNavController)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommunicationCoachApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var feedback by remember { mutableStateOf<CoachFeedback?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var whisperData by remember { mutableStateOf<WhisperResponse?>(null) }
    var showTranscription by remember { mutableStateOf(false) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        videoUri = uri
        feedback = null
        error = null
    }

    // Use BuildConfig to access API keys securely
    val geminiApiKey = BuildConfig.GEMINI_API_KEY
    val openAiApiKey = BuildConfig.OPENAI_API_KEY
    
    val model = remember {
        GenerativeModel(
            modelName = "gemini-3.1-flash-lite",
            apiKey = geminiApiKey
        )
    }

    val coachPrompt = """
        You are an expert communication coach with 20 years experience.
        Watch this video and analyze the speaker's performance.
        Provide a detailed feedback report.
        Also, provide an "improved_transcript" which is a version of the user's speech but polished for better impact.
        In the "improved_transcript", split the text into small segments (1-3 words) and add annotations for "PAUSE", "EMPHASIS", or "RISE" (tonal rise) where they should occur.
        Example: [{"text": "Today,", "annotation": "PAUSE"}, {"text": "I'm excited to", "annotation": null}]
        
        Return ONLY valid JSON with the following structure:
        {
          "filler_words_score": 0-100,
          "filler_word_count": number,
          "filler_words_details": [{"word": "string", "timestamp_seconds": number}],
          "pace_score": 0-100,
          "estimated_wpm": number,
          "voice_modulation_score": 0-100,
          "pronunciation_score": 0-100,
          "volume_consistency_score": 0-100,
          "eye_contact_score": 0-100,
          "posture_score": 0-100,
          "hand_gesture_score": 0-100,
          "facial_expression_score": 0-100,
          "grammar_score": 0-100,
          "vocabulary_score": 0-100,
          "clarity_score": 0-100,
          "storytelling_score": 0-100,
          "framework_usage_score": 0-100,
          "framework_detected": "string",
          "opening_strength": 1-10,
          "closing_strength": 1-10,
          "overall_score": 0-100,
          "top_3_improvements": ["string", "string", "string"],
          "what_went_well": ["string", "string"],
          "biggest_weakness": "string",
          "coach_message": "string",
          "improved_transcript": [{"text": "string", "annotation": "PAUSE|EMPHASIS|RISE|null"}]
        }
    """.trimIndent()

    val jsonConfig = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    val okHttpClient = remember {
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    LaunchedEffect(videoUri) {
        videoUri?.let { uri ->
            exoPlayer.setMediaItem(MediaItem.fromUri(uri))
            exoPlayer.prepare()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "AI Communication Coach",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (videoUri != null) {
            VideoPlayerView(exoPlayer)
            feedback?.let { fb ->
                VideoProgressBar(exoPlayer, fb.filler_words_details)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = { videoPickerLauncher.launch("video/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (videoUri == null) "Select Practice Video" else "Change Video")
        }

        videoUri?.let { uri ->
            Text(
                text = "Selected: ${uri.lastPathSegment}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (geminiApiKey.isEmpty() || geminiApiKey.startsWith("YOUR_")) {
                        error = "Please set your Gemini API key in local.properties"
                        return@Button
                    }
                    if (openAiApiKey.isEmpty() || openAiApiKey.startsWith("YOUR_")) {
                        error = "Please set your OpenAI API key in local.properties"
                        return@Button
                    }
                    isLoading = true
                    error = null
                    feedback = null
                    coroutineScope.launch {
                        try {
                            val audioBytes = extractAudioFromVideo(context, uri)
                            val videoBytes = withContext(Dispatchers.IO) {
                                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                            }

                            if (audioBytes != null && videoBytes != null) {
                                // Save extracted audio to a temporary file for Whisper
                                val audioFile = File(context.cacheDir, "speech.m4a")
                                audioFile.writeBytes(audioBytes)

                                // Whisper API Call
                                val whisperResponse = withContext(Dispatchers.IO) {
                                    val requestBody = MultipartBody.Builder()
                                        .setType(MultipartBody.FORM)
                                        .addFormDataPart("file", "speech.m4a", audioFile.asRequestBody("audio/mpeg".toMediaType()))
                                        .addFormDataPart("model", "whisper-1")
                                        .addFormDataPart("response_format", "verbose_json")
                                        .addFormDataPart("timestamp_granularities[]", "word")
                                        .build()

                                    val request = Request.Builder()
                                        .url("https://api.openai.com/v1/audio/transcriptions")
                                        .header("Authorization", "Bearer $openAiApiKey")
                                        .post(requestBody)
                                        .build()

                                    okHttpClient.newCall(request).execute().use { response ->
                                        if (!response.isSuccessful) {
                                            val errorBody = response.body?.string() ?: ""
                                            throw Exception("Whisper API Error: ${response.code} - $errorBody")
                                        }
                                        response.body?.string() ?: ""
                                    }
                                }
                                
                                whisperData = jsonConfig.decodeFromString<WhisperResponse>(whisperResponse)
                                audioFile.delete()

                                val response = try {
                                    val videoMimeType = context.contentResolver.getType(uri) ?: "video/mp4"
                                    model.generateContent(
                                        content {
                                            blob(videoMimeType, videoBytes)
                                            blob("audio/aac", audioBytes)
                                            text("$coachPrompt\n\nUse this Whisper transcription with word-level timestamps for more accurate filler word detection:\n$whisperResponse")
                                        }
                                    )
                                } catch (e: com.google.ai.client.generativeai.type.ResponseStoppedException) {
                                    throw Exception("Gemini API Error: Response stopped. Possible safety filter or quota issue.")
                                } catch (e: Exception) {
                                    throw Exception("Gemini API Error: ${e.localizedMessage}")
                                }
                                val text = response.text ?: ""
                                val jsonPart = text.substringAfter("```json").substringBefore("```").trim()
                                val finalJson = if (jsonPart.isNotEmpty()) jsonPart else text.trim()
                                
                                feedback = jsonConfig.decodeFromString<CoachFeedback>(finalJson)
                            } else {
                                error = "Could not extract audio from video."
                            }
                        } catch (e: Exception) {
                            error = "Analysis Failed: ${e.localizedMessage}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text("Analyze Performance")
            }
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(8.dp))
            Text("Coach is watching your video...")
        }

        error?.let { msg ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(msg, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }

        feedback?.let { fb ->
            FeedbackDashboard(
                fb = fb,
                whisperData = whisperData,
                onTimestampClick = { seconds ->
                    exoPlayer.seekTo((seconds * 1000).toLong())
                    exoPlayer.play()
                }
            )
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerView(exoPlayer: ExoPlayer) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    player = exoPlayer
                    useController = true
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun FeedbackDashboard(
    fb: CoachFeedback,
    whisperData: WhisperResponse?,
    onTimestampClick: (Double) -> Unit
) {
    Spacer(modifier = Modifier.height(32.dp))
    
    if (fb.improved_transcript.isNotEmpty()) {
        ImprovedTranscriptionCard(fb.improved_transcript)
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (whisperData != null) {
        Text(
            text = "Interactive Transcription",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            fontWeight = FontWeight.Bold
        )
        TranscriptionView(
            transcription = whisperData,
            fillerWords = fb.filler_words_details,
            onWordClick = onTimestampClick
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Overall Score", style = MaterialTheme.typography.titleMedium)
            Text(
                "${fb.overall_score}/100", 
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(
                progress = { fb.overall_score / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            Text(fb.coach_message, style = MaterialTheme.typography.bodyMedium)
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (fb.filler_words_details.isNotEmpty()) {
        Text(
            text = "Filler Word Timestamps",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
            fontWeight = FontWeight.Bold
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                fb.filler_words_details.forEach { detail ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTimestampClick(detail.timestamp_seconds) }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "\"${detail.word}\"", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = formatTimestamp(detail.timestamp_seconds),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    ScoreSection("Voice", listOf(
        "Filler Words" to fb.filler_words_score,
        "Pace" to fb.pace_score,
        "Modulation" to fb.voice_modulation_score,
        "Pronunciation" to fb.pronunciation_score
    ))

    ScoreSection("Visual", listOf(
        "Eye Contact" to fb.eye_contact_score,
        "Posture" to fb.posture_score,
        "Gestures" to fb.hand_gesture_score,
        "Facial Expression" to fb.facial_expression_score
    ))

    ScoreSection("Content", listOf(
        "Grammar" to fb.grammar_score,
        "Vocabulary" to fb.vocabulary_score,
        "Clarity" to fb.clarity_score,
        "Storytelling" to fb.storytelling_score
    ))

    Spacer(modifier = Modifier.height(16.dp))

    InfoCard("Key Strengths", fb.what_went_well, Icons.Default.CheckCircle, Color(0xFF2E7D32))
    InfoCard("Improvements", fb.top_3_improvements, Icons.Default.Star, Color(0xFFF57C00))
    
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Biggest Weakness", fontWeight = FontWeight.Bold)
                Text(fb.biggest_weakness)
            }
        }
    }
}

@Composable
fun ScoreSection(title: String, scores: List<Pair<String, Int>>) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
        fontWeight = FontWeight.Bold
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            scores.forEachIndexed { index, score ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(score.first)
                    Text("${score.second}%", fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { score.second / 100f },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                if (index < scores.size - 1) Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun InfoCard(title: String, items: List<String>, icon: ImageVector, iconColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { item ->
                Text("• $item", modifier = Modifier.padding(vertical = 2.dp))
            }
        }
    }
}

@Serializable
data class WhisperWord(
    val word: String,
    val start: Double,
    val end: Double
)

@Serializable
data class WhisperResponse(
    val text: String,
    val words: List<WhisperWord> = emptyList()
)

fun formatTimestamp(seconds: Double): String {
    val totalSeconds = seconds.toInt()
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

@Composable
fun VideoProgressBar(
    exoPlayer: ExoPlayer,
    fillerWords: List<FillerWordTimestamp>,
    modifier: Modifier = Modifier
) {
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    LaunchedEffect(exoPlayer) {
        while (true) {
            position = exoPlayer.currentPosition
            duration = exoPlayer.duration.coerceAtLeast(0)
            delay(500)
        }
    }

    val progress = if (duration > 0) position.toFloat() / duration else 0f

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (duration > 0) {
                            val ratio = offset.x / size.width
                            exoPlayer.seekTo((ratio * duration).toLong())
                        }
                    }
                }
        ) {
            val width = maxWidth
            
            // Track
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
            )

            // Markers
            if (duration > 0) {
                fillerWords.forEach { filler ->
                    val markerRatio = (filler.timestamp_seconds * 1000) / duration
                    if (markerRatio in 0.0..1.0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset(x = width * markerRatio.toFloat() - 2.dp)
                                .size(width = 4.dp, height = 12.dp)
                                .background(Color.Red.copy(alpha = 0.8f), RoundedCornerShape(1.dp))
                        )
                    }
                }
            }

            // Thumb / Progress
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = width * progress.coerceIn(0f, 1f) - 6.dp)
                    .size(12.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                formatTimestamp(position / 1000.0),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
            Text(
                formatTimestamp(duration / 1000.0),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranscriptionView(
    transcription: WhisperResponse,
    fillerWords: List<FillerWordTimestamp>,
    onWordClick: (Double) -> Unit
) {
    val fillerWordIndices = remember(transcription, fillerWords) {
        val indices = mutableSetOf<Int>()
        val usedWhisperIndices = mutableSetOf<Int>()
        
        fillerWords.forEach { filler ->
            val cleanFiller = filler.word.trim().lowercase().filter { it.isLetterOrDigit() }
            var bestMatchIndex = -1
            var minDiff = Double.MAX_VALUE
            
            transcription.words.forEachIndexed { index, whisperWord ->
                if (index !in usedWhisperIndices) {
                    val cleanWhisper = whisperWord.word.trim().lowercase().filter { it.isLetterOrDigit() }
                    if (cleanWhisper == cleanFiller) {
                        val diff = abs(whisperWord.start - filler.timestamp_seconds)
                        if (diff < 2.0 && diff < minDiff) {
                            minDiff = diff
                            bestMatchIndex = index
                        }
                    }
                }
            }
            if (bestMatchIndex != -1) {
                indices.add(bestMatchIndex)
                usedWhisperIndices.add(bestMatchIndex)
            }
        }
        indices
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Original Transcription",
                color = Color.White.copy(alpha = 0.6f),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                transcription.words.forEachIndexed { index, word ->
                    val isFiller = index in fillerWordIndices

                    Text(
                        text = word.word + " ",
                        modifier = (if (isFiller) Modifier.clickable { onWordClick(word.start) } else Modifier)
                            .padding(vertical = 2.dp),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = if (isFiller) MaterialTheme.colorScheme.error else Color.White,
                            fontWeight = if (isFiller) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 18.sp,
                            background = if (isFiller) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f) else Color.Transparent
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun AnnotationTag(annotation: String) {
    val bgColor = when (annotation.uppercase()) {
        "PAUSE" -> Color(0xFF4A90E2)
        "EMPHASIS" -> Color(0xFFD060D0)
        "RISE" -> Color(0xFFF5A623)
        else -> Color.Gray
    }
    val textColor = if (annotation.uppercase() == "RISE") Color.Black else Color.White
    
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(
            text = annotation.uppercase(),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = 10.sp
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImprovedTranscriptionCard(improvedTranscript: List<AnnotatedWord>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Read text below and record",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalArrangement = Arrangement.Center
            ) {
                improvedTranscript.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 22.sp
                            )
                        )
                        if (item.annotation != null && item.annotation != "null") {
                            AnnotationTag(item.annotation)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranscriptionDialog(
    transcription: WhisperResponse,
    fillerWords: List<FillerWordTimestamp>,
    onDismiss: () -> Unit,
    onWordClick: (Double) -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Interactive Transcription") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Highlighted words are detected filler words. Click on them to jump to that time.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.secondary
                )
                TranscriptionView(transcription, fillerWords, onWordClick)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

private suspend fun extractAudioFromVideo(context: android.content.Context, videoUri: Uri): ByteArray? = withContext(Dispatchers.IO) {
    val extractor = MediaExtractor()
    var muxer: MediaMuxer? = null
    val tempFile = File(context.cacheDir, "temp_audio.m4a")
    try {
        extractor.setDataSource(context, videoUri, null)
        var audioTrackIndex = -1
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME)
            if (mime?.startsWith("audio/") == true) {
                audioTrackIndex = i
                break
            }
        }
        if (audioTrackIndex == -1) return@withContext null
        
        extractor.selectTrack(audioTrackIndex)
        val format = extractor.getTrackFormat(audioTrackIndex)
        
        muxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val writeTrackIndex = muxer.addTrack(format)
        muxer.start()
        
        val buffer = ByteBuffer.allocate(1024 * 1024)
        val bufferInfo = MediaCodec.BufferInfo()
        
        while (true) {
            val sampleSize = extractor.readSampleData(buffer, 0)
            if (sampleSize < 0) break
            
            bufferInfo.offset = 0
            bufferInfo.size = sampleSize
            bufferInfo.presentationTimeUs = extractor.sampleTime
            @Suppress("WrongConstant")
            bufferInfo.flags = extractor.sampleFlags
            
            muxer.writeSampleData(writeTrackIndex, buffer, bufferInfo)
            extractor.advance()
        }
        
        muxer.stop()
        tempFile.readBytes()
    } catch (e: Exception) {
        e.printStackTrace()
        null
    } finally {
        try {
            extractor.release()
            muxer?.release()
        } catch (e: Exception) {}
        if (tempFile.exists()) tempFile.delete()
    }
}
