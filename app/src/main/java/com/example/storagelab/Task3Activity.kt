package com.example.storagelab

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.annotation.RequiresApi
import com.example.storagelab.databinding.ActivityTask3Binding


class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    private var selectedImageUri: Uri? = null
    private var copiedImageName: String = ""
    private var copiedImageSize: Long = 0

    // STEP 1: PHOTO PICKER
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        if (uri != null) {
            selectedImageUri = uri
            b.ivPreview.setImageURI(uri)
            show("Picked image: $uri")
        } else {
            show("No image picked")
        }
    }

    // STEP 2: CREATE DOCUMENT
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->

        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write(
                    "Receipt #001\nTotal: RM25.00\n".toByteArray()
                )
            }

            show("Saved document: $it")
        }
    }

    // STEP 2: OPEN DOCUMENT
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->

        uri?.let {
            val text = contentResolver.openInputStream(it)
                ?.bufferedReader()
                ?.use { reader -> reader.readText() }

            show(text ?: "Could not be read")
        }
    }

    // STEP 5: REQUEST PERMISSION
    private val askPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        show("READ_MEDIA_IMAGES granted = $granted")
        listImages()
    }

    // MAKE PHASE: EXPORT SUMMARY
    private val createSummary = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->

        uri?.let {
            val summary = """
                Image Name: $copiedImageName
                Image Size: $copiedImageSize bytes
            """.trimIndent()

            contentResolver.openOutputStream(it)?.use { output ->
                output.write(summary.toByteArray())
            }

            show("Summary exported: $it")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 1: PICK IMAGE
        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        // STEP 2: SAVE DOCUMENT
        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("receipt.txt")
        }

        // STEP 2: OPEN DOCUMENT
        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        // STEP 3: SAVE IMAGE TO GALLERY
        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveBitmapToPictures()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        // STEP 4: QUERY IMAGES
        b.btnQueryMedia.setOnClickListener {
            listImages()
        }

        // STEP 5: REQUEST PERMISSION
        b.btnPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                askPerm.launch(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                show("READ_MEDIA_IMAGES requires Android 13 or higher")
            }
        }

        // MAKE PHASE: COPY IMAGE

// MAKE PHASE: COPY IMAGE
        b.btnCopyGallery.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                copyPickedImageToGallery()
            } else {
                show("Copy to Gallery requires Android 10 or higher")
            }
        }


        // MAKE PHASE: EXPORT SUMMARY
        b.btnExportSummary.setOnClickListener {
            if (copiedImageName.isNotEmpty()) {
                createSummary.launch("image_summary.txt")
            } else {
                show("Please copy an image first")
            }
        }
    }

    // OUTPUT FUNCTION
    private fun show(message: String) {
        b.tvOutput.append("\n$message")
        Log.d("LAB", message)
    }

    // STEP 3: MEDIASTORE SAVE
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {

        val bmp = Bitmap.createBitmap(
            400,
            400,
            Bitmap.Config.ARGB_8888
        )

        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "task3_${System.currentTimeMillis()}.png"
            )

            put(MediaStore.Images.Media.MIME_TYPE, "image/png")

            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/StorageLab"
            )

            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri == null) {
            show("Failed to create MediaStore entry")
            return
        }

        contentResolver.openOutputStream(uri)?.use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)

        contentResolver.update(uri, values, null, null)

        show("Saved: $uri")
    }

    // STEP 4: QUERY MEDIASTORE
    private fun listImages() {

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )

        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->

            show("Visible images: ${cursor.count}")

            val nameIndex = cursor.getColumnIndexOrThrow(
                MediaStore.Images.Media.DISPLAY_NAME
            )

            var n = 0

            while (cursor.moveToNext() && n < 5) {
                show(" - ${cursor.getString(nameIndex)}")
                n++
            }
        }
    }

    // MAKE PHASE: COPY PICKED IMAGE TO GALLERY
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun copyPickedImageToGallery() {

        val sourceUri = selectedImageUri

        if (sourceUri == null) {
            show("Please pick an image first")
            return
        }

        val imageName = b.etImageName.text.toString().trim()

        if (imageName.isEmpty()) {
            show("Please enter an image name")
            return
        }

        try {
            val values = ContentValues().apply {
                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    if (imageName.endsWith(".jpg", true)) imageName
                    else "$imageName.jpg"
                )

                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")

                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/StorageLab"
                )

                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val destinationUri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            )

            if (destinationUri == null) {
                show("Could not create gallery image")
                return
            }

            var size = 0L

            contentResolver.openInputStream(sourceUri)?.use { input ->
                contentResolver.openOutputStream(destinationUri)?.use { output ->

                    val buffer = ByteArray(8192)
                    var bytesRead: Int

                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        size += bytesRead
                    }
                }
            }

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)

            contentResolver.update(
                destinationUri,
                values,
                null,
                null
            )

            copiedImageName = imageName
            copiedImageSize = size

            show("Image copied successfully!")
            show("Name: $copiedImageName")
            show("Size: $copiedImageSize bytes")

        } catch (e: Exception) {
            show("Copy failed: ${e.message}")
        }
    }

    // MODIFY A: VIDEO ONLY / IMAGE AND VIDEO
    private fun pickVideoOnly() {
        pickImage.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.VideoOnly
            )
        )
    }

    private fun pickImageAndVideo() {
        pickImage.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageAndVideo
            )
        )
    }
}
