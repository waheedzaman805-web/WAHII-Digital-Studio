package com.wahii.digitalstudio

import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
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
import android.widget.VideoView
import android.widget.MediaController
import java.io.File
import java.io.FileOutputStream
import java.io.FileInputStream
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
    private var contrastValue = 100
    private var saturationValue = 100
    private var warmthValue = 0
    private var grayscale = false
    private var overlayText = ""
    private var overlaySticker = ""
    private var frameEnabled = false
    private val undoStack = ArrayDeque<Bitmap>()
    private val redoStack = ArrayDeque<Bitmap>()
    private var overlayColor = Color.WHITE
    private var isGraphicMode = false
    private var graphicBackground = Color.rgb(35, 35, 55)
    private var graphicTitle = "YOUR TITLE"
    private var graphicSubtitle = "Add your message here"
    private var graphicFormat = "Square Post"
    private var graphicMark = "✦"
    private var graphicTransparent = false
    private var graphicWorkspace = "Graphic Design"
    private var depthAmount = 18
    private var productType = "Perfume"
    private var productTint = Color.rgb(190, 145, 45)
    private var productBackdrop = Color.rgb(25, 25, 30)
    private var productRotation = 0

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
        addText("DIGITAL STUDIO  /  CREATIVE SUITE", 12f, soft, true, 0, 5)
        addText("Make something brilliant.", 22f, Color.WHITE, true, 0, 14)
        val banner = TextView(this).apply {
            text = "YOUR IDEAS. YOUR STUDIO.\\nPHOTO  •  VIDEO  •  3D  •  DESIGN"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(Color.rgb(57, 44, 17))
        }
        root.addView(banner, LinearLayout.LayoutParams(-1, dp(104)).apply { bottomMargin = dp(18) })
        addText("EXPLORE TOOLS", 12f, gold, true, 0, 9)
        sections.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(12), dp(14), dp(10))
                setBackgroundColor(panel)
                setOnClickListener { openSection(item.first, item.second) }
            }
            val heading = TextView(this).apply {
                text = "✦   " + item.first
                textSize = 16f
                setTextColor(gold)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            val desc = TextView(this).apply {
                text = item.second
                textSize = 12f
                setTextColor(Color.LTGRAY)
                setPadding(dp(27), dp(4), 0, 0)
            }
            card.addView(heading)
            card.addView(desc)
            root.addView(card, LinearLayout.LayoutParams(-1, dp(72)).apply { bottomMargin = dp(8) })
        }
        addText("OFFLINE FIRST  •  SAVED ON YOUR PHONE", 10f, Color.LTGRAY, true, 0, 8)
    }

    private fun openSection(name: String, description: String) {
        if (name == "Photo Editor") { showPhotoEditor(); return }
        if (name == "3D Video Editor") { showProductSceneStudio(); return }
        if (name == "Video Editor") { showVideoWorkspace(name); return }
        if (name == "3D Photo Studio") { showDepthStudio(); return }
        if (name == "3D Library") { show3DLibrary(); return }
        if (name == "Graphic Design" || name == "Logo Maker" || name == "Thumbnail Maker") { showGraphicDesign(name); return }
        baseScreen(name)
        addText(description, 16f, soft, false, 0, 18)
        when (name) {
            "Thumbnail Maker", "Logo Maker", "3D Photo Studio" -> {
                addAction("Choose a photo") { choosePhoto() }
                addText("This workspace is being developed in stages. Photo editing tools are available in Photo Editor.", 13f, Color.LTGRAY, false, 0, 12)
            }
            "My Projects" -> showMyProjects()
            "3D Library" -> addText("Licensed, lightweight offline model packs will be added after the core editor.", 14f, Color.LTGRAY, false, 0, 12)
            else -> addText("Timeline editing and MP4 export are planned for a later stage.", 14f, Color.LTGRAY, false, 0, 12)
        }
        addAction("Back to Home") { showHome() }
    }



    private fun showDepthStudio() {
        isGraphicMode = false
        baseScreen("3D PHOTO STUDIO")
        addText("Create a layered 2.5D depth-style photo effect offline. This creates a still PNG, not an animated 3D video.", 13f, Color.LTGRAY, false, 0, 12)
        preview = ImageView(this).apply { setBackgroundColor(Color.BLACK); scaleType = ImageView.ScaleType.FIT_CENTER; adjustViewBounds = true }
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(280)).apply { bottomMargin = dp(12) })
        addAction("＋ Import Photo") { choosePhoto() }
        addText("Depth strength", 14f, soft, true, 0, 4)
        addEditorSlider("Depth", 4, 40, depthAmount) { depthAmount = it }
        addAction("Create 2.5D Depth Image") { createDepthImage() }
        addAction("Save Depth Image") { saveGraphic() }
        addAction("Save to My Projects") { saveCurrentProject("Depth_Studio") }
        addAction("Back to Home") { showHome() }
    }

    private fun createDepthImage() {
        val source = originalBitmap ?: return noPhoto()
        val w = source.width
        val h = source.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.rgb(18, 18, 22))
        val layers = 5
        for (i in layers downTo 1) {
            val scale = 1f + (layers - i) * 0.008f
            val sw = w * scale
            val sh = h * scale
            val dx = (layers - i) * depthAmount * 0.35f
            val dy = (layers - i) * depthAmount * 0.18f
            val rect = android.graphics.RectF((w - sw) / 2f + dx, (h - sh) / 2f + dy, (w + sw) / 2f + dx, (h + sh) / 2f + dy)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = if (i == 1) 255 else 28 + (layers - i) * 12 }
            canvas.drawBitmap(source, null, rect, paint)
        }
        val frame = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; style = Paint.Style.STROKE; strokeWidth = maxOf(3f, w * 0.004f) }
        canvas.drawRect(w * 0.015f, h * 0.015f, w * 0.985f, h * 0.985f, frame)
        editedBitmap = out
        preview?.setImageBitmap(out)
        Toast.makeText(this, "2.5D depth-style still image created.", Toast.LENGTH_SHORT).show()
    }

    private fun show3DLibrary() {
        baseScreen("3D LIBRARY")
        addText("Offline starter catalogue of 3D-style product concepts. These are editable visual mockups, not downloadable 3D mesh models.", 13f, Color.LTGRAY, false, 0, 12)
        val categories = listOf("Perfumes", "Watches", "Shoes", "Clothing", "Electronics", "Cosmetics", "Furniture", "Cars", "Toys", "Food & Drinks", "Home Products", "Plants & Decor")
        categories.forEach { category ->
            addAction(category) {
                AlertDialog.Builder(this).setTitle(category)
                    .setMessage("This category is reserved for licensed, real 3D model packs. The current app includes a starter catalogue only; no mesh download is bundled yet.")
                    .setPositiveButton("OK", null).show()
            }
        }
        addAction("Back to Home") { showHome() }
    }


    private fun showProductSceneStudio() {
        baseScreen("3D PRODUCT STUDIO")
        addText("Create an offline 3D-style product showcase image. This is a rendered mockup, not a true animated 3D video editor yet.", 13f, Color.LTGRAY, false, 0, 12)
        preview = ImageView(this).apply { setBackgroundColor(Color.BLACK); scaleType = ImageView.ScaleType.FIT_CENTER; adjustViewBounds = true }
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(300)).apply { bottomMargin = dp(12) })
        addText("Choose product model", 14f, soft, true, 0, 5)
        listOf("Perfume", "Watch", "Shoe", "Gift Box", "Smartphone").forEach { model ->
            addAction(model) { productType = model; renderProductScene() }
        }
        addText("Material colour", 14f, soft, true, 0, 5)
        listOf("Gold" to Color.rgb(190, 145, 45), "Silver" to Color.rgb(170, 180, 190), "Black" to Color.rgb(35, 35, 40), "Red" to Color.rgb(155, 35, 45), "Blue" to Color.rgb(35, 95, 165)).forEach { pair ->
            addAction(pair.first) { productTint = pair.second; renderProductScene() }
        }
        addText("Scene background", 14f, soft, true, 0, 5)
        listOf("Dark" to Color.rgb(25, 25, 30), "Navy" to Color.rgb(15, 30, 65), "Purple" to Color.rgb(55, 25, 75), "Cream" to Color.rgb(225, 215, 190)).forEach { pair ->
            addAction(pair.first) { productBackdrop = pair.second; renderProductScene() }
        }
        addAction("Rotate Left") { productRotation = (productRotation - 15) % 360; renderProductScene() }
        addAction("Rotate Right") { productRotation = (productRotation + 15) % 360; renderProductScene() }
        addAction("Render Product Showcase PNG") { renderProductScene(); saveGraphic() }
        addAction("Save to My Projects") { renderProductScene(); saveCurrentProject("3D_Product") }
        addAction("Back to Home") { showHome() }
        renderProductScene()
    }

    private fun renderProductScene() {
        val w = 1080
        val h = 1080
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(productBackdrop)
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.RadialGradient(w * 0.5f, h * 0.46f, w * 0.48f, intArrayOf(Color.argb(85, 255, 255, 255), Color.TRANSPARENT), null, android.graphics.Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glow)
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(90, 0, 0, 0); setShadowLayer(35f, 0f, 22f, Color.BLACK) }
        canvas.drawOval(w * 0.23f, h * 0.76f, w * 0.77f, h * 0.84f, shadow)
        canvas.save()
        canvas.rotate(productRotation.toFloat(), w / 2f, h * 0.48f)
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(w * 0.32f, 0f, w * 0.68f, 0f, intArrayOf(Color.WHITE, productTint, Color.BLACK), null, android.graphics.Shader.TileMode.CLAMP)
        }
        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(35, 35, 38) }
        when (productType) {
            "Perfume" -> {
                canvas.drawRoundRect(w * 0.37f, h * 0.30f, w * 0.63f, h * 0.72f, 38f, 38f, bodyPaint)
                canvas.drawRoundRect(w * 0.43f, h * 0.22f, w * 0.57f, h * 0.31f, 10f, 10f, darkPaint)
                canvas.drawRect(w * 0.45f, h * 0.18f, w * 0.55f, h * 0.23f, bodyPaint)
            }
            "Watch" -> {
                canvas.drawRoundRect(w * 0.43f, h * 0.18f, w * 0.57f, h * 0.80f, 35f, 35f, bodyPaint)
                canvas.drawCircle(w * 0.5f, h * 0.49f, w * 0.19f, bodyPaint)
                canvas.drawCircle(w * 0.5f, h * 0.49f, w * 0.145f, darkPaint)
                canvas.drawCircle(w * 0.5f, h * 0.49f, w * 0.11f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 8f })
            }
            "Shoe" -> {
                val path = android.graphics.Path().apply { moveTo(w * 0.22f, h * 0.60f); lineTo(w * 0.43f, h * 0.48f); lineTo(w * 0.57f, h * 0.58f); lineTo(w * 0.78f, h * 0.64f); lineTo(w * 0.82f, h * 0.72f); lineTo(w * 0.20f, h * 0.72f); close() }
                canvas.drawPath(path, bodyPaint)
                canvas.drawRoundRect(w * 0.20f, h * 0.70f, w * 0.83f, h * 0.75f, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            }
            "Gift Box" -> {
                canvas.drawRect(w * 0.30f, h * 0.34f, w * 0.70f, h * 0.70f, bodyPaint)
                canvas.drawRect(w * 0.27f, h * 0.30f, w * 0.73f, h * 0.38f, darkPaint)
                canvas.drawRect(w * 0.47f, h * 0.30f, w * 0.53f, h * 0.70f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold })
            }
            else -> {
                canvas.drawRoundRect(w * 0.34f, h * 0.22f, w * 0.66f, h * 0.76f, 48f, 48f, bodyPaint)
                canvas.drawRoundRect(w * 0.36f, h * 0.25f, w * 0.64f, h * 0.71f, 36f, 36f, darkPaint)
                canvas.drawCircle(w * 0.5f, h * 0.73f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            }
        }
        canvas.restore()
        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 58f; textAlign = Paint.Align.CENTER; typeface = android.graphics.Typeface.DEFAULT_BOLD }
        canvas.drawText(productType.uppercase(Locale.US), w / 2f, h * 0.90f, label)
        canvas.drawText("WAHII PRODUCT STUDIO", w / 2f, h * 0.95f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; textSize = 28f; textAlign = Paint.Align.CENTER })
        editedBitmap = bitmap
        preview?.setImageBitmap(bitmap)
    }

    private fun showVideoWorkspace(title: String) {
        baseScreen(title.uppercase(Locale.US))
        addText(if (title == "Video Editor") "Offline video selection and playback preview." else "3D product-video planning workspace. Video preview is available; 3D scene rendering and export are not yet implemented.", 13f, Color.LTGRAY, false, 0, 12)
        val player = VideoView(this)
        player.setBackgroundColor(Color.BLACK)
        root.addView(player, LinearLayout.LayoutParams(-1, dp(230)).apply { bottomMargin = dp(12) })
        addAction("＋ Import Video") {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "video/*" }
            try { startActivityForResult(Intent.createChooser(intent, "Choose a video"), 102) }
            catch (_: Exception) { Toast.makeText(this, "No video picker is available.", Toast.LENGTH_SHORT).show() }
        }
        addAction("Play Video") {
            if (player.tag is Uri) {
                player.start()
            } else Toast.makeText(this, "Import a video first.", Toast.LENGTH_SHORT).show()
        }
        addAction("Pause Video") { player.pause() }
        addText("TRIM VIDEO (seconds)", 12f, gold, true, 0, 6)
        trimStartInput = EditText(this).apply { hint = "Start time in seconds (e.g. 0)"; setText("0"); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL; setTextColor(soft); setHintTextColor(Color.LTGRAY); setBackgroundColor(panel) }
        root.addView(trimStartInput, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(8) })
        trimEndInput = EditText(this).apply { hint = "End time in seconds (e.g. 10)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL; setTextColor(soft); setHintTextColor(Color.LTGRAY); setBackgroundColor(panel) }
        root.addView(trimEndInput, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(8) })
        addAction("Export Trimmed MP4") { trimVideo() }
        addText("NEXT EDITING FEATURES", 12f, gold, true, 0, 6)
        addText("Trim / split timeline, transitions, audio tracks and MP4 export are still under development. This screen currently imports and previews local videos only.", 13f, soft, false, 0, 12)
        addAction("Back to Home") { showHome() }
        videoPreview = player
    }

    private var videoPreview: VideoView? = null
    private var selectedVideoUri: Uri? = null
    private var trimStartInput: EditText? = null
    private var trimEndInput: EditText? = null


    private fun trimVideo() {
        val uri = selectedVideoUri ?: return Toast.makeText(this, "Import a video first.", Toast.LENGTH_SHORT).show()
        val startSeconds = trimStartInput?.text?.toString()?.toDoubleOrNull() ?: 0.0
        val endSeconds = trimEndInput?.text?.toString()?.toDoubleOrNull() ?: 0.0
        if (startSeconds < 0.0 || endSeconds <= startSeconds) {
            Toast.makeText(this, "Enter a valid start and end time.", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "Preparing trimmed video…", Toast.LENGTH_SHORT).show()
        Thread {
            val temp = File(cacheDir, "wahii_trim_${System.currentTimeMillis()}.mp4")
            val extractor = MediaExtractor()
            var muxer: MediaMuxer? = null
            var muxerStarted = false
            try {
                extractor.setDataSource(this, uri, null)
                val trackMap = HashMap<Int, Int>()
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                    if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                        trackMap[i] = -1
                    }
                }
                if (trackMap.isEmpty()) throw IllegalStateException("No audio or video tracks found")
                muxer = MediaMuxer(temp.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                for (track in trackMap.keys.toList()) {
                    val format = extractor.getTrackFormat(track)
                    trackMap[track] = muxer.addTrack(format)
                    extractor.selectTrack(track)
                }
                muxer.start()
                muxerStarted = true
                val info = MediaCodec.BufferInfo()
                val buffer = java.nio.ByteBuffer.allocate(2 * 1024 * 1024)
                val startUs = (startSeconds * 1_000_000.0).toLong()
                val endUs = (endSeconds * 1_000_000.0).toLong()
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
                val baseTimeUs = extractor.sampleTime.coerceAtLeast(0L)
                var wroteSamples = 0
                while (true) {
                    val sampleTime = extractor.sampleTime
                    if (sampleTime < 0 || sampleTime >= endUs) break
                    val sourceTrack = extractor.sampleTrackIndex
                    val targetTrack = trackMap[sourceTrack]
                    if (targetTrack != null) {
                        buffer.clear()
                        val size = extractor.readSampleData(buffer, 0)
                        if (size < 0) break
                        if (sampleTime >= startUs) {
                            info.set(0, size, sampleTime - baseTimeUs, extractor.sampleFlags)
                            muxer.writeSampleData(targetTrack, buffer, info)
                            wroteSamples++
                        }
                    }
                    if (!extractor.advance()) break
                }
                if (wroteSamples == 0) throw IllegalStateException("No samples found in selected range")
                muxer.stop()
                muxerStarted = false
                muxer.release()
                muxer = null
                extractor.release()
                if (Build.VERSION.SDK_INT >= 29) {
                    val name = "WAHII_Trim_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.mp4"
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, name)
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/WAHII Digital Studio")
                        put(MediaStore.Video.Media.IS_PENDING, 1)
                    }
                    val outUri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Could not create output video")
                    contentResolver.openOutputStream(outUri)?.use { output -> FileInputStream(temp).use { it.copyTo(output) } }
                        ?: throw IllegalStateException("Could not write output video")
                    values.clear()
                    values.put(MediaStore.Video.Media.IS_PENDING, 0)
                    contentResolver.update(outUri, values, null, null)
                } else {
                    val folder = File(getExternalFilesDir(android.os.Environment.DIRECTORY_MOVIES), "WAHII Digital Studio")
                    if (!folder.exists()) folder.mkdirs()
                    val target = File(folder, "WAHII_Trim_${System.currentTimeMillis()}.mp4")
                    temp.copyTo(target, overwrite = true)
                }
                runOnUiThread { Toast.makeText(this, "Trimmed MP4 exported successfully.", Toast.LENGTH_LONG).show() }
            } catch (e: Exception) {
                try { extractor.release() } catch (_: Exception) {}
                try { if (muxerStarted) muxer?.stop() } catch (_: Exception) {}
                try { muxer?.release() } catch (_: Exception) {}
                runOnUiThread { Toast.makeText(this, "Trim failed: ${e.message}", Toast.LENGTH_LONG).show() }
            } finally {
                temp.delete()
            }
        }.start()
    }

    private fun showPhotoEditor() {
        baseScreen("PHOTO STUDIO")
        addText("Offline photo editor • Light, colour, filters and transform", 13f, Color.LTGRAY, false, 0, 12)
        preview = ImageView(this).apply { setBackgroundColor(Color.BLACK); scaleType = ImageView.ScaleType.FIT_CENTER; adjustViewBounds = true }
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(285)).apply { bottomMargin = dp(12) })
        addAction("＋ Import Photo") { choosePhoto() }
        addText("LIGHT & COLOUR", 12f, gold, true, 0, 6)
        addEditorSlider("Brightness", -100, 100, brightnessValue) { brightnessValue = it; renderEdits() }
        addEditorSlider("Contrast", 0, 200, contrastValue) { contrastValue = it; renderEdits() }
        addEditorSlider("Saturation", 0, 200, saturationValue) { saturationValue = it; renderEdits() }
        addEditorSlider("Warmth", -100, 100, warmthValue) { warmthValue = it; renderEdits() }
        addText("QUICK FILTERS", 12f, gold, true, 0, 6)
        addAction("Black & White") { grayscale = true; renderEdits() }
        addAction("Vivid") { grayscale = false; saturationValue = 155; contrastValue = 118; renderEdits() }
        addAction("Matte") { grayscale = false; saturationValue = 75; contrastValue = 88; brightnessValue = 8; renderEdits() }
        addAction("Reset Adjustments") { brightnessValue = 0; contrastValue = 100; saturationValue = 100; warmthValue = 0; grayscale = false; overlayText = ""; renderEdits(); showPhotoEditor() }
        addText("TRANSFORM & TEXT", 12f, gold, true, 0, 6)
        addAction("Rotate 90°") { rotatePhoto() }
        addAction("Crop to Square") { cropSquare() }
        addAction("Flip Horizontal") { flipPhoto() }
        addAction("Add Text Overlay") { askOverlayText() }
        addAction("Sticker: Star") { overlaySticker = "★"; renderEdits() }
        addAction("Sticker: Heart") { overlaySticker = "♥"; renderEdits() }
        addAction("Sticker: Sparkle") { overlaySticker = "✦"; renderEdits() }
        addAction("Toggle Gold Frame") { frameEnabled = !frameEnabled; renderEdits() }
        addAction("Clear Text / Sticker") { overlayText = ""; overlaySticker = ""; frameEnabled = false; renderEdits() }
        addAction("Text Colour: White") { overlayColor = Color.WHITE; renderEdits() }
        addAction("Text Colour: Gold") { overlayColor = gold; renderEdits() }
        addAction("Text Colour: Black") { overlayColor = Color.BLACK; renderEdits() }
        addAction("Undo") { undoEdit() }
        addAction("Redo") { redoEdit() }
        addAction("Save to My Projects") { saveCurrentProject("Photo") }
        addAction("SAVE PHOTO") { savePhoto() }
        addAction("Back to Home") { showHome() }
        renderEdits()
    }

    private fun addEditorSlider(label: String, min: Int, max: Int, initial: Int, changed: (Int) -> Unit) {
        val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val name = TextView(this).apply { text = label; textSize = 13f; setTextColor(soft) }
        val value = TextView(this).apply { text = initial.toString(); textSize = 12f; setTextColor(gold); gravity = Gravity.END }
        line.addView(name, LinearLayout.LayoutParams(0, dp(26), 1f)); line.addView(value, LinearLayout.LayoutParams(dp(44), dp(26)))
        root.addView(line)
        val seek = SeekBar(this)
        seek.max = max - min
        seek.progress = (initial - min).coerceIn(0, max - min)
        seek.progressTintList = android.content.res.ColorStateList.valueOf(gold)
        seek.thumbTintList = android.content.res.ColorStateList.valueOf(gold)
        root.addView(seek, LinearLayout.LayoutParams(-1, dp(38)))
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { val v = p + min; value.text = v.toString(); if (fromUser && originalBitmap != null) changed(v) }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
    }

    private fun flipPhoto() {
        val source = originalBitmap ?: return noPhoto()
        rememberEdit()
        val matrix = android.graphics.Matrix().apply { preScale(-1f, 1f) }
        originalBitmap = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        renderEdits()
    }

    private fun showGraphicDesign(screenTitle: String = "Graphic Design") {
        baseScreen(screenTitle)
        addText("Create a square social post or promotional poster. Works offline.", 13f, Color.LTGRAY, false, 0, 12)
        preview = ImageView(this).apply {
            setBackgroundColor(panel)
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
            contentDescription = "Graphic design preview"
        }
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(320)).apply { bottomMargin = dp(12) })
        addText(if (screenTitle == "Logo Maker") "Logo symbol" else if (screenTitle == "Thumbnail Maker") "Thumbnail canvas (16:9)" else "Canvas format", 15f, soft, true, 0, 5)
        if (screenTitle == "Logo Maker") {
            listOf("✦", "◆", "★", "●", "✿", "⚡", "➤", "♛").forEach { mark -> addAction("Use $mark") { graphicMark = mark; renderGraphic() } }
            addAction("Transparent Background") { graphicTransparent = true; renderGraphic() }
            addAction("Dark Gold Background") { graphicTransparent = false; graphicBackground = Color.rgb(23, 23, 23); renderGraphic() }
        }
        if (screenTitle == "Thumbnail Maker") {
            listOf("Gaming Style" to Color.rgb(55, 15, 75), "Education Style" to Color.rgb(15, 45, 85), "Business Style" to Color.rgb(25, 25, 25), "News Style" to Color.rgb(100, 20, 20)).forEach { style -> addAction(style.first) { graphicBackground = style.second; renderGraphic() } }
            addAction("Add Attention Mark") { graphicMark = "⚡"; renderGraphic() }
        }
        listOf("Square Post", "Story / Reel", "Landscape Banner").forEach { format ->
            addAction(format) {
                graphicFormat = format
                renderGraphic()
            }
        }
        addText("Background colour", 15f, soft, true, 0, 5)
        listOf(
            "Dark Navy" to Color.rgb(25, 35, 65),
            "Black" to Color.rgb(20, 20, 20),
            "Gold" to Color.rgb(145, 105, 20),
            "Purple" to Color.rgb(75, 40, 105),
            "Teal" to Color.rgb(20, 95, 95)
        ).forEach { pair ->
            addAction(pair.first) { graphicBackground = pair.second; renderGraphic() }
        }
        addAction("Add / Change Background Photo") { choosePhoto() }
        addAction("Remove Background Photo") {
            originalBitmap = null
            renderGraphic()
        }
        addText("Main heading", 14f, soft, true, 0, 4)
        val titleInput = EditText(this).apply {
            setText(graphicTitle)
            hint = "Enter heading"
            setTextColor(soft)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(panel)
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        root.addView(titleInput, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(8) })
        addText("Subtitle / details", 14f, soft, true, 0, 4)
        val subtitleInput = EditText(this).apply {
            setText(graphicSubtitle)
            hint = "Enter supporting text"
            setTextColor(soft)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(panel)
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        root.addView(subtitleInput, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(10) })
        addAction("Update Design Preview") {
            graphicTitle = titleInput.text.toString()
            graphicSubtitle = subtitleInput.text.toString()
            renderGraphic()
        }
        addAction("Save Design to My Projects") { graphicTitle = titleInput.text.toString(); graphicSubtitle = subtitleInput.text.toString(); renderGraphic(); saveCurrentProject(screenTitle) }
        addAction("Save Design as PNG") {
            graphicTitle = titleInput.text.toString()
            graphicSubtitle = subtitleInput.text.toString()
            saveGraphic()
        }
        addAction("Back to Home") { isGraphicMode = false; showHome() }
        renderGraphic()
    }

    private fun screenTitleForGraphic(): String = graphicWorkspace

    private fun renderGraphic() {
        val width = when (graphicFormat) { "Story / Reel" -> 720; "Landscape Banner" -> 1280; else -> 1080 }
        val height = when (graphicFormat) { "Story / Reel" -> 1280; "Landscape Banner" -> 720; else -> 1080 }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        if (graphicTransparent) canvas.drawColor(Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR) else canvas.drawColor(graphicBackground)
        val photo = originalBitmap
        if (photo != null) {
            val scale = maxOf(width.toFloat() / photo.width, height.toFloat() / photo.height)
            val sw = photo.width * scale
            val sh = photo.height * scale
            val dst = android.graphics.RectF((width - sw) / 2f, (height - sh) / 2f, (width + sw) / 2f, (height + sh) / 2f)
            val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(photo, null, dst, photoPaint)
            canvas.drawRect(0f, height * 0.48f, width.toFloat(), height.toFloat(),
                Paint().apply { color = Color.argb(175, 0, 0, 0) })
        }
        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        canvas.drawRect(width * 0.08f, height * 0.12f, width * 0.92f, height * 0.125f, accent)
        val heading = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = width * 0.085f
            typeface = android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD)
            setShadowLayer(4f, 2f, 2f, Color.BLACK)
        }
        val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 225, 165)
            textSize = width * 0.038f
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        }
        val title = graphicTitle.ifBlank { "YOUR TITLE" }.take(32)
        if (graphicTransparent) {
            val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; textSize = width * 0.25f; textAlign = Paint.Align.CENTER }
            canvas.drawText(graphicMark, width / 2f, height * 0.43f, markPaint)
        } else if (graphicFormat == "Landscape Banner" && graphicMark.isNotBlank()) {
            val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; textSize = width * 0.12f; textAlign = Paint.Align.RIGHT }
            canvas.drawText(graphicMark, width * 0.91f, height * 0.28f, markPaint)
        }
        val subtitle = graphicSubtitle.ifBlank { "Add your message here" }.take(70)
        val titleX = width * 0.09f
        val titleY = height * if (photo != null) 0.72f else 0.55f
        if (screenTitleForGraphic() == "Logo Maker") {
            heading.textAlign = Paint.Align.CENTER
            canvas.drawText(title, width / 2f, height * 0.70f, heading)
            canvas.drawText(subtitle, width / 2f, height * 0.78f, sub)
        } else {
            canvas.drawText(title, titleX, titleY, heading)
            canvas.drawText(subtitle, titleX, titleY + height * 0.075f, sub)
        }
        canvas.drawText("WAHII DIGITAL STUDIO", titleX, height * 0.91f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = 210; textSize = width * 0.022f })
        editedBitmap = bitmap
        preview?.setImageBitmap(bitmap)
    }

    private fun saveGraphic() {
        val bitmap = editedBitmap ?: return
        try {
            val name = "WAHII_Design_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= 29) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/WAHII Digital Studio")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Could not create design file")
            contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                ?: throw IllegalStateException("Could not write design file")
            if (Build.VERSION.SDK_INT >= 29) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
            }
            Toast.makeText(this, "Design saved in Pictures/WAHII Digital Studio", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not save design: ${e.message}", Toast.LENGTH_LONG).show()
        }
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
        if (requestCode == 102 && resultCode == RESULT_OK && data?.data != null) {
            val uri = data.data!!
            videoPreview?.apply {
                selectedVideoUri = uri
                setVideoURI(uri)
                setOnPreparedListener { mediaPlayer ->
                    val duration = mediaPlayer.duration / 1000
                    if (trimEndInput?.text.isNullOrBlank()) trimEndInput?.setText(duration.toString())
                }
                setMediaController(MediaController(this@MainActivity).also { it.setAnchorView(this) })
                tag = uri
                Toast.makeText(this@MainActivity, "Video loaded. Use Play to preview.", Toast.LENGTH_SHORT).show()
            }
        }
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
        val source = originalBitmap ?: run { preview?.setImageDrawable(null); return }
        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val saturation = if (grayscale) 0f else saturationValue / 100f
        val matrix = ColorMatrix().apply { setSaturation(saturation) }
        val contrast = contrastValue / 100f
        val shift = 128f * (1f - contrast) + brightnessValue
        val tone = ColorMatrix(floatArrayOf(contrast,0f,0f,0f,shift + warmthValue, 0f,contrast,0f,0f,shift, 0f,0f,contrast,0f,shift - warmthValue, 0f,0f,0f,1f,0f))
        matrix.postConcat(tone)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { colorFilter = ColorMatrixColorFilter(matrix) }
        Canvas(output).drawBitmap(source, 0f, 0f, paint)
        if (overlayText.isNotBlank()) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = overlayColor; textSize = (output.width * 0.075f).coerceIn(28f, 100f); setShadowLayer(5f, 2f, 2f, Color.BLACK); typeface = android.graphics.Typeface.create("sans-serif-bold", android.graphics.Typeface.BOLD) }
            Canvas(output).drawText(overlayText, 24f, output.height - 36f, tp)
        }
        editedBitmap = output; preview?.setImageBitmap(output)
    }

    private fun rotatePhoto() {
        val source = originalBitmap ?: return noPhoto()
        rememberEdit()
        val matrix = android.graphics.Matrix().apply { postRotate(90f) }
        originalBitmap = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        renderEdits()
    }

    private fun cropSquare() {
        val source = originalBitmap ?: return noPhoto()
        rememberEdit()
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
            .setPositiveButton("Apply") { _, _ -> rememberEdit(); overlayText = field.text.toString(); renderEdits() }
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



    private fun projectFolder(): File {
        val folder = File(filesDir, "wahii_projects")
        if (!folder.exists()) folder.mkdirs()
        return folder
    }

    private fun saveCurrentProject(kind: String) {
        val bitmap = editedBitmap ?: return noPhoto()
        try {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(projectFolder(), "${kind.replace(" ", "_")}_$stamp.png")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            Toast.makeText(this, "Saved in My Projects on this phone.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Project could not be saved: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showMyProjects() {
        baseScreen("MY PROJECTS")
        addText("Projects are stored privately on this device. They remain available offline.", 13f, Color.LTGRAY, false, 0, 12)
        val files = projectFolder().listFiles()?.filter { it.isFile && it.extension.lowercase(Locale.US) == "png" }?.sortedByDescending { it.lastModified() } ?: emptyList()
        if (files.isEmpty()) {
            addText("No saved projects yet. Open Photo Editor or a Design workspace and tap Save to My Projects.", 14f, soft, false, 0, 14)
        } else {
            files.forEach { file ->
                addAction(file.nameWithoutExtension.replace('_', ' ')) { showProjectActions(file) }
            }
        }
        addAction("Back to Home") { showHome() }
    }

    private fun showProjectActions(file: File) {
        val actions = arrayOf("Open project", "Rename project", "Delete project", "Cancel")
        AlertDialog.Builder(this).setTitle(file.nameWithoutExtension.replace('_', ' '))
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> openProject(file)
                    1 -> renameProject(file)
                    2 -> AlertDialog.Builder(this).setTitle("Delete this project?")
                        .setMessage("This cannot be undone.")
                        .setPositiveButton("Delete") { _, _ ->
                            file.delete()
                            showMyProjects()
                        }.setNegativeButton("Cancel", null).show()
                }
            }.show()
    }

    private fun openProject(file: File) {
        try {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: throw IllegalStateException("Image could not be opened")
            originalBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
            overlayText = ""
            brightnessValue = 0
            contrastValue = 100
            saturationValue = 100
            warmthValue = 0
            grayscale = false
            undoStack.clear()
            redoStack.clear()
            showPhotoEditor()
            Toast.makeText(this, "Project opened.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open project: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun renameProject(file: File) {
        val field = EditText(this).apply { setText(file.nameWithoutExtension); setSingleLine(true) }
        AlertDialog.Builder(this).setTitle("Rename project").setView(field)
            .setPositiveButton("Save") { _, _ ->
                val safeName = field.text.toString().trim().replace(Regex("[^A-Za-z0-9 _-]"), "").replace(' ', '_').take(48)
                if (safeName.isNotBlank()) {
                    val target = File(file.parentFile, "$safeName.png")
                    if (target.exists()) Toast.makeText(this, "A project with that name already exists.", Toast.LENGTH_SHORT).show()
                    else {
                        file.renameTo(target)
                        showMyProjects()
                    }
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun rememberEdit() {
        val current = originalBitmap ?: return
        if (undoStack.size >= 12) undoStack.removeFirst()
        undoStack.addLast(current.copy(Bitmap.Config.ARGB_8888, true))
        redoStack.clear()
    }

    private fun undoEdit() {
        if (undoStack.isEmpty()) {
            Toast.makeText(this, "Nothing to undo yet.", Toast.LENGTH_SHORT).show()
            return
        }
        originalBitmap?.let { if (redoStack.size >= 12) redoStack.removeFirst(); redoStack.addLast(it.copy(Bitmap.Config.ARGB_8888, true)) }
        originalBitmap = undoStack.removeLast()
        renderEdits()
    }

    private fun redoEdit() {
        if (redoStack.isEmpty()) {
            Toast.makeText(this, "Nothing to redo yet.", Toast.LENGTH_SHORT).show()
            return
        }
        originalBitmap?.let { if (undoStack.size >= 12) undoStack.removeFirst(); undoStack.addLast(it.copy(Bitmap.Config.ARGB_8888, true)) }
        originalBitmap = redoStack.removeLast()
        renderEdits()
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
