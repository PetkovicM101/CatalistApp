package com.example.myapplication.breeds.breedlist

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
class BreedListViewModel @Inject constructor(
    private val repository: CatRepository
) : ViewModel() {
    private val _state = MutableStateFlow(BreedListScreenContract.State())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<BreedListScreenContract.Effect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: BreedListScreenContract.Event) {
        when (event) {
            is BreedListScreenContract.Event.LoadBreeds -> loadBreeds()
            is BreedListScreenContract.Event.SearchBreeds -> searchBreeds(event.query)
            is BreedListScreenContract.Event.BreedClicked -> navigateToDetails(event.breedId)
            is BreedListScreenContract.Event.SearchDismissed -> dismissSearch()
        }
    }

    private fun loadBreeds() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.getAllBreeds()
                .onSuccess { breeds ->
                    _state.update {
                        it.copy(
                            breeds = breeds,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to load breeds"
                        )
                    }
                }
        }
    }

    private fun searchBreeds(query: String) {
        viewModelScope.launch {
            _state.update { it.copy(isSearching = true, searchQuery = query, isLoading = true) }

            try {
                val breeds = if (query.isBlank()) {
                    repository.getAllBreeds().getOrElse { throw it }
                } else {
                    repository.searchBreeds(query).getOrElse { throw it }
                }

                _state.update {
                    it.copy(
                        breeds = breeds,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Search failed"
                    )
                }
            }
        }
    }

    private fun navigateToDetails(breedId: String) {
        viewModelScope.launch {
            _effect.emit(BreedListScreenContract.Effect.NavigateToDetails(breedId))
        }
    }

    private fun dismissSearch() {
        _state.update {
            it.copy(
                isSearching = false,
                searchQuery = ""
            )
        }
        loadBreeds()
    }
}