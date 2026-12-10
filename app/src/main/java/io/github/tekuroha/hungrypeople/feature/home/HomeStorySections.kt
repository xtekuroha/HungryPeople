package io.github.tekuroha.hungrypeople.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.tekuroha.hungrypeople.R
import io.github.tekuroha.hungrypeople.core.designsystem.component.TextAction
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing

@Composable
fun StorySection(onOpenAbout: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xl)) {
        Image(
            painter = painterResource(R.drawable.img_about),
            contentDescription = "The dining room at Hungry People",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(14.dp))
        )
        Spacer(Modifier.height(18.dp))
        Text("THE ROOM", color = BrandColors.SignatureGold, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(6.dp))
        Text("A little theatre, no rush.", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Low light, open fire and a dining room that makes it easy to stay for one more course.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(10.dp))
        TextAction(
            text = "READ OUR STORY",
            onClick = onOpenAbout
        )
    }
}

@Composable
fun HomeFooterCta(onBook: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrandColors.SignatureGold)
            .padding(horizontal = Spacing.screen, vertical = Spacing.xl)
    ) {
        Column {
            Text(
                text = "MAKE AN EVENING OF IT.",
                color = BrandColors.Obsidian,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Reserve a table and let the kitchen take it from there.",
                color = BrandColors.Obsidian.copy(alpha = 0.76f),
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onBook,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandColors.Obsidian,
                    contentColor = BrandColors.SignatureGold
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("RESERVE A TABLE", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
