package com.example.videoplayer.presentation.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isEmpty
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.navigation.NavController

import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.example.videoplayer.common.convertBytesToMB
import com.example.videoplayer.data.models.VideoFileModels
import com.example.videoplayer.presentation.nav.Routes
import com.example.videoplayer.presentation.viewModel.MyViewModel
import java.io.File
import kotlin.text.isNullOrEmpty

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideosInFolderScreen(
    viewModel: MyViewModel,
    navController: NavController,
    folderName: String?
) {
    Log.d("VideosInFolderScreen", "Received viewModel instance: $viewModel")
    val videosToShow = viewModel.selectedFolderVideoList.collectAsState().value
    Log.d("VideosInFolderScreen", "Recomposing. videosToShow has ${videosToShow.size} items.")

    if (videosToShow.isNotEmpty()) {
        Log.d(
            "VideosInFolderScreen",
            "First video in videosToShow (from collectAsState): ${videosToShow[0].title}"
        )
    }


    Scaffold(
        topBar = {
            TopAppBar(title = { Text(folderName ?: "Videos") }) // Display folder name
        }
    ) { paddingValues ->
        if (videosToShow.isEmpty()) {
            Log.d("VideosInFolderScreen", "videosToShow is EMPTY. Displaying 'No videos' message.")
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues), contentAlignment = Alignment.Center
            ) {
                Text("No videos in this folder or still loading.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp) // Adjust spacing
            ) {
                items(
                    items = videosToShow,
                    key = { video -> video.id ?: video.path ?: "" }) { video ->
                    VideoItemCard(video = video, onClick = {

                        val encodedPath = Uri.encode(video.path)
                        navController.navigate(
                            Routes.PlayerScreen(
                                encodedPath,
                                video.title ?: video.filename ?: "Unknown Video"
                            )
                        )
                    })
                }
            }
        }
    }
}

// Example VideoItemCard (simplified)
@Composable
fun VideoItemCard(video: VideoFileModels, onClick: () -> Unit) {
    val sizeInMB = convertBytesToMB(video.size)
    val context = LocalContext.current // Coil may need the context for its ImageRequest

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail Display using Coil
            if (!video.path.isNullOrEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(video.path) // Path to your video file
                        .decoderFactory(VideoFrameDecoder.Factory()) // Specify to decode video frames
                        .videoFrameMillis(1000) // Get frame at 1000ms (1 second)
                        .crossfade(true) // Optional: for a fade-in effect
                        .build(),
                    contentDescription = "Thumbnail for ${video.title ?: video.filename}",
                    modifier = Modifier.size(width = 96.dp, height = 72.dp),
                    // contentScale = ContentScale.Crop // Optional
                )
            } else {
                // Placeholder if path is null or empty
                Box(modifier = Modifier.size(width = 96.dp, height = 72.dp))
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title ?: video.filename ?: "Unknown Video",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Duration: ${video.duration}s | Size: ${sizeInMB}MB",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (!video.path.isNullOrEmpty()) { // Only show share if path exists
                IconButton(onClick = {
                    
                    try {
                        val videoFile = File(video.path.toString())
                        if (videoFile.exists()) {
                            // IMPORTANT: Authority must match exactly what's in AndroidManifest.xml
                            val authority = "${context.packageName}.provider"
                            val videoUri = FileProvider.getUriForFile(context, authority, videoFile)

                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "video/*" // MIME type for video
                                putExtra(Intent.EXTRA_STREAM, videoUri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Grant read permission
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share video via"))
                        } else {
                            // Handle case where file doesn't exist (e.g., show a Toast)
                            android.util.Log.e("VideoShare", "File not found: $video.path")
                        }
                    } catch (e: Exception) {
                        // Log any exception during the process
                        android.util.Log.e("VideoShare", "Error sharing video: $video.path", e)
                        // Optionally, show a Toast to the user e.g.
                        // Toast.makeText(context, "Error sharing video", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share Video"
                    )
                }
            }
        }
    }
}
