package com.example.videoplayer.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import com.example.videoplayer.presentation.viewModel.MyViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabScreen(
    viewmodel: MyViewModel,
    navController: NavController
) {
    val tabs = listOf(
        TabItem("Folder", Icons.Default.AddCircle, Icons.Default.AddCircle),
        TabItem("All Video", Icons.Default.PlayArrow, Icons.Default.PlayArrow)
    )

    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    // Keep this if you use the TopAppBar
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
           .nestedScroll(scrollBehavior.nestedScrollConnection), // Keep this
        topBar = { // Add this
            TopAppBar(
                title = { Text("Yash Player") },
              scrollBehavior = scrollBehavior // Connect the scroll behavior here
                // You can add navigation icons, actions, etc.
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = pagerState.currentPage,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, tabItem ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        text = { Text(text = tabItem.title) },
                        icon = {
                            Icon(
                                imageVector = if (pagerState.currentPage == index) tabItem.icon else tabItem.fillicon,
                                contentDescription = tabItem.title
                            )
                        }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> FolderVideoScreen(navController = navController, viewModel = viewmodel)
                    1 -> AllVideoScreen(
                        navController = navController
                    )
                }
            }
        }
    }
}


data class TabItem(val title: String, val icon: ImageVector, val fillicon: ImageVector)

