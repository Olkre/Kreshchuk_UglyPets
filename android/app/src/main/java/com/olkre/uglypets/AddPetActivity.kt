package com.olkre.uglypets

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.olkre.uglypets.ApiConfig.baseApi
import org.json.JSONObject

class AddPetActivity : AppCompatActivity() {
    private lateinit var cancelButton: Button
    private lateinit var uploadButton: Button
    private lateinit var submitButton: Button
    private lateinit var petNameInput: EditText
    private lateinit var imagePreview: ImageView
    private var selectedPhotoUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_pet)

        cancelButton = findViewById(R.id.cancelButton)
        uploadButton = findViewById(R.id.uploadButton)
        submitButton = findViewById(R.id.submitButton)
        petNameInput = findViewById(R.id.petNameInput)
        imagePreview = findViewById(R.id.imagePreview)


        cancelButton.setOnClickListener {
            finish()
        }

        val photoPicker = registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                selectedPhotoUri = uri
                imagePreview.setImageURI(uri)
            }
        }

        uploadButton.setOnClickListener {
            photoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        submitButton.setOnClickListener {
            if (selectedPhotoUri == null || petNameInput.text.isBlank()) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.pet_details_required)
                    .setPositiveButton(R.string.ok, null)
                    .show()
                return@setOnClickListener
            }

            val uri = selectedPhotoUri!!

            val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes == null) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.image_load_failed)
                    .setPositiveButton(R.string.ok, null)
                    .show()

                return@setOnClickListener
            }

            val body = JSONObject()
                .put("name", petNameInput.text.toString())
                .put("filetype", contentResolver.getType(uri) ?: "image/jpeg")
                .put("photo", Base64.encodeToString(bytes, Base64.NO_WRAP))


            val token = getSharedPreferences("session", MODE_PRIVATE)
                .getString("token", null) ?: return@setOnClickListener

            val request = object : JsonObjectRequest(
                Request.Method.POST,
                "$baseApi/api/pets",
                body,
                { response ->
                    Toast.makeText(
                        this,
                        getString(R.string.pet_added_toast, petNameInput.text.toString()),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                },
                { error ->
                    if (error.networkResponse?.statusCode == 401) {
                        val apiClient = ApiClient()
                        apiClient.logoutProcess(this);
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle(R.string.upload_failed)
                            .setPositiveButton(R.string.ok, null)
                            .show()
                    }
                }
            ) {
                override fun getHeaders(): MutableMap<String, String> = hashMapOf("Authorization" to "Bearer $token")
            }

            val queue = Volley.newRequestQueue(this)
            request.setShouldCache(false)
            queue.add(request)

        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
