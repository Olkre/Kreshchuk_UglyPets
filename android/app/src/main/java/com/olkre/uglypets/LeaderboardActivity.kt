package com.olkre.uglypets

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.remote.creation.dsl.length
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.olkre.uglypets.ApiConfig.baseApi
import org.json.JSONObject

class LeaderboardActivity : AppCompatActivity() {
    private lateinit var backButton: Button
    private lateinit var leaderboardText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_leaderboard)

        backButton = findViewById(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }

        leaderboardText = findViewById(R.id.leaderboardText)

        val petNames = mutableListOf<String>()

        val petsContainer = findViewById<RecyclerView>(R.id.leaderboardRecyclerView)
        petsContainer.layoutManager = LinearLayoutManager(this)

        var url = baseApi + "/api/leaderboard/"


        val token = getSharedPreferences("session", MODE_PRIVATE)
            .getString("token", null)

        val request = object : JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                leaderboardText.text = ""
                val pets = response.optJSONArray("items")

                val petObjects = mutableListOf<Pet>()

                if (pets != null) {
                    for (i in 0 until pets.length()) {
                        val pet = pets.optJSONObject(i)
                        petObjects.add(
                            Pet(
                                name = pet.optString("name", "..."),
                                id = pet.optString("id"),
                                imageUrl = pet.optString("imageUrl"),
                                username = pet.optJSONObject("owner")?.optString("username") ?: "...",
                                voteCount = pet.optInt("voteCount", 0)
                            )
                        )
                    }
                }
                petsContainer.adapter = PetAdapter(petObjects)

            },
            { error ->
                val message = error.networkResponse?.data?.let {
                    JSONObject(String(it, Charsets.UTF_8)).optString("error")
                } ?: "Request failed."

                AlertDialog.Builder(this)
                    .setTitle("request failed")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show()
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> = hashMapOf("Authorization" to "Bearer $token")
        }

        request.setShouldCache(false)
        val queue = Volley.newRequestQueue(this)
        queue.add(request)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
