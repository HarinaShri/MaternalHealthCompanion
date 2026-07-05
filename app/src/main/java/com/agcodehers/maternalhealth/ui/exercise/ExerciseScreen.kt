package com.agcodehers.maternalhealth.ui.exercise

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agcodehers.maternalhealth.R

data class YogaSession(
    val title: String,
    val duration: String,
    val description: String,
    val imageResId: Int,
    val youtubeUrl: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val sessions = listOf(
        YogaSession(
            title = "Gentle Morning Flow",
            duration = "15 Mins",
            description = "A refreshing start to your day with gentle Cat-Cow stretches and focus on deep, mindful breathing.",
            imageResId = R.drawable.yoga_gentle,
            youtubeUrl = "https://www.youtube.com/watch?v=B87FpWtkika"
        ),
        YogaSession(
            title = "Strength & Balance",
            duration = "20 Mins",
            description = "Build stability with modified Warrior II poses designed to strengthen your legs and improve posture.",
            imageResId = R.drawable.yoga_balance,
            youtubeUrl = "https://www.youtube.com/watch?v=2v-p5WkOlyc"
        ),
        YogaSession(
            title = "Evening Relief & Relaxation",
            duration = "10 Mins",
            description = "Unwind before bed with supported Child's Pose and gentle stretches to relieve lower back pressure.",
            imageResId = R.drawable.yoga_relief,
            youtubeUrl = "https://www.youtube.com/watch?v=vV-GZ96U5is"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.prenatal_yoga)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Text("<", style = MaterialTheme.typography.headlineMedium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.recommended_for_preg),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.consult_doctor),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(sessions) { session ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        // Image Thumbnail
                        Image(
                            painter = painterResource(id = session.imageResId),
                            contentDescription = session.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentScale = ContentScale.Crop
                        )
                        
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Badge(containerColor = MaterialTheme.colorScheme.tertiaryContainer) {
                                    Text(session.duration, modifier = Modifier.padding(4.dp))
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = session.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(session.youtubeUrl))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Watch Video on YouTube")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                Divider()
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Safety Tips:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "• Keep hydrated throughout the session.\n" +
                    "• Avoid poses that place pressure on the abdominal area.\n" +
                    "• If you feel dizzy or lightheaded, stop immediately.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
