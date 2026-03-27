package com.example.r34browser

import android.app.DownloadManager
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.bumptech.glide.Glide
import com.github.chrisbanes.photoview.PhotoView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class DetailActivity : AppCompatActivity() {
    private val TAG = "R34_DEBUG"
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_detail)

            val url = intent.getStringExtra("file_url") ?: ""
            val tagsString = intent.getStringExtra("tags") ?: ""

            // ВОТ ЭТИ СТРОЧКИ ПРАВЯТ ТВОЮ ОШИБКУ:
            val img = findViewById<PhotoView>(R.id.fullImage)
            val playerView = findViewById<PlayerView>(R.id.playerView)
            val chipGroup = findViewById<ChipGroup>(R.id.tagsChipGroup)
            val btn = findViewById<Button>(R.id.downloadBtn)

            // Рисуем таблетки-теги
            tagsString.split(" ").filter { it.isNotEmpty() }.forEach { tag ->
                val chip = Chip(this).apply {
                    text = tag
                    setTextColor(android.graphics.Color.WHITE)
                    setChipBackgroundColorResource(android.R.color.transparent)
                    chipStrokeWidth = 2f
                    setChipStrokeColorResource(android.R.color.darker_gray)
                }

                chip.setOnClickListener { view ->
                    val popup = PopupMenu(this, view)
                    popup.menu.add("Copy Tag")
                    popup.setOnMenuItemClickListener {
                        val cb = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        cb.setPrimaryClip(android.content.ClipData.newPlainText("tag", tag))
                        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show()
                        true
                    }
                    popup.show()
                }
                chipGroup.addView(chip)
            }

            // Проверка на видео
            if (url.endsWith(".mp4") || url.endsWith(".webm")) {
                img.visibility = View.GONE
                playerView.visibility = View.VISIBLE
                setupPlayer(url, playerView)
            } else {
                img.visibility = View.VISIBLE
                playerView.visibility = View.GONE
                Glide.with(this).load(url).into(img)
            }

            btn.setOnClickListener { downloadFile(url) }

        } catch (e: Exception) {
            Log.e(TAG, "CRASH in DetailActivity: ${e.message}")
        }
    }

    private fun setupPlayer(url: String, pView: PlayerView) {
        player = ExoPlayer.Builder(this).build().also {
            pView.player = it
            it.setMediaItem(MediaItem.fromUri(url.toUri()))
            it.prepare()
            it.playWhenReady = true
        }
    }

    private fun downloadFile(url: String) {
        val ext = if (url.contains(".mp4")) "mp4" else "png"
        val request = DownloadManager.Request(url.toUri())
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "R34_${System.currentTimeMillis()}.$ext")
        (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        Toast.makeText(this, "Starting download...", Toast.LENGTH_SHORT).show()
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }
}