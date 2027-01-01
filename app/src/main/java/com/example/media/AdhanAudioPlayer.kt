package com.example.media

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.annotation.RawRes

/**
 * Offline real Adhan MP3 audio player using bundled raw recordings of renowned muazzins.
 */
class AdhanAudioPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    fun playPreview(
        @RawRes rawResId: Int,
        onError: (String) -> Unit = {},
        onFinished: () -> Unit
    ) {
        stop()
        try {
            val player = MediaPlayer()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            val afd = context.resources.openRawResourceFd(rawResId)
            if (afd == null) {
                player.release()
                onError("تعذّر تشغيل ملف الأذان")
                onFinished()
                return
            }
            afd.use { descriptor ->
                player.setDataSource(
                    descriptor.fileDescriptor,
                    descriptor.startOffset,
                    descriptor.length
                )
            }
            player.setOnCompletionListener { completed ->
                if (mediaPlayer === completed) {
                    stop()
                    onFinished()
                }
            }
            player.setOnErrorListener { failed, _, _ ->
                if (mediaPlayer === failed) {
                    stop()
                    onError("حدث خطأ أثناء تشغيل صوت المؤذن")
                    onFinished()
                }
                true
            }
            player.setOnPreparedListener { prepared ->
                if (mediaPlayer === prepared) {
                    prepared.start()
                } else {
                    prepared.release()
                }
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (_: Exception) {
            stop()
            onError("تعذّر تشغيل صوت المؤذن")
            onFinished()
        }
    }

    fun stop() {
        val current = mediaPlayer
        mediaPlayer = null
        current?.let { player ->
            try {
                player.setOnPreparedListener(null)
                player.setOnCompletionListener(null)
                player.setOnErrorListener(null)
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
            }
            try {
                player.release()
            } catch (_: Exception) {
            }
        }
    }
}
