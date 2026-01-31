package com.cloudi.task.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cloudi.task.R
import com.cloudi.task.data.model.UserEntity
import com.cloudi.task.data.viewmodel.UserViewModel
import com.cloudi.task.ui.theme.BlueSecondary
import com.cloudi.task.ui.theme.Typography

@Composable
fun SetupName(modifier: Modifier = Modifier) {
    val userViewModel = hiltViewModel<UserViewModel>()
    val user by userViewModel.getUser().collectAsState(initial = null)

    var isEditing by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .fillMaxWidth()
            .padding(48.dp)
            .height(380.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isEditing) {
            EditName(user, userViewModel, onEdit = { isEditing = it })
        } else {
            Name(user)

            Button(
                onClick = { isEditing = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BlueSecondary,
                    contentColor = Color.White
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.edit),
                    contentDescription = "Edit",
                    modifier = Modifier.size(28.dp)
                )

                Text(
                    text = "Edit",
                    modifier = Modifier.padding(start = 8.dp),
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun Name(user: UserEntity?) {
    Text(
        text = "Name",
        style = Typography.bodyLarge.copy(
            color = Color.Black,
            fontWeight = FontWeight.Black
        )
    )

    Box(
        modifier = Modifier.border(
            width = 2.dp,
            color = BlueSecondary,
            shape = CircleShape
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "User",
                modifier = Modifier.size(32.dp),
                tint = Color.Black
            )

            Text(
                text = user?.name ?: "User",
                style = Typography.titleLarge.copy(
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun EditName(user: UserEntity?, userViewModel: UserViewModel, onEdit: (Boolean) -> Unit) {
    var name by remember { mutableStateOf(user?.name) }

    Column {
        name?.let { it1 ->
            TextField(
                value = it1,
                onValueChange = { name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 3.dp,
                        color = BlueSecondary,
                        shape = CircleShape
                    ),
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    unfocusedTextColor = Color.Black,
                    focusedTextColor = Color.Black,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                )
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    userViewModel.updateUser(user!!.copy(name = name!!))
                    onEdit(false)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BlueSecondary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Save",
                    fontWeight = FontWeight.Black
                )
            }

            TextButton(
                onClick = { onEdit(false) }
            ) {
                Text(
                    text = "Cancel",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}