package com.cloudi.task.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cloudi.task.R
import com.cloudi.task.ui.theme.ButtonPrimary
import com.cloudi.task.ui.utils.LoadingDialog
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigate: () -> Unit) {
    var isClicked by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.landing_page),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .padding(start = 20.dp, top = 250.dp)
                .align(Alignment.TopCenter)
        ) {
            Button(
                onClick = { isClicked = !isClicked },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .background(
                        color = if (isClicked) ButtonPrimary else Color.Transparent,
                        CircleShape
                    )
                    .border(
                        width = 1.dp,
                        color = ButtonPrimary,
                        shape = CircleShape
                    )
            ) {
                Text(
                    modifier = Modifier.padding(end = 8.dp),
                    text = "CONTINUE",
                    fontWeight = FontWeight.W900,
                    color = if (isClicked) Color.White else Color.Black
                )

                Icon(
                    painter = painterResource(R.drawable.button_continue),
                    contentDescription = "Continue",
                    modifier = Modifier.size(28.dp),
                    tint = if (isClicked) Color.White else Color.Black
                )
            }
        }
    }

    if (isClicked) {
        LoadingDialog()

        LaunchedEffect(Unit) {
//            delay(3000)
            onNavigate()
        }
    }
}