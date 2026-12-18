package com.wahii.digitalstudio

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = Color.rgb(23, 23, 23)
    private val panel = Color.rgb(35, 35, 35)
    private val gold = Color.rgb(212, 175, 55)
    private val soft = Color.rgb(238, 235, 226)
    private lateinit var root: LinearLayout
    private val sections = listOf(
        "Photo Editor" to "Photo editing workspace: crop, rotate, adjustments, filters, text and stickers.",
        "3D Photo Studio" to "Create 2.5D parallax-style motion from a photo. Automatic true 3D conversion is not included in this first build.",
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
            setPadding(dp(20), dp(22), dp(20), dp(28))
            setBackgroundColor(bg)
        }
        scroll.addView(root)
        setContentView(scroll)
        addText(title, 27f, gold, true, 0, 8)
    }

    private fun showHome() {
        baseScreen("WAHII")
        addText("DIGITAL STUDIO", 13f, soft, true, 0, 4)
        addText("Your creative workspace", 14f, Color.LTGRAY, false, 0, 20)
        addText("Choose a studio", 18f, soft, true, 0, 12)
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
            root.addView(button, LinearLayout.LayoutParams(-1, dp(58)).apply { bottomMargin = dp(9) })
        }
        addText("OFFLINE-FIRST • PROJECTS ON YOUR PHONE", 10f, Color.LTGRAY, true, 0, 10)
    }

    private fun openSection(name: String, description: String) {
        baseScreen(name)
        addText(description, 16f, soft, false, 0, 18)
        when (name) {
            "Photo Editor", "Thumbnail Maker", "Graphic Design", "Logo Maker", "3D Photo Studio" -> {
                addAction("Choose a photo") { choosePhoto() }
                addText("This first version sets up the app structure. Editing controls and export are being added in stages.", 13f, Color.LTGRAY, false, 0, 12)
            }
            "My Projects" -> addText("No saved projects yet. Local project saving is planned for the next development stage.", 14f, Color.LTGRAY, false, 0, 12)
            "3D Library" -> addText("Licensed, lightweight offline model packs will be added after the core editor.", 14f, Color.LTGRAY, false, 0, 12)
            else -> addText("The editing timeline and local MP4 export are planned for a later stage. This starter build does not claim those tools are ready yet.", 14f, Color.LTGRAY, false, 0, 12)
        }
        addAction("Back to Home") { showHome() }
    }

    private fun choosePhoto() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
        try {
            startActivityForResult(Intent.createChooser(intent, "Choose an image"), 101)
        } catch (_: Exception) {
            AlertDialog.Builder(this).setMessage("No image picker is available on this device.")
                .setPositiveButton("OK", null).show()
        }
    }

    @Deprecated("Legacy result callback kept for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == RESULT_OK && data?.data != null) {
            val uri: Uri = data.data!!
            AlertDialog.Builder(this)
                .setTitle("Image selected")
                .setMessage("Your image was selected. Full editing and export tools are coming in the next build.")
                .setPositiveButton("OK", null).show()
        }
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
        root.addView(button, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(12) })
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
