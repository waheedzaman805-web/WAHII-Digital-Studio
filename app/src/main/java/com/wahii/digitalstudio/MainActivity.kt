package com.wahii.digitalstudio

import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(23, 23, 23)
    private val panel = Color.rgb(35, 35, 35)
    private val gold = Color.rgb(212, 175, 55)
    private val soft = Color.rgb(238, 235, 226)
    private lateinit var root: LinearLayout
    private var originalBitmap: Bitmap? = null
    private var editedBitmap: Bitmap? = null
    private var preview: ImageView? = null
    private var brightnessValue = 0
    private var grayscale = false
    private var overlayText = ""

    private val sections = listOf(
        "Photo Editor" to "Edit photos with practical offline tools.",
        "3D Photo Studio" to "Create 2.5D parallax-style motion from a photo. Full motion export is planned.",
        "Video Editor" to "A workspace for trimming, joining clips, titles, audio and video effects.",
        "3D Video Editor" to "Plan product showcases with 3D models, materials, lighting, camera movement and text.",
        "Graphic Design" to "Create posters, social posts, banners and flyers from layouts.",
        "Logo Maker" to "Build a logo using text, shapes, colors and icon-style elements.",
        "Thumbnail Maker" to "Design YouTube, gaming, education and business thumbnails.",
        "3D Library" to "A future offline library of licensed 3D assets, organized by product category.",
        "My Projects" to "Your saved work will be kept on this device."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun baseScreen(title: String) {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(26))
            setBackgroundColor(bg)
        }
        scroll.addView(root)
        setContentView(scroll)
        addText(title, 26f, gold, true, 0, 8)
    }

    private fun showHome() {
        baseScreen("WAHII")
        addText("DIGITAL STUDIO", 13f, soft, true, 0, 4)
        addText("Your creative workspace", 14f, Color.LTGRAY, false, 0, 18)
        addText("Choose a studio", 18f, soft, true, 0, 10)
        sections.forEachIndexed { index, item ->
            val button = Button(this).apply {
                text = "${index + 1}.  ${item.first}"
                textSize = 15f
                isAllCaps = false
                setTextColor(gold)
                setBackgroundColor(panel)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), 0, dp(12), 0)
                setOnClickListener { openSection(item.first, item.second) }
            }
            root.addView(button, LinearLayout.LayoutParams(-1, dp(56)).apply { bottomMargin = dp(8) })
        }
        addText("OFFLINE-FIRST • PROJECTS ON YOUR PHONE", 10f, Color.LTGRAY, true, 0, 8)
    }

    private fun openSection(name: String, description: String) {
        if (name == "Photo Editor") {
            showPhotoEditor()
            return
        }
        baseScreen(name)
        addText(description, 16f, soft, false, 0, 18)
        when (name) {
            "Thumbnail Maker", "Graphic Design", "Logo Maker", "3D Photo Studio" -> {
                addAction("Choose a photo") { choosePhoto() }
                addText("This workspace is being developed in stages. Photo editing tools are available in Photo Editor.", 13f, Color.LTGRAY, false, 0, 12)
            }
            "My Projects" -> addText("Project library and local save management are planned for the next development stage.", 14f, Color.LTGRAY, false, 0, 12)
            "3D Library" -> addText("Licensed, lightweight offline model packs will be added after the core editor.", 14f, Color.LTGRAY, false, 0, 12)
            else -> addText("Timeline editing and MP4 export are planned for a later stage.", 14f, Color.LTGRAY, false, 0, 12)
        }
        addAction("Back to Home") { showHome() }
    }

    private fun showPhotoEditor() {
        baseScreen("Photo Editor")
        addText("Import a photo, make edits and export a copy.", 13f, Color.LTGRAY, false, 0, 12)
        preview = ImageView(this).apply {
            setBackgroundColor(panel)
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
            contentDescription = "Photo editing preview"
        }
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(300)).apply { bottomMargin = dp(12) })
        addAction("Choose photo from Gallery") { choosePhoto() }
        addText("Brightness", 14f, soft, true, 0, 4)
        val seek = SeekBar(this).apply {
            max = 200
            progress = 100
            progressTintList = android.content.res.ColorStateList.valueOf(gold)
            thumbTintList = android.content.res.ColorStateList.valueOf(gold)
        }
        root.addView(seek, LinearLayout.LayoutParams(-1, dp(42)))
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, value: Int, fromUser: Boolean) {
                if (fromUser && originalBitmap != null) {
                    brightnessValue = value - 100
                    renderEdits()
                }
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        addAction("Rotate 90°") { rotatePhoto() }
        addAction("Crop to Square") { cropSquare() }
        addAction("Black & White: Toggle") { grayscale = !grayscale; renderEdits() }
        addAction("Add Text") { askOverlayText() }
        addAction("Save Edited Photo") { savePhoto() }
        addAction("Reset Edits") {
            brightnessValue = 0
            grayscale = false
            overlayText = ""
            seek.progress = 100
            renderEdits()
        }
        addAction("Back to Home") { showHome() }
        renderEdits()
    }

    private fun choosePhoto() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
        try {
            startActivityForResult(Intent.createChooser(intent, "Choose an image"), 101)
        } catch (_: Exception) {
            Toast.makeText(this, "No image picker is available.", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Legacy result callback kept for Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == RESULT_OK && data?.data != null) {
            try {
                val source = contentResolver.openInputStream(data.data!!)?.use {
                    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeStream(it, null, options)
                }
                if (source == null) throw IllegalStateException("Image could not be opened")
                originalBitmap = source.copy(Bitmap.Config.ARGB_8888, true)
                brightnessValue = 0
                grayscale = false
                overlayText = ""
                renderEdits()
                Toast.makeText(this, "Photo loaded. Start editing.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Could not load this photo.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderEdits() {
        val source = originalBitmap ?: run {
            preview?.setImageDrawable(null)
            return
        }
        val output = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(output)
        if (brightnessValue != 0 || grayscale) {
            val matrix = ColorMatrix()
            if (grayscale) matrix.setSaturation(0f)
            val values = floatArrayOf(
                1f, 0f, 0f, 0f, brightnessValue.toFloat(),
                0f, 1f, 0f, 0f, brightnessValue.toFloat(),
                0f, 0f, 1f, 0f, brightnessValue.toFloat(),
                0f, 0f, 0f, 1f, 0f
            )
            val brightness = ColorMatrix(values)
            if (grayscale) matrix.postConcat(brightness) else matrix.set(brightness)
            val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(matrix) }
            val filtered = Bitmap.createBitmap(output.width, output.height, Bitmap.Config.ARGB_8888)
            Canvas(filtered).drawBitmap(output, 0f, 0f, paint)
            editedBitmap = filtered
        } else {
            editedBitmap = output
        }
        val current = editedBitmap ?: output
        if (overlayText.isNotBlank()) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = (current.width * 0.075f).coerceIn(28f, 100f)
                setShadowLayer(5f, 2f, 2f, Color.BLACK)
                typeface = android.graphics.Typeface.create("sans-serif-bold", android.graphics.Typeface.BOLD)
            }
            Canvas(current).drawText(overlayText, 24f, current.height - 36f, textPaint)
        }
        preview?.setImageBitmap(current)
    }

    private fun rotatePhoto() {
        val source = originalBitmap ?: return noPhoto()
        val matrix = android.graphics.Matrix().apply { postRotate(90f) }
        originalBitmap = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        renderEdits()
    }

    private fun cropSquare() {
        val source = originalBitmap ?: return noPhoto()
        val side = minOf(source.width, source.height)
        val x = (source.width - side) / 2
        val y = (source.height - side) / 2
        originalBitmap = Bitmap.createBitmap(source, x, y, side, side)
        renderEdits()
    }

    private fun askOverlayText() {
        if (originalBitmap == null) return noPhoto()
        val field = EditText(this).apply { hint = "Enter text for your photo"; setText(overlayText) }
        AlertDialog.Builder(this).setTitle("Add text").setView(field)
            .setPositiveButton("Apply") { _, _ -> overlayText = field.text.toString(); renderEdits() }
            .setNegativeButton("Cancel", null).show()
    }

    private fun savePhoto() {
        val bitmap = editedBitmap ?: return noPhoto()
        try {
            val name = "WAHII_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
            if (Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/WAHII Digital Studio")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Could not create image")
                contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 94, it) }
                    ?: throw IllegalStateException("Could not write image")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
            } else {
                val folder = File(getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), "WAHII Digital Studio")
                if (!folder.exists()) folder.mkdirs()
                FileOutputStream(File(folder, name)).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 94, it) }
            }
            Toast.makeText(this, "Photo saved successfully.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not save photo: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun noPhoto() {
        Toast.makeText(this, "Please choose a photo first.", Toast.LENGTH_SHORT).show()
    }

    private fun addAction(label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 14f
            setTextColor(bg)
            setBackgroundColor(gold)
            setOnClickListener { action() }
        }
        root.addView(button, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(9) })
    }

    private fun addText(value: String, size: Float, color: Int, bold: Boolean, top: Int, bottom: Int) {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(top), 0, dp(bottom))
        }
        root.addView(view)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
