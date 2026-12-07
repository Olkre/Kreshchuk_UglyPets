package com.olkre.uglypets

import android.app.AlertDialog
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.util.Base64
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.olkre.uglypets.ApiConfig.baseApi
import org.json.JSONObject
import androidx.core.content.edit


class ApiClient {

    public fun submitVote(context: Context, winnerId: String, loserId: String) {
        val body = JSONObject()
            .put("winnerId", winnerId)
            .put("loserId", loserId)


        val token = context.getSharedPreferences("session", Context.MODE_PRIVATE)
            .getString("token", null)

        val request = object : JsonObjectRequest(
            Request.Method.POST,
            "$baseApi/api/vote",
            body,
            { response ->
                Toast.makeText(context, "Vote casted", Toast.LENGTH_SHORT).show()

            },
            { error ->
                if (error.networkResponse?.statusCode == 401) {
                    val apiClient = ApiClient()
                    apiClient.logoutProcess(context);
                } else {
                    AlertDialog.Builder(context)
                        .setTitle("Something went wrong during the vote")
                        .setPositiveButton("OK", null)
                        .show()
                }


            }
        ) {
            override fun getHeaders(): MutableMap<String, String> = hashMapOf("Authorization" to "Bearer $token")
        }

        val queue = Volley.newRequestQueue(context)
        request.setShouldCache(false)
        queue.add(request)

    }

    // force log out when needed
    fun logoutProcess(context: Context) {
        context.getSharedPreferences("session", Context.MODE_PRIVATE)
            .edit {
                remove("token").remove("username")
            }

        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)
    }
}
