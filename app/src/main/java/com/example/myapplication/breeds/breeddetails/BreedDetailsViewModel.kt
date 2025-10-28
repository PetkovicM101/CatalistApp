package com.example.myapplication.breeds.breeddetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.breeds.domain.CatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BreedDetailsViewModel @Inject constructor(
    private val repository: CatRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val breedId = savedStateHandle.get<String>("breedId") ?: ""

    private val _state = MutableStateFlow(BreedDetailsScreenContract.State())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<BreedDetailsScreenContract.Effect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: BreedDetailsScreenContract.Event) {
        when (event) {
            is BreedDetailsScreenContract.Event.LoadBreedDetails -> loadBreedDetails()
            is BreedDetailsScreenContract.Event.OpenWikipedia -> openWikipedia()
        }
    }

    private fun loadBreedDetails() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.getBreedById(breedId).onSuccess { breed ->
                _state.update { it.copy(breed = breed) }

                val refId = breed.reference_image_id
                if (!refId.isNullOrEmpty()) {
                    repository.getImageByReferenceId(refId).onSuccess { image ->
                        _state.update {
                            it.copy(
                                images = listOf(image),
                                isLoading = false,
                                error = null
                            )
                        }
                    }.onFailure { e ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = e.message ?: "Failed to load image"
                            )
                        }
                    }
                } else {
                    _state.update { it.copy(isLoading = false) }
                }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load breed details"
                    )
                }
            }
        }
    }


    private fun openWikipedia() {
        viewModelScope.launch {
            state.value.breed?.wikipedia_url?.let { url ->
                _effect.emit(BreedDetailsScreenContract.Effect.OpenWikipediaUrl(url))
            }
        }
    }
}


