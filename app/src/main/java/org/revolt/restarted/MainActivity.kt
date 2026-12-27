package org.revolt.restarted

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val background = Color.rgb(13, 17, 24)
    private val surface = Color.rgb(24, 31, 42)
    private val accent = Color.rgb(255, 115, 48)
    private val muted = Color.rgb(163, 174, 190)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility = 0

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(28))
            setBackgroundColor(background)
        }

        page.addView(label("RE-VOLT / ANDROID", 12, accent, true))
        page.addView(space(18))
        page.addView(label("RE-VOLT\nRESTARTED", 34, Color.WHITE, true))
        page.addView(space(12))
        page.addView(label(
            "A new home for the original racing feel.",
            16,
            muted,
            false
        ))
        page.addView(space(28))

        val status = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(surface)
        }
        status.addView(label("ENGINE STATUS", 11, accent, true))
        status.addView(space(8))
        status.addView(label("RVGL runtime not integrated yet", 18, Color.WHITE, true))
        status.addView(space(8))
        status.addView(label(
            "The Android shell is in place. A matching RVGL native runtime and SDL bridge are required before the game can launch.",
            14,
            muted,
            false
        ))
        page.addView(status, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        page.addView(space(18))
        page.addView(label("WHAT'S NEXT", 11, accent, true))
        page.addView(space(10))
        page.addView(label("01   Integrate the compatible RVGL Android runtime", 15, Color.WHITE, false))
        page.addView(space(10))
        page.addView(label("02   Select and validate your own game data", 15, Color.WHITE, false))
        page.addView(space(10))
        page.addView(label("03   Tune visuals and performance on real devices", 15, Color.WHITE, false))
        page.addView(LinearLayout.LayoutParams(0, dp(1), 1f))
        page.addView(space(24))
        page.addView(label(
            "No game data is bundled. Original handling comes first. Visual upgrades come after profiling.",
            12,
            muted,
            false
        ))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(page)
        }
        setContentView(scroll)
    }

    private fun label(text: String, sizeSp: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = sizeSp.toFloat()
            setTextColor(color)
            typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD)
                else Typeface.create("sans-serif", Typeface.NORMAL)
            letterSpacing = if (bold) 0.04f else 0f
            gravity = Gravity.START
            setLineSpacing(dp(3).toFloat(), 1f)
        }

    private fun space(heightDp: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(heightDp))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
