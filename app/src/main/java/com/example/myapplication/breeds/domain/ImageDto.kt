package com.example.myapplication.breeds.domain

import kotlinx.serialization.Serializable

@Serializable
data class ImageDto(
    val height: Int,
    val id: String,
    val url: String,
    val width: Int
)
