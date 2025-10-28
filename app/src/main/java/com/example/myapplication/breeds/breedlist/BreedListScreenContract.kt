package com.example.myapplication.breeds.breedlist

import com.example.myapplication.breeds.domain.CatItemDto

interface BreedListScreenContract {
    data class State(
        val breeds: List<CatItemDto> = emptyList(),
        val searchQuery: String = "",
        val isSearching: Boolean = false,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    sealed class Event {
        data object LoadBreeds : Event()
        data class SearchBreeds(val query: String) : Event()
        data class BreedClicked(val breedId: String) : Event()
        data object SearchDismissed : Event()
    }

    sealed class Effect {
        data class NavigateToDetails(val breedId: String) : Effect()
    }
}