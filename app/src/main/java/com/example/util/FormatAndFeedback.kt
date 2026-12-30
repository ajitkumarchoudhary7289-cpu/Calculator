package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val currencyFormat = DecimalFormat("#,##0.00")
    private val compactFormat = DecimalFormat("#,##0.##")

    fun formatMoney(value: Double, symbol: String = "₹"): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        return "$symbol${currencyFormat.format(value)}"
    }

    fun formatPercent(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        return "${compactFormat.format(value)}%"
    }

    fun formatDecimal(value: Double, maxDecimals: Int = 6): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        val pattern = buildString {
            append("#,##0")
            if (maxDecimals > 0) {
                append(".")
                repeat(maxDecimals) { append("#") }
            }
        }
        return DecimalFormat(pattern).format(value)
    }

    fun formatTimestamp(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }
}

object FeedbackUtils {
    @Volatile
    private var cachedAudioManager: AudioManager? = null
    private val soundExecutor = java.util.concurrent.Executors.newSingleThreadExecutor()

    fun performTapFeedback(
        view: View,
        context: Context,
        hapticsEnabled: Boolean,
        soundEnabled: Boolean
    ) {
        if (hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (soundEnabled) {
            val manager = cachedAudioManager
                ?: (context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)
                    ?.also { cachedAudioManager = it }
            if (manager != null) {
                soundExecutor.execute {
                    manager.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.30f)
                }
            }
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    fun shareText(context: Context, title: String, content: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(
                Intent.EXTRA_TEXT,
                "$content\n\n— Calculated with CALCULATOR PRO MAX\nPOWERED BY AJIT TECHNOLOGIES"
            )
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, title)
        context.startActivity(shareIntent)
    }
}
