package com.example.videoplayer.domain.repo

import android.app.Application
import com.example.videoplayer.data.models.FolderFileModel
import com.example.videoplayer.data.models.VideoFileModels
import kotlinx.coroutines.flow.Flow

interface repo {


    suspend fun getAllVideos(application: Application): Flow<ArrayList<VideoFileModels>>

    suspend fun getAllFolders(application: Application): Flow<ArrayList<FolderFileModel>>

    suspend fun getAllVideosInFolder(application: Application, folderId: String): Flow<ArrayList<VideoFileModels>>
}