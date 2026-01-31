package com.cloudi.task.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cloudi.task.R
import com.cloudi.task.data.model.UserEntity
import com.cloudi.task.data.viewmodel.UserViewModel
import com.cloudi.task.ui.theme.BlueSecondary
import com.cloudi.task.ui.theme.BlueTertiary
import com.cloudi.task.ui.theme.OrangePrimary
import com.cloudi.task.ui.theme.RedPrimary
import com.cloudi.task.ui.theme.Typography
import com.cloudi.task.ui.utils.SetupAvatar
import com.cloudi.task.ui.utils.SetupName
import com.cloudi.task.ui.utils.uriToBitmap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val userViewModel = hiltViewModel<UserViewModel>()
    val user by userViewModel.getUser().collectAsState(initial = null)

    var uploadedUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(uploadedUri) {
        if (uploadedUri != null) {
            if (user != null) {
                userViewModel.updateUser(user!!.copy(avatarUri = uploadedUri))
            } else {
                userViewModel.insertUser(
                    UserEntity(
                        name = "User",
                        avatarUri = uploadedUri
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = "Background",
            modifier = Modifier
                .fillMaxWidth(),
            contentScale = ContentScale.Crop
        )

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = Color.Black,
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(38.dp)
                .offset(x = 16.dp, y = 58.dp)
                .clickable { onBack() }
        )

        Box(
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.TopCenter)
                .offset(y = 80.dp)
        ) {
            if (user != null) {
                uriToBitmap(context, user!!.avatarUri!!)?.asImageBitmap()?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Image",
                        modifier = Modifier
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {
                Image(
                    painter = painterResource(R.drawable.user),
                    contentDescription = "user",
                    modifier = Modifier.border(
                        width = 5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF2596be), Color(0xFF836ef9))
                        ),
                        shape = CircleShape
                    )
                )
            }

            SetupAvatar(onUploadedUri = { uploadedUri = it }, Modifier.align(Alignment.BottomEnd))
        }

        SetupName(Modifier.align(Alignment.BottomCenter))
    }
}
