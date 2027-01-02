package com.ferhatozcelik.jetpackcomposetemplate.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.ferhatozcelik.jetpackcomposetemplate.data.local.WatchedVideosStore
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(
    viewModel: DetailViewModel = hiltViewModel(),
    navController: NavController,
    id: Int,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val watchedStore = remember { WatchedVideosStore(context) }
    val scope = rememberCoroutineScope()
    val watchedIds by watchedStore.watchedIds.collectAsState(initial = emptySet())

    LaunchedEffect(id) {
        viewModel.onEvent(DetailEvent.LoadDetail(id))
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val state = uiState) {
            DetailUiState.Loading -> Text(text = "Loading…")
            is DetailUiState.Content -> {
                val videoKey = state.id.toString()
                val isWatched = videoKey in watchedIds

                Text(text = videoKey)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            watchedStore.toggleWatched(videoKey)
                        }
                    }
                ) {
                    Text(if (isWatched) "Watched" else "Mark as Watched")
                }
            }
        }
    }
}
