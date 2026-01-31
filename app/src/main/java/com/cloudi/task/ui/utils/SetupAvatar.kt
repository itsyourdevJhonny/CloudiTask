package com.cloudi.task.ui.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.cloudi.task.R
import com.cloudi.task.data.viewmodel.UserViewModel
import com.cloudi.task.ui.theme.BlueSecondary
import java.io.IOException


@Composable
fun SetupAvatar(onUploadedUri: (Uri?) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var isShowDialog by remember { mutableStateOf(false) }
    var isUploaded by remember { mutableStateOf(false) }
    var isSelected by remember { mutableStateOf(false) }
    var fileUri by remember { mutableStateOf<Uri?>(null) }

    Box(
        modifier = modifier
            .size(46.dp)
            .background(Color.White, CircleShape)
            .border(
                width = 3.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF11C6DC), Color(0xFF0E6092))
                ),
                shape = CircleShape
            )
            .clickable { isShowDialog = true },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.edit),
            contentDescription = "Edit",
            modifier = Modifier.size(26.dp),
            tint = Color.Black
        )
    }

    if (isShowDialog) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 22.dp)
                    .background(Color.White),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = {
                        if (isSelected) isSelected = false
                        isShowDialog = false
                    },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Back Icon",
                        tint = Color.White
                    )
                }

                fileUri?.let { it1 ->
                    uriToBitmap(context, it1)?.asImageBitmap()?.let {
                        Image(
                            bitmap = it,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .size(200.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                if (isSelected && fileUri != null) {
                    TextButton(
                        onClick = {
                            isUploaded = true
                            isShowDialog = false
                        },
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .background(BlueSecondary, RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.upload_image),
                            contentDescription = "Upload",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(32.dp)
                        )

                        Text(
                            text = "Confirm",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                        )
                    }
                } else {
                    Text(
                        modifier = Modifier.padding(bottom = 4.dp),
                        text = "Choose image as your avatar",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.Gray
                        )
                    )
                }

                ImageGallery(
                    onSelectedImage = { uri, uploaded ->
                        fileUri = uri
                        isSelected = uploaded
                    }
                )
            }
        }
    }

    if (isUploaded) {
        onUploadedUri(fileUri)
    }
}

fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        BitmapFactory.decodeStream(inputStream).also {
            inputStream?.close()
        }
    } catch (e: IOException) {
        e.printStackTrace()
        null
    }
}