package com.example.notesapp.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.notesapp.database.MultimediaEntity
import com.example.notesapp.database.MultimediaType

@Composable
fun MultimediaItem(
    multimedia: MultimediaEntity,
    modifier: Modifier = Modifier,
    onDeleteClick: () -> Unit
) {
    val context = LocalContext.current
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        Column(
            modifier = Modifier.clickable {
                try {
                    val uri = Uri.parse(multimedia.uri)
                    val contentUri = if (uri.scheme == "file") {
                        androidx.core.content.FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            java.io.File(uri.path!!)
                        )
                    } else {
                        uri
                    }

                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(contentUri, when (multimedia.type) {
                            MultimediaType.VIDEO -> "video/*"
                            MultimediaType.AUDIO -> "audio/*"
                            MultimediaType.IMAGE -> "image/*"
                            else -> "*/*"
                        })
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (multimedia.type) {
                MultimediaType.IMAGE -> {
                    Image(
                        painter = rememberAsyncImagePainter(multimedia.uri),
                        contentDescription = multimedia.description,
                        modifier = Modifier.size(100.dp)
                    )
                }

                MultimediaType.VIDEO -> {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Video",
                        modifier = Modifier.size(100.dp)
                    )
                }

                MultimediaType.AUDIO -> {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Audio",
                        modifier = Modifier.size(100.dp)
                    )
                }

                MultimediaType.FILE -> {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "File",
                        modifier = Modifier.size(100.dp)
                    )
                }
            }
            Text(text = multimedia.description)
        }
        
        // Delete Button
        androidx.compose.material3.IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Close,
                contentDescription = "Delete Multimedia",
                tint = androidx.compose.ui.graphics.Color.Red
            )
        }
    }
}


