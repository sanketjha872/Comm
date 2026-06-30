package com.jhainusa.comm.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

import com.jhainusa.comm.ui.theme.PlusJakartaSans

@Preview
@Composable
fun WaitingScreen(mainNavController: NavController = rememberNavController()) {
    Surface(
        modifier = Modifier.fillMaxSize().systemBarsPadding(),
        color = Color(0xFFF9F9FF)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                IconButton(onClick = { /* Handle back */ }) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Back",
                        modifier = Modifier.size(32.dp),
                        tint = Color.Gray
                    )
                }
                Text(
                    text = "Pick a Topic",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = PlusJakartaSans,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Heading
            Text(
                text = "What do you enjoy doing in your free time?",
                textAlign = TextAlign.Center,
                fontSize = 32.sp,
                fontWeight = FontWeight.W600,
                fontFamily = PlusJakartaSans,
                lineHeight = 42.sp,
                color = Color(0xFF262626)
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Circular Progress Area
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(280.dp)
            ) {
                // Gradient Circular Progress
                Canvas(modifier = Modifier.size(260.dp)) {
                    val gradient = Brush.sweepGradient(
                        0.0f to Color(0xFFE0E0FF),
                        0.2f to Color(0xFF7B61FF),
                        0.3f to Color(0xFF6259FF),
                        0.8f to Color(0xFFE0E0FF)
                    )
                    drawArc(
                        brush = gradient,
                        startAngle = -100f,
                        sweepAngle = 310f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Avatar Placeholder
                    Text(text = "👳", fontSize = 56.sp)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "00:26",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PlusJakartaSans,
                        color = Color.Black
                    )
                    
                    Text(
                        text = "Preparation time",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        fontFamily = PlusJakartaSans
                    )
                    Text(
                        text = "0–2 minutes",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        fontFamily = PlusJakartaSans
                    )
                }
            }

            Spacer(modifier = Modifier.height(72.dp))

            // Search Message
            Text(
                text = "Don't lock the screen or exit the app\nduring the search",
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                color = Color.Gray.copy(alpha = 0.9f),
                lineHeight = 22.sp,
                fontFamily = PlusJakartaSans
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Search Settings
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { /* Handle settings */ }
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = Color(0xFF6259FF),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Change Topic Level",
                    color = Color(0xFF6259FF),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    fontFamily = PlusJakartaSans
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom Button
            Button(
                onClick = { mainNavController.navigate("VideoRecodingScreen") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.elevatedButtonElevation(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xE86259FF))
            ) {
                Text(
                    text = "Start Recording",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

