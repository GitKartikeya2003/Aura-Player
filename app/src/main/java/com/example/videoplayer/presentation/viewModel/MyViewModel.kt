package com.example.videoplayer.presentation.viewModel

import android.app.Application
import androidx.annotation.OptIn
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.videoplayer.data.models.FolderFileModel
import com.example.videoplayer.data.models.VideoFileModels
import com.example.videoplayer.domain.repo.repo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.ArrayList
import javax.inject.Inject

@HiltViewModel
class MyViewModel @Inject constructor(
    private val repo: repo,
    private val application: Application
) : ViewModel() {

    private val _showUi = MutableStateFlow(false)
    val showUi = _showUi.asStateFlow()

    private val _videoList = MutableStateFlow<List<VideoFileModels>>(emptyList())
    val videoList = _videoList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _folderList = MutableStateFlow<List<FolderFileModel>>(emptyList())
    val folderList = _folderList.asStateFlow()

    private val _selectedFolderVideoList = MutableStateFlow<List<VideoFileModels>>(emptyList())
    val selectedFolderVideoList: StateFlow<List<VideoFileModels>> =
        _selectedFolderVideoList.asStateFlow()


    init {
        Log.d("MyViewModel", "ViewModel instance CREATED: $this")
        loadAllVideos()
        loadAllFolders()
    }

    fun loadAllVideos() {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            repo.getAllVideos(application).collect {
                _videoList.value = it
                _isLoading.value = false
                _showUi.value = true
            }
        }
    }

    fun loadAllFolders() {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            repo.getAllFolders(application).collect {
                _folderList.value = it
                _isLoading.value = false
                _showUi.value = true
            }
        }
    }

    @OptIn(UnstableApi::class)
    fun loadVidInFolder(videos: ArrayList<VideoFileModels>?) { // Or List<VideoFileModels>? if that's what you pass
        Log.d("MyViewModel", "loadVidInFolder called with ${videos?.size ?: 0} videos.")
        if (videos != null && videos.isNotEmpty()) { // Added isNotEmpty check for safety before accessing [0]
            _selectedFolderVideoList.value = videos.toList() // Defensive copy here
            Log.d("MyViewModel", "loadVidInFolder: _selectedFolderVideoList value UPDATED. New size: ${_selectedFolderVideoList.value.size}")
            if (_selectedFolderVideoList.value.isNotEmpty()) { // Check again after toList()
                Log.d("MyViewModel", "loadVidInFolder: First video title now in _selectedFolderVideoList: ${_selectedFolderVideoList.value[0].title}")
            }
        } else {
            _selectedFolderVideoList.value = emptyList()
            Log.d("MyViewModel", "loadVidInFolder: _selectedFolderVideoList set to empty because input was null or empty.")
        }
    }

}



