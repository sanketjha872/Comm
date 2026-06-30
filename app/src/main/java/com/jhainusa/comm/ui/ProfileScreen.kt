package com.jhainusa.comm.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhainusa.comm.R
import com.jhainusa.comm.ui.theme.PlusJakartaSans

@Composable
fun ProfileScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9FF))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp).systemBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.pp),
                    contentDescription = "Profile Picture",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(id = R.string.profile_name),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PlusJakartaSans,
                        color = Color(0xFF262626)
                    )
                    Text(
                        text = stringResource(id = R.string.profile_status),
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontFamily = PlusJakartaSans
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFD1FAE5)
            ) {
                Text(
                    text = stringResource(id = R.string.profile_edit),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaSans,
                    color = Color(0xFF065F46)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Communication Goals
        ProfileSectionTitle(stringResource(id = R.string.profile_section_goals))
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoalChip(stringResource(id = R.string.profile_goal_vocabulary))
                GoalChip(stringResource(id = R.string.profile_goal_articulation))
                GoalChip(stringResource(id = R.string.profile_goal_clarity))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoalChip(stringResource(id = R.string.profile_goal_pacing))
                GoalChip(stringResource(id = R.string.profile_goal_filler_words))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Session Preferences
        ProfileSectionTitle(stringResource(id = R.string.profile_section_preferences))
        ProfileItem(stringResource(id = R.string.profile_item_reminders), hasChevron = true)
        var voiceFeedback by remember { mutableStateOf(true) }
        ProfileItem(stringResource(id = R.string.profile_item_voice_feedback), showSwitch = true, switchValue = voiceFeedback, onSwitchChange = { voiceFeedback = it })

        Spacer(modifier = Modifier.height(24.dp))

        // App Settings
        ProfileSectionTitle(stringResource(id = R.string.profile_section_settings))
        ProfileItem(stringResource(id = R.string.profile_item_notifications))
        ProfileItem(stringResource(id = R.string.profile_item_language), hasChevron = true)
        ProfileItem(stringResource(id = R.string.profile_item_dark_mode))
        ProfileItem(stringResource(id = R.string.profile_item_subscription), hasChevron = true)

        Spacer(modifier = Modifier.height(24.dp))

        // Support
        ProfileSectionTitle(stringResource(id = R.string.profile_section_support))
        ProfileItem(stringResource(id = R.string.profile_item_contact), hasChevron = true)
        ProfileItem(stringResource(id = R.string.profile_item_terms), hasChevron = true)
        ProfileItem(stringResource(id = R.string.profile_item_about), hasChevron = true)

        Spacer(modifier = Modifier.height(32.dp))

        // Logout Button
        Button(
            onClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D3E33))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(id = R.string.profile_logout),
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
fun ProfileSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = PlusJakartaSans,
        color = Color(0xFF262626)
    )
}

@Composable
fun GoalChip(label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFE5E7EB).copy(alpha = 0.5f)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = Color(0xFF374151)
        )
    }
}

@Composable
fun ProfileItem(
    title: String,
    hasChevron: Boolean = false,
    showSwitch: Boolean = false,
    switchValue: Boolean = false,
    onSwitchChange: (Boolean) -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = PlusJakartaSans,
            color = Color(0xFF262626)
        )
        if (hasChevron) {
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
        } else if (showSwitch) {
            Switch(
                checked = switchValue,
                onCheckedChange = onSwitchChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF2D3E33),
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.LightGray,
                    uncheckedBorderColor = Color.Transparent
                ),
                modifier = Modifier.scale(0.6f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen()
}
