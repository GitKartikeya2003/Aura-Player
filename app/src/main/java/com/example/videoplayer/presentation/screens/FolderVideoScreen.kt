package com.example.videoplayer.presentation.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.videoplayer.presentation.nav.Routes
import com.example.videoplayer.presentation.viewModel.MyViewModel

@Composable
fun FolderVideoScreen(viewModel: MyViewModel, navController: NavController) {


    val allFolders = viewModel.folderList.collectAsState().value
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
            items(allFolders) { folder ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            folder.videos?.let { videos ->
                                folder.name?.let { name ->
                                    val videosForThisFolder = videos
                                    viewModel.loadVidInFolder(videosForThisFolder)
                                    Log.d(
                                        "FolderVideoScreen",
                                        "Called loadVidInFolder on instance: $viewModel"
                                    ) // Optional: log instance
                                    Log.d(
                                        "FolderVideoScreen",
                                        "Navigating. videosForThisFolder has {${videosForThisFolder.size}} videos."
                                    )
                                    navController.navigate(Routes.VideosinFolderScreen(foldername = name))

                                }
                            }

                        }) {
                    Foldercard(
                        title = folder.name,
                        videoCount = folder.videoCount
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
fun Foldercard(title: String?, videoCount: Int?) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
        ,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(5.dp))
        {
            Text(text = title ?: "Unknown title",style = MaterialTheme.typography.titleMedium)
            Text(text = "${videoCount.toString()} videos", style = MaterialTheme.typography.bodySmall)
        }


    }
}