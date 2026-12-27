package com.example.smartemotionjournal.utils

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
fun rememberCameraLauncher(onPictureTaken: (Uri) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    var pictureUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { pictureTaken ->
        if (pictureTaken) pictureUri?.let(onPictureTaken)
    }

    return {
        val file = File.createTempFile("photo_", ".jpg", ctx.cacheDir)
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.provider", file)
        pictureUri = uri
        launcher.launch(uri)
    }
}
