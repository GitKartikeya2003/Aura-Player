package com.example.videoplayer.presentation.screens

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.example.videoplayer.common.convertBytesToMB
import com.example.videoplayer.presentation.nav.Routes
import com.example.videoplayer.presentation.viewModel.MyViewModel
import java.io.File
import kotlin.io.path.exists


@Composable
fun AllVideoScreen(viewModel: MyViewModel = hiltViewModel(), navController: NavController) {

    val allVideos = viewModel.videoList.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value
    val showUi = viewModel.showUi.collectAsState().value

    if (showUi && !isLoading) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            // userScrollEnabled = false

        ) {
            items(allVideos) { video ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            video.path?.let { path ->
                                video.title?.let { title ->
                                    navController.navigate(Routes.PlayerScreen(path, title))
                                }
                            }
                        }) {
                    videocard(
                        title = video.title,
                        filename = video.filename,
                        duration = video.duration,
                        size = video.size,
                        path = video.path
                    )

                }
            }
        }
    } else if (isLoading) {
        CircularProgressIndicator()
    } else {
        Text(text = "No Video Found")
    }
}


@Composable
fun videocard(title: String?, filename: String?, duration: String?, size: String?, path: String?) {
    val sizeInMB = convertBytesToMB(size)
    val context = LocalContext.current // Coil may need the context for its ImageRequest
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        //.clickable(onLongClick = {})
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),

        ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail Display using Coil
            if (!path.isNullOrEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(path) // Path to your video file
                        .decoderFactory(VideoFrameDecoder.Factory()) // Specify to decode video frames
                        .videoFrameMillis(1000) // Get frame at 1000ms (1 second)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Thumbnail for ${title ?: filename}",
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
                    text = title ?: filename ?: "Unknown Video",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Duration: ${duration}s | Size: ${sizeInMB}MB",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (!path.isNullOrEmpty()) { // Only show share if path exists
                IconButton(onClick = {
                    try {
                        val videoFile = File(path)
                        if (videoFile.exists()) {
                            // IMPORTANT: Authority must match exactly what's in AndroidManifest.xml
                            val authority = "${context.packageName}.provider"
                            val videoUri = FileProvider.getUriForFile(context, authority, videoFile)

                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "video/*" // MIME type for video
                                putExtra(Intent.EXTRA_STREAM, videoUri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Grant read permission
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    shareIntent,
                                    "Share video via"
                                )
                            )
                        } else {
                            // Handle case where file doesn't exist (e.g., show a Toast)
                            Log.e("VideoShare", "File not found: $path")
                        }
                    } catch (e: Exception) {
                        // Log any exception during the process
                        Log.e("VideoShare", "Error sharing video: $path", e)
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


