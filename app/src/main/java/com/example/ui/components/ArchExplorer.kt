package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
fun ArchExplorer(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.systemLogs.collectAsState()

    // Interactive Node Selector State
    var selectedNode by remember { mutableStateOf<ArchNode?>(null) }

    val clientLayerNodes = listOf(
        ArchNode("Web Client", "Next.js 15 Frontend", "CLI", "Operational", "SSR edge caching", "/"),
        ArchNode("React Native Mobile", "Android / iOS App", "CLI", "Operational", "Native rendering core", "com.aistudio.clipdrop"),
        ArchNode("PWA Offline Client", "Progressive Web App", "CLI", "Operational", "Service workers caching", "/pwa")
    )

    val gatewayNode = ArchNode("API Gateway", "Kong / Nginx Gateway", "GTW", "Operational", "Rate limiting, SSL termination, Load balancing", ":443/api/*")

    val apiProtocols = listOf(
        ArchNode("REST API", "NestJS controller routing", "API", "Active", "Standard CRUD / Project flows", "/api/v1/projects"),
        ArchNode("GraphQL API", "Apollo Server engine", "API", "Active", "Asset metrics aggregation", "/graphql"),
        ArchNode("WebSockets", "Socket.IO clusters", "API", "Operational", "Real-time subtitle rendering status", "/ws/render"),
        ArchNode("gRPC API", "Node.js Workers", "API", "Operational", "Heavy media asset encoding RPCs", ":50051")
    )

    val microserviceNodes = listOf(
        ArchNode("Auth Service", "Prisma auth logic", "SVC", "Operational", "JWT authorization checks", "POST /auth/login"),
        ArchNode("Video Service", "Video timing indexer", "SVC", "Operational", "Timeline structure serialization", "POST /video/timeline"),
        ArchNode("AI Service", "Gemini LLM integration", "SVC", "Operational", "Prompt synthesis & metadata parser", "POST /ai/generate"),
        ArchNode("Render Farm", "FFmpeg Render workers", "SVC", "Idle", "Stitching scene assets with audio tracks", "RPC RenderQueue"),
        ArchNode("Analytics Service", "Telemetry aggregators", "SVC", "Operational", "Click retention scoring logic", "GET /metrics/engagement"),
        ArchNode("Billing Service", "Stripe subscription API", "SVC", "Operational", "Active credits and tier checking", "POST /billing/hook")
    )

    val dataLayerNodes = listOf(
        ArchNode("PostgreSQL", "Primary relational store", "DB", "Active", "User profiles, project schema", "tcp://db-master:5432"),
        ArchNode("Redis Cluster", "High-speed cache & pub/sub", "DB", "Active", "Render event queues, token lists", "tcp://redis-cluster:6379"),
        ArchNode("Elasticsearch", "Metadata search index", "DB", "Operational", "SEO terms & trend hunting keywords", "tcp://search-cluster:9200")
    )

    val storageNodes = listOf(
        ArchNode("AWS S3", "Media assets vault", "STR", "Operational", "Input video clips, synthesized TTS audio", "s3://clipdrop-assets"),
        ArchNode("Cloudflare R2", "CDN Edge delivery", "STR", "Active", "Static thumbnails, cached subtitles", "https://cdn.clipdrop.ai")
    )

    val foundationAiNodes = listOf(
        ArchNode("Gemini Pro API", "Google Foundation Model", "AI", "Active", "Script writing, subtitle tags, YouTube SEO", "gemini-3.5-flash (Injected)"),
        ArchNode("Whisper Model", "Speech transcription", "AI", "Operational", "Audio track speech-to-text", "openai-whisper-v3"),
        ArchNode("ElevenLabs", "AI Voice synthesis", "AI", "Operational", "Synthesized voice talent render", "elevenlabs-multilingual-v2")
    )

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Left: Vertical Monorepo Layers Map ---
        Column(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "SYSTEM ARCHITECTURE MODEL MAP",
                color = SleekAccentHigh,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.2.sp
            )

            // LAYER 1: CLI
            ArchLayerCard("CLIENT LAYER", SleekAccentHigh) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    clientLayerNodes.forEach { NodeItemButton(it, selectedNode) { selectedNode = it } }
                }
            }

            // Connection Arrow Visual
            CenterDotArrow()

            // LAYER 2: GATEWAY
            ArchLayerCard("API GATEWAY (Proxy Firewall)", Color(0xFFE65100)) {
                NodeItemButton(gatewayNode, selectedNode) { selectedNode = gatewayNode }
            }

            CenterDotArrow()

            // LAYER 3: APIS PROTOCOLS
            ArchLayerCard("API SCHEMAS & PROTOCOLS", SleekAccentHigh) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    apiProtocols.forEach { NodeItemButton(it, selectedNode) { selectedNode = it } }
                }
            }

            CenterDotArrow()

            // LAYER 4: MICROSERVICES
            ArchLayerCard("MICROSERVICES CLUSTER", Color(0xFFC2185B)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    microserviceNodes.forEach { NodeItemButton(it, selectedNode) { selectedNode = it } }
                }
            }

            CenterDotArrow()

            // LAYER 5: PERSISTENT STORES
            ArchLayerCard("DATA & STORAGE METASTORES (AWS S3, Postgres, Redis)", SleekActiveGreen) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        dataLayerNodes.forEach { NodeItemButton(it, selectedNode) { selectedNode = it } }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        storageNodes.forEach { NodeItemButton(it, selectedNode) { selectedNode = it } }
                    }
                }
            }

            CenterDotArrow()

            // LAYER 6: AI CORES
            ArchLayerCard("AI CORE MODELS & SYNTHESIZERS", SleekAccentHigh) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    foundationAiNodes.forEach { NodeItemButton(it, selectedNode) { selectedNode = it } }
                }
            }
        }

        // --- Right: Diagnostics Console Tool ---
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Interactive Node details
            Card(
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "NODE INSPECTIONS",
                        color = SleekAccentHigh,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (selectedNode == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No node selected.\nTap on any block on search map to inspect live specifications, connection endpoints, and status metrics.",
                                color = SleekTextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        val node = selectedNode!!
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = node.name.uppercase(),
                                    color = SleekTextTitle,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (node.status == "Active" || node.status == "Operational") SleekActiveGreen.copy(alpha = 0.15f) else Color(0xFFFFF3E0))
                                        .border(1.dp, if (node.status == "Active" || node.status == "Operational") SleekActiveGreen else Color(0xFFFFB74D), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = node.status.uppercase(),
                                        color = if (node.status == "Active" || node.status == "Operational") SleekActiveGreen else Color(0xFFE65100),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Text(
                                text = node.subtitle,
                                color = SleekTextMuted,
                                fontSize = 12.sp
                            )

                            Divider(color = SleekBorder, modifier = Modifier.padding(vertical = 4.dp))

                            Text("SYSTEM RESPONSIBILITIES:", color = Color(0xFFE65100), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text(node.details, color = SleekTextDark, fontSize = 12.sp)

                            Spacer(modifier = Modifier.height(6.dp))

                            Text("API ENDPOINT / URI ACCESS:", color = SleekAccentHigh, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SleekGroupBg.copy(alpha = 0.5f))
                                    .border(1.dp, SleekBorder)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = node.endpoint,
                                    color = SleekActiveGreen,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Real-time Gateway logs
            Card(
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "REALTIME DISTRIBUTED ENGINE CONSOLE",
                        color = SleekTextTitle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(logs) { log ->
                            Text(
                                text = log,
                                color = if (log.contains("DATABASE")) SleekActiveGreen
                                else if (log.contains("AI")) SleekAccentHigh
                                else if (log.contains("SVC")) Color(0xFFC2185B)
                                else SleekTextMuted,
                                fontSize = 10.2.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Component Helper Blocks ---
@Composable
fun ArchLayerCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SleekSurface),
        border = BorderStroke(1.dp, SleekBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun NodeItemButton(
    node: ArchNode,
    selectedNode: ArchNode?,
    onClick: () -> Unit
) {
    val isSelected = selectedNode?.name == node.name
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) SleekAccentLow else SleekGroupBg.copy(alpha = 0.7f))
            .border(1.dp, if (isSelected) SleekAccentHigh else SleekBorder, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("node_${node.name.replace(" ", "_").lowercase()}")
    ) {
        Text(
            text = node.name,
            color = if (isSelected) SleekAccentHigh else SleekTextDark,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CenterDotArrow() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxHeight().width(30.dp)) {
            drawLine(
                color = SleekBorder,
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width / 2f, size.height),
                strokeWidth = 2f
            )
            drawCircle(
                color = SleekAccentHigh,
                radius = 3.dp.toPx(),
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }
    }
}

data class ArchNode(
    val name: String,
    val subtitle: String,
    val type: String,
    val status: String,
    val details: String,
    val endpoint: String
)
