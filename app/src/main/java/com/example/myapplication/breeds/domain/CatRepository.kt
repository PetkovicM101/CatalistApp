package com.example.myapplication.breeds.domain

interface CatRepository {

    suspend fun getAllBreeds(): Result<List<CatItemDto>>

    suspend fun searchBreeds(query: String): Result<List<CatItemDto>>

    suspend fun getBreedById(id: String): Result<CatItemDto>

    suspend fun getImageByReferenceId(id: String): Result<ImageDto>
}