package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AppColors
import kotlin.math.cos
import kotlin.math.sin

val PLAYER_COLORS: List<Color> = listOf(
    Color(0xFFFF5A6E),
    Color(0xFF4DA3FF),
    Color(0xFF22D39A),
    Color(0xFFFFC13B),
    Color(0xFFA182FF),
    Color(0xFFFF8A4C),
    Color(0xFF28C9DC),
    Color(0xFFFF68B0),
)

val PLAYER_AVATAR_ICONS: List<ImageVector> = listOf(
    Icons.Rounded.Pets,
    Icons.Rounded.SentimentSatisfiedAlt,
    Icons.Rounded.WbSunny,
    Icons.Rounded.RocketLaunch,
    Icons.Rounded.Favorite,
    Icons.Rounded.Explore,
    Icons.Rounded.Bolt,
    Icons.Rounded.Star,
    Icons.Rounded.Casino,
    Icons.Rounded.Key,
    Icons.Rounded.Extension,
    Icons.Rounded.LocalFireDepartment,
)

val PLAYER_AVATAR_LABELS: List<String> = listOf(
    "Dog", "Smile", "Sun", "Rocket", "Heart", "Compass",
    "Bolt", "Star", "Dice", "Key", "Puzzle", "Flame",
)

fun playerColorAt(index: Int): Color {
    val safe = ((index % PLAYER_COLORS.size) + PLAYER_COLORS.size) % PLAYER_COLORS.size
    return PLAYER_COLORS[safe]
}

fun playerIconAt(index: Int): ImageVector {
    val safe = ((index % PLAYER_AVATAR_ICONS.size) + PLAYER_AVATAR_ICONS.size) % PLAYER_AVATAR_ICONS.size
    return PLAYER_AVATAR_ICONS[safe]
}

@Composable
fun TableBackdropBox(
    showBlobs: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = AppColors.isDark
    val bgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0E1320),
                Color(0xFF090C13),
                Color(0xFF0C101B),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                AppColors.WarmBg,
                Color(0xFFF1F0EA),
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
    ) {
        if (showBlobs) {
            val transition = rememberInfiniteTransition(label = "ambientBackdrop")
            val drift by transition.animateFloat(
                initialValue = 0f,
                targetValue = (Math.PI * 2).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(18000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "orbDrift",
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val dx1 = cos(drift) * size.minDimension * 0.045f
                val dy1 = sin(drift) * size.minDimension * 0.035f
                val dx2 = sin(drift * 0.8f) * size.minDimension * 0.05f
                val dy2 = cos(drift * 0.8f) * size.minDimension * 0.04f

                if (isDark) {
                    val topCenter = Offset(size.width * 0.86f + dx1, size.height * 0.08f + dy1)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x36FF5A6E), Color.Transparent),
                            center = topCenter,
                            radius = size.minDimension * 0.62f,
                        ),
                        radius = size.minDimension * 0.62f,
                        center = topCenter,
                    )

                    val midLeft = Offset(size.width * 0.06f + dx2, size.height * 0.34f + dy2)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x2D4DA3FF), Color.Transparent),
                            center = midLeft,
                            radius = size.minDimension * 0.58f,
                        ),
                        radius = size.minDimension * 0.58f,
                        center = midLeft,
                    )

                    val botRight = Offset(size.width * 0.90f - dx2, size.height * 0.86f - dy1)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x2622D39A), Color.Transparent),
                            center = botRight,
                            radius = size.minDimension * 0.54f,
                        ),
                        radius = size.minDimension * 0.54f,
                        center = botRight,
                    )

                    val botLeft = Offset(size.width * 0.14f - dx1, size.height * 0.92f + dy2)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x1EA182FF), Color.Transparent),
                            center = botLeft,
                            radius = size.minDimension * 0.48f,
                        ),
                        radius = size.minDimension * 0.48f,
                        center = botLeft,
                    )

                    // Subtle luxury dot matrix grid
                    val step = 34.dp.toPx()
                    val dotColor = Color.White.copy(alpha = 0.032f)
                    var y = step * 0.5f
                    while (y < size.height) {
                        var x = step * 0.5f
                        while (x < size.width) {
                            drawCircle(color = dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                } else {
                    drawCircle(
                        color = Color(0x24FFD166),
                        radius = size.minDimension * 0.42f,
                        center = Offset(size.width * 0.92f + dx1, size.height * 0.06f + dy1),
                    )
                    drawCircle(
                        color = Color(0x2173D6B0),
                        radius = size.minDimension * 0.34f,
                        center = Offset(size.width * 0.02f + dx2, size.height * 0.25f + dy2),
                    )
                    drawCircle(
                        color = Color(0x145B8DEF),
                        radius = size.minDimension * 0.38f,
                        center = Offset(size.width * 0.95f - dx2, size.height * 0.80f - dy1),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp),
                content = content,
            )
        }
    }
}

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = AppColors.CardWhite,
    borderColor: Color = AppColors.SoftBorder,
    borderWidth: Dp = 1.3.dp,
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isDark = AppColors.isDark
    val effectiveBorder = if (isDark && borderColor == AppColors.SoftBorder) {
        BorderStroke(
            borderWidth,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.14f),
                    borderColor.copy(alpha = 0.72f),
                    borderColor.copy(alpha = 0.35f),
                ),
            ),
        )
    } else {
        BorderStroke(borderWidth, borderColor)
    }

    val shadowColor = if (isDark) Color.Black.copy(alpha = 0.45f) else AppColors.Charcoal.copy(alpha = 0.08f)

    if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) 0.975f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "cardPress",
        )
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            modifier = modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(elevation = if (isDark) 8.dp else 2.dp, shape = shape, ambientColor = shadowColor, spotColor = shadowColor),
            shape = shape,
            color = backgroundColor,
            border = effectiveBorder,
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .shadow(elevation = if (isDark) 6.dp else 2.dp, shape = shape, ambientColor = shadowColor, spotColor = shadowColor),
            shape = shape,
            color = backgroundColor,
            border = effectiveBorder,
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    color: Color = AppColors.Coral,
    height: Dp = 56.dp,
    shimmer: Boolean = false,
    testTag: String? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "btnPress",
    )
    val endColor = lerp(color, Color(0xFF141824), if (AppColors.isDark) 0.16f else 0.08f)
    val highlightColor = lerp(color, Color.White, 0.22f)
    val textColor = if (color == AppColors.YellowAccent) AppColors.YellowDeep else Color.White

    val shimmerOffset = if (shimmer && enabled) {
        val inf = rememberInfiniteTransition(label = "btnShimmer")
        val v by inf.animateFloat(
            initialValue = -0.4f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "shimmerX",
        )
        v
    } else -2f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = shape,
                ambientColor = color.copy(alpha = 0.55f),
                spotColor = color.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(highlightColor, color, endColor))
                } else {
                    Brush.horizontalGradient(listOf(AppColors.Elevated, AppColors.Elevated))
                },
            )
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (enabled) 0.36f else 0.06f),
                        Color.Transparent,
                    ),
                ),
                shape = shape,
            ),
    ) {
        if (shimmer && enabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width * shimmerOffset
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        startX = centerX - size.width * 0.25f,
                        endX = centerX + size.width * 0.25f,
                    ),
                )
            }
        }
        Button(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interaction,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = textColor,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = AppColors.SubtleGrey,
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            modifier = Modifier
                .fillMaxSize()
                .let { if (testTag != null) it.testTag(testTag) else it },
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(21.dp))
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun LuxurySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    accentColor: Color = AppColors.Charcoal,
    height: Dp = 52.dp,
    testTag: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "secBtnPress",
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.4.dp,
            if (AppColors.isDark) Color.White.copy(alpha = 0.14f) else AppColors.SoftBorder,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (AppColors.isDark) AppColors.CardWhite.copy(alpha = 0.85f) else AppColors.CardWhite,
            contentColor = accentColor,
            disabledContainerColor = AppColors.SoftNeutral,
            disabledContentColor = AppColors.SubtleGrey,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .let { if (testTag != null) it.testTag(testTag) else it },
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    backLabel: String = "Back",
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("top_bar_back"),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(AppColors.CardWhite)
                    .border(1.3.dp, AppColors.SoftBorder, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = backLabel,
                    tint = AppColors.Charcoal,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            text = title,
            fontSize = 18.5.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.3.sp,
            color = AppColors.Charcoal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun PlayerAvatarBadge(
    avatarIndex: Int,
    colorIndex: Int,
    size: Dp = 52.dp,
    highlighted: Boolean = false,
    dimmed: Boolean = false,
    animatePulse: Boolean = true,
) {
    val safeColor = playerColorAt(colorIndex)
    val icon = playerIconAt(avatarIndex)
    val pulse = if (highlighted && animatePulse) {
        val transition = rememberInfiniteTransition(label = "avatarPulse")
        val a by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(950, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulseAlpha",
        )
        a
    } else if (highlighted) 0.65f else 0f

    Box(
        modifier = Modifier
            .size(size)
            .alpha(if (dimmed) 0.36f else 1f),
        contentAlignment = Alignment.Center,
    ) {
        if (highlighted) {
            Box(
                modifier = Modifier
                    .size(size + 10.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(safeColor.copy(alpha = 0.42f * pulse), Color.Transparent),
                        ),
                    ),
            )
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(safeColor.copy(alpha = 0.28f), safeColor.copy(alpha = 0.11f)),
                    ),
                )
                .border(if (highlighted) 2.8.dp else 1.8.dp, safeColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = PLAYER_AVATAR_LABELS.getOrNull(avatarIndex.mod(PLAYER_AVATAR_LABELS.size)),
                tint = safeColor,
                modifier = Modifier.size(size * 0.48f),
            )
        }
    }
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.2.sp,
        color = AppColors.MutedGrey,
        modifier = modifier,
    )
}

@Composable
fun SoftPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = AppColors.BlueSurface,
    textColor: Color = AppColors.BlueDark,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = if (AppColors.isDark) textColor.copy(alpha = 0.28f) else Color.Transparent,
                shape = CircleShape,
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SelectPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = AppColors.BlueAccent,
) {
    val selectedTextColor = if (selected && accentColor == AppColors.Charcoal && AppColors.isDark) {
        Color(0xFF0A0D14)
    } else if (selected && accentColor == AppColors.YellowAccent) {
        AppColors.YellowDeep
    } else if (selected) {
        Color.White
    } else {
        AppColors.Charcoal
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) accentColor else AppColors.SoftNeutral,
        border = BorderStroke(
            1.4.dp,
            if (selected) accentColor else AppColors.SoftBorder,
        ),
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = selectedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String? = null,
    enabled: Boolean = true,
    accentColor: Color = AppColors.MintStrong,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.Charcoal,
            )
            if (description != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = AppColors.MutedGrey,
                )
            }
        }
        Switch(
            checked = checked && enabled,
            onCheckedChange = if (enabled) onCheckedChange else null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = if (AppColors.isDark) AppColors.MutedGrey else Color.White,
                uncheckedTrackColor = AppColors.Elevated,
                uncheckedBorderColor = AppColors.SoftBorder,
            ),
        )
    }
}

@Composable
fun LuxuryConfirmDialog(
    open: Boolean,
    title: String,
    body: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    destructive: Boolean = false,
) {
    if (!open) return
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp),
            shape = RoundedCornerShape(26.dp),
            color = AppColors.CardWhite,
            border = BorderStroke(1.5.dp, AppColors.SoftBorder),
            shadowElevation = 20.dp,
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = AppColors.Charcoal,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = body,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = AppColors.MutedGrey,
                )
                Spacer(modifier = Modifier.height(22.dp))
                GoldPrimaryButton(
                    text = confirmText,
                    onClick = onConfirm,
                    color = if (destructive) AppColors.Coral else AppColors.BlueAccent,
                    height = 50.dp,
                    testTag = "dialog_confirm_button",
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxurySecondaryButton(
                    text = cancelText,
                    onClick = onCancel,
                    height = 48.dp,
                    testTag = "dialog_cancel_button",
                )
            }
        }
    }
}
