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
            greetingText.text = getString(R.string.hello_text, username)
        }


        logoutButton.setOnClickListener {
            logoutProcess();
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
                val pet1json = pets?.optJSONObject(0)
                val pet2json = pets?.optJSONObject(1)



                if (pet1json != null && pet2json != null) {
                    val petMapping = PetMapping()

                    val pet1 = petMapping.ApiJsonToPetObject(pet1json)
                    val pet2 = petMapping.ApiJsonToPetObject(pet2json)

                    pet1Name.text = pet1.name
                    pet1Description.text = getString(R.string.pet_details, pet1.username, pet1.voteCount)
                    Picasso.get()
                        .load("$baseApi${pet1.imageUrl}")
                        .into(pet1Image)

                    pet2Name.text = pet2.name
                    pet2Description.text = getString(R.string.pet_details, pet2.username, pet2.voteCount)
                    Picasso.get()
                        .load("$baseApi${pet2.imageUrl}")
                        .into(pet2Image)


                    val apiClient = ApiClient()


                    val voteForPet1 = {
                        apiClient.submitVote(this, pet1.id, pet2.id)
                        loadPetsComparison()
                    }
                    val voteForPet2 = {
                        apiClient.submitVote(this, pet2.id, pet1.id)
                        loadPetsComparison()
                    }

                    pet1Name.setOnClickListener { voteForPet1() }
                    voteButton1.setOnClickListener { voteForPet1() }
                    pet2Name.setOnClickListener { voteForPet2() }
                    voteButton2.setOnClickListener { voteForPet2() }
                } else {
                    pet1Name.setText(R.string.pet_not_found)
                    pet2Name.setText(R.string.pet_not_found)

                    // clear listeners
                    pet1Name.setOnClickListener(null)
                    pet2Name.setOnClickListener(null)
                    voteButton1.setOnClickListener(null)
                    voteButton2.setOnClickListener(null)
                }


            },
            { error ->


                // check for expired sessions
                // if expired token, log the user out
                if (error.networkResponse?.statusCode == 401) {
                    logoutProcess()
                } else {

                    val message = error.networkResponse?.data?.let {
                        JSONObject(String(it, Charsets.UTF_8)).optString("error")
                    } ?: "Request failed."

                    AlertDialog.Builder(this)
                        .setTitle("request failed")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> = hashMapOf("Authorization" to "Bearer $token")
        }

        request.setShouldCache(false)
        val queue = Volley.newRequestQueue(this)
        queue.add(request)

    }

    fun logoutProcess() {
        getSharedPreferences("session", MODE_PRIVATE)
            .edit {
                remove("token")
                remove("username")
            }

        // initiate back the main activity so that user would have something to go back to afrer logging out
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)

        finish()
    }
}
