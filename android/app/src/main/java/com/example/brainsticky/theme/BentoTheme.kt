package com.example.brainsticky.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object BentoColors {
    // Bright pastel pink-cream surfaces matching the pink brain icon and iOS CuteAmbientBackground
    val BgPrimaryLight = Color(0xFFFFF4F7)
    val BgPrimaryDark = BgPrimaryLight

    val BgSecondaryLight = Color(0xFFFDE9F0)
    val BgSecondaryDark = BgSecondaryLight

    val BgCardLight = Color(0xEBFFFFFF)
    val BgCardDark = BgCardLight

    val CardBorderLight = Color(0xF5FFFFFF)
    val ShadowPink = Color(0x28D49AB2)

    val UrgentCoral = Color(0xFFFF5A5F)
    val NoteAmber = Color(0xFFFF9F1C)
    val VaultViolet = Color(0xFF845EC2)
    val GroceryMint = Color(0xFF2EC4B6)
    val WishlistRuby = Color(0xFFFF4B78)
    val OmniElectric = Color(0xFF4D88FF)

    val CapturePinkStart = Color(0xFFFF7593)
    val CapturePinkEnd = Color(0xFFFF4B78)

    val TextPrimaryLight = Color(0xFF2B2229)
    val TextPrimaryDark = TextPrimaryLight

    val TextSecondaryLight = Color(0xFF8A7A86)
    val TextSecondaryDark = TextSecondaryLight

    val AllStickyHexes = listOf(
        "#FFF7D1", // Soft yellow
        "#FFE4D6", // Soft coral/peach
        "#E8F5E9", // Soft mint
        "#E1F5FE", // Soft sky blue
        "#F3E5F5", // Soft purple
        "#FFF0F5", // Soft pink
        "#E0F2F1", // Soft teal
        "#FCE4EC"  // Rose
    )

    fun colorForHex(hex: String, defaultColor: Color = Color(0xFFFFF7D1)): Color {
        return try {
            val cleanHex = hex.removePrefix("#")
            val colorInt = if (cleanHex.length == 6) {
                ("FF$cleanHex").toLong(16)
            } else {
                cleanHex.toLong(16)
            }
            Color(colorInt)
        } catch (e: Exception) {
            defaultColor
        }
    }
}

private val PastelColorScheme = lightColorScheme(
    primary = BentoColors.OmniElectric,
    secondary = BentoColors.WishlistRuby,
    tertiary = BentoColors.VaultViolet,
    background = BentoColors.BgPrimaryLight,
    surface = BentoColors.BgCardLight,
    surfaceVariant = BentoColors.BgSecondaryLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = BentoColors.TextPrimaryLight,
    onSurface = BentoColors.TextPrimaryLight,
    onSurfaceVariant = BentoColors.TextSecondaryLight
)

/**
 * Renders the dreamy pastel-pink, buttercream, lavender, and mint ambient glow
 * matching the iOS CuteAmbientBackground and Brain Sticky app icon.
 */
@Composable
fun CuteAmbientBackground(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF8FA),
                        Color(0xFFFFEFF4),
                        Color(0xFFFCF3FA)
                    )
                )
            )
    ) {
        val w = size.width
        val h = size.height

        // Top-right sakura pink glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFCDDE).copy(alpha = 0.72f),
                    Color(0xFFFFDCE8).copy(alpha = 0.30f),
                    Color.Transparent
                ),
                center = Offset(w * 0.88f, h * 0.12f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.88f, h * 0.12f)
        )

        // Top-left buttercream glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF2C6).copy(alpha = 0.72f),
                    Color(0xFFFFF7DC).copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = Offset(w * 0.14f, h * 0.16f),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.14f, h * 0.16f)
        )

        // Center soft rose aura matching the pink brain icon
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFDDE8).copy(alpha = 0.45f),
                    Color.Transparent
                ),
                center = Offset(w * 0.50f, h * 0.48f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.50f, h * 0.48f)
        )

        // Bottom-right lavender haze glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE7DAFF).copy(alpha = 0.62f),
                    Color(0xFFF2EBFF).copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = Offset(w * 0.84f, h * 0.84f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.84f, h * 0.84f)
        )

        // Bottom-left mint bubble glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFD8F7EA).copy(alpha = 0.56f),
                    Color(0xFFE8FBF3).copy(alpha = 0.20f),
                    Color.Transparent
                ),
                center = Offset(w * 0.16f, h * 0.76f),
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = Offset(w * 0.16f, h * 0.76f)
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun BrainStickyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Always render the warm pastel pink-cream aesthetic regardless of system Dark Mode, matching iOS.
    MaterialTheme(
        colorScheme = PastelColorScheme,
        content = content
    )
}

/**
 * Renders hollow white rounded display text surrounded by a soft misty-gray outline & glow,
 * matching iOS CuteHollowTitleView.
 */
@Composable
fun CuteHollowTitle(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 21.sp,
    letterSpacing: TextUnit = 0.6.sp,
    strokeColor: Color = Color(0xFF787087),
    strokeWidth: Dp = 1.4.dp,
    fillColor: Color = Color.White,
    shadowBlur: Dp = strokeWidth * 6f
) {
    val density = LocalDensity.current
    val mainStrokePx = with(density) { (strokeWidth * 2f).toPx() }
    val mistInnerStrokePx = with(density) { (strokeWidth * 3.0f).toPx() }
    val mistOuterStrokePx = with(density) { (strokeWidth * 4.4f).toPx() }
    val shadowOffsetY = with(density) { 2.dp.toPx() }
    val shadowBlurPx = with(density) { shadowBlur.toPx() }

    val baseStyle = TextStyle(
        fontSize = fontSize,
        fontWeight = FontWeight.Black,
        letterSpacing = letterSpacing
    )

    Box(modifier = modifier.padding(horizontal = 3.dp, vertical = 2.dp)) {
        // Wide misty-gray outer fog halo
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = baseStyle.copy(
                color = strokeColor.copy(alpha = 0.16f),
                drawStyle = Stroke(
                    width = mistOuterStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                ),
                shadow = Shadow(
                    color = strokeColor.copy(alpha = 0.58f),
                    offset = Offset(0f, shadowOffsetY),
                    blurRadius = shadowBlurPx
                )
            )
        )

        // Mid misty feather layer
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = baseStyle.copy(
                color = strokeColor.copy(alpha = 0.34f),
                drawStyle = Stroke(
                    width = mistInnerStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
        )

        // Primary rounded slate-gray contour
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = baseStyle.copy(
                color = strokeColor.copy(alpha = 0.90f),
                drawStyle = Stroke(
                    width = mainStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
        )

        // Pure white hollow interior fill
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = baseStyle.copy(
                color = fillColor
            )
        )
    }
}
