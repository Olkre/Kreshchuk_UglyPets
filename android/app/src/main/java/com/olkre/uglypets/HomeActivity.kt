package com.olkre.uglypets

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.olkre.uglypets.ApiConfig.baseApi
import com.squareup.picasso.Picasso
import org.json.JSONObject
import org.w3c.dom.Text

class HomeActivity : AppCompatActivity() {
    private lateinit var logoutButton: Button
    private lateinit var addpetButton: Button
    private lateinit var leaderboardButton: Button
    private lateinit var voteButton1: Button
    private lateinit var voteButton2: Button
    private lateinit var skipButton: Button
    private lateinit var greetingText: TextView
    private lateinit var pet1Name: TextView
    private lateinit var pet2Name: TextView
    private lateinit var pet1Description: TextView
    private lateinit var pet2Description: TextView
    private lateinit var pet1Image: ImageView
    private lateinit var pet2Image: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)


        logoutButton = findViewById(R.id.logoutButton)
        addpetButton = findViewById(R.id.addpetButton)
        leaderboardButton = findViewById(R.id.leaderboardButton)
        voteButton1 = findViewById(R.id.voteButton1)
        voteButton2 = findViewById(R.id.voteButton2)
        skipButton = findViewById(R.id.skipButton)
        greetingText = findViewById(R.id.greetingText)
        pet1Name = findViewById(R.id.pet1Name)
        pet2Name = findViewById(R.id.pet2Name)
        pet1Description = findViewById(R.id.pet1Description)
        pet2Description = findViewById(R.id.pet2Description)
        pet1Image = findViewById(R.id.imageView)
        pet2Image = findViewById(R.id.imageView2)


        val username = intent.getStringExtra("username")


        if (username != null) {
            greetingText.text = "Hello, $username"
        }


        logoutButton.setOnClickListener {
            getSharedPreferences("session", MODE_PRIVATE)
                .edit {
                    remove("token")
                }
            finish()
        }

        addpetButton.setOnClickListener {
            val intent = Intent(this, AddPetActivity::class.java)
            startActivity(intent)
        }

        leaderboardButton.setOnClickListener {
            val intent = Intent(this, LeaderboardActivity::class.java)
            startActivity(intent)
        }

        skipButton.setOnClickListener {
            loadPetsComparison()
        }

        loadPetsComparison()


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun loadPetsComparison() {
        val url = baseApi + "/api/pets"

        val token = getSharedPreferences("session", MODE_PRIVATE)
            .getString("token", null)

        val request = object : JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                val pets = response.optJSONArray("items")
                val pet1 = pets?.optJSONObject(0)
                val pet2 = pets?.optJSONObject(1)


                val pet1id = pet1?.optString("id", "")
                val pet2id = pet2?.optString("id", "")

                if (!pet1id.isNullOrBlank() || !pet2id.isNullOrBlank()) {

                    pet1Name.text = pet1
                        ?.optString("name", "")
                        ?.takeIf { it.isNotBlank() }
                        ?: "No pet available"

                    val pet1votesCount = pet1?.optInt("voteCount", 0)

                    val pet1owner = pet1?.optJSONObject("owner")
                    val pet1username = pet1owner?.optString("username")

                    pet1Description.text = buildString {
                        append("Owner: ")
                        append(pet1username)
                        append("\nVotes: ")
                        append(pet1votesCount)
                    }

                    pet2Name.text = pet2?.optString("name", "")
                        ?.takeIf { it.isNotBlank() }
                        ?: "No pet available"

                    val pet2votesCount = pet2?.optInt("voteCount", 0)

                    val pet2owner = pet2?.optJSONObject("owner")
                    val pet2username = pet2owner?.optString("username")

                    pet2Description.text = buildString {
                        append("Owner: ")
                        append(pet2username)
                        append("\nVotes: ")
                        append(pet2votesCount)
                    }

                    val pet1Imagepath = pet1?.optString("imageUrl").orEmpty()
                    val pet2Imagepath = pet2?.optString("imageUrl").orEmpty()

                    if (pet1Imagepath.isNotBlank()) {
                        Picasso.get()
                            .load("$baseApi$pet1Imagepath")
                            .into(pet1Image)
                    }

                    if (pet2Imagepath.isNotBlank()) {
                        Picasso.get()
                            .load("$baseApi$pet2Imagepath")
                            .into(pet2Image)
                    }


                    val apiClient = ApiClient()


                    val voteForPet1 = {
                        apiClient.submitVote(this, pet1id!!, pet2id!!)
                        loadPetsComparison()
                    }
                    val voteForPet2 = {
                        apiClient.submitVote(this, pet2id!!, pet1id!!)
                        loadPetsComparison()
                    }

                    pet1Name.setOnClickListener { voteForPet1() }
                    voteButton1.setOnClickListener { voteForPet1() }
                    pet2Name.setOnClickListener { voteForPet2() }
                    voteButton2.setOnClickListener { voteForPet2() }
                } else {
                    pet1Name.text = "Pets could not be found"
                    pet2Name.text = "Pets could not be found"

                    // clear listeners
                    pet1Name.setOnClickListener(null)
                    pet2Name.setOnClickListener(null)
                    voteButton1.setOnClickListener(null)
                    voteButton2.setOnClickListener(null)
                }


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

    }
}
