package com.example.myapplication.breeds.breeddetails

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip

import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import androidx.navigation.NavController

import androidx.core.net.toUri
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedDetailsScreen(
    navController: NavController,
    viewModel: BreedDetailsViewModel
) {
    val state = viewModel.state.collectAsState().value
    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        viewModel.onEvent(BreedDetailsScreenContract.Event.LoadBreedDetails)
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(state.breed?.name ?: "Breed Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.error != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = state.error!!,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(scrollState)
                ) {
                    // Main Image
                        state.images.firstOrNull()?.let { image ->
                            Image(
                                painter = rememberAsyncImagePainter(
                                    ImageRequest.Builder(LocalContext.current)
                                        .data(image.url)
                                        .crossfade(true)
                                        .build()
                                ),
                                contentDescription = state.breed?.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Breed Information
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Name and Origin
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.breed?.name ?: "",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = state.breed?.origin ?: "",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Description
                        Text(
                            text = state.breed?.description ?: "",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Stats Section
                        Text(
                            text = "Statistics",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Stats Grid
                        Column {
                            BreedStatItem("Life Span", state.breed?.life_span ?: "Unknown")
                            BreedStatItem("Weight", state.breed?.weight?.metric ?: "Unknown kg")
                            BreedStatItem("Adaptability", state.breed?.adaptability?.toString() ?: "0")
                            BreedStatItem("Affection Level", state.breed?.affection_level?.toString() ?: "0")
                            BreedStatItem("Energy Level", state.breed?.energy_level?.toString() ?: "0")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Temperament
                        Text(
                            text = "Temperament",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.breed?.temperament?.split(",")?.take(5)?.forEach { trait ->
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(trait.trim()) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        state.breed?.wikipedia_url?.let { url ->
                            val context = LocalContext.current
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("View on Wikipedia")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BreedStatItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}