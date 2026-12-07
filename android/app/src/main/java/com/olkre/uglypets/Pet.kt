package com.olkre.uglypets

import org.json.JSONObject

data class Pet(
    val name: String,
    val id: String,
    val imageUrl: String,
    val username: String,
    val voteCount: Int = 0,
    val rating: Double = 0.0
) {
    val description: String
        get() = "Owner: $username\nVotes: $voteCount\nRating: ${String.format("%.2f", rating)}"
}

class PetMapping {
    public fun ApiJsonToPetObject(petJson: JSONObject): Pet {


        val pet = Pet(
            name = petJson.optString("name", "..."),
            id = petJson.optString("id", ""),
            imageUrl = petJson.optString("imageUrl", ""),
            username = petJson.optJSONObject("owner")
                ?.optString("username", "")
                .orEmpty(),
            voteCount = petJson.optInt("voteCount", 0),
            rating = petJson.optDouble("rating", 0.0)
        )

        return pet
    }
}
