package com.base.feature.reflect.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.base.core.designsystem.RiverbloomColors
import com.base.core.designsystem.RiverbloomShapes
import com.base.core.designsystem.RiverbloomType
import com.base.core.designsystem.SectionEyebrow
import com.base.core.designsystem.ShieldIcon
import com.base.core.designsystem.WaveBadge
import com.base.feature.reflect.ReflectConstants
import com.base.feature.reflect.ReflectStrings

/**
 * Stateless Welcome / permission screen. The wave mark drifts gently; the card explains why
 * usage access is needed; the two actions flow up through [onGrant] / [onDemo].
 */
@Composable
fun WelcomeScreen(
    onGrant: () -> Unit,
    onDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val drift by rememberInfiniteTransition(label = "drift").animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(5000), RepeatMode.Reverse),
        label = "driftY",
    )

    Column(
        modifier
            .fillMaxSize()
            .background(RiverbloomColors.WarmOffWhite)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ReflectConstants.screenPaddingH, vertical = 26.dp),
    ) {
        WaveBadge(
            size = ReflectConstants.logoSize,
            modifier = Modifier
                .padding(top = 26.dp, bottom = 26.dp)
                .graphicsLayer { translationY = drift },
        )

        SectionEyebrow(
            text = ReflectStrings.BRAND,
            color = RiverbloomColors.DeepTeal,
            style = RiverbloomType.brandEyebrow,
        )
        Text(
            text = ReflectStrings.WELCOME_TITLE,
            style = RiverbloomType.displayTitle,
            color = RiverbloomColors.DeepTeal,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            text = ReflectStrings.WELCOME_BODY,
            style = RiverbloomType.body,
            color = RiverbloomColors.InkSoft,
            modifier = Modifier.padding(top = 14.dp),
        )

        PermissionCard(modifier = Modifier.padding(top = 26.dp))

        Spacer(Modifier.height(20.dp))

        GrantButton(onGrant = onGrant, modifier = Modifier.padding(top = 6.dp))
        Text(
            text = ReflectStrings.DEMO_CTA,
            style = RiverbloomType.textButton.copy(textDecoration = TextDecoration.Underline),
            color = RiverbloomColors.InkFaint,
            modifier = Modifier
                .padding(top = 12.dp)
                .align(Alignment.CenterHorizontally)
                .clip(RiverbloomShapes.pill)
                .clickable(onClick = onDemo)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun PermissionCard(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(RiverbloomColors.Surface)
            .padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RiverbloomColors.SageMist),
                contentAlignment = Alignment.Center,
            ) {
                ShieldIcon(Modifier.size(17.dp), tint = RiverbloomColors.DeepTeal)
            }
            Text(
                text = ReflectStrings.PERMISSION_TITLE,
                style = RiverbloomType.cardTitle,
                color = RiverbloomColors.DeepTeal,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
        Text(
            text = ReflectStrings.PERMISSION_BODY,
            style = RiverbloomType.cardBody,
            color = RiverbloomColors.InkSoft,
        )
    }
}

@Composable
private fun GrantButton(onGrant: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(ReflectConstants.ctaHeight)
            .clip(RiverbloomShapes.pill)
            .background(RiverbloomColors.DeepTeal)
            .clickable(onClick = onGrant),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = ReflectStrings.GRANT_CTA,
            style = RiverbloomType.cta,
            color = RiverbloomColors.WarmOffWhite,
        )
    }
}
