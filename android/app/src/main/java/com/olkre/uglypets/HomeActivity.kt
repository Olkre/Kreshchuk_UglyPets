package com.olkre.uglypets

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.w3c.dom.Text

class HomeActivity : AppCompatActivity() {
    private lateinit var logoutButton: Button
    private lateinit var addpetButton: Button
    private lateinit var leaderboardButton: Button
    private lateinit var greetingText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)


        logoutButton = findViewById(R.id.logoutButton)
        addpetButton = findViewById(R.id.addpetButton)
        leaderboardButton = findViewById(R.id.leaderboardButton)
        greetingText = findViewById(R.id.greetingText)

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

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
