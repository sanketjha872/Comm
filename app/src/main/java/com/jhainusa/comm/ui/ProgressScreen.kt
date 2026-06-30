package com.jhainusa.comm.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhainusa.comm.R
import com.jhainusa.comm.ui.theme.PlusJakartaSans

@Composable
fun ProgressScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9FF))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp).systemBarsPadding()
    ) {

        Text(
            text = stringResource(id = R.string.progress_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = Color(0xFF262626)
        )
        Text(
            text = stringResource(id = R.string.progress_subtitle),
            fontSize = 16.sp,
            color = Color.Gray,
            fontFamily = PlusJakartaSans
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2D3E33))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = stringResource(id = R.string.progress_overall_improvement),
                    color = Color.White.copy(alpha = 0.7f),
                    fontFamily = PlusJakartaSans,
                    fontSize = 14.sp
                )
                Text(
                    text = "+24%",
                    color = Color.White,
                    fontFamily = PlusJakartaSans,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = R.string.progress_time_range),
                    color = Color.White.copy(alpha = 0.7f),
                    fontFamily = PlusJakartaSans,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(id = R.string.progress_performance_trends),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = Color(0xFF262626)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        // Placeholder for a Chart
        Card(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    
                    // Simple line chart mockup
                    val points = listOf(
                        Offset(0f, height * 0.8f),
                        Offset(width * 0.2f, height * 0.6f),
                        Offset(width * 0.4f, height * 0.7f),
                        Offset(width * 0.6f, height * 0.4f),
                        Offset(width * 0.8f, height * 0.3f),
                        Offset(width, height * 0.2f)
                    )
                    
                    for (i in 0 until points.size - 1) {
                        drawLine(
                            color = Color(0xFF6259FF),
                            start = points[i],
                            end = points[i + 1],
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(id = R.string.progress_key_metrics),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = Color(0xFF262626)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        MetricItem(stringResource(id = R.string.progress_metric_confidence), 85)
        MetricItem(stringResource(id = R.string.progress_metric_clarity), 72)
        MetricItem(stringResource(id = R.string.progress_metric_pacing), 64)
        MetricItem(stringResource(id = R.string.progress_metric_body_language), 78)

        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
fun MetricItem(label: String, score: Int) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = PlusJakartaSans,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$score%",
                fontFamily = PlusJakartaSans,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6259FF)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Color(0xFF6259FF),
            trackColor = Color(0xFFF0F0F0),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}
