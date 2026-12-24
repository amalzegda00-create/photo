package com.example.profilphoto

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import pub.devrel.easypermissions.EasyPermissions
import pub.devrel.easypermissions.AppSettingsDialog
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class MainActivity : AppCompatActivity(),
    EasyPermissions.PermissionCallbacks {
    private lateinit var imgProfile: ImageView
    private lateinit var tvStatus: TextView
    private lateinit var tvScanResult: TextView
    private var pendingAction = ""
    companion object { const val RC_CAMERA = 100 }
    private val takePhoto =
        registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap != null) {
                savePhoto(bitmap)
                imgProfile.setImageBitmap(bitmap)
                tvStatus.text = "Photo enregistrée"
            }
        }
    private val selectPhoto =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            if (uri != null) {
                try {
                    val bitmap = contentResolver.openInputStream(uri)?.use {
                            BitmapFactory.decodeStream(it)
                        }
                    if (bitmap != null) {
                        savePhoto(bitmap)
                        imgProfile.setImageBitmap(bitmap)
                        tvStatus.text = "Photo enregistrée"
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Erreur lors du chargement de l'image",
                        Toast.LENGTH_SHORT).show()
                }
            }
        }
    private val qrScanner =
        registerForActivityResult(ScanContract()) { result ->
            if (result.contents != null) {
                tvScanResult.text =
                    "Résultat : ${result.contents}" }
            else { tvScanResult.text = "Scan annulé" }
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        imgProfile = findViewById(R.id.imgProfile)
        tvStatus = findViewById(R.id.tvStatus)
        tvScanResult = findViewById(R.id.tvScanResult)
        loadPhoto()
        findViewById<Button>(R.id.btnPhoto)
            .setOnClickListener { checkCameraPermission("PHOTO") }
        findViewById<Button>(R.id.btnGallery)
            .setOnClickListener { selectPhoto.launch("image/*") }
        findViewById<Button>(R.id.btnScan)
            .setOnClickListener { checkCameraPermission("SCAN") }
        findViewById<Button>(R.id.btnDelete)
            .setOnClickListener { deletePhoto() }
    }
    private fun checkCameraPermission(action: String) {
        pendingAction = action
        if (EasyPermissions.hasPermissions(this, Manifest.permission.CAMERA)) {
            executeAction() }
        else {
            EasyPermissions.requestPermissions(this, "L'application a besoin de la caméra.",
                RC_CAMERA, Manifest.permission.CAMERA)
        }
    }
    private fun executeAction() {
        when (pendingAction) {
            "PHOTO" -> { takePhoto.launch(null) }
            "SCAN" -> { val options = ScanOptions()
                options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                options.setPrompt("Scanner un QR Code")
                options.setBeepEnabled(true)
                options.setOrientationLocked(false)
                qrScanner.launch(options)
            }
        }
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(
            requestCode, permissions,
            grantResults, this)
    }
    override fun onPermissionsGranted(requestCode: Int, perms: List<String>) {
        if (requestCode == RC_CAMERA) { executeAction() }
    }
    override fun onPermissionsDenied(requestCode: Int, perms: List<String>) {
        if (requestCode == RC_CAMERA) {
            if (EasyPermissions.somePermissionPermanentlyDenied(this, perms)
            ) {
                tvStatus.text = "Caméra bloquée"
                AppSettingsDialog.Builder(this).build().show() }
            else {
                tvStatus.text = "Permission refusée"
                Toast.makeText(this, "Autorisation de la caméra refusée",
                    Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun savePhoto(bitmap: Bitmap) {
        openFileOutput("profile.jpg", MODE_PRIVATE).use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
        }
    }
    private fun loadPhoto() {  // Charger la photo enregistrée
        val file = getFileStreamPath("profile.jpg")
        if (file.exists()) {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            imgProfile.setImageBitmap(bitmap)
            tvStatus.text = "Photo enregistrée"
        }
    }
    private fun deletePhoto() {
        val deleted = deleteFile("profile.jpg")
        imgProfile.setImageDrawable(null)
        if (deleted) { tvStatus.text = "Photo supprimée" }
        else { tvStatus.text = "Aucune photo" }
        Toast.makeText(this, "Photo supprimée",
            Toast.LENGTH_SHORT).show()
    }
}