package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudyLog
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ActivityWeeklyChart(logs: List<StudyLog>, modifier: Modifier = Modifier) {
    val currentThemePrimary = MaterialTheme.colorScheme.primary
    val currentThemeSecondary = MaterialTheme.colorScheme.secondary
    val currentThemeTertiary = MaterialTheme.colorScheme.tertiary
    
    val heightAnim = remember { Animatable(0f) }
    LaunchedEffect(logs) {
        heightAnim.animateTo(1f, animationSpec = tween(1000))
    }

    // Prepare reviews per last 7 days count
    val calendar = Calendar.getInstance()
    val sdf = SimpleDateFormat("EE", Locale.getDefault())
    val datesSdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())

    val last7DaysData = remember(logs) {
        val daysList = mutableListOf<Pair<String, Int>>()
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val dateLabel = sdf.format(cal.time)
            val compareKey = datesSdf.format(cal.time)
            
            val reviewsCount = logs.count { log ->
                datesSdf.format(Date(log.timestamp)) == compareKey
            }
            daysList.add(dateLabel to reviewsCount)
        }
        daysList
    }

    val maxReviews = remember(last7DaysData) {
        val maxVal = last7DaysData.maxOfOrNull { it.second } ?: 1
        if (maxVal == 0) 5 else maxVal
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 6.dp,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Hoạt động 7 ngày gần nhất",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                last7DaysData.forEach { (day, count) ->
                    val proportion = count.toFloat() / maxReviews
                    val animatedPercentage = proportion * heightAnim.value

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            // Column drawing
                            if (animatedPercentage > 0.05f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(animatedPercentage)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    currentThemePrimary,
                                                    currentThemeSecondary.copy(alpha = 0.7f)
                                                )
                                            ),
                                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                        )
                                )
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.offset(y = (-18).dp)
                                )
                            } else {
                                // Draw extremely subtle empty state placeholder dot
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RetentionCurveChart(modifier: Modifier = Modifier) {
    val startColor = MaterialTheme.colorScheme.primary
    val endColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, animationSpec = tween(1200))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 6.dp,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Đường Cong Quên Lãng (Ebbinghaus)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Trí nhớ cải thiện 4x nhờ phương pháp Spaced Repetition",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val width = size.width
                    val height = size.height

                    // Drawing background horizontal grids
                    for (i in 1..3) {
                        val gridY = height * (i / 4f)
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.25f),
                            start = Offset(0f, gridY),
                            end = Offset(width, gridY),
                            strokeWidth = 2f
                        )
                    }

                    // Drawing Ebbinghaus forgetting curve line with restoration ripples
                    val curvePath = Path().apply {
                        // Start at 100% (Day 0)
                        moveTo(0f, 0f)
                        
                        // Drop 1 (No review curve)
                        cubicTo(
                            width * 0.1f, height * 0.7f,
                            width * 0.2f, height * 0.85f,
                            width * 0.3f, height * 0.9f
                        )

                        // 1st review restore to 100%
                        quadraticTo(
                            width * 0.31f, height * 0.1f,
                            width * 0.32f, 20f
                        )

                        // Drop 2 (Decays slower)
                        cubicTo(
                            width * 0.45f, height * 0.4f,
                            width * 0.55f, height * 0.55f,
                            width * 0.65f, height * 0.62f
                        )

                        // 2nd review restore to 100%
                        quadraticTo(
                            width * 0.66f, height * 0.05f,
                            width * 0.67f, 10f
                        )

                        // Drop 3 (Sustains high retention!)
                        cubicTo(
                            width * 0.8f, height * 0.15f,
                            width * 0.9f, height * 0.18f,
                            width, height * 0.2f
                        )
                    }

                    drawPath(
                        path = curvePath,
                        brush = Brush.horizontalGradient(listOf(startColor, endColor)),
                        style = Stroke(width = 6f, miter = 5f)
                    )

                    // Draw glowing memory restoration points
                    val spot1 = Offset(width * 0.32f, 20f * animProgress.value)
                    val spot2 = Offset(width * 0.67f, 10f * animProgress.value)
                    
                    drawCircle(
                        color = startColor,
                        radius = 12f * animProgress.value,
                        center = spot1
                    )
                    drawCircle(
                        color = endColor,
                        radius = 12f * animProgress.value,
                        center = spot2
                    )

                    drawCircle(
                        color = Color.White,
                        radius = 5f * animProgress.value,
                        center = spot1
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 5f * animProgress.value,
                        center = spot2
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ngày 0",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Ngày 3 (Ôn lần 1)",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ngày 7 (Ôn lần 2)",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "Lưu nhớ dài hạn",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
