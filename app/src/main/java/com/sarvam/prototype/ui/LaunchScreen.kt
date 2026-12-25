package com.sarvam.prototype.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.components.AutoRickshawIllustration
import com.sarvam.prototype.ui.components.SwalpaLogo
import com.sarvam.prototype.ui.theme.SwalpaColors

@Composable
fun LaunchScreen(
    onSaySomethingClick: () -> Unit = {},
    onTeachMeClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = SwalpaColors.Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SwalpaColors.Background)
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            SwalpaLogo()

            Spacer(modifier = Modifier.height(24.dp))

            AutoRickshawIllustration()

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Kannada for your\nday in Bengaluru.",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    color = SwalpaColors.DarkGreen
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Get the words you need now or practise a conversation for later.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    color = SwalpaColors.MutedText
                )
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onSaySomethingClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SwalpaColors.PrimaryGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "I need to say something",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onTeachMeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, SwalpaColors.DarkGreen.copy(alpha = 0.25f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = SwalpaColors.DarkGreen
                )
            ) {
                Text(
                    text = "Teach me Kannada",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No account needed",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    color = SwalpaColors.MutedText
                )
            )
        }
    }
}
