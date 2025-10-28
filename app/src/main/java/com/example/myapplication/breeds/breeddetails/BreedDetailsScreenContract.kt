package com.example.myapplication.breeds.breeddetails

import com.example.myapplication.breeds.domain.CatItemDto
import com.example.myapplication.breeds.domain.ImageDto

interface BreedDetailsScreenContract {
    data class State(
        val breed: CatItemDto? = null,
        val images: List<ImageDto> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    sealed class Event {
        data object LoadBreedDetails : Event()
        data object OpenWikipedia : Event()
    }

    sealed class Effect {
        data class OpenWikipediaUrl(val url: String) : Effect()
    }
}