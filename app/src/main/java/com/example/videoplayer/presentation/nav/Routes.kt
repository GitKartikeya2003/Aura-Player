package com.example.videoplayer.presentation.nav

import com.example.videoplayer.data.models.VideoFileModels
import kotlinx.serialization.Serializable

sealed class Routes {


    @Serializable
    object Permissions

    @Serializable
    object TabScreen

    @Serializable
    data class PlayerScreen(
        val videoPath : String,
        val videoTitle : String
    )

    @Serializable
  object FolderVideoScreen

    @Serializable
    data class VideosinFolderScreen(
        val foldername: String,
    )



}