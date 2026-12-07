package com.olkre.uglypets

data class Pet(
    val name: String,
    val id: String,
    val imageUrl: String,
    val votesCount: Int = 0
)
