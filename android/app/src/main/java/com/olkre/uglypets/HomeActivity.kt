package com.olkre.uglypets

import android.content.Intent
import android.os.Bundle
import android.widget.Button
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
import org.json.JSONObject
import org.w3c.dom.Text

class HomeActivity : AppCompatActivity() {
    private lateinit var logoutButton: Button
    private lateinit var addpetButton: Button
    private lateinit var leaderboardButton: Button
    private lateinit var greetingText: TextView
    private lateinit var pet1Name: TextView
    private lateinit var pet2Name: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)


        logoutButton = findViewById(R.id.logoutButton)
        addpetButton = findViewById(R.id.addpetButton)
        leaderboardButton = findViewById(R.id.leaderboardButton)
        greetingText = findViewById(R.id.greetingText)
        pet1Name = findViewById(R.id.pet1Name)
        pet2Name = findViewById(R.id.pet2Name)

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

        loadPetsComparison()



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun loadPetsComparison() {
        val url = baseApi + "/api/feed"

        val request = JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                val pets = response.optJSONArray("pets")
                pet1Name.text = pets
                    ?.optJSONObject(0)
                    ?.optString("name", "")
                    ?.takeIf { it.isNotBlank() }
                    ?: "No pet available"
                pet2Name.text = pets
                    ?.optJSONObject(1)
                    ?.optString("name", "")
                    ?.takeIf { it.isNotBlank() }
                    ?: "No pet available"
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
            },
        )
        request.setShouldCache(false)
        val queue = Volley.newRequestQueue(this)
        queue.add(request)

    }
}
