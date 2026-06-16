package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BookViewModel
import com.example.ui.theme.Brass
import com.example.ui.theme.Burgundy
import com.example.ui.theme.OxfordBlue

@Composable
fun AudioPlayerScreen(viewModel: BookViewModel, modifier: Modifier = Modifier) {
    val audiobook by viewModel.currentAudiobook.collectAsState()
    val isPlaying by viewModel.isAudioPlaying.collectAsState()
    val playSpeed by viewModel.audioPlaybackSpeed.collectAsState()
    val progress by viewModel.audioProgress.collectAsState()
    val sleepTimer by viewModel.sleepTimerMinutes.collectAsState()

    if (audiobook == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active narration loaded")
        }
        return
    }

    val book = audiobook!!

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("audio_player_screen")
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // --- Top Bar ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo("library") },
                modifier = Modifier.testTag("back_button_player")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Player")
            }

            Text(
                text = "AUDIBLE SCRIPTORIUM",
                style = MaterialTheme.typography.labelSmall,
                color = Brass,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            IconButton(onClick = { /* offline download toggle */ }) {
                Icon(Icons.Default.CloudDownload, contentDescription = "Offline enabled", tint = MaterialTheme.colorScheme.primary)
            }
        }

        // --- Cover Artwork ---
        Card(
            modifier = Modifier
                .size(200.dp, 300.dp)
                .clip(RoundedCornerShape(8.dp)),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(OxfordBlue, Burgundy)
                        )
                    )
                    .padding(16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = book.genre.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Brass,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.displaySmall,
                        fontFamily = FontFamily.Serif,
                        color = Color.White,
                        lineHeight = 28.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.LightGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            // --- Title Details ---
            Text(
                text = book.title,
                style = MaterialTheme.typography.headlineLarge,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Narrated by ${book.narrator ?: "Sir Jonathan Kent"}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // --- Controls: Sleep timer and Speed ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Variable play speed
            Button(
                onClick = {
                    val nextSpeed = when (playSpeed) {
                        1.0f -> 1.25f
                        1.25f -> 1.5f
                        1.5f -> 2.0f
                        2.0f -> 0.75f
                        else -> 1.0f
                    }
                    viewModel.setAudioPlaybackSpeed(nextSpeed)
                },
                modifier = Modifier.testTag("audio_speed_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            ) {
                Icon(Icons.Default.Speed, contentDescription = "Speed", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "${playSpeed}x", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }

            // Sleep timer
            Button(
                onClick = {
                    val nextTimer = when (sleepTimer) {
                        0 -> 15
                        15 -> 30
                        30 -> 60
                        else -> 0
                    }
                    viewModel.setSleepTimer(nextTimer)
                },
                modifier = Modifier.testTag("sleep_timer_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            ) {
                Icon(Icons.Outlined.Timer, contentDescription = "Timer", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (sleepTimer == 0) "Sleep Off" else "${sleepTimer}m",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // --- Seeker Slider Bar ---
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = progress,
                onValueChange = { viewModel.setAudioProgress(it) },
                colors = SliderDefaults.colors(
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    thumbColor = Brass
                ),
                modifier = Modifier.fillMaxWidth().testTag("audio_slider")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "04:12", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = book.audioDuration ?: "15h 42m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // --- Core Player Navigation Keys ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Skip Back 15s
            IconButton(
                onClick = { viewModel.setAudioProgress((progress - 0.02f).coerceIn(0f, 1f)) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Replay10, contentDescription = "Rewind", modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))

            // Play/Pause Hub
            IconButton(
                onClick = { viewModel.toggleAudioPlaying() },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .size(64.dp)
                    .testTag("audio_play_pause_button")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play or Pause",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))
            // Skip Forward 15s
            IconButton(
                onClick = { viewModel.setAudioProgress((progress + 0.02f).coerceIn(0f, 1f)) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Forward30, contentDescription = "Fast Forward", modifier = Modifier.size(28.dp))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}
