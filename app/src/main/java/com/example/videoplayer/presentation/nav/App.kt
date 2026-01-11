package com.example.videoplayer.presentation.nav

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

import com.example.videoplayer.presentation.screens.AllVideoScreen
import com.example.videoplayer.presentation.screens.FolderVideoScreen
import com.example.videoplayer.presentation.screens.TabScreen
import com.example.videoplayer.presentation.screens.VideoPlay
import com.example.videoplayer.presentation.screens.VideosInFolderScreen
import com.example.videoplayer.presentation.viewModel.MyViewModel
import java.security.Permission


@Composable
fun App() {

    val navController = rememberNavController()
    val activity = LocalContext.current as ComponentActivity
    val myViewModel: MyViewModel = hiltViewModel(activity)

    NavHost(
        navController, startDestination = Routes.TabScreen
    ) {
        composable<Routes.TabScreen> {
            TabScreen( navController = navController,
                viewmodel = myViewModel
            )
        }
        composable<Routes.FolderVideoScreen> {
            FolderVideoScreen(navController = navController,
                viewModel = myViewModel
            )
        }
        composable<Routes.PlayerScreen> {

            val data = it.toRoute<Routes.PlayerScreen>()
            VideoPlay(uri = data.videoPath, title = data.videoTitle)

        }
        composable<Routes.VideosinFolderScreen> {
            val data = it.toRoute<Routes.VideosinFolderScreen>()
            VideosInFolderScreen(
                viewModel = myViewModel,
                folderName = data.foldername,
                navController = navController
            )
        }
    }
}








