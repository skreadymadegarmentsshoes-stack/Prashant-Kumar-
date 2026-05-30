package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.model.Project
import com.example.model.SubtitlePhrase
import com.example.viewmodel.StudioViewModel
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectTimelineEditor(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val projects by viewModel.projectsState.collectAsState()
    val activeProject = viewModel.currentProject

    Row(modifier = modifier.fillMaxSize()) {
        // --- Sidebar (Projects List) ---
        Box(
            modifier = Modifier
                .width(280.dp)
                .fillMaxHeight()
                .background(SleekSurface)
                .border(1.dp, SleekBorder, RoundedCornerShape(0.dp))
                .padding(12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "WORKSPACE",
                        color = SleekAccentHigh,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    )
                    Badge(
                        containerColor = SleekAccentHigh,
                        contentColor = Color.White
                    ) {
                        Text(projects.size.toString(), modifier = Modifier.padding(2.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (projects.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No projects in catalog.\nUse AI Script Writer to create one!",
                            color = SleekTextMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(projects) { _, project ->
                            val isSelected = activeProject?.id == project.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectProject(project) }
                                    .testTag("project_item_${project.id}"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) SleekAccentLow else SleekGroupBg.copy(alpha = 0.5f)
                                ),
                                border = if (isSelected) BorderStroke(1.dp, SleekAccentHigh) else BorderStroke(1.dp, SleekBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = project.category.uppercase(),
                                            color = if (project.category == "Shorts") Color(0xFFC2185B) else SleekAccentHigh,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = "${project.durationSeconds}s",
                                            color = SleekTextMuted,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = project.title,
                                        color = SleekTextTitle,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = project.status,
                                            color = if (project.status == "Completed") SleekActiveGreen else Color(0xFFE65100),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete project",
                                            tint = Color(0xFFD32F2F).copy(alpha = 0.8f),
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { viewModel.deleteProject(project) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Workspace Canvas, Timeline, & Mixer ---
        if (activeProject == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SleekBg),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MovieFilter,
                        contentDescription = "Empty editor placeholder",
                        tint = SleekBorder,
                        modifier = Modifier.size(82.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "CLIPDROP DESIGN WORKSPACE",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextTitle,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select an existing project in the workspace or go to AI Tools to generate a brand new interactive story script.",
                        color = SleekTextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .padding(8.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SleekBg)
                    .padding(16.dp)
            ) {
                // Header Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = activeProject.title,
                            color = SleekTextTitle,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Model: Gemini 3.5 Flash | Aspect Ratio: ${activeProject.videoAspect} (${activeProject.category})",
                            color = SleekTextMuted,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Surface(
                        color = SleekAccentLow,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = viewModel.dbSyncStatus,
                            color = SleekAccentHigh,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Canvas & Audio Mixer Section Side-by-Side
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // LEFT: Interactive Canvas simulator (The Preview monitor)
                    Box(
                        modifier = Modifier
                            .weight(1.5f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF111424))
                            .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
                    ) {
                        // Drawing beautiful animated visual graphics simulating a video frame using Compose Canvas!
                        val playbackVal = viewModel.currentPlayPercentage
                        val subText = viewModel.activeSubtitleText

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val canvasWidth = size.width
                            val canvasHeight = size.height

                            // Draw space gradient backdrop
                            val brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF111424), Color(0xFF1E1430)),
                                start = Offset(0f, 0f),
                                end = Offset(canvasWidth, canvasHeight)
                            )
                            drawRect(brush = brush)

                            // Simulated scene animation grids
                            val lineGap = 40f
                            val offsetMotion = (playbackVal * 400) % lineGap
                            for (x in 0 until (canvasWidth / lineGap).toInt() + 1) {
                                drawLine(
                                    color = SleekBorder.copy(alpha = 0.3f),
                                    start = Offset(x * lineGap - offsetMotion, 0f),
                                    end = Offset(x * lineGap - offsetMotion, canvasHeight),
                                    strokeWidth = 1f
                                )
                            }

                            // Dynamic particle waveforms or floating boxes as simulated footage!
                            val centerX = canvasWidth / 2f
                            val centerY = canvasHeight / 2f

                            for (i in 0..10) {
                                val radiusFactor = (i * 20f) + (playbackVal * 150f)
                                val finalR = radiusFactor % 200f
                                drawCircle(
                                    color = SleekAccentHigh.copy(alpha = (1f - (finalR / 200f)) * 0.45f),
                                    radius = finalR,
                                    center = Offset(centerX, centerY),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }

                            // Active sine wave representation of synthesized speaker voice
                            val pathPoints = 120
                            val pxGap = canvasWidth / pathPoints
                            for (i in 0 until pathPoints - 1) {
                                val x1 = i * pxGap
                                val y1 = centerY + sin(i * 0.15f + playbackVal * 50f) * 60f * sin(playbackVal * Math.PI.toFloat())
                                val x2 = (i + 1) * pxGap
                                val y2 = centerY + sin((i + 1) * 0.15f + playbackVal * 50f) * 60f * sin(playbackVal * Math.PI.toFloat())

                                drawLine(
                                    color = SleekAccentHigh,
                                    start = Offset(x1, y1),
                                    end = Offset(x2, y2),
                                    strokeWidth = 3f.coerceAtLeast(1f)
                                )
                            }

                            // Frame overlay graphics
                            drawRect(
                                color = Color(0xFFFFB74D).copy(alpha = 0.82f),
                                size = Size(20f, 20f),
                                topLeft = Offset(30f, 30f)
                            )
                        }

                        // Subtitles Overlay on Preview
                        if (subText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 24.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E1B24).copy(alpha = 0.85f))
                                    .border(1.dp, SleekAccentHigh.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = subText,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // Indicator bar
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (viewModel.isPlaying) SleekActiveGreen else Color(0xFFD32F2F))
                            )
                            Text(
                                text = if (viewModel.isPlaying) "PREVIEW STREAMING" else "MONITOR STANDBY",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // RIGHT: Studio Audio Mixer Simulator & Timeline Script
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SleekSurface)
                            .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "AUDIO STUDIO MIXER",
                            color = SleekAccentHigh,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Audio Track Slides
                        var t1Vol by remember { mutableStateOf(0.82f) }
                        var t2Vol by remember { mutableStateOf(0.40f) }
                        var t3Vol by remember { mutableStateOf(0.20f) }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Slider 1: Voice Synth
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Voice Synthesizer (Gemini TTS)", color = SleekTextDark, fontSize = 11.sp)
                                    Text("${(t1Vol * 100).toInt()}%", color = SleekAccentHigh, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                                Slider(
                                    value = t1Vol,
                                    onValueChange = {
                                        t1Vol = it
                                        viewModel.updateVolumeSettings(t1Vol, t2Vol)
                                    },
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        activeTrackColor = SleekAccentHigh,
                                        thumbColor = SleekAccentHigh
                                    ),
                                    modifier = Modifier.testTag("voice_volume_slider")
                                )
                            }

                            // Slider 2: Ambient Background SFX
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Ambient BGM Track (Lyria AI)", color = SleekTextDark, fontSize = 11.sp)
                                    Text("${(t2Vol * 100).toInt()}%", color = SleekAccentHigh, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                                Slider(
                                    value = t2Vol,
                                    onValueChange = {
                                        t2Vol = it
                                        viewModel.updateVolumeSettings(t1Vol, t2Vol)
                                    },
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        activeTrackColor = SleekAccentHigh,
                                        thumbColor = SleekAccentHigh
                                    ),
                                    modifier = Modifier.testTag("bgm_volume_slider")
                                )
                            }

                            // Slider 3: Outbox System Render Rate
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Foley Effects", color = SleekTextDark, fontSize = 11.sp)
                                    Text("${(t3Vol * 100).toInt()}%", color = Color(0xFFE65100), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                                Slider(
                                    value = t3Vol,
                                    onValueChange = { t3Vol = it },
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        activeTrackColor = Color(0xFFFFB74D),
                                        thumbColor = Color(0xFFFFB74D)
                                    ),
                                    modifier = Modifier.testTag("foley_volume_slider")
                                )
                            }
                        }

                        Divider(color = SleekBorder, modifier = Modifier.padding(vertical = 12.dp))

                        // Script / Subtitles Section
                        Text(
                            text = "ACTIVE SUBTITLES EDITOR",
                            color = Color(0xFFE65100),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        )

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            itemsIndexed(viewModel.currentSubtitles) { idx, phrase ->
                                var textVal by remember(phrase.text) { mutableStateOf(phrase.text) }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SleekGroupBg.copy(alpha = 0.4f))
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "[${phrase.startMs / 1000}s-${phrase.endMs / 1000}s]",
                                        color = SleekAccentHigh,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.width(72.dp)
                                    )

                                    BasicTextField(
                                        value = textVal,
                                        onValueChange = { newVal ->
                                            textVal = newVal
                                            viewModel.updateSubtitlePhrase(idx, newVal)
                                        },
                                        textStyle = TextStyle(
                                            color = SleekTextDark,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.SansSerif
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 8.dp)
                                            .testTag("subtitle_text_field_$idx")
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // BOTTOM: Timeline track playback seeking & Play controllers
                Surface(
                    color = SleekSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SleekBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Play/Pause button
                            IconButton(
                                onClick = { viewModel.togglePlay() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(SleekAccentHigh)
                                    .testTag("play_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (viewModel.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Toggle Timeline Playback",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // Dynamic Seekbar track block
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val duration = activeProject.durationSeconds
                                    val currentSec = (viewModel.currentPlayPercentage * duration).toInt()
                                    Text(
                                        text = String.format("0:%02d", currentSec),
                                        color = SleekAccentHigh,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = String.format("0:%02d", duration),
                                        color = SleekTextMuted,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Slider(
                                    value = viewModel.currentPlayPercentage,
                                    onValueChange = {
                                        viewModel.currentPlayPercentage = it
                                        viewModel.isPlaying = false // Pause while dragging
                                    },
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        activeTrackColor = SleekAccentHigh,
                                        inactiveTrackColor = SleekGroupBg,
                                        thumbColor = SleekAccentHigh
                                    ),
                                    modifier = Modifier.height(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Visual timeline track block layers
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(SleekGroupBg.copy(alpha = 0.5f))
                                .border(1.dp, SleekBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "CLIP TRACK LAYERS:",
                                color = SleekTextMuted,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.width(130.dp)
                            )

                            // Simulated blocks representing timing segments on timeline
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    color = SleekAccentHigh.copy(alpha = 0.4f),
                                    border = BorderStroke(1.dp, SleekAccentHigh),
                                    modifier = Modifier
                                        .weight(0.4f)
                                        .fillMaxHeight(0.7f)
                                        .clip(RoundedCornerShape(3.dp))
                                ) {}
                                Surface(
                                    color = SleekAccentLow,
                                    border = BorderStroke(1.dp, SleekAccentHigh.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .weight(0.3f)
                                        .fillMaxHeight(0.7f)
                                        .clip(RoundedCornerShape(3.dp))
                                ) {}
                                Surface(
                                    color = Color(0xFFFFE082),
                                    border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                                    modifier = Modifier
                                        .weight(0.5f)
                                        .fillMaxHeight(0.7f)
                                        .clip(RoundedCornerShape(3.dp))
                                ) {}
                            }
                        }
                    }
                }
            }
        }
    }
}
