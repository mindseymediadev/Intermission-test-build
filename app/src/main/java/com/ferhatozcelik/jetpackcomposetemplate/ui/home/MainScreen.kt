package com.ferhatozcelik.jetpackcomposetemplate.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ferhatozcelik.jetpackcomposetemplate.data.local.WatchedVideosStore
import com.ferhatozcelik.jetpackcomposetemplate.navigation.Screen
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    navController: NavHostController,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val watchedStore = remember { WatchedVideosStore(context) }
    val scope = rememberCoroutineScope()
    val watchedIds by watchedStore.watchedIds.collectAsState(initial = emptySet())

    LaunchedEffect(Unit) {
        viewModel.onEvent(HomeEvent.LoadExamples)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 2.dp,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text(
                text = "Watched: ${watchedIds.size}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        when (val state = uiState) {
            HomeUiState.Idle -> Text(text = "Idle")
            HomeUiState.Loading -> CircularProgressIndicator()
            is HomeUiState.Success -> {
                Text(text = "Loaded ${state.items.size} example item(s)")
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = state.items,
                        key = { item -> item.title ?: item.description ?: item.hashCode() }
                    ) { item ->
                        val itemKey = item.title?.trim().orEmpty()
                        val isWatched = itemKey.isNotEmpty() && itemKey in watchedIds

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title ?: "Untitled",
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            OutlinedButton(
                                enabled = itemKey.isNotEmpty(),
                                onClick = {
                                    scope.launch {
                                        watchedStore.toggleWatched(itemKey)
                                    }
                                }
                            ) {
                                Text(if (isWatched) "Watched" else "Mark as Watched")
                            }
                        }
                    }
                }
            }
            is HomeUiState.Error -> Text(text = state.message)
        }

        val featuredId = "123"
        val isFeaturedWatched = featuredId in watchedIds

        Row(
            modifier = Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    scope.launch {
                        watchedStore.toggleWatched(featuredId)
                    }
                }
            ) {
                Text(if (isFeaturedWatched) "Watched #123" else "Mark #123 Watched")
            }

            Button(
                onClick = { navController.navigate(Screen.Detail(id = 123)) }
            ) {
                Text(text = "Go to Detail")
            }
        }
    }
}
