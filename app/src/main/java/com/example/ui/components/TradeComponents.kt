package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// Premium filled dark text input
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = BrandMutedGray, fontSize = 14.sp) },
        modifier = modifier.fillMaxWidth(),
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        singleLine = singleLine,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = BrandWhiteAccent,
            unfocusedTextColor = BrandWhiteAccent,
            focusedContainerColor = BrandDarkSurfaceVariant.copy(alpha = 0.5f),
            unfocusedContainerColor = BrandDarkSurface.copy(alpha = 0.5f),
            focusedBorderColor = BrandDeepPrimary,
            unfocusedBorderColor = BrandCardBorder,
            cursorColor = BrandDeepPrimary
        )
    )
}

// Custom modern primary action button with deep Material3 ripple feedback
@Composable
fun TradeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BrandDeepPrimary,
    contentColor: Color = Color(0xFF0B0D10),
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = BrandMutedGray.copy(alpha = 0.3f),
            disabledContentColor = BrandMutedGray
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = contentColor,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

// Gorgeous gradient-filled premium Canvas Line Chart
@Composable
fun EquityLineChart(
    dataPoints: List<Double>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    lineColor: Color = BrandDeepPrimary,
    gridColor: Color = BrandCardBorder
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(BrandDarkSurface, RoundedCornerShape(16.dp))
            .border(1.dp, BrandCardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        if (dataPoints.size < 2) {
            // Empty State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Establishing Analytics...",
                    color = BrandWhiteAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Log manual mock trades to generate the equity line graph.",
                    color = BrandMutedGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        } else {
            val maxVal = dataPoints.maxOrNull() ?: 1.0
            val minVal = dataPoints.minOrNull() ?: 0.0
            val valueRange = if (maxVal - minVal == 0.0) 1.0 else maxVal - minVal

            Column(modifier = Modifier.fillMaxSize()) {
                // Top header of chart
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text("EQUITY LOGS", fontSize = 10.sp, fontWeight = FontWeight.Black, color = BrandMutedGray)
                        Text(
                            "$${String.format("%,.2f", dataPoints.last())}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandDeepPrimary
                        )
                    }
                    val growth = ((dataPoints.last() - dataPoints.first()) / dataPoints.first()) * 100.0
                    Text(
                        text = (if (growth >= 0.0) "+" else "") + String.format("%.2f%%", growth),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (growth >= 0.0) BrandDeepPrimary else BrandLossRed,
                        modifier = Modifier
                            .background(
                                (if (growth >= 0.0) BrandDeepPrimary else BrandLossRed).copy(alpha = 0.15f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Canvas line plot
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val width = size.width
                    val height = size.height
                    val spacingX = width / (dataPoints.size - 1)

                    // Draw Horizontal grid lines
                    val gridLines = 4
                    for (i in 0..gridLines) {
                        val y = (height / gridLines) * i
                        drawLine(
                            color = gridColor.copy(alpha = 0.3f),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1f
                        )
                    }

                    // Map value coordinate list to Canvas space
                    val coordinates = dataPoints.mapIndexed { index, value ->
                        val x = index * spacingX
                        val normalizedY = (value - minVal) / valueRange
                        // Reverse Y coordinates because Canvas 0,0 is Top-Left
                        val y = height - (normalizedY.toFloat() * height)
                        Offset(x, y)
                    }

                    // Stroke Path drawing
                    val strokePath = Path().apply {
                        if (coordinates.isNotEmpty()) {
                            moveTo(coordinates.first().x, coordinates.first().y)
                            for (i in 1 until coordinates.size) {
                                val current = coordinates[i]
                                val prev = coordinates[i - 1]
                                // Cubic bezier control points for smoother vectors
                                val cp1X = prev.x + (current.x - prev.x) / 2f
                                cubicTo(cp1X, prev.y, cp1X, current.y, current.x, current.y)
                            }
                        }
                    }

                    // Background Gradient fill shader path
                    val fillPath = Path().apply {
                        if (coordinates.isNotEmpty()) {
                            moveTo(coordinates.first().x, height)
                            lineTo(coordinates.first().x, coordinates.first().y)
                            for (i in 1 until coordinates.size) {
                                val current = coordinates[i]
                                val prev = coordinates[i - 1]
                                val cp1X = prev.x + (current.x - prev.x) / 2f
                                cubicTo(cp1X, prev.y, cp1X, current.y, current.x, current.y)
                            }
                            lineTo(coordinates.last().x, height)
                            close()
                        }
                    }

                    // Drawing visual items
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent),
                            startY = 0f,
                            endY = height
                        )
                    )

                    drawPath(
                        path = strokePath,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Draw glowing circular indicator on last point
                    if (coordinates.isNotEmpty()) {
                        drawCircle(
                            color = lineColor,
                            radius = 6.dp.toPx(),
                            center = coordinates.last()
                        )
                        drawCircle(
                            color = BrandWhiteAccent,
                            radius = 2.5.dp.toPx(),
                            center = coordinates.last()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Labels bar beneath graph
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (lbl in labels) {
                        Text(lbl, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BrandMutedGray)
                    }
                }
            }
        }
    }
}

// Custom modern Pie Ratio Gauge for win/loss analytics
@Composable
fun WinLossGauge(
    winCount: Int,
    lossCount: Int,
    modifier: Modifier = Modifier
) {
    val total = winCount + lossCount
    val winPercentage = if (total > 0) (winCount.toFloat() / total) * 100f else 0f

    val winSweepAngle = if (total > 0) (winCount.toFloat() / total) * 360f else 180f
    val lossSweepAngle = 360f - winSweepAngle

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BrandDarkSurface, RoundedCornerShape(16.dp))
            .border(1.dp, BrandCardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 12.dp.toPx()
                // Draw grey underlying shadow ring
                drawArc(
                    color = BrandCardBorder.copy(alpha = 0.5f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )

                if (total == 0) {
                    drawArc(
                        color = BrandMutedGray,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                } else {
                    // Win sweep arc
                    drawArc(
                        color = BrandDeepPrimary,
                        startAngle = -90f,
                        sweepAngle = winSweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    // Loss sweep arc
                    drawArc(
                        color = BrandLossRed,
                        startAngle = -90f + winSweepAngle,
                        sweepAngle = lossSweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%.0f%%", winPercentage),
                    color = BrandWhiteAccent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text("WIN RATIO", color = BrandMutedGray, fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.width(24.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                "WIN/LOSS DISTRIBUTION",
                fontSize = 10.sp,
                color = BrandMutedGray,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$winCount Winning Trades",
                color = BrandDeepPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$lossCount Losing Trades",
                color = BrandLossRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${winCount + lossCount} Execution entries recorded",
                color = BrandMutedGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// Float floating bar showing simulated top indices values (BTC, TSLA, AAPL, EUR)
@Composable
fun IndicesLiveTicker(
    simulatedPriceOffsets: Map<String, Double>
) {
    val btcOffset = simulatedPriceOffsets["BTC/USD"] ?: 0.0
    val nvdaOffset = simulatedPriceOffsets["NVDA"] ?: 0.0
    val eurOffset = simulatedPriceOffsets["EUR/USD"] ?: 0.0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrandDarkSurfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TickerItem("BTC/USD", 67450.0 + btcOffset, btcOffset >= 0)
        Divider(modifier = Modifier.height(14.dp).width(1.dp), color = BrandCardBorder)
        TickerItem("NVDA", 860.50 + nvdaOffset, nvdaOffset >= 0)
        Divider(modifier = Modifier.height(14.dp).width(1.dp), color = BrandCardBorder)
        TickerItem("EUR/USD", 1.0924 + eurOffset, eurOffset >= 0, isForex = true)
    }
}

@Composable
fun TickerItem(name: String, price: Double, isUp: Boolean, isForex: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(name, fontSize = 10.sp, color = BrandMutedGray, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = if (isForex) String.format("%.4f", price) else String.format("%.2f", price),
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            color = BrandWhiteAccent
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = if (isUp) "▲" else "▼",
            fontSize = 9.sp,
            color = if (isUp) BrandDeepPrimary else BrandLossRed
        )
    }
}

// Beautiful Animated Banner Toast Alert for user actions feedback
@Composable
fun AnimatedToastBanner(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
            border = borderStroke(BrandDeepPrimary),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message ?: "",
                    color = BrandWhiteAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = BrandDeepPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun borderStroke(color: Color) = androidx.compose.foundation.BorderStroke(1.2.dp, color)
