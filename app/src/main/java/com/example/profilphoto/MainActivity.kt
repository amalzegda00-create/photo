package com.example.profilphoto

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView
    private lateinit var tvStatus: TextView

    private val takePhoto =
        registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->

            if (bitmap != null) {
                imgProfile.setImageBitmap(bitmap)
                savePhoto(bitmap)
                tvStatus.text = "Photo enregistrée "
            }
        }

    private val askCamera =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                takePhoto.launch(null)
            } else {
                tvStatus.text = "Caméra refusée "

                Toast.makeText(
                    this,
                    "Sans caméra, pas de photo de profil",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imgProfile = findViewById(R.id.imgProfile)
        tvStatus = findViewById(R.id.tvStatus)

        loadPhoto()

        findViewById<Button>(R.id.btnPhoto)
            .setOnClickListener {
                onPhotoClick()
            }

        findViewById<Button>(R.id.btnDelete)
            .setOnClickListener {
                deleteFile("profile.jpg")
                imgProfile.setImageDrawable(null)
                tvStatus.text = "Aucune photo"
            }
    }

    private fun onPhotoClick() {
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            takePhoto.launch(null)
        } else {
            askCamera.launch(Manifest.permission.CAMERA)
        }
    }

    private fun savePhoto(bitmap: Bitmap) {
        openFileOutput("profile.jpg", MODE_PRIVATE).use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
        }
    }

    private fun loadPhoto() {
        val file = getFileStreamPath("profile.jpg")

        if (file.exists()) {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            imgProfile.setImageBitmap(bitmap)
            tvStatus.text = "Photo enregistrée "
        }
    }
}