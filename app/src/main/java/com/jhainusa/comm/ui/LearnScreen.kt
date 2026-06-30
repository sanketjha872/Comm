package com.jhainusa.comm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhainusa.comm.R
import com.jhainusa.comm.ui.theme.PlusJakartaSans

@Composable
fun LearnScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9FF))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp).systemBarsPadding()
    ) {

        Text(
            text = stringResource(id = R.string.learn_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = Color(0xFF262626)
        )
        Text(
            text = stringResource(id = R.string.learn_subtitle),
            fontSize = 16.sp,
            color = Color.Gray,
            fontFamily = PlusJakartaSans
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Search Bar
        OutlinedTextField(
            value = "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(id = R.string.learn_search_hint), fontFamily = PlusJakartaSans, color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Color(0xFF6259FF)
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        LearnSectionTitle(stringResource(id = R.string.learn_popular_courses))
        Spacer(modifier = Modifier.height(16.dp))
        
        CourseCard(
            title = "Mastering Body Language",
            duration = "45 mins",
            lessons = 8,
            progress = 0.6f
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        CourseCard(
            title = "The Art of Persuasion",
            duration = "1h 20m",
            lessons = 12,
            progress = 0.2f
        )

        Spacer(modifier = Modifier.height(32.dp))

        LearnSectionTitle(stringResource(id = R.string.learn_quick_tips))
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TipCard(stringResource(id = R.string.learn_tip_eye_contact), Modifier.weight(1f))
            TipCard(stringResource(id = R.string.learn_tip_active_listening), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
fun LearnSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = PlusJakartaSans,
        color = Color(0xFF262626)
    )
}

@Composable
fun CourseCard(title: String, duration: String, lessons: Int, progress: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PlusJakartaSans,
                        color = Color(0xFF262626)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.learn_course_info, lessons, duration),
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontFamily = PlusJakartaSans
                    )
                }
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF6259FF), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = Color(0xFF6259FF),
                trackColor = Color(0xFFF0F0F0),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

@Composable
fun TipCard(title: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E7FF))
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontFamily = PlusJakartaSans,
                fontSize = 15.sp,
                color = Color(0xFF1E1B4B)
            )
        }
    }
}
