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

    public fun loadLeaderboard(context: Context) {
        var url = baseApi + "/api/leaderboard/"

        // val request = JsonObjectRequest(
        //     Request.Method.GET,
        //     url,
        //     null,
        //     { response ->
        //         leaderboardText.text = ""
        //         val pets = response.optJSONArray("pets")

        //         if (pets != null) {
        //             for (i in 0 until pets.length()) {
        //                 val pet = pets.optJSONObject(i)
        //                 petNames.add(pet.optString("name", "Unnamed pet"))
        //             }
        //         }
        //         petsContainer.adapter = PetAdapter(petNames)

        //     },
        //     { error ->
        //         val message = error.networkResponse?.data?.let {
        //             JSONObject(String(it, Charsets.UTF_8)).optString("error")
        //         } ?: "Request failed."

        //         AlertDialog.Builder(this)
        //             .setTitle("request failed")
        //             .setMessage(message)
        //             .setPositiveButton("OK", null)
        //             .show()
        //     },
        // )
        // request.setShouldCache(false)
        // val queue = Volley.newRequestQueue(this)
        // queue.add(request)
    }

    public fun baseCall(context: Context, url: String, request: JsonObjectRequest) {
        // prep the token
        // submit
        // return the results
    }
}
