package com.estebanl.talktomeappmobile.data.file

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

actual class ImagePicker(private val context: Context) {
    actual suspend fun pickImage(): FileData? {
        return null
    }
}

@Composable
fun rememberImagePickerLauncher(
    onImageSelected: (FileData?) -> Unit
): () -> Unit {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val contentResolver: ContentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/*"
            val fileName = getFileName(contentResolver, uri)

            val data = try {
                contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            if (data != null) {
                val fileData = FileData(
                    fileName = fileName,
                    mimeType = mimeType,
                    data = data
                )
                onImageSelected(fileData)
            } else {
                onImageSelected(null)
            }
        } else {
            onImageSelected(null)
        }
    }

    return remember {
        { launcher.launch("image/*") }
    }
}

private fun getFileName(contentResolver: ContentResolver, uri: Uri): String {
    var name = "image.jpg"
    val cursor = contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0) {
                name = it.getString(nameIndex)
            }
        }
    }
    return name
}

