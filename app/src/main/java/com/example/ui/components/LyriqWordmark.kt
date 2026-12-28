package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.design.MorphFonts
import com.example.domain.models.ThemeConfig

@Composable
fun LyriqWordmark(
    theme: ThemeConfig,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val primaryColor = theme.colors.primaryTextColor.copy(alpha = 0.94f)

    val interactiveModifier = if (onClick != null) {
        modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .semantics {
                role = Role.Button
                contentDescription = "Lyriq. Tap to open Echo listening story."
            }
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .testTag("lyriq_wordmark")
    } else {
        modifier.testTag("lyriq_wordmark")
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = interactiveModifier
    ) {
        LyriqLogo(
            color = primaryColor,
            accent = theme.colors.activeAccentColor,
            modifier = Modifier.width(66.dp)
        )
        if (theme.visibility.showCreatorCredit) {
            Spacer(modifier = Modifier.height(2.5.dp))
            Text(
                text = "by akhil",
                fontFamily = MorphFonts.PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 9.5.sp,
                letterSpacing = 1.2.sp,
                color = theme.colors.secondaryTextColor.copy(alpha = 0.60f),
                maxLines = 1,
                modifier = Modifier.testTag("lyriq_creator_credit")
            )
        }
    }
}

/** Custom lettering with a theme-aware full stop. All dimensions use the SVG viewBox. */
@Composable
fun LyriqLogo(
    color: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(R.drawable.lyriq_word),
        contentDescription = stringResource(R.string.app_name),
        colorFilter = ColorFilter.tint(color),
        alignment = Alignment.CenterStart,
        modifier = modifier
            .aspectRatio(147f / 62f)
            .drawBehind {
                val unit = size.width / 147f
                drawCircle(accent, 5.7f * unit, Offset(140.7f * unit, 41.5f * unit))
            }
    )
}
