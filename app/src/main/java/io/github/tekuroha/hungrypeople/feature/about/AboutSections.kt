package io.github.tekuroha.hungrypeople.feature.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.tekuroha.hungrypeople.R
import io.github.tekuroha.hungrypeople.core.common.openDialer
import io.github.tekuroha.hungrypeople.core.designsystem.component.PrimaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.component.SectionHeader
import io.github.tekuroha.hungrypeople.core.designsystem.component.TextAction
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo

@Composable
fun AboutHero() {
    val compactHeight = LocalConfiguration.current.screenHeightDp < 600
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compactHeight) 220.dp else 360.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.img_about),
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
                            Color.Black.copy(alpha = 0.18f),
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(Spacing.screen)
        ) {
            Text("OUR STORY", color = BrandColors.SignatureGold, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                "A little room,\na long evening.",
                color = Color.White,
                style = MaterialTheme.typography.displaySmall
            )
        }
    }
}

@Composable
fun AboutIntro() {
    Column(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xl)) {
        SectionHeader(
            eyebrow = "THE IDEA",
            title = "Generous plates. No hurry.",
            supportingText = "Hungry People is built around the kind of dinner that starts with one plate and ends with another bottle. The room is warm, the menu is broad and the service is there when you need it."
        )
    }
}

@Composable
fun EditorialStorySection() {
    Column(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xl)) {
        SectionHeader(
            eyebrow = "THE KITCHEN",
            title = "Familiar food, a little more considered.",
            supportingText = "The kitchen keeps the comfort of a neighbourhood restaurant while giving every plate a clear point of view."
        )
        Spacer(Modifier.height(20.dp))
        Image(
            painter = painterResource(R.drawable.img_our_team),
            contentDescription = "A chef plating a dish in the kitchen",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(14.dp))
        )
    }
}

@Composable
fun GallerySection() {
    val images = listOf(
        R.drawable.img_slider_1,
        R.drawable.img_slider_2,
        R.drawable.img_slider_3,
        R.drawable.img_slider_4
    )
    Column(modifier = Modifier.padding(top = Spacing.xl, bottom = Spacing.xl)) {
        SectionHeader(
            eyebrow = "THE ROOM",
            title = "A look around.",
            supportingText = "Low light, open fire and a table that feels like it is yours for the evening.",
            modifier = Modifier.padding(horizontal = Spacing.screen)
        )
        Spacer(Modifier.height(18.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.screen),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(images) { image ->
                Image(
                    painter = painterResource(image),
                    contentDescription = "Hungry People dining room",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(230.dp)
                        .height(280.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
        }
    }
}

@Composable
fun PrivateEventsSection() {
    val context = LocalContext.current
    Column(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xl)) {
        SectionHeader(
            eyebrow = "PRIVATE EVENTS",
            title = "A table for your people.",
            supportingText = "For a celebration, a small reception or a team dinner, call us and we will help shape the evening."
        )
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(
                painter = painterResource(R.drawable.img_private_events_1),
                contentDescription = "A table set for a private event",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .height(180.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Image(
                painter = painterResource(R.drawable.img_private_events_2),
                contentDescription = "A private dining setting",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .height(180.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        }
        Spacer(Modifier.height(10.dp))
        TextAction(
            text = "CALL ${RestaurantInfo.phoneDisplay}",
            onClick = { context.openDialer(RestaurantInfo.phoneDial) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun HoursAndContactSection(onBook: () -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xl)) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("COME BY", color = BrandColors.SignatureGold, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                Text("Mon–Fri · 8 PM–10 PM", style = MaterialTheme.typography.titleMedium)
                Text("Sat–Sun · 8 PM–3 AM", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Reservations are requests and are confirmed by the restaurant.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(10.dp))
                TextAction(
                    text = "CALL ${RestaurantInfo.phoneDisplay}",
                    onClick = { context.openDialer(RestaurantInfo.phoneDial) }
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            text = "RESERVE A TABLE",
            onClick = onBook,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Portfolio concept · restaurant, menu and contact details are illustrative sample content.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
