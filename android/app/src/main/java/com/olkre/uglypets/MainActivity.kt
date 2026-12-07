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
import com.olkre.uglypets.ApiConfig.baseApi

class MainActivity : AppCompatActivity() {
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var signUpButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // check if user is signed in
        val token = getSharedPreferences("session", MODE_PRIVATE)
            .getString("token", null)


        val savedUsername = getSharedPreferences("session", MODE_PRIVATE)
            .getString("username", null)

        if (!token.isNullOrBlank()) {
            val intent = Intent(this, HomeActivity::class.java)

            if (!savedUsername.isNullOrBlank()) {
                intent.putExtra("username", savedUsername)
            }
            startActivity(intent)

            finish()
            return
        }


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
                .setTitle(R.string.auth_empty_fields)
                .setPositiveButton(R.string.ok, null)
                .show()
            return
        }

        var url = baseApi + "/api/auth/" + authType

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
                    Toast.makeText(this, getString(R.string.auth_failed_toast, authType), Toast.LENGTH_SHORT).show()
                    return@JsonObjectRequest
                }

                getSharedPreferences("session", MODE_PRIVATE)
                    .edit {
                        putString("token", token)
                    }

                Toast.makeText(this, getString(R.string.auth_succeeded_toast, authType), Toast.LENGTH_SHORT).show()

                // successful auth:
                val user = response.getJSONObject("user")
                val username = user.getString("username")

                getSharedPreferences("session", MODE_PRIVATE)
                    .edit {
                        putString("token", token)
                        putString("username", username)
                    }


                val intent = Intent(this, HomeActivity::class.java)
                intent.putExtra("username", username)
                startActivity(intent)

                // complete the sign in itent
                finish()
            },
            { error ->
                val message = error.networkResponse?.data?.let {
                    JSONObject(String(it, Charsets.UTF_8)).optString("error")
                } ?: getString(R.string.auth_failed_fallback)


                AlertDialog.Builder(this)
                    .setTitle(R.string.auth_failed_title)
                    .setMessage(message)
                    .setPositiveButton(R.string.ok, null)
                    .show()
            },
        )
        request.setShouldCache(false)
        queue.add(request)
    }
}
