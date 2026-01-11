package com.example.videoplayer.data.models

data class FolderFileModel (

    val name : String?,
    val path : String?,
    val videos : ArrayList<VideoFileModels>,
    val videoCount : Int =videos.size
)