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

            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString()
            if (username.isBlank() || password.isBlank()) {
                AlertDialog.Builder(this)
                    .setTitle("The password or username can't be empty")
                    .setPositiveButton("OK", null)
                    .show()
                return@setOnClickListener
            }

            val url = "http://10.0.2.2:3000/api/auth/login"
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
                        Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show()
                        return@JsonObjectRequest
                    }

                    Toast.makeText(this, "Login succeeded: $token", Toast.LENGTH_SHORT).show()


                    val user = response.optString("token")

                    // successful login:
                    val username = response
                        .getJSONObject("user")
                        .getString("username")


                    val intent = Intent(this, HomeActivity::class.java)
                    intent.putExtra("username", username)
                    startActivity(intent)


                },
                { error ->
                    AlertDialog.Builder(this)
                        .setTitle("The server did not return a valid response")
                        .setMessage(error.message)
                        .setPositiveButton("OK", null)
                        .show()
                },
            )
            request.setShouldCache(false)
            queue.add(request)
        }

        signUpButton.setOnClickListener {
            Log.i("MainActivity", "Signup button clicked")

            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString()
            if (username.isBlank() || password.isBlank()) {
                AlertDialog.Builder(this)
                    .setTitle("The password or username can't be empty")
                    .setPositiveButton("OK", null)
                    .show()
                return@setOnClickListener
            }

            val url = "http://10.0.2.2:3000/api/auth/register"
            val body = JSONObject().apply {
                put("username", username)
                put("password", password)
            }

            val request = JsonObjectRequest(
                Request.Method.POST,
                url,
                body,
                { response ->
                    if (response.getString("success") == "true") {
                        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show()
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle("Wrong credentials for $username")
                            .setPositiveButton("OK", null)
                            .show()
                    }
                },
                { error ->
                    AlertDialog.Builder(this)
                        .setTitle("The server did not return a valid response")
                        .setMessage(error.message)
                        .setPositiveButton("OK", null)
                        .show()
                },
            )
            request.setShouldCache(false)
            queue.add(request)

            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("title", "test")
            startActivity(intent)
        }
    }
}
