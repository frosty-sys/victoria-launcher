// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.ui.common

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import dev.victorialauncher.data.IconShape
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * How much larger an adaptive icon's layers are than the part of them that shows.
 *
 * An adaptive icon is drawn on a 108dp canvas of which the middle 72dp is guaranteed visible;
 * the rest is bleed for the system to mask into, and for parallax. Re-masking it by hand means
 * rendering the layers at full size and cropping back to that visible middle.
 */
private const val ADAPTIVE_BLEED = 108f / 72f

/**
 * Draws [drawable] into a square bitmap, applying the user's chosen adaptive [shape] and
 * Material You [themed] icon palette consistently across both adaptive and legacy app icons.
 */
fun renderIcon(
    drawable: Drawable,
    px: Int,
    shape: IconShape,
    themed: Boolean,
    themedBackground: Int,
    themedForeground: Int,
): Bitmap {
    val size = px.coerceAtLeast(1)
    val adaptive = drawable as? AdaptiveIconDrawable

    val mono = if (themed && adaptive != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        adaptive.monochrome?.mutate()
    } else {
        null
    }

    // Legacy (non-adaptive) icons: keep untouched only when using SYSTEM shape and not themed.
    // Otherwise adapt them cleanly inside a uniform shaped plate so every icon matches.
    if (adaptive == null) {
        if (shape == IconShape.SYSTEM && !themed) {
            return drawable.toSquareBitmap(size)
        }
        return renderLegacyAdaptedIcon(
            drawable = drawable,
            px = size,
            shape = if (shape == IconShape.SYSTEM) IconShape.CIRCLE else shape,
            themed = themed,
            themedBackground = themedBackground,
            themedForeground = themedForeground,
        )
    }

    // Nothing custom requested and system handles its own shape.
    if (shape == IconShape.SYSTEM && !themed) {
        return drawable.toSquareBitmap(size)
    }

    val full = (size * ADAPTIVE_BLEED).toInt().coerceAtLeast(size)
    val bleed = Bitmap.createBitmap(full, full, Bitmap.Config.ARGB_8888)
    val bleedCanvas = Canvas(bleed)

    when {
        mono != null -> {
            // Official Android 13+ monochrome layer tinted to Material You palette
            bleedCanvas.drawColor(themedBackground)
            mono.setTint(themedForeground)
            mono.setBounds(0, 0, full, full)
            mono.draw(bleedCanvas)
        }
        themed -> {
            // Tasteful adaptive fallback for apps without a monochrome layer so ALL icons harmonize
            bleedCanvas.drawColor(themedBackground)
            val fg = adaptive.foreground?.mutate()
            if (fg != null) {
                val fgBitmap = Bitmap.createBitmap(full, full, Bitmap.Config.ARGB_8888)
                fg.setBounds(0, 0, full, full)
                fg.draw(Canvas(fgBitmap))
                val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    colorFilter = PorterDuffColorFilter(themedForeground, PorterDuff.Mode.SRC_IN)
                }
                bleedCanvas.drawBitmap(fgBitmap, 0f, 0f, tintPaint)
                fgBitmap.recycle()
            } else {
                val raw = Bitmap.createBitmap(full, full, Bitmap.Config.ARGB_8888)
                adaptive.background?.apply { setBounds(0, 0, full, full); draw(Canvas(raw)) }
                val monoPaint = createThemedFallbackPaint(themedForeground)
                bleedCanvas.drawBitmap(raw, 0f, 0f, monoPaint)
                raw.recycle()
            }
        }
        else -> {
            adaptive.background?.apply { setBounds(0, 0, full, full); draw(bleedCanvas) }
            adaptive.foreground?.apply { setBounds(0, 0, full, full); draw(bleedCanvas) }
        }
    }

    val inset = (full - size) / 2
    val cropped = Bitmap.createBitmap(bleed, inset, inset, size, size)
    bleed.recycle()

    val effectiveShape = if (shape == IconShape.SYSTEM) IconShape.CIRCLE else shape
    return cropped.maskedTo(shapePath(effectiveShape, size))
}

/**
 * Adapts a non-adaptive legacy icon into a uniform adaptive-style plate so shape and theme
 * preferences look consistent across every app in the launcher.
 */
private fun renderLegacyAdaptedIcon(
    drawable: Drawable,
    px: Int,
    shape: IconShape,
    themed: Boolean,
    themedBackground: Int,
    themedForeground: Int,
): Bitmap {
    val source = drawable.toSquareBitmap(px)
    val plate = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(plate)

    if (themed) {
        canvas.drawColor(themedBackground)
        val inset = (px * 0.16f).toInt()
        val dst = RectF(inset.toFloat(), inset.toFloat(), (px - inset).toFloat(), (px - inset).toFloat())
        val paint = createThemedFallbackPaint(themedForeground)
        canvas.drawBitmap(source, null, dst, paint)
    } else {
        // Fill plate with subtle dominant backdrop sampled from the icon edge/body
        val bg = extractPlateColor(source)
        canvas.drawColor(bg)
        val inset = (px * 0.12f).toInt()
        val dst = RectF(inset.toFloat(), inset.toFloat(), (px - inset).toFloat(), (px - inset).toFloat())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, null, dst, paint)
    }
    source.recycle()
    return plate.maskedTo(shapePath(shape, px))
}

private fun createThemedFallbackPaint(foregroundColor: Int): Paint {
    val r = Color.red(foregroundColor) / 255f
    val g = Color.green(foregroundColor) / 255f
    val b = Color.blue(foregroundColor) / 255f
    // Desaturate and map luminance softly into the themed foreground hue
    val matrix = ColorMatrix(
        floatArrayOf(
            0.299f * r, 0.587f * r, 0.114f * r, 0f, r * 35f,
            0.299f * g, 0.587f * g, 0.114f * g, 0f, g * 35f,
            0.299f * b, 0.587f * b, 0.114f * b, 0f, b * 35f,
            0f, 0f, 0f, 1f, 0f,
        )
    )
    return Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(matrix)
    }
}

private fun extractPlateColor(bitmap: Bitmap): Int {
    val w = bitmap.width
    val h = bitmap.height
    var rSum = 0L
    var gSum = 0L
    var bSum = 0L
    var count = 0L
    val step = (w / 10).coerceAtLeast(1)
    for (y in step until h step step) {
        for (x in step until w step step) {
            val pixel = bitmap.getPixel(x, y)
            if (Color.alpha(pixel) > 200) {
                rSum += Color.red(pixel)
                gSum += Color.green(pixel)
                bSum += Color.blue(pixel)
                count++
            }
        }
    }
    if (count == 0L) return Color.WHITE
    // Lighten slightly toward neutral clean plate so foreground pops
    val avgR = ((rSum / count) * 0.35f + 245f * 0.65f).toInt().coerceIn(0, 255)
    val avgG = ((gSum / count) * 0.35f + 245f * 0.65f).toInt().coerceIn(0, 255)
    val avgB = ((bSum / count) * 0.35f + 245f * 0.65f).toInt().coerceIn(0, 255)
    return Color.rgb(avgR, avgG, avgB)
}

private fun Drawable.toSquareBitmap(px: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, px, px)
    draw(Canvas(bitmap))
    return bitmap
}

/**
 * Generates an anti-aliased clipping [Path] for every supported [IconShape].
 * Exposed internally so the Look settings preview can render live shape chips.
 */
fun iconShapePath(shape: IconShape, px: Int): Path = shapePath(shape, px)

private fun shapePath(shape: IconShape, px: Int): Path {
    val size = px.toFloat()
    val half = size / 2f
    val rect = RectF(0f, 0f, size, size)
    return Path().apply {
        when (shape) {
            IconShape.CIRCLE, IconShape.SYSTEM -> addOval(rect, Path.Direction.CW)
            IconShape.ROUNDED -> addRoundRect(rect, size * 0.24f, size * 0.24f, Path.Direction.CW)
            IconShape.SQUARE -> addRoundRect(rect, size * 0.08f, size * 0.08f, Path.Direction.CW)
            IconShape.SQUIRCLE -> {
                // Smooth n=4 superellipse (iOS/OneUI/Niagara squircle)
                val n = 4.0
                val steps = 72
                for (i in 0..steps) {
                    val theta = (2.0 * Math.PI * i) / steps
                    val cosT = cos(theta)
                    val sinT = sin(theta)
                    val x = half + half * sign(cosT).toFloat() * abs(cosT).pow(2.0 / n).toFloat()
                    val y = half + half * sign(sinT).toFloat() * abs(sinT).pow(2.0 / n).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            IconShape.TEARDROP -> {
                val radii = floatArrayOf(
                    half, half, // top-left
                    half, half, // top-right
                    size * 0.14f, size * 0.14f, // bottom-right pointed corner
                    half, half, // bottom-left
                )
                addRoundRect(rect, radii, Path.Direction.CW)
            }
            IconShape.PEBBLE -> {
                // Organic pebble silhouette (asymmetric soft curves)
                val radii = floatArrayOf(
                    size * 0.48f, size * 0.42f,
                    size * 0.34f, size * 0.48f,
                    size * 0.48f, size * 0.36f,
                    size * 0.36f, size * 0.46f,
                )
                addRoundRect(rect, radii, Path.Direction.CW)
            }
        }
    }
}

/** Keeps only what falls inside [path], leaving the corners transparent rather than black. */
private fun Bitmap.maskedTo(path: Path): Bitmap {
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    canvas.drawPath(path, paint)
    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    canvas.drawBitmap(this, 0f, 0f, paint)
    recycle()
    return out
}
