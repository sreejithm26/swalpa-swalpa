package com.sarvam.prototype.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.*
import com.sarvam.prototype.R
import kotlin.math.roundToInt

enum class TrailSprite { BIRD, HIKER, STAR, CHEST, CUP, RUPEE }

private val palette = mapOf(
    '#' to Color(0xFF251A39), 'o' to Color(0xFF533461), 'w' to Color.White,
    'v' to Color(0xFF8455EA), 'V' to Color(0xFF5034AC), 'b' to Color(0xFFC1C4FF),
    'L' to Color(0xFFEEFF9A), 'l' to Color(0xFFB5ED49), 'g' to Color(0xFF74CE43),
    's' to Color(0xFF2EAC67), 'S' to Color(0xFF167664), 'p' to Color(0xFFFF9296),
    'R' to Color(0xFFDE4353), 'r' to Color(0xFFFF7151), 'Y' to Color(0xFFFFF7BC),
    'y' to Color(0xFFFFDA48), 'a' to Color(0xFFFF9D26), 'A' to Color(0xFFC45A24),
    'B' to Color(0xFF853044)
)

// Native pixel rows. All of the companion's poses share one silhouette.
private val parakeet = listOf(
    ".............#####..............",
    "...........##bbbbb##............",
    ".........##bvvvvvvvb##..........",
    "........#bvV#######vvv#.........",
    ".......#bv##LLLllll##Vv#........",
    "......#bv#LLLllllllll#Vv#.......",
    "......#v#LLllllllggggg#V#.......",
    ".....#V#Llllllllgggggg#V#.......",
    ".....##Lllllllllgggggg#V#.......",
    ".....#Llllllllllggg#####V#......",
    "....#Lllll###llggg#bbbbb#V#.....",
    "....#lllll#w#llgg#bvvvvvb#......",
    "...###llll###lllg#vV###vv#......",
    "..#Yrr##llllllppp#v#bvb#v#......",
    ".#YrrrR#lllllpppp#v#vvV#v#......",
    ".#rrRR#Lllllllllg#Vv###vV#......",
    ".#R###YLLLLLllgggg#VvvvV#.......",
    "..#.#r#LLLLllllgggs#####........",
    ".....#LLLLlllllgsssssgg#........",
    ".....#LLLlllllgs###sssg#........",
    "....#LLLlllllg#lllg###sg#.......",
    "....#LLllllllg#ggggggg###.......",
    "....#Llllllllg#sggggssgg#...###.",
    "....#lllllllggg#sssSsssgg###sg#.",
    ".....#lllllggggs##SSSSssggggs#..",
    ".....#llggggggssss########ss#...",
    "......##gggsssssSSSS##ssSSS##...",
    "........############..######....",
    "........#aa#..#aa#..............",
    ".......#yya#.#yya#..............",
    ".......#####.#####.............."
)

private val treasure = listOf(
    "...........Y............",
    ".....w....YyY.......Y...",
    "....wYw....Y.......YyY..",
    ".....w..............Y...",
    "......############......",
    "....##yyrrrrrrrryy##....",
    "...#YyaarrAAAAAAaayY#...",
    "..#Yy#ArrrrrrrrrrA#yy#..",
    "..#yy#ArrBBBBBBBBB#ya#..",
    "..#ya#ABBBBBBBBBBB#aa#..",
    "..####################..",
    "..#Yyyyyyy####yyyyyya#..",
    "..#aaaaaa#Yyyy#aaaaaA#..",
    "..#######yY##ya#######..",
    "..#yy#Arr#y##a#rrA#ya#..",
    "..#ya#Arr#aaaa#rrA#ya#..",
    "..#ya#AAA######AAA#ya#..",
    "..#ya#rrrrrrrrrrrr#ya#..",
    "..#aa#AAAAAAAAAAAA#aa#..",
    "..#AA#BBBBBBBBBBBB#AA#..",
    "..####################..",
    "...####..........####..."
)

private val trophy = listOf(
    "....################....",
    "....#YYYYYYYYYYYYyy#....",
    ".####yyyyyyyyyyyyya####.",
    "#yyya#Yyyyyyyyyyya#ayyY#",
    "#y##a#Yyyyyyyyyyya#a##y#",
    "#y#..#YyyyyYyyyyya#..#y#",
    "#a#..#YyyyYYYyyyya#..#a#",
    ".#y#.#YyYYYYYYYyya#.#y#.",
    ".#ay##yyYYYYYYYyaa##ya#.",
    "..#ay#yyyYYYYYyyaa#ya#..",
    "...#aa#yyYYyYYyaa#aa#...",
    "....###ayyyyyyaaa###....",
    ".......#ayyyyaaa#.......",
    "........##aaaa##........",
    "..........#yy#..........",
    "..........#Ya#..........",
    ".........#yyaA#.........",
    "........########........",
    "......##oooooooo##......",
    "......#oo#YYYY#oo#......",
    "......#oo#yyyy#oo#......",
    ".....##############.....",
    ".....#VVVVVVVVVVVV#.....",
    ".....##############....."
)
private val rupee = listOf(
    ".......########.......",
    ".....##YYYYYYYY##.....",
    "....#YYyyyyyyyyyy#....",
    "...#YYyaaaaaaaayyy#...",
    "..#YYyaYYYYYYYYayyy#..",
    ".#YYyaYyyyyyyyyyayya#.",
    ".#YyaYy########yyaya#.",
    "#YyaYyyyyy##yyyyyyaya#",
    "#YyaYyy########yyyaya#",
    "#YyaYyyyyy##yyyyyyaya#",
    "#YyaYyyyy##yyyyyyyaya#",
    "#YyaYyy###yyyyyyyyaya#",
    "#YyaYyyy##yyyyyyyyaya#",
    "#yyaYyyyy##yyyyyyyaya#",
    "#yyaYyyyyy##yyyyyyaya#",
    ".#yyaYyyyyy##yyyyaya#.",
    ".#yyaaYyyyyyyyyyaaAa#.",
    "..#yyaaYYYYYYYYaaAa#..",
    "...#yyaaaaaaaaaaAa#...",
    "....#yaaaaaaaaaAa#....",
    ".....##aaaaaaaa##.....",
    ".......########......."
)

@Composable
fun Sprite(sprite: TrailSprite, side: Dp, modifier: Modifier = Modifier, bounce: Boolean = false) {
    val atlas = if (sprite == TrailSprite.HIKER || sprite == TrailSprite.STAR)
        ImageBitmap.imageResource(R.drawable.trail_sprites) else null
    val motion = if (bounce) rememberInfiniteTransition(label = "Companion").animateFloat(
        0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "Bob"
    ) else null
    Canvas(modifier.size(side)) {
        val dx = (size.width / 32f).roundToInt().coerceAtLeast(1)
        val dy = ((motion?.value ?: 0f) * 1.5f).roundToInt() * dx
        if (atlas != null) {
            val star = sprite == TrailSprite.STAR
            drawImage(atlas, if (star) IntOffset(144, 4) else IntOffset(0, 40),
                if (star) IntSize(16, 16) else IntSize(32, 36),
                IntOffset(0, -dy), IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.None)
        } else {
            val rows = when (sprite) {
                TrailSprite.CHEST -> treasure
                TrailSprite.CUP -> trophy
                TrailSprite.RUPEE -> rupee
                else -> parakeet
            }
            val scale = size.minDimension / rows[0].length
            rows.forEachIndexed { y, row ->
                val top = (y * scale).roundToInt() - dy
                var x = 0
                while (x < row.length) {
                    val ch = row[x]
                    val from = x++
                    while (x < row.length && row[x] == ch) x++
                    val color = palette[ch] ?: continue
                    val left = (from * scale).roundToInt()
                    drawRect(color, Offset(left.toFloat(), top.toFloat()),
                        Size((x * scale).roundToInt() - left.toFloat(), ((y+1)*scale).roundToInt() - dy - top.toFloat()))
                }
            }
        }
    }
}

private fun DrawScope.block(color: Color, x: Int, y: Int, w: Int, h: Int) =
    drawRect(color, Offset(x.toFloat(), y.toFloat()), Size(w.toFloat(), h.toFloat()))

private fun DrawScope.spark(x: Int, y: Int, tint: Color) {
    block(tint, x, y - 2, 1, 5)
    block(tint, x - 2, y, 5, 1)
}

/** A strip of Bengaluru at the foot of the panel. Anchored to the bottom as titles wrap. */
@Composable
fun CityStrip(modifier: Modifier = Modifier, night: Boolean = false) {
    Canvas(modifier) {
        val unit = 2.dp.toPx().roundToInt().coerceAtLeast(1).toFloat()
        val w = (size.width / unit).toInt() + 1
        val h = (size.height / unit).toInt()
        val lights = if (night) Mango else Color.White
        val wall = if (night) Color(0xFF3D2E88) else Color(0xFF6656A6).copy(.24f)
        val trim = if (night) Color(0xFF201E53) else Color(0xFF484377)
        withTransform({ translate(0f, size.height - 31 * unit); scale(unit, unit, Offset.Zero) }) {
            if (!night) {
                for ((x,y) in listOf(w-67 to 6, w-16 to 2, w-54 to 10)) {
                    block(Color.White.copy(.76f), x, y, 13, 2)
                    block(Color.White.copy(.76f), x+3, y-2, 7, 2)
                }
            }
            for (i in 0..w/9) {
                val top = 17 - (i * 7 % 9)
                val x = i * 9
                block(wall, x, top, 8, 21)
                block(wall, x+2, top-1, 4, 1)
                for (j in 0..1) block(lights.copy(.55f), x+1+j*4, top+2, 2, 1)
            }
            // Purple Line on an elevated track
            for (i in 0..w/25) block(trim, 11+i*25, 23, 4, 8)
            block(trim, 0, 21, w, 3)
            block(Color(0xFF9389BD), 0, 22, w, 1)
            for (i in 0..3) {
                val x = w / 4 - 54 + 29 * i
                block(trim, x, 14, 28, 7)
                block(Color(0xFFECEBFF), x+1, 15, 26, 5)
                block(Color(0xFF9934B4), x+1, 19, 26, 1)
                for (j in 0..4) block(trim, x+2+j*5, 16, 4, 2)
                if (i == 3) {
                    block(trim, x+28, 16, 2, 5)
                    block(Mango, x+28, 19, 1, 1)
                }
            }
            val leaves = if (night) Color(0xFF7445BD) else Color(0xFF48B77E)
            val tips = if (night) Color(0xFFC594FF) else Color(0xFFB1E86B)
            for (x in -5..w step 9) {
                val top = if (x < 14 || x > w-18) 14 + (x+5)*3%6 else 24 + (x+5)*7%5
                block(trim, x, top+2, 13, 18)
                block(leaves, x+1, top+1, 10, 8)
                block(tips, x+3, top, 6, 2)
                block(tips, x+2, top+2, 2, 2)
                block(trim, x+5, top+6, 5, 2)
            }
            spark(w-54, 36-h, lights)
            spark(w-9, 42-h, lights)
            spark(w-58, 1, lights)
        }
    }
}


/** The opening view in a roleplay uses the same streets as the lesson trail. */
@Composable
fun StreetScene(topic: String) {
    val terrain = ImageBitmap.imageResource(R.drawable.bengaluru_trail)
    val y = terrain.height - when (topic) {
        "Auto", "Cab" -> 410
        "Travelling" -> 1375
        "Bus" -> 1151
        "Buying" -> 869
        "Delivery" -> 1578
        else -> 2040
    }
    Canvas(Modifier.fillMaxWidth().height(112.dp).trailCard()) {
        val height = (terrain.width * size.height / size.width).roundToInt().coerceIn(1, terrain.height - y)
        drawImage(terrain, IntOffset(0, y), IntSize(terrain.width, height), IntOffset.Zero,
            IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.None)
    }
}
