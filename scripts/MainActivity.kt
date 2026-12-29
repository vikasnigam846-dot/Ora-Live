package com.oralive.ora_live

import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import java.io.File

class MainActivity : FlutterActivity() {
    private val channelName = "com.oralive.ora_live/music"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, channelName)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "querySongs" -> {
                        Thread {
                            val list = queryDeviceAudio()
                            runOnUiThread { result.success(list) }
                        }.start()
                    }
                    "prepareSongPath" -> {
                        val id = call.argument<String>("id") ?: ""
                        val uriStr = call.argument<String>("uri") ?: ""
                        val pathStr = call.argument<String>("path") ?: ""
                        Thread {
                            val resolved = resolveAudioPath(id, uriStr, pathStr)
                            runOnUiThread { result.success(resolved) }
                        }.start()
                    }
                    else -> result.notImplemented()
                }
            }
    }

    private fun queryDeviceAudio(): List<Map<String, Any?>> {
        val songs = mutableListOf<Map<String, Any?>>()
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA
        )
        val selection = "${MediaStore.Audio.Media.DURATION} > 3000"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"
        try {
            contentResolver.query(uri, projection, selection, null, sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol)?.trim().orEmpty().ifEmpty { "Unknown Track" }
                    val rawArtist = cursor.getString(artistCol)?.trim().orEmpty()
                    val artist = if (rawArtist.isEmpty() || rawArtist == "<unknown>") "Unknown Artist" else rawArtist
                    val durationMs = cursor.getLong(durCol)
                    val filePath = if (dataCol >= 0) cursor.getString(dataCol) else null
                    val contentUri = ContentUris.withAppendedId(uri, id).toString()
                    songs.add(
                        mapOf(
                            "id" to id.toString(),
                            "title" to title,
                            "artist" to artist,
                            "durationMs" to durationMs,
                            "uri" to contentUri,
                            "path" to filePath
                        )
                    )
                }
            }
        } catch (_: Exception) {
        }
        return songs
    }

    private fun resolveAudioPath(id: String, uriStr: String, directPath: String): String? {
        if (directPath.isNotEmpty()) {
            val f = File(directPath)
            if (f.exists() && f.canRead() && f.length() > 0L) {
                return f.absolutePath
            }
        }
        if (uriStr.isEmpty()) return null
        return try {
            val safeId = id.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifEmpty { "track" }
            val parsed = Uri.parse(uriStr)
            val mime = contentResolver.getType(parsed)
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.takeIf { it.isNotBlank() } ?: "mp3"
            val dir = File(cacheDir, "room_music").apply { mkdirs() }
            val outFile = File(dir, "$safeId.$ext")
            if (outFile.exists() && outFile.length() > 0L) {
                return outFile.absolutePath
            }
            contentResolver.openInputStream(parsed)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (outFile.exists() && outFile.length() > 0L) outFile.absolutePath else null
        } catch (_: Exception) {
            null
        }
    }
}
