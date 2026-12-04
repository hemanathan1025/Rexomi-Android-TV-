
package com.rexomi.tv.presentation.createprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text

private val BackgroundColor = Color(0xFF101210)
private val CardColor = Color(0xFF202520)
private val GreenColor = Color(0xFF9DBB9A)
private val WhiteColor = Color(0xFFFFFFFF)
private val GreyColor = Color(0xFF9A9F98)

@Composable
fun CreateProfileScreen(
    onSave: (String) -> Unit,
    onCancel: () -> Unit
) {

    var profileName by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableIntStateOf(0) }
    var saveFocused by remember { mutableStateOf(false) }
    var cancelFocused by remember { mutableStateOf(false) }

    val avatars = listOf(
        "👨", "👩", "🧑", "👦", "👧", "🧔"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(horizontal = 70.dp, vertical = 35.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Create Profile",
            color = WhiteColor,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Create your personal watching experience",
            color = GreyColor,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "Choose your avatar",
            color = WhiteColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            avatars.forEachIndexed { index, avatar ->

                val selected = selectedAvatar == index

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(CardColor)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) GreenColor else Color.DarkGray,
                            shape = CircleShape
                        )
                        .clickable {
                            selectedAvatar = index
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = avatar,
                        fontSize = 34.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "Profile Name",
            color = WhiteColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        BasicTextField(
            value = profileName,
            onValueChange = { profileName = it },
            singleLine = true,
            textStyle = TextStyle(
                color = WhiteColor,
                fontSize = 18.sp
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .width(340.dp)
                        .height(55.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardColor)
                        .border(
                            1.dp,
                            GreenColor,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (profileName.isEmpty()) {
                        Text(
                            text = "Enter profile name",
                            color = GreyColor,
                            fontSize = 16.sp
                        )
                    }

                    innerTextField()
                }
            }
        )

        Spacer(modifier = Modifier.height(35.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            ProfileActionButton(
                text = "Cancel",
                focused = cancelFocused,
                onFocusChanged = { cancelFocused = it },
                onClick = {
                    onCancel()
                }
            )

            ProfileActionButton(
                text = "Save Profile",
                focused = saveFocused,
                onFocusChanged = { saveFocused = it },
                onClick = {
                    if (profileName.isNotBlank()) {
                        onSave(profileName.trim())
                    }
                }
            )
        }
    }
}

@Composable
private fun ProfileActionButton(
    text: String,
    focused: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .width(160.dp)
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (focused) GreenColor else CardColor
            )
            .border(
                2.dp,
                if (focused) GreenColor else Color.DarkGray,
                RoundedCornerShape(10.dp)
            )
            .onFocusChanged {
                onFocusChanged(it.isFocused)
            }
            .clickable {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (focused) BackgroundColor else WhiteColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
