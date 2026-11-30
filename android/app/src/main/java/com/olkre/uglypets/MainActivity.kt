package com.olkre.uglypets

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import androidx.core.content.edit

class MainActivity : AppCompatActivity() {
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var signUpButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        usernameInput = findViewById(R.id.usernameInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        signUpButton = findViewById(R.id.signUpButton)

        val queue = Volley.newRequestQueue(this)
        loginButton.setOnClickListener {
            Log.i("MainActivity", "Login button clicked")

            callAuth("login")
        }

        signUpButton.setOnClickListener {
            Log.i("MainActivity", "Signup button clicked")

            callAuth("register")
        }
    }

    fun callAuth(authType: String) {
        val queue = Volley.newRequestQueue(this)

        val username = usernameInput.text.toString().trim()
        val password = passwordInput.text.toString()
        if (username.isBlank() || password.isBlank()) {
            AlertDialog.Builder(this)
                .setTitle("The password or username can't be empty")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        var url = "http://10.0.2.2:3000/api/auth/" + authType

        val body = JSONObject().apply {
            put("username", username)
            put("password", password)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            url,
            body,
            { response ->
                val token = response.optString("token")
                if (token.isBlank()) {
                    Toast.makeText(this, "$authType failed", Toast.LENGTH_SHORT).show()
                    return@JsonObjectRequest
                }

                getSharedPreferences("session", MODE_PRIVATE)
                    .edit {
                        putString("token", token)
                    }

                Toast.makeText(this, "$authType succeeded: $token", Toast.LENGTH_SHORT).show()

                // successful auth:
                val user = response.getJSONObject("user")
                val username = user.getString("username")


                val intent = Intent(this, HomeActivity::class.java)
                intent.putExtra("username", username)
                startActivity(intent)
            },
            { error ->
                val message = error.networkResponse?.data?.let {
                    JSONObject(String(it, Charsets.UTF_8)).optString("error")
                } ?: "Authentication failed."


                AlertDialog.Builder(this)
                    .setTitle("Auth failed")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show()
            },
        )
        request.setShouldCache(false)
        queue.add(request)
    }
}
