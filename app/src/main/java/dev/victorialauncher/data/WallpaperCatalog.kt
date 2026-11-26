// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import androidx.compose.runtime.Immutable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    AURORA("Aurora"),
    LANDSCAPES("Landscapes"),
    GRADIENTS("Mesh"),
    COSMIC("Cosmic"),
    MINIMAL("Minimal"),
    AMOLED("AMOLED"),
}

enum class WallpaperStyle {
    AURORA_RIBBONS,
    MOUNTAIN_HORIZON,
    MESH_ORBS,
    COSMIC_NEBULA,
    OCEAN_DUNES,
    CLOUD_SKY,
    GEOMETRIC_ARCS,
    TOPO_WAVES,
    SOLAR_ECLIPSE,
    AMOLED_SILK,
    ZEN_RINGS,
    PRISM_BEAMS,
}

@Immutable
data class WallpaperItem(
    val id: String,
    val name: String,
    val category: WallpaperCategory,
    val style: WallpaperStyle,
    val colors: List<Int>,
    val seed: Int,
    val isDark: Boolean = true,
)

enum class WallpaperTarget {
    HOME,
    LOCK,
    BOTH,
    LAUNCHER_ONLY,
}

/**
 * 36 curated 4K-capable procedural wallpapers rendered natively with multi-stop shaders and
 * layered vector artwork. Zero network dependencies and full 2160x3840 4K clarity on export.
 */
object WallpaperCatalog {

    val items: List<WallpaperItem> = listOf(
        // --- AURORA (6) ---
        WallpaperItem(
            id = "aurora_nordic",
            name = "Nordic Lights",
            category = WallpaperCategory.AURORA,
            style = WallpaperStyle.AURORA_RIBBONS,
            colors = listOf(0xFF040B14.toInt(), 0xFF0A2438.toInt(), 0xFF14D8A3.toInt(), 0xFF42A5F5.toInt(), 0xFF7B4BFF.toInt()),
            seed = 101,
        ),
        WallpaperItem(
            id = "aurora_emerald",
            name = "Emerald Curtain",
            category = WallpaperCategory.AURORA,
            style = WallpaperStyle.AURORA_RIBBONS,
            colors = listOf(0xFF030D0B.toInt(), 0xFF092A26.toInt(), 0xFF00E676.toInt(), 0xFF00B8D4.toInt(), 0xFF1DE9B6.toInt()),
            seed = 102,
        ),
        WallpaperItem(
            id = "aurora_violet_mist",
            name = "Polar Violet",
            category = WallpaperCategory.AURORA,
            style = WallpaperStyle.AURORA_RIBBONS,
            colors = listOf(0xFF0B0718.toInt(), 0xFF1E133D.toInt(), 0xFFD05CE3.toInt(), 0xFF5C6BC0.toInt(), 0xFF4FC3F7.toInt()),
            seed = 103,
        ),
        WallpaperItem(
            id = "aurora_crimson",
            name = "Arctic Crimson",
            category = WallpaperCategory.AURORA,
            style = WallpaperStyle.AURORA_RIBBONS,
            colors = listOf(0xFF0C050D.toInt(), 0xFF281022.toInt(), 0xFFFF4081.toInt(), 0xFFFF8A65.toInt(), 0xFF7C4DFF.toInt()),
            seed = 104,
        ),
        WallpaperItem(
            id = "aurora_glacier",
            name = "Glacier Glow",
            category = WallpaperCategory.AURORA,
            style = WallpaperStyle.AURORA_RIBBONS,
            colors = listOf(0xFF04101A.toInt(), 0xFF0D2E46.toInt(), 0xFF80DEEA.toInt(), 0xFF29B6F6.toInt(), 0xFF82B1FF.toInt()),
            seed = 105,
        ),
        WallpaperItem(
            id = "aurora_solar",
            name = "Solar Drift",
            category = WallpaperCategory.AURORA,
            style = WallpaperStyle.AURORA_RIBBONS,
            colors = listOf(0xFF120906.toInt(), 0xFF2C1710.toInt(), 0xFFFFB74D.toInt(), 0xFFFF7043.toInt(), 0xFFE040FB.toInt()),
            seed = 106,
        ),

        // --- LANDSCAPES (6) ---
        WallpaperItem(
            id = "land_storm_clouds",
            name = "Twilight Clouds",
            category = WallpaperCategory.LANDSCAPES,
            style = WallpaperStyle.CLOUD_SKY,
            colors = listOf(0xFF0B1C2C.toInt(), 0xFF1B3A52.toInt(), 0xFF3E5E73.toInt(), 0xFF7F959E.toInt(), 0xFFD9C3A3.toInt()),
            seed = 201,
        ),
        WallpaperItem(
            id = "land_alpine_dusk",
            name = "Alpine Dusk",
            category = WallpaperCategory.LANDSCAPES,
            style = WallpaperStyle.MOUNTAIN_HORIZON,
            colors = listOf(0xFF121528.toInt(), 0xFF2C2A54.toInt(), 0xFF7B436E.toInt(), 0xFFD47479.toInt(), 0xFF0D1120.toInt()),
            seed = 202,
        ),
        WallpaperItem(
            id = "land_misty_peaks",
            name = "Misty Peaks",
            category = WallpaperCategory.LANDSCAPES,
            style = WallpaperStyle.MOUNTAIN_HORIZON,
            colors = listOf(0xFF0B1923.toInt(), 0xFF1B3544.toInt(), 0xFF345E6E.toInt(), 0xFF6996A0.toInt(), 0xFF09141C.toInt()),
            seed = 203,
        ),
        WallpaperItem(
            id = "land_sahara_gold",
            name = "Golden Dunes",
            category = WallpaperCategory.LANDSCAPES,
            style = WallpaperStyle.OCEAN_DUNES,
            colors = listOf(0xFF1E1410.toInt(), 0xFF563222.toInt(), 0xFFA76037.toInt(), 0xFFE3A466.toInt(), 0xFF2B1810.toInt()),
            seed = 204,
        ),
        WallpaperItem(
            id = "land_deep_pacific",
            name = "Deep Pacific",
            category = WallpaperCategory.LANDSCAPES,
            style = WallpaperStyle.OCEAN_DUNES,
            colors = listOf(0xFF041421.toInt(), 0xFF0A2E47.toInt(), 0xFF125A7A.toInt(), 0xFF2FA4B8.toInt(), 0xFF051926.toInt()),
            seed = 205,
        ),
        WallpaperItem(
            id = "land_morning_cloud",
            name = "Soft Cumulus",
            category = WallpaperCategory.LANDSCAPES,
            style = WallpaperStyle.CLOUD_SKY,
            colors = listOf(0xFF1C4E78.toInt(), 0xFF4582B5.toInt(), 0xFF8AB9DB.toInt(), 0xFFD5E7F5.toInt(), 0xFFF7EEE3.toInt()),
            seed = 206,
            isDark = false,
        ),

        // --- MESH GRADIENTS (6) ---
        WallpaperItem(
            id = "mesh_cobalt_silk",
            name = "Cobalt Silk",
            category = WallpaperCategory.GRADIENTS,
            style = WallpaperStyle.MESH_ORBS,
            colors = listOf(0xFF0A1026.toInt(), 0xFF1A3A8A.toInt(), 0xFF00BCD4.toInt(), 0xFF651FFF.toInt(), 0xFF1E88E5.toInt()),
            seed = 301,
        ),
        WallpaperItem(
            id = "mesh_sunset_bloom",
            name = "Sunset Bloom",
            category = WallpaperCategory.GRADIENTS,
            style = WallpaperStyle.MESH_ORBS,
            colors = listOf(0xFF1B0C1E.toInt(), 0xFF881B4C.toInt(), 0xFFFF6E40.toInt(), 0xFFFFC107.toInt(), 0xFF6A1B9A.toInt()),
            seed = 302,
        ),
        WallpaperItem(
            id = "mesh_jade_velvet",
            name = "Jade Velvet",
            category = WallpaperCategory.GRADIENTS,
            style = WallpaperStyle.MESH_ORBS,
            colors = listOf(0xFF071A18.toInt(), 0xFF0F4C45.toInt(), 0xFF26A69A.toInt(), 0xFF80CBC4.toInt(), 0xFF00695C.toInt()),
            seed = 303,
        ),
        WallpaperItem(
            id = "mesh_peach_haze",
            name = "Peach Haze",
            category = WallpaperCategory.GRADIENTS,
            style = WallpaperStyle.MESH_ORBS,
            colors = listOf(0xFFF6E7DF.toInt(), 0xFFF7B8A1.toInt(), 0xFFE58C8A.toInt(), 0xFFB8A9E5.toInt(), 0xFFFDE2B8.toInt()),
            seed = 304,
            isDark = false,
        ),
        WallpaperItem(
            id = "mesh_lavender_air",
            name = "Lavender Air",
            category = WallpaperCategory.GRADIENTS,
            style = WallpaperStyle.MESH_ORBS,
            colors = listOf(0xFFECEAF9.toInt(), 0xFFC5B9F5.toInt(), 0xFF93D3F7.toInt(), 0xFFF3B8DC.toInt(), 0xFFDCECFB.toInt()),
            seed = 305,
            isDark = false,
        ),
        WallpaperItem(
            id = "mesh_indigo_ember",
            name = "Indigo Ember",
            category = WallpaperCategory.GRADIENTS,
            style = WallpaperStyle.MESH_ORBS,
            colors = listOf(0xFF0B0E1D.toInt(), 0xFF1E2B6B.toInt(), 0xFFEC407A.toInt(), 0xFFFF7043.toInt(), 0xFF3949AB.toInt()),
            seed = 306,
        ),

        // --- COSMIC (6) ---
        WallpaperItem(
            id = "cosmic_orion",
            name = "Orion Nebula",
            category = WallpaperCategory.COSMIC,
            style = WallpaperStyle.COSMIC_NEBULA,
            colors = listOf(0xFF04050D.toInt(), 0xFF151238.toInt(), 0xFF7E57C2.toInt(), 0xFF26C6DA.toInt(), 0xFFFF80AB.toInt()),
            seed = 401,
        ),
        WallpaperItem(
            id = "cosmic_eclipse",
            name = "Total Eclipse",
            category = WallpaperCategory.COSMIC,
            style = WallpaperStyle.SOLAR_ECLIPSE,
            colors = listOf(0xFF030408.toInt(), 0xFF0B1120.toInt(), 0xFFFFB74D.toInt(), 0xFFFF7043.toInt(), 0xFF42A5F5.toInt()),
            seed = 402,
        ),
        WallpaperItem(
            id = "cosmic_andromeda",
            name = "Andromeda Dust",
            category = WallpaperCategory.COSMIC,
            style = WallpaperStyle.COSMIC_NEBULA,
            colors = listOf(0xFF030712.toInt(), 0xFF0C1D3A.toInt(), 0xFF38BDF8.toInt(), 0xFF818CF8.toInt(), 0xFF34D399.toInt()),
            seed = 403,
        ),
        WallpaperItem(
            id = "cosmic_crimson_ring",
            name = "Red Corona",
            category = WallpaperCategory.COSMIC,
            style = WallpaperStyle.SOLAR_ECLIPSE,
            colors = listOf(0xFF060205.toInt(), 0xFF1C0910.toInt(), 0xFFFF5252.toInt(), 0xFFFFAB40.toInt(), 0xFFAB47BC.toInt()),
            seed = 404,
        ),
        WallpaperItem(
            id = "cosmic_lunar_halo",
            name = "Lunar Halo",
            category = WallpaperCategory.COSMIC,
            style = WallpaperStyle.SOLAR_ECLIPSE,
            colors = listOf(0xFF040810.toInt(), 0xFF102033.toInt(), 0xFF90CAF9.toInt(), 0xFFE3F2FD.toInt(), 0xFF5C6BC0.toInt()),
            seed = 405,
        ),
        WallpaperItem(
            id = "cosmic_supernova",
            name = "Supernova",
            category = WallpaperCategory.COSMIC,
            style = WallpaperStyle.COSMIC_NEBULA,
            colors = listOf(0xFF080410.toInt(), 0xFF241038.toInt(), 0xFFFF6F00.toInt(), 0xFFEC407A.toInt(), 0xFF40C4FF.toInt()),
            seed = 406,
        ),

        // --- MINIMAL (6) ---
        WallpaperItem(
            id = "min_topo_slate",
            name = "Topographic Slate",
            category = WallpaperCategory.MINIMAL,
            style = WallpaperStyle.TOPO_WAVES,
            colors = listOf(0xFF12161E.toInt(), 0xFF1E2633.toInt(), 0xFF4B647D.toInt(), 0xFF89B4FA.toInt(), 0xFF283344.toInt()),
            seed = 501,
        ),
        WallpaperItem(
            id = "min_zen_stone",
            name = "Zen Ripple",
            category = WallpaperCategory.MINIMAL,
            style = WallpaperStyle.ZEN_RINGS,
            colors = listOf(0xFF181A1B.toInt(), 0xFF23272A.toInt(), 0xFF607D8B.toInt(), 0xFFB0BEC5.toInt(), 0xFF37474F.toInt()),
            seed = 502,
        ),
        WallpaperItem(
            id = "min_bauhaus_dusk",
            name = "Bauhaus Arcs",
            category = WallpaperCategory.MINIMAL,
            style = WallpaperStyle.GEOMETRIC_ARCS,
            colors = listOf(0xFF141824.toInt(), 0xFF232D42.toInt(), 0xFFE07A5F.toInt(), 0xFF81B29A.toInt(), 0xFFF2CC8F.toInt()),
            seed = 503,
        ),
        WallpaperItem(
            id = "min_prism_glass",
            name = "Glass Prism",
            category = WallpaperCategory.MINIMAL,
            style = WallpaperStyle.PRISM_BEAMS,
            colors = listOf(0xFF0D111A.toInt(), 0xFF1A253A.toInt(), 0xFF64B5F6.toInt(), 0xFF80CBC4.toInt(), 0xFFCE93D8.toInt()),
            seed = 504,
        ),
        WallpaperItem(
            id = "min_linen_sand",
            name = "Warm Linen",
            category = WallpaperCategory.MINIMAL,
            style = WallpaperStyle.GEOMETRIC_ARCS,
            colors = listOf(0xFFF3ECE2.toInt(), 0xFFE5D8C5.toInt(), 0xFFC7A887.toInt(), 0xFF8D7B68.toInt(), 0xFFD9C5B2.toInt()),
            seed = 505,
            isDark = false,
        ),
        WallpaperItem(
            id = "min_sage_contour",
            name = "Sage Contours",
            category = WallpaperCategory.MINIMAL,
            style = WallpaperStyle.TOPO_WAVES,
            colors = listOf(0xFF111B16.toInt(), 0xFF1C2E24.toInt(), 0xFF4F7B63.toInt(), 0xFFA5D6A7.toInt(), 0xFF2A4235.toInt()),
            seed = 506,
        ),

        // --- AMOLED (6) ---
        WallpaperItem(
            id = "amoled_cyan_silk",
            name = "Obsidian Cyan",
            category = WallpaperCategory.AMOLED,
            style = WallpaperStyle.AMOLED_SILK,
            colors = listOf(0xFF000000.toInt(), 0xFF020810.toInt(), 0xFF00E5FF.toInt(), 0xFF2979FF.toInt(), 0xFF00B8D4.toInt()),
            seed = 601,
        ),
        WallpaperItem(
            id = "amoled_magenta_flow",
            name = "Neon Orchid",
            category = WallpaperCategory.AMOLED,
            style = WallpaperStyle.AMOLED_SILK,
            colors = listOf(0xFF000000.toInt(), 0xFF0A0212.toInt(), 0xFFFF007F.toInt(), 0xFFAA00FF.toInt(), 0xFF651FFF.toInt()),
            seed = 602,
        ),
        WallpaperItem(
            id = "amoled_gold_ribbon",
            name = "Liquid Gold",
            category = WallpaperCategory.AMOLED,
            style = WallpaperStyle.AMOLED_SILK,
            colors = listOf(0xFF000000.toInt(), 0xFF0C0903.toInt(), 0xFFFFD54F.toInt(), 0xFFFF8F00.toInt(), 0xFFFFAB00.toInt()),
            seed = 603,
        ),
        WallpaperItem(
            id = "amoled_emerald_pulse",
            name = "Emerald Pulse",
            category = WallpaperCategory.AMOLED,
            style = WallpaperStyle.ZEN_RINGS,
            colors = listOf(0xFF000000.toInt(), 0xFF00140E.toInt(), 0xFF00E676.toInt(), 0xFF1DE9B6.toInt(), 0xFF004D40.toInt()),
            seed = 604,
        ),
        WallpaperItem(
            id = "amoled_prism_noir",
            name = "Prism Noir",
            category = WallpaperCategory.AMOLED,
            style = WallpaperStyle.PRISM_BEAMS,
            colors = listOf(0xFF000000.toInt(), 0xFF060812.toInt(), 0xFF536DFE.toInt(), 0xFF00B0FF.toInt(), 0xFFE040FB.toInt()),
            seed = 605,
        ),
        WallpaperItem(
            id = "amoled_crimson_wave",
            name = "Crimson Void",
            category = WallpaperCategory.AMOLED,
            style = WallpaperStyle.TOPO_WAVES,
            colors = listOf(0xFF000000.toInt(), 0xFF0E0205.toInt(), 0xFFFF1744.toInt(), 0xFFFF6D00.toInt(), 0xFF4A0716.toInt()),
            seed = 606,
        ),
    )

    fun findById(id: String?): WallpaperItem? = id?.let { key -> items.firstOrNull { it.id == key } }

    /**
     * Renders any wallpaper at the requested pixel resolution. Use 2160x3840 for 4K export or
     * smaller dimensions (e.g. 360x640 / 1080x1920) for instant gallery and in-app display.
     */
    fun renderBitmap(item: WallpaperItem, width: Int, height: Int): Bitmap {
        val w = width.coerceAtLeast(64)
        val h = height.coerceAtLeast(64)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawWallpaper(canvas, item, w.toFloat(), h.toFloat())
        return bitmap
    }

    /** Applies the wallpaper at full 4K (2160x3840) resolution via Android WallpaperManager. */
    fun applySystemWallpaper(context: Context, item: WallpaperItem, target: WallpaperTarget): Boolean {
        return runCatching {
            val wm = WallpaperManager.getInstance(context)
            // Render crisp 4K UHD portrait (2160 x 3840) capped safely for low-RAM devices
            val maxMemMb = Runtime.getRuntime().maxMemory() / (1024 * 1024)
            val (w, h) = if (maxMemMb >= 256) 2160 to 3840 else 1440 to 2560
            val bmp = renderBitmap(item, w, h)
            try {
                val flags = when (target) {
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    WallpaperTarget.LAUNCHER_ONLY -> return true
                }
                wm.setBitmap(bmp, null, true, flags)
            } finally {
                bmp.recycle()
            }
            true
        }.getOrDefault(false)
    }

    private fun drawWallpaper(canvas: Canvas, item: WallpaperItem, w: Float, h: Float) {
        val c = item.colors
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rng = Random(item.seed)

        // Base vertical gradient
        bgPaint.shader = LinearGradient(
            0f, 0f, w * 0.25f, h,
            intArrayOf(c[0], c[1], c[0]),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        when (item.style) {
            WallpaperStyle.AURORA_RIBBONS -> drawAurora(canvas, c, w, h, rng)
            WallpaperStyle.MOUNTAIN_HORIZON -> drawMountains(canvas, c, w, h, rng)
            WallpaperStyle.MESH_ORBS -> drawMeshOrbs(canvas, c, w, h, rng)
            WallpaperStyle.COSMIC_NEBULA -> drawCosmicNebula(canvas, c, w, h, rng)
            WallpaperStyle.OCEAN_DUNES -> drawOceanDunes(canvas, c, w, h, rng)
            WallpaperStyle.CLOUD_SKY -> drawCloudSky(canvas, c, w, h, rng)
            WallpaperStyle.GEOMETRIC_ARCS -> drawGeometricArcs(canvas, c, w, h, rng)
            WallpaperStyle.TOPO_WAVES -> drawTopoWaves(canvas, c, w, h, rng)
            WallpaperStyle.SOLAR_ECLIPSE -> drawSolarEclipse(canvas, c, w, h, rng)
            WallpaperStyle.AMOLED_SILK -> drawAmoledSilk(canvas, c, w, h, rng)
            WallpaperStyle.ZEN_RINGS -> drawZenRings(canvas, c, w, h, rng)
            WallpaperStyle.PRISM_BEAMS -> drawPrismBeams(canvas, c, w, h, rng)
        }
    }

    private fun drawStars(canvas: Canvas, w: Float, h: Float, rng: Random, count: Int, maxYFraction: Float = 0.7f) {
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        repeat(count) {
            val sx = rng.nextFloat() * w
            val sy = rng.nextFloat() * h * maxYFraction
            val r = (0.4f + rng.nextFloat() * 1.6f) * (w / 1080f).coerceAtLeast(0.5f)
            val alpha = (70 + rng.nextInt(180)).coerceIn(0, 255)
            starPaint.color = Color.argb(alpha, 255, 255, 255)
            canvas.drawCircle(sx, sy, r, starPaint)
        }
    }

    private fun drawAurora(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        drawStars(canvas, w, h, rng, 110, 0.75f)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (band in 0 until 4) {
            val path = Path()
            val baseY = h * (0.18f + band * 0.14f)
            val amp = h * (0.06f + rng.nextFloat() * 0.06f)
            val phase = rng.nextFloat() * 6.28f
            path.moveTo(-w * 0.1f, baseY)
            val steps = 16
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val x = -w * 0.1f + w * 1.2f * t
                val y = baseY + sin(t * 4.5f + phase) * amp + cos(t * 2.3f + band) * (amp * 0.4f)
                path.lineTo(x, y)
            }
            path.lineTo(w * 1.1f, baseY + h * 0.32f)
            path.lineTo(-w * 0.1f, baseY + h * 0.32f)
            path.close()

            val accent = c[2 + (band % 3)]
            glowPaint.shader = LinearGradient(
                0f, baseY - amp, w * 0.3f, baseY + h * 0.28f,
                intArrayOf(
                    withAlpha(accent, 0),
                    withAlpha(accent, 140),
                    withAlpha(c[2 + ((band + 1) % 3)], 70),
                    withAlpha(accent, 0),
                ),
                floatArrayOf(0f, 0.3f, 0.65f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(path, glowPaint)
        }
        // Soft bottom horizon glow
        glowPaint.shader = RadialGradient(
            w * 0.5f, h * 0.92f, w * 0.9f,
            intArrayOf(withAlpha(c[2], 70), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, h * 0.5f, w, h, glowPaint)
    }

    private fun drawMountains(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        // Sky gradient
        val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        skyPaint.shader = LinearGradient(
            0f, 0f, 0f, h * 0.72f,
            intArrayOf(c[0], c[1], c[2], c[3]),
            floatArrayOf(0f, 0.35f, 0.68f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, skyPaint)
        drawStars(canvas, w, h, rng, 70, 0.45f)

        // Glowing sun/moon near horizon
        val sunX = w * (0.3f + rng.nextFloat() * 0.4f)
        val sunY = h * 0.48f
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                sunX, sunY, w * 0.38f,
                intArrayOf(withAlpha(c[3], 220), withAlpha(c[2], 90), Color.TRANSPARENT),
                floatArrayOf(0f, 0.35f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(sunX, sunY, w * 0.38f, sunPaint)

        // 5 layered mountain ridges
        val ridgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (layer in 0 until 5) {
            val frac = layer / 4f
            val baseY = h * (0.50f + frac * 0.36f)
            val path = Path().apply { moveTo(0f, h) }
            val segments = 10 + layer * 2
            var prevX = 0f
            var prevY = baseY
            path.lineTo(0f, prevY)
            for (s in 1..segments) {
                val nx = w * (s.toFloat() / segments)
                val peak = (sin(s * 1.4f + layer * 2.1f) * 0.5f + rng.nextFloat() * 0.6f) * h * (0.09f - frac * 0.03f)
                val ny = baseY - peak
                val cx = (prevX + nx) * 0.5f
                path.quadTo(cx, minOf(prevY, ny) - peak * 0.2f, nx, ny)
                prevX = nx
                prevY = ny
            }
            path.lineTo(w, h)
            path.close()

            val topColor = blendColors(c[2], c[4], frac * 0.85f)
            val bottomColor = blendColors(c[1], c[4], 0.4f + frac * 0.6f)
            ridgePaint.shader = LinearGradient(0f, baseY - h * 0.1f, 0f, h, topColor, bottomColor, Shader.TileMode.CLAMP)
            canvas.drawPath(path, ridgePaint)
        }
    }

    private fun drawMeshOrbs(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, c[0], c[1], Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val orbSpecs = listOf(
            Triple(0.18f, 0.20f, 0.85f),
            Triple(0.86f, 0.32f, 0.90f),
            Triple(0.28f, 0.66f, 0.95f),
            Triple(0.82f, 0.78f, 0.85f),
            Triple(0.50f, 0.46f, 0.72f),
        )
        orbSpecs.forEachIndexed { idx, (fx, fy, fr) ->
            val cx = w * (fx + (rng.nextFloat() - 0.5f) * 0.14f)
            val cy = h * (fy + (rng.nextFloat() - 0.5f) * 0.12f)
            val radius = w * fr
            val color = c[1 + (idx % (c.size - 1))]
            orbPaint.shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(withAlpha(color, 210), withAlpha(color, 95), withAlpha(color, 0)),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawCircle(cx, cy, radius, orbPaint)
        }
    }

    private fun drawCosmicNebula(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        drawStars(canvas, w, h, rng, 180, 1.0f)
        val nebulaPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(6) { i ->
            val cx = w * (0.15f + rng.nextFloat() * 0.7f)
            val cy = h * (0.15f + rng.nextFloat() * 0.7f)
            val rad = w * (0.45f + rng.nextFloat() * 0.45f)
            val col = c[2 + (i % 3)]
            nebulaPaint.shader = RadialGradient(
                cx, cy, rad,
                intArrayOf(withAlpha(col, 130), withAlpha(col, 40), Color.TRANSPARENT),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawCircle(cx, cy, rad, nebulaPaint)
        }
        // Subtle glowing planet silhouette
        val px = w * 0.68f
        val py = h * 0.34f
        val pr = w * 0.18f
        nebulaPaint.shader = RadialGradient(
            px - pr * 0.35f, py - pr * 0.35f, pr * 1.4f,
            intArrayOf(withAlpha(c[3], 220), c[1], c[0]),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(px, py, pr, nebulaPaint)
    }

    private fun drawOceanDunes(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h * 0.5f, c[0], c[3], Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, skyPaint)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (i in 0 until 7) {
            val t = i / 6f
            val baseY = h * (0.28f + t * 0.62f)
            val path = Path().apply { moveTo(0f, h); lineTo(0f, baseY) }
            val ctrl1X = w * (0.25f + (rng.nextFloat() - 0.5f) * 0.1f)
            val ctrl1Y = baseY - h * (0.08f * sin(i + 1.0).toFloat())
            val ctrl2X = w * (0.75f + (rng.nextFloat() - 0.5f) * 0.1f)
            val ctrl2Y = baseY + h * (0.08f * cos(i + 0.5).toFloat())
            path.cubicTo(ctrl1X, ctrl1Y, ctrl2X, ctrl2Y, w, baseY - h * 0.02f)
            path.lineTo(w, h)
            path.close()

            val colTop = blendColors(c[3], c[1], t)
            val colBot = blendColors(c[2], c[4], t)
            paint.shader = LinearGradient(0f, baseY - h * 0.08f, 0f, baseY + h * 0.25f, colTop, colBot, Shader.TileMode.CLAMP)
            canvas.drawPath(path, paint)
        }
    }

    private fun drawCloudSky(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        val sky = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w * 0.85f, h,
                intArrayOf(c[0], c[1], c[2]),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, sky)

        // Billowing atmospheric clouds sweeping diagonally like classic Niagara sky wallpapers
        val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 26) {
            val t = i / 25f
            val cx = w * (-0.05f + t * 0.72f + (rng.nextFloat() - 0.5f) * 0.25f)
            val cy = h * (0.12f + t * 0.82f + (rng.nextFloat() - 0.5f) * 0.15f)
            val radius = w * (0.22f + rng.nextFloat() * 0.30f)
            val tint = if (i % 3 == 0) c[4] else c[3]
            cloudPaint.shader = RadialGradient(
                cx - radius * 0.2f, cy - radius * 0.2f, radius,
                intArrayOf(withAlpha(tint, 145), withAlpha(c[2], 70), Color.TRANSPARENT),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawCircle(cx, cy, radius, cloudPaint)
        }
    }

    private fun drawGeometricArcs(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(0f, 0f, w, h, c[0], c[1], Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)

        paint.shader = null
        // Large subtle architectural circles and arcs
        val shapes = listOf(
            Triple(w * 0.85f, h * 0.22f, w * 0.62f),
            Triple(w * 0.15f, h * 0.72f, w * 0.58f),
            Triple(w * 0.78f, h * 0.80f, w * 0.34f),
            Triple(w * 0.22f, h * 0.26f, w * 0.22f),
        )
        shapes.forEachIndexed { idx, (cx, cy, r) ->
            paint.color = withAlpha(c[2 + (idx % 3)], if (idx < 2) 120 else 175)
            paint.style = Paint.Style.FILL
            canvas.drawCircle(cx, cy, r, paint)
        }

        // Crisp thin architectural rings
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = (w * 0.004f).coerceAtLeast(2f)
        paint.color = withAlpha(c[4], 110)
        canvas.drawCircle(w * 0.5f, h * 0.48f, w * 0.38f, paint)
        canvas.drawCircle(w * 0.5f, h * 0.48f, w * 0.55f, paint)
    }

    private fun drawTopoWaves(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.0032f).coerceAtLeast(1.8f)
        }
        val lineCount = 34
        for (i in 0 until lineCount) {
            val t = i.toFloat() / (lineCount - 1)
            val baseY = h * (0.08f + t * 0.88f)
            val path = Path()
            val steps = 28
            for (s in 0..steps) {
                val u = s.toFloat() / steps
                val x = u * w
                val wave1 = sin(u * PI * 2.4 + t * 4.5 + itemSeedPhase(c)).toFloat() * h * 0.032f
                val wave2 = cos(u * PI * 4.2 - t * 3.0).toFloat() * h * 0.015f
                val y = baseY + wave1 + wave2
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            val color = blendColors(c[2], c[3], sin(t * PI).toFloat())
            strokePaint.color = withAlpha(color, (65 + (sin(t * PI) * 145).toInt()).coerceIn(40, 220))
            canvas.drawPath(path, strokePaint)
        }
    }

    private fun drawSolarEclipse(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        drawStars(canvas, w, h, rng, 130, 1.0f)
        val cx = w * 0.5f
        val cy = h * 0.42f
        val r = w * 0.25f

        // Outer corona glow
        val coronaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, r * 2.5f,
                intArrayOf(withAlpha(c[2], 235), withAlpha(c[3], 130), withAlpha(c[4], 45), Color.TRANSPARENT),
                floatArrayOf(0.36f, 0.50f, 0.72f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(cx, cy, r * 2.5f, coronaPaint)

        // Bright ring edge
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.012f).coerceAtLeast(4f)
            shader = SweepGradient(cx, cy, intArrayOf(c[2], c[3], c[4], c[2]), null)
        }
        canvas.drawCircle(cx, cy, r * 1.02f, ringPaint)

        // Dark eclipse core
        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c[0]
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, r, corePaint)
    }

    private fun drawAmoledSilk(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        canvas.drawColor(Color.BLACK)
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (layer in 0 until 22) {
            val t = layer / 21f
            val path = Path()
            val startY = h * (0.18f + t * 0.64f)
            path.moveTo(-w * 0.1f, startY)
            path.cubicTo(
                w * 0.28f, startY - h * (0.18f * sin(t * PI).toFloat() + 0.05f),
                w * 0.72f, startY + h * (0.20f * cos(t * PI * 1.3).toFloat()),
                w * 1.1f, startY - h * 0.06f,
            )
            val col = blendColors(c[2], c[3], t)
            ribbonPaint.strokeWidth = (w * (0.018f - t * 0.008f)).coerceAtLeast(3f)
            ribbonPaint.shader = LinearGradient(
                0f, startY - h * 0.15f, w, startY + h * 0.15f,
                intArrayOf(Color.TRANSPARENT, withAlpha(col, 150), withAlpha(c[4], 120), Color.TRANSPARENT),
                floatArrayOf(0f, 0.32f, 0.72f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(path, ribbonPaint)
        }
    }

    private fun drawZenRings(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, w * 0.9f,
                intArrayOf(withAlpha(c[2], 70), withAlpha(c[1], 30), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, glow)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.0035f).coerceAtLeast(2f)
        }
        val rings = 18
        for (i in 1..rings) {
            val t = i.toFloat() / rings
            val rad = w * (0.08f + t * 0.85f)
            ringPaint.color = withAlpha(blendColors(c[3], c[2], t), ((1f - t * 0.6f) * 160).toInt().coerceIn(25, 190))
            canvas.drawCircle(cx, cy, rad, ringPaint)
        }
    }

    private fun drawPrismBeams(canvas: Canvas, c: List<Int>, w: Float, h: Float, rng: Random) {
        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 7) {
            val t = i / 6f
            val path = Path().apply {
                val xTop = w * (-0.1f + t * 1.1f)
                val beamW = w * (0.14f + (i % 3) * 0.06f)
                moveTo(xTop, 0f)
                lineTo(xTop + beamW, 0f)
                lineTo(xTop + beamW + w * 0.35f, h)
                lineTo(xTop + w * 0.35f, h)
                close()
            }
            val col = c[2 + (i % 3)]
            beamPaint.shader = LinearGradient(
                0f, 0f, w * 0.5f, h,
                intArrayOf(Color.TRANSPARENT, withAlpha(col, 115), withAlpha(col, 35), Color.TRANSPARENT),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(path, beamPaint)
        }
    }

    private fun itemSeedPhase(c: List<Int>): Double = (c.firstOrNull() ?: 0).rem(100) * 0.05

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    private fun blendColors(c1: Int, c2: Int, ratio: Float): Int {
        val r = ratio.coerceIn(0f, 1f)
        val inv = 1f - r
        return Color.argb(
            (Color.alpha(c1) * inv + Color.alpha(c2) * r).toInt(),
            (Color.red(c1) * inv + Color.red(c2) * r).toInt(),
            (Color.green(c1) * inv + Color.green(c2) * r).toInt(),
            (Color.blue(c1) * inv + Color.blue(c2) * r).toInt(),
        )
    }
}
