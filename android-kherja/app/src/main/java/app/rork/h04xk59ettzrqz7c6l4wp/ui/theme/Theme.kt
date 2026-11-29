package app.rork.h04xk59ettzrqz7c6l4wp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object KJ {
    val blue = Color(0xFF075BFF)
    val blueDeep = Color(0xFF0043C7)
    val blueLight = Color(0xFF1668FF)
    val burgundy = Color(0xFF85003F)
    val burgundyBright = Color(0xFFC4145A)
    val ink = Color(0xFF0D1B4C)
    val inkSoft = Color(0xFF3D4A73)
    val muted = Color(0xFF7A8199)
    val canvas = Color(0xFFF7F8FC)
    val softBlue = Color(0xFFE9EEFB)
    val softBlueMid = Color(0xFFDCE4F8)
    val success = Color(0xFF12A150)
    val successBg = Color(0xFFE3F6EB)
    val danger = Color(0xFFE5484D)
    val dangerBg = Color(0xFFFCE9EA)
    val warning = Color(0xFFF0A52D)
    val warningBg = Color(0xFFFFF4E0)

    // Official design system: flat royal-blue actions, burgundy as a controlled accent.
    // Names kept so every existing call site inherits the new look.
    val buttonGradient = Brush.horizontalGradient(listOf(blue, blue))
    val burgundyGradient = Brush.linearGradient(listOf(burgundy, burgundy))
    val canvasGradient = Brush.verticalGradient(0f to Color(0xFFE9EFFD), 0.30f to Color(0xFFF3F6FD), 0.6f to canvas, 1f to canvas)

    // Tokens (mirror iOS KJ.Radius / KJ.Size / KJ.Shadow)
    val radiusControl = 14.dp
    val radiusButton = 16.dp
    val radiusCard = 18.dp
    val radiusSheet = 24.dp
    val buttonHeight = 52.dp
    val screenPadding = 20.dp
    val shadowElevation = 6.dp
    val shadowColor = Color(0xFF0D1B4C)
}

private val colors = lightColorScheme(
    primary = KJ.blue,
    onPrimary = Color.White,
    secondary = KJ.burgundy,
    onSecondary = Color.White,
    background = KJ.canvas,
    onBackground = KJ.ink,
    surface = Color.White,
    onSurface = KJ.ink,
    surfaceVariant = KJ.softBlue,
    onSurfaceVariant = KJ.inkSoft,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerLow = KJ.canvas,
    outline = KJ.softBlueMid,
    error = KJ.danger,
)

// Material components (text fields, menus, dialogs, bottom sheets) pick these up automatically.
private val shapes = Shapes(
    extraSmall = RoundedCornerShape(KJ.radiusControl),
    small = RoundedCornerShape(KJ.radiusControl),
    medium = RoundedCornerShape(KJ.radiusCard),
    large = RoundedCornerShape(KJ.radiusSheet),
    extraLarge = RoundedCornerShape(KJ.radiusSheet),
)

private val base = Typography()
private val typography = Typography(
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Bold, color = KJ.ink),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
    bodyLarge = base.bodyLarge,
    bodyMedium = base.bodyMedium,
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Bold),
)

val PriceStyle = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, color = KJ.ink)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
}
