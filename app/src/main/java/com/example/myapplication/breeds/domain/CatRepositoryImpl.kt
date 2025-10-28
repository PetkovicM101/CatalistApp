package com.example.myapplication.breeds.domain

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlin.coroutines.cancellation.CancellationException

class CatRepositoryImpl(
    private val client: HttpClient
) : CatRepository {
    override suspend fun getAllBreeds(): Result<List<CatItemDto>> {
        return try {
            val body: List<CatItemDto> = client.get("v1/breeds").body()

            Result.success(body)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    override suspend fun searchBreeds(query: String): Result<List<CatItemDto>> {
        return try {
            val body: List<CatItemDto> = client.get("/v1/breeds/search") {
                url {
                    parameters.append("q", query)
                }
            }.body()

            Result.success(body)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    override suspend fun getBreedById(id: String): Result<CatItemDto> {
        return try {
            val body: CatItemDto = client.get("/v1/breeds/$id").body()

            Result.success(body)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    override suspend fun getImageByReferenceId(id: String): Result<ImageDto> {
        return try {
            val body: ImageDto = client.get("/v1/images/$id").body()
            Result.success(body)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

}