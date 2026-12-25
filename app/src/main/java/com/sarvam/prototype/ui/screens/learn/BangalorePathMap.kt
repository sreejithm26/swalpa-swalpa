package com.sarvam.prototype.ui.screens.learn

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import com.sarvam.prototype.data.bengaluruTrail
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Coordinates are native pixels in bengaluru_trail.png. Distances are measured up
 * from the south edge, so lesson 1 is always at the bottom of the scroll range.
 * trail_sprites.png contains the counters, hiker frames, and an 8 × 10 ASCII atlas.
 */
internal class BangalorePathMap(private val terrain: Bitmap, private val sprites: Bitmap) {
    val mapWidth = terrain.width
    fun counterWidth(completed: Int) = if (completed < 10) 56 else 63
    fun counterX(completed: Int) = mapWidth - counterWidth(completed) - 6
    private val stops = intArrayOf(
        64, 153, 62,     // Lalbagh
        129, 72, 148,    // VV Puram
        65, 136, 51,     // KR Market
        141, 68, 154,    // Majestic
        69, 146, 61,     // MG Road
        151, 76, 154,    // Church Street
        68, 157, 80,     // Ulsoor Lake
        150, 62, 142,    // Cubbon Park
        53, 147, 64,     // Palace
        154, 67, 108     // Vidhana Soudha
    )
    private val areas = bengaluruTrail.flatMap { area -> area.lessons.map { area.name } }
    private val paint = Paint().apply { isFilterBitmap = false }
    private val src = Rect()
    private val dst = Rect()
    private val ink = 0xFF282243.toInt()
    private val cream = 0xFFFFFAE5.toInt()
    private val violet = 0xFF6742D5.toInt()
    private val inkFilter = PorterDuffColorFilter(ink, PorterDuff.Mode.SRC_IN)

    private val glyphWidths = IntArray(96) { code ->
        val x = code % 24 * 8
        val y = 80 + code / 24 * 10
        (5 downTo 1).firstOrNull { w ->
            (0..7).any { row -> sprites.getPixel(x + w - 1, y + row) != 0 }
        } ?: 3
    }

    init {
        check(areas.size == stops.size)
    }

    fun area(index: Int) = areas[index]
    fun fromBottom(index: Int) = 110 + 100 * index

    private fun labelWidth(title: String) = maxOf(76, textWidth(title) + 16)

    fun hitBox(index: Int, active: Boolean, title: String): Rect {
        val x = stops[index]
        val y = -fromBottom(index)
        return Rect(x - 22, y - 22, x + 22, y + 22).apply {
            if (active) {
                top = y - 43
                if (x > mapWidth / 2) left -= labelWidth(title)
                else right += labelWidth(title)
            }
        }
    }

    fun draw(
        canvas: Canvas,
        viewport: TrailViewport,
        scroll: Int,
        position: Float,
        frame: Int,
        progress: TrailProgress
    ) = with(canvas) {
        val bottom = (viewport.height + scroll) / viewport.scale
        val visibleHeight = viewport.height / viewport.scale
        save()
        translate(viewport.left, 0f)
        scale(viewport.scale, viewport.scale)
        scenery(viewport.left, viewport.scale, bottom, visibleHeight)
        translate(0f, bottom)
        for (index in stops.indices) {
            val y = -fromBottom(index)
            if (bottom + y in -125f..(visibleHeight + 65f)) {
                stop(index, y, frame, progress.current, progress.done)
            }
        }
        hiker(position, frame, progress)
        translate(0f, -bottom)
        val viewed = ((scroll + viewport.focus) / viewport.scale - fromBottom(0)) / 100
        val top = (viewport.hudTop / viewport.scale).roundToInt()
        val playerY = bottom - fromBottom(progress.current)
        location(top, area(viewed.roundToInt().coerceIn(stops.indices)))
        counter(top, progress.completed, playerY, visibleHeight)
        restore()
    }

    private fun Canvas.scenery(left: Float, scale: Float, bottom: Float, visibleHeight: Float) {
        if (left > 0f) {
            // Continue the forest canopy into the margins on landscape displays.
            var margin = 0
            while (margin * scale < left) {
                var y = (bottom.roundToInt() % 44) - 44
                while (y < visibleHeight) {
                    src.set(0, terrain.height - 44, mapWidth, terrain.height)
                    dst.set(-margin - mapWidth, y, -margin, y + 44)
                    drawBitmap(terrain, src, dst, paint)
                    dst.offset(2 * (mapWidth + margin), 0)
                    drawBitmap(terrain, src, dst, paint)
                    y += 44
                }
                margin += mapWidth
            }
        }
        drawBitmap(terrain, 0f, bottom - terrain.height, paint)
    }

    private fun Canvas.stop(index: Int, y: Int, frame: Int, current: Int, done: List<Boolean>) {
        if (index < stops.lastIndex) {
            val x = roadX(index + .5f)
            if (done[index] && (done[index + 1] || index + 1 == current)) {
                for (step in 3..7) {
                    val dx = roadX(index + step / 10f)
                    val dy = y - step * 10
                    block(dx - 2, dy - 1, 5, 3, ink)
                    block(dx - 1, dy - 2, 3, 5, ink)
                    block(dx - 1, dy - 1, 3, 3, 0xFFFFCB38.toInt())
                }
            } else if (!hasCrossing(index)) {
                sprite(181, 5, 10, 7, x - 5, y - 54)
            }
        }
        val active = index == current
        val x = stops[index]
        val tile = when {
            active -> 80
            done[index] -> 40
            else -> 0
        }
        sprite(tile, 0, 40, 40, x - 20, y - 19)
        if (!active && !done[index]) {
            val number = (index + 1).toString()
            save()
            translate(x.toFloat(), y - 2f)
            scale(1.45f, 1.45f)
            label(-textWidth(number) / 2, -4, number)
            restore()
        }
        if (index % 3 == 0) {
            val drift = abs(frame - 12)
            val bx = if (x < 108) 130 + drift else 62 - drift
            sprite(208 + frame % 2 * 16, 3, 12, 9, bx, y - 40 + drift / 2)
        }
    }

    private fun Canvas.hiker(position: Float, frame: Int, progress: TrailProgress) {
        val current = progress.current
        val here = position == current.toFloat()
        val x = roadX(position)
        val y = -fromBottom(0) - (100 * position).roundToInt()
        val bounce = if (here) frame / 6 % 2 else frame % 2
        val delta = roadX(position + .04f) - roadX(position - .04f)
        val pose = when {
            here -> 0
            abs(delta) > 4 -> 4 + frame % 3
            else -> 1 + frame % 3
        }
        save()
        translate(x.toFloat(), y.toFloat())
        if (!here && delta < 0) scale(-1f, 1f)
        sprite(pose * 32, 40, 32, 36, -16, -32 - bounce)
        restore()
        if (here) {
            sprite(164, 4, 12, 12, x - 25, y - 22 - bounce * 3)
            sprite(164, 4, 12, 12, x + 10, y - 36 + bounce * 3)
            val finished = progress.completed == stops.size
            val caption = if (finished) "All done!" else progress.title
            val w = labelWidth(caption)
            val right = x <= mapWidth / 2
            val sx = if (right) x + 22 else x - w - 22
            val sy = y - 34
            panel(sx, sy, w, 42)
            val tip = if (right) sx else sx + w
            for (i in 0..5) {
                val dx = if (right) tip - i - 1 else tip + i
                block(dx, sy + 10 + i, 1, 12 - i * 2, ink)
                if (i < 4) block(if (right) dx + 2 else dx - 2, sy + 12 + i, 1, 8 - i * 2, cream)
            }
            label(sx + (w - textWidth(caption)) / 2, sy + 8, caption)
            block(sx + 4, sy + 21, w - 8, 16, violet)
            val action = when {
                finished -> "REPLAY"
                current == 0 -> "START"
                else -> "NEXT"
            }
            val ax = sx + (w - textWidth(action) - 10) / 2
            sprite(197, 5, 6, 9, ax, sy + 25)
            label(ax + 10, sy + 26, action, white = true)
        }
    }

    private fun Canvas.location(top: Int, place: String) {
        panel(6, top, 29 + textWidth(place), 26)
        sprite(124, 3, 15, 19, 11, top + 3)
        label(30, top + 9, place)
        panel(6, top + 30, 76, 21)
        repeat(3) { block(12, top + 36 + it * 3, 8, 2, ink) }
        label(23, top + 37, "Lessons")
    }

    private fun Canvas.counter(top: Int, completed: Int, playerY: Float, height: Float) {
        val count = "$completed/${stops.size}"
        val counterX = counterX(completed)
        panel(counterX, top, counterWidth(completed), 26)
        if (playerY in (top + 58f)..(height - 65f)) {
            sprite(143, 4, 17, 17, counterX + 5, top + 4)
        } else {
            save()
            translate(counterX + 14f, top + 12f)
            if (playerY > height - 65) scale(1f, -1f)
            sprite(179, 21, 15, 13, -7, -6)
            restore()
        }
        label(counterX + 24, top + 9, count)
    }

    private fun hasCrossing(index: Int) = index in 2..17 && index % 3 == 2

    // Follow the eased dirt trail, straightening over zebra crossings and the footbridge.
    private fun roadX(position: Float): Int {
        val index = position.toInt().coerceIn(0, stops.lastIndex - 1)
        val t = ((position - index - .08f) / .84f).coerceIn(0f, 1f)
        val progress = when {
            hasCrossing(index) || index == 20 -> when {
                t < .25f -> 2 * t
                t > .75f -> 2 * t - 1
                else -> .5f
            }
            else -> t * t * (3 - 2 * t)
        }
        return (stops[index] + (stops[index + 1] - stops[index]) * progress).roundToInt()
    }

    private fun Canvas.sprite(u: Int, v: Int, w: Int, h: Int, x: Int, y: Int) {
        src.set(u, v, u + w, v + h)
        dst.set(x, y, x + w, y + h)
        drawBitmap(sprites, src, dst, paint)
    }

    private fun Canvas.block(x: Int, y: Int, w: Int, h: Int, color: Int) {
        paint.color = color
        drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), paint)
    }

    private fun Canvas.panel(x: Int, y: Int, w: Int, h: Int) {
        block(x + 4, y, w - 8, h + 2, ink)
        block(x + 2, y + 2, w - 4, h - 2, ink)
        block(x, y + 4, w, h - 6, ink)
        block(x + 2, y + 5, w - 4, h - 9, 0xFFD69A74.toInt())
        block(x + 4, y + 4, w - 8, h - 6, 0xFFD69A74.toInt())
        block(x + 4, y + 2, w - 8, h - 7, cream)
        block(x + 2, y + 4, w - 4, h - 11, cream)
    }

    private fun textWidth(text: String) = text.sumOf { glyphWidths[it - ' '] + 2 } - 1

    private fun Canvas.label(x: Int, y: Int, text: String, white: Boolean = false) {
        if (!white) paint.colorFilter = inkFilter
        var dx = x
        for (letter in text) {
            val code = letter - ' '
            val w = glyphWidths[code]
            repeat(2) { sprite(code % 24 * 8, 80 + code / 24 * 10, w, 8, dx + it, y) }
            dx += w + 2
        }
        paint.colorFilter = null
    }
}
