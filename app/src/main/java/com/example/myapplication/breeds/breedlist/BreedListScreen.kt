package com.example.myapplication.breeds.breedlist


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.breeds.domain.CatItemDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedListScreen(
    viewModel: BreedListViewModel,
    onBreedClick: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val effect by viewModel.effect.collectAsState(initial = null)

    LaunchedEffect(Unit) {
        viewModel.onEvent(BreedListScreenContract.Event.LoadBreeds)
    }

    LaunchedEffect(effect) {
        when (val currentEffect = effect) {
            is BreedListScreenContract.Effect.NavigateToDetails -> {
                onBreedClick(currentEffect.breedId)
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cat Breeds") },
                actions = {
                    IconButton(onClick = {
                        viewModel.onEvent(BreedListScreenContract.Event.LoadBreeds)
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            SearchBar(
                query = state.searchQuery,
                onQueryChange = { query ->
                    viewModel.onEvent(BreedListScreenContract.Event.SearchBreeds(query))
                },
                onSearch = {
                    //todo
                },
                active = state.isSearching,
                onActiveChange = { active ->
                    viewModel.onEvent(
                        if (active) {
                            BreedListScreenContract.Event.SearchBreeds(state.searchQuery)
                        } else {
                            BreedListScreenContract.Event.SearchDismissed
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search cat breeds...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") }
            ) {
                // Search suggestions could go here
                if (state.searchQuery.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(state.breeds.filter {
                            it.name?.contains(state.searchQuery, ignoreCase = true) == true
                        }) { breed ->
                            Text(
                                text = breed.name ?: "Unknown",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.onEvent(
                                            BreedListScreenContract.Event.BreedClicked(breed.id ?: "")
                                        )
                                    }
                                    .padding(16.dp)
                            )
                        }
                    }
                }
            }

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.error ?: "Unknown error",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.onEvent(BreedListScreenContract.Event.LoadBreeds) }) {
                            Text("Retry")
                        }
                    }
                }

                state.breeds.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No breeds found")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.breeds) { breed ->
                            BreedListItem(
                                breed = breed,
                                onClick = {
                                    viewModel.onEvent(
                                        BreedListScreenContract.Event.BreedClicked(breed.id ?: "")
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun BreedListItem(
    breed: CatItemDto,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = breed.name ?: "Unknown Breed",
                style = MaterialTheme.typography.headlineSmall
            )
            breed.alt_names?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = "Also known as: $it",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            breed.description?.let { description ->
                Text(
                    text = description.take(250) + if (description.length > 250) "..." else "",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

