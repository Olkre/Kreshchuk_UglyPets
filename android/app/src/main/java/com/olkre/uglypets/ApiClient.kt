package com.olkre.uglypets

import android.app.AlertDialog
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.util.Base64
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.olkre.uglypets.ApiConfig.baseApi
import org.json.JSONObject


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
                AlertDialog.Builder(context)
                    .setTitle("Something went wrong during the vote")
                    .setPositiveButton("OK", null)
                    .show()
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> = hashMapOf("Authorization" to "Bearer $token")
        }

        val queue = Volley.newRequestQueue(context)
        request.setShouldCache(false)
        queue.add(request)

    }

    
}
