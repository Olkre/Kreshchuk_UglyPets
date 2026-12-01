package com.olkre.uglypets

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts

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
            if(selectedPhotoUri == null || petNameInput.text.isBlank()) {
                AlertDialog.Builder(this)
                    .setTitle("Please include the pet's name and an image")
                    .setPositiveButton("OK", null)
                    .show()
            }
            else {
                // submit

            }
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
