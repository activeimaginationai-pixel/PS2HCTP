package com.example.ps2hctp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.BufferedInputStream
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var details: TextView
    private lateinit var play: Button
    private var selectedUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.setBackgroundColor(Color.rgb(9, 11, 16))

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(36), dp(24), dp(24))
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val scroll = ScrollView(this)
        scroll.addView(page)

        val eyebrow = text("PS2 GAME LOADER", 12, Color.rgb(224, 184, 79), true)
        page.addView(eyebrow)
        page.addView(space(12))
        page.addView(text("WWE HCTP", 34, Color.WHITE, true))
        page.addView(text("HERE COMES THE PAIN", 15, Color.LTGRAY, true))
        page.addView(space(28))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            setBackgroundColor(Color.rgb(23, 27, 36))
        }
        panel.addView(text("GAME DISC", 12, Color.rgb(224, 184, 79), true))
        panel.addView(space(10))
        status = text("No ISO selected", 18, Color.WHITE, true)
        panel.addView(status)
        panel.addView(space(8))
        details = text("Choose your own PS2 .iso image to inspect its disc ID.", 13, Color.LTGRAY, false)
        panel.addView(details)
        page.addView(panel, LinearLayout.LayoutParams(-1, -2))
        page.addView(space(18))

        val choose = Button(this).apply {
            text = "SELECT PS2 ISO"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(intent, PICK_ISO)
            }
        }
        page.addView(choose, LinearLayout.LayoutParams(-1, dp(54)))
        page.addView(space(10))
        play = Button(this).apply {
            text = "PLAY GAME"
            isEnabled = false
            setOnClickListener {
                Toast.makeText(this@MainActivity, "PS2 emulation core is not included in this prototype yet.", Toast.LENGTH_LONG).show()
            }
        }
        page.addView(play, LinearLayout.LayoutParams(-1, dp(54)))
        page.addView(space(24))
        page.addView(text("STATUS: ISO INSPECTOR PROTOTYPE", 11, Color.rgb(150, 160, 177), true))
        page.addView(space(8))
        page.addView(text("This build can select and identify a PS2 disc image. Game playback requires a separately integrated, licensed PS2 emulator core and is not active yet.", 12, Color.rgb(150, 160, 177), false))
        setContentView(scroll)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICK_ISO || resultCode != Activity.RESULT_OK) return
        val uri = data?.data ?: return
        selectedUri = uri
        contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        status.text = "Reading disc image…"
        details.text = uri.lastPathSegment ?: uri.toString()
        Thread {
            val result = inspectIso(uri)
            runOnUiThread {
                status.text = result.title
                details.text = result.message
                play.isEnabled = false
            }
        }.start()
    }

    private data class DiscResult(val title: String, val message: String)

    private fun inspectIso(uri: Uri): DiscResult {
        return try {
            val input = contentResolver.openInputStream(uri) ?: return DiscResult("Cannot open ISO", "The selected file provider did not return a readable stream.")
            val bytes = BufferedInputStream(input).use { stream ->
                val out = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(1024 * 1024)
                var total = 0
                while (total < 32 * 1024 * 1024) {
                    val n = stream.read(buffer)
                    if (n <= 0) break
                    out.write(buffer, 0, n)
                    total += n
                }
                out.toByteArray()
            }
            val text = String(bytes, Charsets.ISO_8859_1).uppercase(Locale.ROOT)
            val boot = Regex("(?:SLUS|SCUS|SLES|SCES|SLPM|SCPM|SLPS)[_ -]?[0-9]{3}[._ -]?[0-9]{2}").find(text)?.value
            val serial = boot?.replace(Regex("[^A-Z0-9]"), "")
            if (serial == "SLUS20787" || serial == "SLUS20787".replace("-", "")) {
                DiscResult("WWE HERE COMES THE PAIN", "Disc ID: $serial\nThe expected US release ID was found.\nISO inspection complete. Playback core not yet integrated.")
            } else if (serial != null) {
                DiscResult("PS2 DISC DETECTED", "Disc ID: $serial\nThis is a PS2-style boot identifier, but it is not the expected WWE HCTP US ID (SLUS-20787).")
            } else {
                DiscResult("ISO SELECTED", "No PS2 boot identifier was found in the first 32 MB. The image may use another layout, be compressed, or not be a PS2 disc.")
            }
        } catch (e: Exception) {
            DiscResult("ISO READ FAILED", e.message ?: "Unknown file read error")
        }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    companion object { private const val PICK_ISO = 1001 }
}
