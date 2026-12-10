package io.github.tekuroha.hungrypeople.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tekuroha.hungrypeople.R
import io.github.tekuroha.hungrypeople.core.designsystem.component.PrimaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.component.SecondaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo
import io.github.tekuroha.hungrypeople.core.model.RestaurantStatus
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeHero(
    status: RestaurantStatus,
    onBook: () -> Unit,
    onMenu: () -> Unit
) {
    val compactHeight = LocalConfiguration.current.screenHeightDp < 600
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val wide = maxWidth >= 700.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(
                    min = when {
                        wide -> 260.dp
                        compactHeight -> 360.dp
                        else -> 470.dp
                    }
                )
        ) {
            Image(
                painter = painterResource(R.drawable.bg_slider),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.78f),
                                Color.Black.copy(alpha = 0.24f),
                                BrandColors.Obsidian.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = Spacing.screen, vertical = if (wide) Spacing.sm else Spacing.md)
            ) {
                HomeWordmark()
                if (wide) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroCopy(
                            modifier = Modifier.weight(1f),
                            compact = true
                        )
                        Spacer(Modifier.width(28.dp))
                        Column(
                            modifier = Modifier.widthIn(min = 250.dp, max = 300.dp)
                        ) {
                            RestaurantStatusPill(status)
                            Spacer(Modifier.height(12.dp))
                            PrimaryButton(
                                text = "RESERVE A TABLE",
                                onClick = onBook,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            SecondaryButton(
                                text = "MENU",
                                onClick = onMenu,
                                onDarkBackground = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(if (compactHeight) 22.dp else 62.dp))
                    HeroCopy(compact = compactHeight)
                    Spacer(Modifier.height(22.dp))
                    RestaurantStatusPill(status)
                    Spacer(Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryButton(
                            text = "RESERVE A TABLE",
                            onClick = onBook,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = "MENU",
                            onClick = onMenu,
                            onDarkBackground = true,
                            modifier = Modifier.weight(0.55f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCopy(compact: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = "MODERN DINING",
            color = BrandColors.SignatureGold,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 2.4.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "A TABLE FOR\nTHE EVENING.",
            color = Color.White,
            style = if (compact) {
                MaterialTheme.typography.displaySmall
            } else {
                MaterialTheme.typography.displayMedium
            },
            lineHeight = if (compact) 40.sp else 46.sp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Seasonal plates, warm service and a room built for staying a little longer.",
            color = BrandColors.OnDarkMuted,
            style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth(0.92f)
        )
    }
}

@Composable
private fun HomeWordmark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.ic_anchor),
            contentDescription = null,
            modifier = Modifier.size(32.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = RestaurantInfo.shortName,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 2.2.sp
        )
    }
}

@Composable
private fun RestaurantStatusPill(status: RestaurantStatus) {
    val isOpen = status is RestaurantStatus.Open
    val label = if (isOpen) "OPEN NOW" else "CLOSED"
    val detail = when (status) {
        is RestaurantStatus.Open -> "until ${status.until.format(timeFormatter)}"
        is RestaurantStatus.Closed -> "opens ${status.nextOpening.format(timeFormatter)}"
    }
    Surface(
        color = Color.Black.copy(alpha = 0.46f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isOpen) BrandColors.SignatureGold else BrandColors.MutedStone)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$label · $detail",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
fun OpeningStatusStrip(status: RestaurantStatus, onCall: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screen, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = when (status) {
                    is RestaurantStatus.Open -> "Kitchen open until ${status.until.format(timeFormatter)}"
                    is RestaurantStatus.Closed -> "Next service ${status.nextOpening.format(dayTimeFormatter)}"
                },
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Mon–Fri 8–10 PM · Sat–Sun 8 PM–3 AM",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Surface(
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
                .clickable(role = Role.Button, onClick = onCall)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_phone),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("CALL", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
private val dayTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM · h:mm a", Locale.ENGLISH)
