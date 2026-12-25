package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.ItemRarity
import com.example.model.TimeOfDay
import com.example.model.WeatherType
import com.example.ui.theme.ArcaneSapphire
import com.example.ui.theme.EmeraldRelic
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RaritySSR
import com.example.ui.theme.RaritySuperRare
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

fun rarityColor(rarity: ItemRarity): Color = when (rarity) {
    ItemRarity.R -> RarityRare
    ItemRarity.SR -> RaritySuperRare
    ItemRarity.SSR -> RaritySSR
    ItemRarity.MYTHIC -> RarityMythic
}

fun formatNumber(value: Long): String = when {
    value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000.0)
    value >= 10_000 -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}

@Composable
fun WarWorldAssetImage(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun RoyalCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) RoyalGold else ObsidianBorder,
        ),
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianSurfaceHigh.copy(alpha = 0.94f),
                            ObsidianSurfaceElevated.copy(alpha = 0.96f),
                        )
                    )
                )
                .padding(14.dp),
            content = content,
        )
    }
}

@Composable
fun GoldActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RoyalGold,
            contentColor = TextOnGold,
            disabledContainerColor = ObsidianBorder,
            disabledContentColor = TextSecondary,
        ),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ResourcePill(
    icon: ImageVector,
    tint: Color,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = ObsidianBg.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, GoldBorderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun RarityBadge(rarity: ItemRarity) {
    val c = rarityColor(rarity)
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = c.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, c.copy(alpha = 0.7f)),
    ) {
        Text(
            text = rarity.name,
            style = MaterialTheme.typography.labelSmall,
            color = c,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(listOf(RoyalGoldDeep.copy(alpha = 0.4f), ArcaneSapphire.copy(alpha = 0.25f)))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = RoyalGoldSoft, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = RoyalGoldSoft,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
fun DynamicAtmosphereOverlay(
    weather: WeatherType,
    timeOfDay: TimeOfDay,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "atmosphere")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "weather_phase",
    )

    val tint = when (timeOfDay) {
        TimeOfDay.DAWN -> Color(0x28FF9E6D)
        TimeOfDay.DAY -> Color(0x14FFE699)
        TimeOfDay.DUSK -> Color(0x33C8323B)
        TimeOfDay.NIGHT -> Color(0x550A1430)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = tint)
        val w = size.width
        val h = size.height
        when (weather) {
            WeatherType.STORM -> {
                for (i in 0 until 24) {
                    val xBase = ((i * 73) % 100) / 100f * w
                    val yProgress = (phase + (i * 0.13f)) % 1f
                    val y = yProgress * h
                    drawLine(
                        color = ArcaneSapphire.copy(alpha = 0.45f),
                        start = Offset(xBase, y),
                        end = Offset(xBase - 12f, y + 34f),
                        strokeWidth = 2.2f,
                    )
                }
            }
            WeatherType.SNOW -> {
                for (i in 0 until 22) {
                    val x = (((i * 47) % 100) / 100f * w) + sin((phase + i) * 6.28f) * 14f
                    val y = ((phase + i * 0.09f) % 1f) * h
                    drawCircle(
                        color = Color.White.copy(alpha = 0.65f),
                        radius = 2.5f + (i % 3),
                        center = Offset(x, y),
                    )
                }
            }
            WeatherType.MIST -> {
                for (i in 0 until 5) {
                    val x = ((phase * 0.4f + i * 0.25f) % 1.2f - 0.1f) * w
                    val y = h * (0.2f + i * 0.16f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(x, y),
                            radius = w * 0.35f,
                        ),
                        center = Offset(x, y),
                        radius = w * 0.35f,
                    )
                }
            }
            WeatherType.SUNNY -> {
                for (i in 0 until 12) {
                    val angle = (phase + i * 0.17f) * 6.283f
                    val x = (((i * 31) % 100) / 100f * w) + cos(angle) * 8f
                    val y = (((i * 53) % 100) / 100f * h) + sin(angle) * 8f
                    drawCircle(
                        color = RoyalGoldSoft.copy(alpha = 0.38f),
                        radius = 2.5f + (i % 2),
                        center = Offset(x, y),
                    )
                }
            }
        }
    }
}

@Composable
fun StatusChip(
    label: String,
    color: Color = EmeraldRelic,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
