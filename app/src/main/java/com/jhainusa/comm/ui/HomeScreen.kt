package com.jhainusa.comm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jhainusa.comm.R
import com.jhainusa.comm.ui.theme.PlusJakartaSans

@Composable
fun HomeScreen(navController: NavHostController,mainNavController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9FF))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp).systemBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(id = R.string.home_greeting),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaSans,
                    color = Color(0xFF262626)
                )
                Text(
                    text = stringResource(id = R.string.home_subtitle),
                    fontSize = 16.sp,
                    color = Color.Gray,
                    fontFamily = PlusJakartaSans
                )
            }
            IconButton(
                onClick = { },
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.Black)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // UI from image: Prompt
        Text(
            text = stringResource(id = R.string.home_today_topic),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = Color(0xFF262626),
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(id = R.string.home_practice_prompt),
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = PlusJakartaSans,
                    color = Color(0xFF4A4A4A),
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Button(
                    onClick = { mainNavController.navigate("Waiting Screen") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6259FF))
                ) {
                    Text(
                        stringResource(id = R.string.home_start_training), 
                        fontFamily = PlusJakartaSans, 
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Search Bar with Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(id = R.string.home_search_hint), fontFamily = PlusJakartaSans, color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color(0xFF6259FF)
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            IconButton(
                onClick = { },
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White, RoundedCornerShape(16.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Categories / Recommended
        Text(
            text = stringResource(id = R.string.home_recommended),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = Color(0xFF262626),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CategoryCard(
                stringResource(id = R.string.home_category_job_interview), 
                stringResource(id = R.string.home_topics_count, 12), 
                Color(0xFFE0E0FF), 
                Modifier.weight(1f)
            )
            CategoryCard(
                stringResource(id = R.string.home_category_casual_talk), 
                stringResource(id = R.string.home_topics_count, 8), 
                Color(0xFFFFE0E0), 
                Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
fun CategoryCard(title: String, subtitle: String, bgColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontFamily = PlusJakartaSans, fontSize = 16.sp)
            Text(subtitle, fontSize = 13.sp, fontFamily = PlusJakartaSans, color = Color.DarkGray)
        }
    }
}

