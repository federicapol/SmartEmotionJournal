package com.example.smartemotionjournal.utils

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileNotFoundException
import java.util.UUID

fun copyPhotoToFiles(ctx: Context, uri: Uri): Uri {
    val dir = File(ctx.filesDir, "photos").apply { mkdirs() }
    val file = File(dir, "${UUID.randomUUID()}.jpg")
    val input = ctx.contentResolver.openInputStream(uri) ?: throw FileNotFoundException()
    input.use { source -> file.outputStream().use { source.copyTo(it) } }
    return Uri.fromFile(file)
}
