package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // e.g. "Shorts", "YouTube", "Teaser", "Promo"
    val scriptContent: String = "",
    val subtitlesJson: String = "[]", // Timeline subtitles (JSON array)
    val videoAspect: String = "16:9", // Aspect ratio: "16:9", "9:16", "1:1"
    val durationSeconds: Int = 30,
    val status: String = "Draft", // "Draft", "Rendering", "Completed"
    val likes: Int = 0,
    val views: Int = 0,
    val watchTimeHours: Float = 0.0f,
    val seoTitle: String = "",
    val seoDescription: String = "",
    val seoTags: String = "", // Comma-separated tags
    val timestamp: Long = System.currentTimeMillis()
)

data class SubtitlePhrase(
    val startMs: Long,
    val endMs: Long,
    val text: String
)
