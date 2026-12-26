package com.sarvam.prototype.ui.screens.speak

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.components.*

@Composable
internal fun SnapShortcut(onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(20.dp))
        .background(Mint).clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PixelCamera(48.dp)
        Column(Modifier.weight(1f)) {
            Text("Snap & Speak", fontSize = 20.sp, fontWeight = FontWeight.Black, color = TrailInk)
            Text("Get Kannada phrases from a photo", fontSize = 13.sp, lineHeight = 17.sp, color = TrailInk)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = TrailInk)
    }
}

@Composable
internal fun PixelCamera(side: Dp) {
    Canvas(Modifier.size(side)) {
        val unit = size.minDimension / 32
        fun rect(x: Int, y: Int, w: Int, h: Int, color: Color = TrailInk) =
            drawRect(color, Offset(x*unit, y*unit), Size(w*unit, h*unit))
        fun spark(x: Int, y: Int, color: Color) {
            rect(x-2,y,5,1,color)
            rect(x,y-2,1,5,color)
        }
        val pink = Color(0xFFFF666C)
        rect(4,7,6,4)
        rect(5,8,4,2,Mango)
        rect(12,5,10,6)
        rect(11,7,12,4)
        rect(14,7,6,3,Lilac)
        rect(3,10,25,18)
        rect(1,12,29,14)
        rect(3,12,25,14,Color(0xFFCC3959))
        rect(3,12,25,11,pink)
        rect(3,12,25,5,Color(0xFFFFF5DD))
        rect(4,18,2,5,Color(0xFFFFAEA1))
        rect(23,13,4,2)
        rect(5,13,2,2,pink)
        rect(12,12,8,14)
        rect(10,13,12,12)
        rect(9,15,14,8)
        rect(12,14,8,10,Lilac)
        rect(11,16,10,6,Lilac)
        rect(13,15,6,8)
        rect(12,17,8,4)
        rect(14,17,4,4,Iris)
        rect(16,19,3,2,Sky)
        rect(13,16,3,3,Color.White)
        spark(27,5,Color.White)
        spark(4,4,Color.White)
        spark(29,27,Color(0xFFFFEE7B))
    }
}

