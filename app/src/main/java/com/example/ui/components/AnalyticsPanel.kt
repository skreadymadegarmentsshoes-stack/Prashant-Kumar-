package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.StudioViewModel

@Composable
fun AnalyticsPanel(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "CHANNELS PERFORMANCE INDEX",
            color = SleekAccentHigh,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Row 1: Metrics Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: Total Views
            Card(
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL VIEWS", color = SleekTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Icon(imageVector = Icons.Default.Visibility, contentDescription = "Views icon", tint = SleekAccentHigh)
                    }
                    Text("132,490", color = SleekTextTitle, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ArrowDropUp, contentDescription = "Arrow up", tint = SleekActiveGreen)
                        Text("+18.4% vs last week", color = SleekActiveGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card 2: CTR
            Card(
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AVG CLICK-THROUGH RATE", color = SleekTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Icon(imageVector = Icons.Default.QueryStats, contentDescription = "CTR icon", tint = SleekAccentHigh)
                    }
                    Text("8.45%", color = SleekTextTitle, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ArrowDropUp, contentDescription = "Arrow up", tint = SleekActiveGreen)
                        Text("+1.1% vs industry cap", color = SleekActiveGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card 3: Watch Time
            Card(
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ESTIMATED EARNINGS", color = SleekTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Icon(imageVector = Icons.Default.BarChart, contentDescription = "Earnings icon", tint = Color(0xFFFF9800))
                    }
                    Text("$2,410.82", color = SleekTextTitle, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ArrowDropUp, contentDescription = "Arrow up", tint = SleekActiveGreen)
                        Text("+24.9% vs previous payout", color = SleekActiveGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Row 2: Custom Live Graph Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SleekSurface),
            border = BorderStroke(1.dp, SleekBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "TRAFFIC ENGAGEMENT RETENTION TRAJECTORY (WEEKLY)",
                    color = SleekTextTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "A realtime graph compiling views flow over user segments, powered by local SQLite cached dataset indexing.",
                    color = SleekTextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // The Chart Panel drawing beautifully on Canvas!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SleekGroupBg.copy(alpha = 0.5f))
                        .border(1.dp, SleekBorder)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        // Grid lines
                        val gridLinesCount = 5
                        for (i in 0..gridLinesCount) {
                            val y = height * (i.toFloat() / gridLinesCount)
                            drawLine(
                                color = SleekBorder.copy(alpha = 0.4f),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1f
                            )
                        }

                        // Coordinates representation
                        val points = listOf(
                            Offset(0f, height * 0.85f),
                            Offset(width * 0.15f, height * 0.70f),
                            Offset(width * 0.30f, height * 0.75f),
                            Offset(width * 0.45f, height * 0.35f),
                            Offset(width * 0.60f, height * 0.40f),
                            Offset(width * 0.75f, height * 0.15f),
                            Offset(width * 0.90f, height * 0.25f),
                            Offset(width, height * 0.10f)
                        )

                        // Draw path area gradient (solid neon fill)
                        val pathFill = Path().apply {
                            moveTo(0f, height)
                            lineTo(points.first().x, points.first().y)
                            for (p in points) {
                                lineTo(p.x, p.y)
                            }
                            lineTo(width, height)
                            close()
                        }
                        drawPath(
                            path = pathFill,
                            brush = Brush.verticalGradient(
                                colors = listOf(SleekAccentHigh.copy(alpha = 0.25f), Color.Transparent),
                                startY = 0f,
                                endY = height
                            )
                        )

                        // Draw vector path line (Smooth curve or simple high-fidelity strokes)
                        val linePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (p in points) {
                                lineTo(p.x, p.y)
                            }
                        }
                        drawPath(
                            path = linePath,
                            color = SleekAccentHigh,
                            style = Stroke(width = 4.dp.toPx())
                        )

                        // Highlight dots with outer rings
                        for (p in points) {
                            drawCircle(
                                color = SleekAccentHigh,
                                radius = 6.dp.toPx(),
                                center = p
                            )
                            drawCircle(
                                color = SleekSurface,
                                radius = 3.dp.toPx(),
                                center = p
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // X-axis legend coordinates
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun", "Peak").forEach { day ->
                        Text(
                            text = day,
                            color = SleekTextMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(42.dp)
                        )
                    }
                }
            }
        }
    }
}
