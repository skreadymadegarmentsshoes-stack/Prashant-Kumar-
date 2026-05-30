package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiHelper
import com.example.data.AppDatabase
import com.example.data.ProjectRepository
import com.example.model.Project
import com.example.model.SubtitlePhrase
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository
    val projectsState: StateFlow<List<Project>>

    // Moshi Json Parsing for Subtitles
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val subtitleListType = Types.newParameterizedType(List::class.java, SubtitlePhrase::class.java)
    private val jsonAdapter = moshi.adapter<List<SubtitlePhrase>>(subtitleListType)

    // UI Interactive States
    var selectedTab by mutableStateOf(0) // 0: Workspace, 1: AI Tools, 2: Analytics, 3: System Arch
    var currentProject by mutableStateOf<Project?>(null)
    var currentSubtitles by mutableStateOf<List<SubtitlePhrase>>(emptyList())

    // Timeline Playing Animation States
    var isPlaying by mutableStateOf(false)
    var currentPlayPercentage by mutableStateOf(0f)
    var activeSubtitleText by mutableStateOf("Ready to play")

    // AI Generation States
    var isGeneratingScript by mutableStateOf(false)
    var isGeneratingSeo by mutableStateOf(false)
    var generatedScriptResult by mutableStateOf("")
    var aiErrorMessage by mutableStateOf<String?>(null)

    // SEO Results
    var seoTitleResult by mutableStateOf("")
    var seoDescriptionResult by mutableStateOf("")
    var seoTagsResult by mutableStateOf("")

    // System Architecture Logs State (realtime console simulator!)
    private val _systemLogs = MutableStateFlow<List<String>>(
        listOf(
            "[SYSTEM] ClipDrop AI Studio System initialized.",
            "[GATEWAY] SSL Termination verified via Cloudflare Edge.",
            "[DATABASE] Postgres connections active (Pool: 12/50).",
            "[STORAGE] Cloudflare R2 bucket linked as CDN cache index."
        )
    )
    val systemLogs: StateFlow<List<String>> = _systemLogs.asStateFlow()

    // Database Metrics
    var dbSyncStatus by mutableStateOf("Synced in local SQLite")

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ProjectRepository(database.projectDao())
        projectsState = repository.allProjects.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed initial beautiful sample data if database is empty
        seedSampleData()

        // Handle timeline simulation loops
        startPlaybackObserver()
    }

    private fun seedSampleData() {
        viewModelScope.launch {
            repository.allProjects.first().let { items ->
                if (items.isEmpty()) {
                    addLog("[SYSTEM] Empty database. Seeding exquisite demo projects...", "DATABASE")
                    val sample1 = Project(
                        title = "Unleashing Gemini Nano",
                        description = "Simulating edge AI models and real-time developer workflows.",
                        category = "YouTube Screenplay",
                        videoAspect = "16:9",
                        durationSeconds = 60,
                        status = "Completed",
                        views = 8540,
                        likes = 1240,
                        watchTimeHours = 342.5f,
                        scriptContent = "[Scene: Cosmic workspace background, neon terminals sliding in...]\n" +
                                "NARRATOR (Excited): \"What if your mobile app could think entirely on-device?\"\n" +
                                "NARRATOR: \"Meet Gemini Nano. A localized LLM designed for ultra-low latency inputs.\"",
                        subtitlesJson = jsonAdapter.toJson(
                            listOf(
                                SubtitlePhrase(0, 3000, "What if your mobile app could think entirely on-device?"),
                                SubtitlePhrase(3500, 7000, "Meet Gemini Nano. A localized LLM designed for ultra-low latency inputs."),
                                SubtitlePhrase(7500, 11000, "We strip away the cloud servers for maximum privacy.")
                            )
                        ),
                        seoTitle = "Gemini Nano on Android: Complete Setup Guide",
                        seoDescription = "Build beautiful offline AI experiences using Jetpack Compose and local models. In this video, we build a fully working code sample...",
                        seoTags = "android, gemini, ai, jetpack compose, coding, offline ai"
                    )

                    val sample2 = Project(
                        title = "10x Productivity Hacks",
                        description = "Viral tech tips for quick creation strategies.",
                        category = "Shorts",
                        videoAspect = "9:16",
                        durationSeconds = 15,
                        status = "Draft",
                        views = 42100,
                        likes = 3200,
                        watchTimeHours = 105.2f,
                        scriptContent = "SPEAKER (Upbeat): \"Stop coding your own SQL queries!\n" +
                                "SPEAKER: \"This automated schema-to-Room generator does it in seconds.\n" +
                                "SPEAKER: \"Hit subscribe for more rapid Android hacks!\"",
                        subtitlesJson = jsonAdapter.toJson(
                            listOf(
                                SubtitlePhrase(0, 3000, "Stop coding your own SQL queries!"),
                                SubtitlePhrase(3200, 6800, "This automated schema-to-Room generator does it in seconds."),
                                SubtitlePhrase(7000, 10000, "Hit subscribe for more rapid Android hacks!")
                            )
                        ),
                        seoTitle = "How to generate Room databases automatically",
                        seoDescription = "Stop writing boilerplate SQLite code. Learn Room Database in 15 seconds.",
                        seoTags = "shorts, room database, android studio, productivity, coding hacks"
                    )

                    repository.insertProject(sample1)
                    repository.insertProject(sample2)
                    addLog("[SYSTEM] Successfully seeded database.", "DATABASE")
                }
            }
        }
    }

    fun addLog(message: String, origin: String = "CLIENT") {
        val timestamp = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        val formatted = "[$origin] $timestamp - $message"
        _systemLogs.update { logs ->
            (listOf(formatted) + logs).take(50) // Limit to latest 50 logs
        }
    }

    fun selectProject(project: Project?) {
        currentProject = project
        currentSubtitles = if (project == null) {
            emptyList()
        } else {
            try {
                jsonAdapter.fromJson(project.subtitlesJson) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
        // Reset timeline playback
        isPlaying = false
        currentPlayPercentage = 0f
        activeSubtitleText = if (currentSubtitles.isNotEmpty()) currentSubtitles[0].text else "Ready to play"
        addLog("Project Selected: '${project?.title ?: "None"}'", "INTERFACE")
    }

    private fun startPlaybackObserver() {
        viewModelScope.launch {
            while (true) {
                if (isPlaying) {
                    val durationSeconds = currentProject?.durationSeconds ?: 30
                    val totalMs = durationSeconds * 1000L
                    val incrementMs = 100 // 10 frames per second simulation
                    val percentageIncrement = (incrementMs.toFloat() / totalMs.toFloat())

                    currentPlayPercentage += percentageIncrement
                    if (currentPlayPercentage >= 1.0f) {
                        currentPlayPercentage = 0f
                        isPlaying = false
                        activeSubtitleText = "Playback Finished"
                    } else {
                        // Find current subtitle
                        val currentMs = (currentPlayPercentage * totalMs).toLong()
                        val matchingSub = currentSubtitles.find { currentMs in it.startMs..it.endMs }
                        activeSubtitleText = matchingSub?.text ?: ""
                    }
                }
                delay(100)
            }
        }
    }

    fun togglePlay() {
        isPlaying = !isPlaying
        addLog("Toggled timeline playback. IsPlaying: $isPlaying", "RENDER_FARM")
    }

    fun updateVolumeSettings(voiceVolume: Float, musicVolume: Float) {
        addLog("Adjusted AudioMixer (Voice: ${(voiceVolume * 100).toInt()}%, Musik: ${(musicVolume * 100).toInt()}%)", "WORKER")
    }

    // --- Gemini Write Script Feature ---
    fun writeScript(topic: String, category: String, tone: String) {
        if (topic.isBlank()) {
            aiErrorMessage = "Topic cannot be blank"
            return
        }

        viewModelScope.launch {
            isGeneratingScript = true
            aiErrorMessage = null
            generatedScriptResult = "Connecting to Microservice AI cluster API..."

            addLog("POST request initiating for custom script: Topic = '$topic'", "CLIENT_LAYER")
            addLog("Routing to AI Service Microservice -> Gemini Pro Endpoint...", "API_GATEWAY")

            val systemPrompt = "You are an expert viral script writer for ClipDrop AI Studio. " +
                    "Your job is to write a highly engaging script for the category '$category' in a '$tone' tone. " +
                    "Include scene direction markers in brackets [like this] and speaker labels. Keep it concise, high impact, and visually descriptive. Return ONLY readable script text."

            val prompt = "Write a complete video script about the topic: \"$topic\". It should fit beautifully inside a $category video."

            val result = GeminiHelper.generateContent(prompt, systemPrompt)

            if (result == "API_KEY_MISSING") {
                isGeneratingScript = false
                generatedScriptResult = ""
                aiErrorMessage = "Gemini API key is missing. Please add it securely through the Secrets panel of AI Studio using 'GEMINI_API_KEY'."
                addLog("[AI_SERVICE] Operation failed: Gemini API key missing.", "AI_SERVICE")
            } else if (result.startsWith("API_ERROR:")) {
                isGeneratingScript = false
                generatedScriptResult = ""
                aiErrorMessage = "Failed to communicate with AI model. Please verify internet and credentials. ${result.removePrefix("API_ERROR:")}"
                addLog("[AI_SERVICE] Service Exception: $result", "AI_SERVICE")
            } else {
                isGeneratingScript = false
                generatedScriptResult = result
                addLog("Script received securely (${result.split(" ").size} words written).", "AI_SERVICE")
                addLog("Caching script outputs in Redis stream buffer.", "STORAGE_LAYER")
            }
        }
    }

    // --- Save Script into projects Database ---
    fun saveGeneratedAsProject(title: String, category: String, scriptText: String) {
        viewModelScope.launch {
            if (title.isBlank() || scriptText.isBlank()) return@launch

            addLog("Inserting new project into local Room schema database...", "CLIENT_LAYER")

            // Automatically segment into simple timestamped subtitle segments for simulation
            val paragraphs = scriptText.split("\n\n", "\n")
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.startsWith("[") }
                .take(4)

            val mockedSubs = paragraphs.mapIndexed { idx, paragraph ->
                val start = idx * 4000L
                val end = start + 3500L
                val cleanText = if (paragraph.contains(":")) paragraph.substringAfter(":").trim().removeSurrounding("\"") else paragraph
                SubtitlePhrase(start, end, if (cleanText.length > 55) cleanText.take(52) + "..." else cleanText)
            }

            val isShort = category == "Shorts"
            val newProject = Project(
                title = title,
                description = "Generated about ${title}",
                category = category,
                videoAspect = if (isShort) "9:16" else "16:9",
                durationSeconds = if (isShort) 15 else 35,
                scriptContent = scriptText,
                subtitlesJson = jsonAdapter.toJson(mockedSubs),
                status = "Draft"
            )

            val newId = repository.insertProject(newProject)
            val created = repository.getProjectById(newId.toInt())
            if (created != null) {
                selectProject(created)
                dbSyncStatus = "Room DB ID #$newId Local Master"
                addLog("Room SQLite insert committed. Assigned ID: $newId", "DATABASE")
            }
        }
    }

    // --- Subtitle Edit Operation ---
    fun updateSubtitlePhrase(index: Int, newText: String) {
        val proj = currentProject ?: return
        viewModelScope.launch {
            val updatedSubs = currentSubtitles.toMutableList()
            if (index in updatedSubs.indices) {
                updatedSubs[index] = updatedSubs[index].copy(text = newText)
                currentSubtitles = updatedSubs

                val updatedJson = jsonAdapter.toJson(updatedSubs)
                val updatedProj = proj.copy(subtitlesJson = updatedJson)
                repository.updateProject(updatedProj)
                currentProject = updatedProj

                addLog("Updated subtitle segment #$index to '$newText'", "CLIENT_LAYER")
            }
        }
    }

    // --- SEO Metadata Generator ---
    fun generateSeoData(title: String, script: String) {
        if (title.isBlank()) {
            aiErrorMessage = "Provide a title for SEO analytics"
            return
        }

        viewModelScope.launch {
            isGeneratingSeo = true
            seoTitleResult = "Analyzing keywords..."
            seoDescriptionResult = ""
            seoTagsResult = ""

            addLog("Analysing YouTube SEO profiles for '$title'", "SEO_SERVICE")
            addLog("Executing trends cross-reference script...", "SEO_SERVICE")

            val prompt = "Create highly search-engine-optimized metadata for a video with the title: \"$title\". " +
                    "Ensure high click-through rates. " +
                    "Return a JSON structured format containing exact keys: 'title', 'description', and 'tags' (as a comma-separated list)."

            val systemPrompt = "You are an elite YouTube SEO expert and Trend Hunter. " +
                    "You always return result strictly formatted in raw JSON with exact keys: 'title', 'description', 'tags'. No extra markdown words, just raw JSON."

            val result = GeminiHelper.generateContent(prompt, systemPrompt)

            if (result == "API_KEY_MISSING") {
                isGeneratingSeo = false
                seoTitleResult = "Analytics Key Missing"
                seoDescriptionResult = "Set up your Gemini Developer Key in secrets first."
            } else if (result.startsWith("API_ERROR:")) {
                isGeneratingSeo = false
                seoTitleResult = "Optimization Sync Timeout"
                seoDescriptionResult = result
            } else {
                isGeneratingSeo = false
                // Parse simple json heuristics if Gemini returns correct JSON, or parse regex safely!
                try {
                    val cleanJson = result.removeSurrounding("```json", "```").trim()
                    val titleRegex = "\"title\"\\s*:\\s*\"([^\"]+)\"".toRegex()
                    val descRegex = "\"description\"\\s*:\\s*\"([^\"]+)\"".toRegex()
                    val tagsRegex = "\"tags\"\\s*:\\s*\"([^\"]+)\"".toRegex()

                    seoTitleResult = titleRegex.find(cleanJson)?.groupValues?.get(1) ?: "${title} - AI Optimised"
                    seoDescriptionResult = descRegex.find(cleanJson)?.groupValues?.get(1) ?: "Watch this cinematic breakdown of $title..."
                    seoTagsResult = tagsRegex.find(cleanJson)?.groupValues?.get(1) ?: "video, creative, viral, trending"

                    // If a project is selected, let's update its SEO in Database
                    val curr = currentProject
                    if (curr != null) {
                        val upd = curr.copy(
                            seoTitle = seoTitleResult,
                            seoDescription = seoDescriptionResult,
                            seoTags = seoTagsResult
                        )
                        repository.updateProject(upd)
                        currentProject = upd
                        addLog("Committed SEO index records directly inside Project Row.", "DATABASE")
                    }

                    addLog("SEO metadata index metrics saved successfully.", "SEO_SERVICE")

                } catch (e: Exception) {
                    // Fallback manual parser
                    seoTitleResult = "${title} - AI Optimised"
                    seoDescriptionResult = "Watch this exclusive AI production explaining: $title."
                    seoTagsResult = "ai content, viral creation, marketing, editing, clipdrop"
                    addLog("Warning: SEO metadata parsed with failover heuristics.", "SEO_SERVICE")
                }
            }
        }
    }

    // --- Delete Project ---
    fun deleteProject(project: Project) {
        viewModelScope.launch {
            repository.deleteProjectById(project.id)
            if (currentProject?.id == project.id) {
                selectProject(null)
            }
            addLog("Dropped database Row indices for project '${project.title}'", "DATABASE")
        }
    }
}
