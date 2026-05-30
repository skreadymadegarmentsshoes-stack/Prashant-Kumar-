package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiToolsPanel(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    var scriptTopic by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Shorts") }
    var selectedTone by remember { mutableStateOf("Educational") }

    val categories = listOf("Shorts", "YouTube Screenplay", "Teaser", "Promo")
    val tones = listOf("Educational", "Humorous", "Cinematic", "Dramatic")

    val isGenerating = viewModel.isGeneratingScript
    val generatesResult = viewModel.generatedScriptResult
    val error = viewModel.aiErrorMessage

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Column 1: Input controls ---
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .clip(RoundedCornerShape(12.dp))
                .background(SleekSurface)
                .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "GEMINI SCRIPT CO-PILOT",
                color = SleekAccentHigh,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Topic field
            Text(
                "What is your video about?",
                color = SleekTextTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = scriptTopic,
                onValueChange = { scriptTopic = it },
                placeholder = { Text("e.g. 5 amazing facts about Quantum Computing", color = SleekTextMuted) },
                textStyle = LocalTextStyle.current.copy(color = SleekTextDark, fontSize = 14.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SleekAccentHigh,
                    unfocusedBorderColor = SleekBorder,
                    cursorColor = SleekAccentHigh,
                    focusedContainerColor = SleekSurface,
                    unfocusedContainerColor = SleekBg.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_story_topic_input"),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Video Format Category
            Text(
                "Select Video Format",
                color = SleekTextTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { category ->
                    val isCatActive = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isCatActive) SleekAccentHigh else SleekGroupBg.copy(alpha = 0.7f))
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("category_button_$category")
                    ) {
                        Text(
                            text = category,
                            color = if (isCatActive) Color.White else SleekTextDark,
                            fontSize = 12.sp,
                            fontWeight = if (isCatActive) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tone
            Text(
                "Adjust Voice Tone",
                color = SleekTextTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                tones.forEach { tone ->
                    val isToneActive = selectedTone == tone
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isToneActive) SleekAccentLow else SleekGroupBg.copy(alpha = 0.7f))
                            .border(width = 1.dp, color = if (isToneActive) SleekAccentHigh else Color.Transparent, shape = RoundedCornerShape(20.dp))
                            .clickable { selectedTone = tone }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("tone_button_$tone")
                    ) {
                        Text(
                            text = tone,
                            color = if (isToneActive) SleekAccentHigh else SleekTextDark,
                            fontSize = 12.sp,
                            fontWeight = if (isToneActive) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Write Button
            Button(
                onClick = { viewModel.writeScript(scriptTopic, selectedCategory, selectedTone) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SleekAccentHigh,
                    disabledContainerColor = SleekGroupBg
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("write_script_button"),
                enabled = !isGenerating && scriptTopic.isNotBlank()
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                } else {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Spark logo", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WRITE SCRIPT WITH GEMINI", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                }
            }

            // Error display card
            AnimatedVisibility(
                visible = error != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFF4D4D).copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, Color(0xFFFF4D4D)),
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = error ?: "",
                        color = Color(0xFFFF9E9E),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // --- Column 2: Results & Workspace instantiation ---
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Output Terminal Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE SCRIPT OUTPUT PANEL",
                            color = SleekAccentHigh,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        )

                        // Save script as a workspace project
                        if (generatesResult.isNotEmpty() && !generatesResult.startsWith("Connecting") && !generatesResult.startsWith("API_ERROR") && !generatesResult.contains("API_KEY")) {
                            Button(
                                onClick = {
                                    val safeTitle = if (scriptTopic.length > 25) scriptTopic.take(22) + "..." else scriptTopic
                                    viewModel.saveGeneratedAsProject(safeTitle, selectedCategory, generatesResult)
                                    viewModel.selectedTab = 0 // Transition beautifully directly to Workspace
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SleekAccentLow),
                                modifier = Modifier
                                    .height(30.dp)
                                    .testTag("save_script_project_button")
                            ) {
                                Text("LOAD WORKSPACE", color = SleekAccentHigh, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SleekGroupBg.copy(alpha = 0.5f))
                            .border(1.dp, SleekBorder)
                            .padding(12.dp)
                    ) {
                        if (generatesResult.isBlank() && !isGenerating) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = "Empty script",
                                    tint = SleekBorder,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Your written script will display here in real-time.\nInput parameters and click 'WRITE SCRIPT' above.",
                                    color = SleekTextMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                Text(
                                    text = generatesResult,
                                    color = SleekTextDark,
                                    fontSize = 12.1.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }

            // Youtube SEO Meta tags booster module
            Card(
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YOUTUBE SEO & METADATA BOOST",
                            color = SleekAccentHigh,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        )

                        // Optimize action trigger
                        Button(
                            onClick = {
                                val title = if (viewModel.currentProject != null) viewModel.currentProject!!.title else "ClipDrop AI Studio Breakthrough"
                                val scriptData = if (viewModel.currentProject != null) viewModel.currentProject!!.scriptContent else "Default video presentation details."
                                viewModel.generateSeoData(title, scriptData)
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SleekAccentHigh),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .height(28.dp)
                                .testTag("trigger_seo_button"),
                            enabled = !viewModel.isGeneratingSeo
                        ) {
                            if (viewModel.isGeneratingSeo) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), color = Color.White)
                            } else {
                                Text("BOOST SEO", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Title Result Box
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SleekGroupBg.copy(alpha = 0.5f))
                                .border(1.dp, SleekBorder)
                                .padding(8.dp)
                        ) {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                Text("CLICK-OPTIMISED TITLE", color = SleekTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (viewModel.seoTitleResult.isBlank()) "No optimization indexed yet. Run BOOST SEO." else viewModel.seoTitleResult,
                                    color = SleekTextTitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Tags Result Box
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SleekGroupBg.copy(alpha = 0.5f))
                                .border(1.dp, SleekBorder)
                                .padding(8.dp)
                        ) {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                Text("BOOSTED KEYWORD TAGS", color = Color(0xFFE65100), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (viewModel.seoTagsResult.isBlank()) "ai, clipdrop, production" else viewModel.seoTagsResult,
                                    color = SleekTextDark,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
