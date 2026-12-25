package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SwalpaBrandMark
import com.sarvam.prototype.ui.components.SwalpaFlowerIcon
import com.sarvam.prototype.ui.theme.SwalpaColors

@Composable
fun LaunchScreen(
    onSaySomethingClick: () -> Unit,
    onTeachMeClick: () -> Unit,
    onOpenApiLabClick: () -> Unit
) {
    Scaffold(containerColor = SwalpaColors.Background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SwalpaColors.Background)
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SwalpaBrandMark()
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenApiLabClick),
                    shape = RoundedCornerShape(16.dp),
                    color = SwalpaColors.Surface,
                    border = BorderStroke(1.dp, SwalpaColors.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = "API Lab",
                            tint = SwalpaColors.Violet,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "API Lab",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwalpaColors.Ink
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.65f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SwalpaColors.RoseLight
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SwalpaFlowerIcon(size = 18.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ನಮಸ್ಕಾರ",
                            color = SwalpaColors.Rose,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = buildAnnotatedString {
                        append("Kannada for life\n")
                        withStyle(
                            SpanStyle(
                                color = SwalpaColors.Violet,
                                fontStyle = FontStyle.Italic
                            )
                        ) {
                            append("in Bengaluru.")
                        }
                    },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 34.sp,
                        lineHeight = 42.sp
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Get help in the moment. Practise the\nsame conversation later.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = SwalpaColors.SecondaryInk,
                        lineHeight = 22.sp
                    )
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            PrimaryPillButton(
                text = "I need to say something",
                icon = Icons.Rounded.ChatBubbleOutline,
                onClick = onSaySomethingClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryPillButton(
                text = "Teach me Kannada",
                icon = Icons.Rounded.MenuBook,
                onClick = onTeachMeClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenApiLabClick),
                shape = RoundedCornerShape(16.dp),
                color = SwalpaColors.SurfaceMuted
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SwalpaColors.Violet,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Test Sarvam 105B, Saaras, Bulbul, Dictate & Agents",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SwalpaColors.Ink
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "No account needed",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp)
            )
        }
    }
}
