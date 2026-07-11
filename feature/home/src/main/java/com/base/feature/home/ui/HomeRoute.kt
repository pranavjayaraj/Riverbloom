package com.base.feature.home.ui

import android.widget.Toast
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.base.core.designsystem.RbColors
import com.base.core.designsystem.RbShieldIcon
import com.base.core.designsystem.RbType
import com.base.core.designsystem.RbWaveMark
import com.base.feature.home.HomeState
import com.base.feature.home.HomeViewModel
import com.base.feature.home.navigation.HomeIntent
import com.base.feature.home.navigation.HomeSideEffect

@Composable
fun HomeRoute(
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.container.stateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.container.sideEffectFlow) {
        viewModel.container.sideEffectFlow.collect { effect ->
            when (effect) {
                is HomeSideEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    HomeScreen(
        state = state,
        onIntent = viewModel::handleHomeIntent,
    )
}

@Composable
fun HomeScreen(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RbColors.surface)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 30.dp)
            .padding(top = 34.dp, bottom = 26.dp),
    ) {
        BrandButton()

        Spacer(Modifier.height(26.dp))

        Text(
            text = "RIVERBLOOM",
            style = RbType.brand,
            color = RbColors.primary,
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "See the habits\nyou can't see.",
            style = RbType.heroTitle,
            color = RbColors.primary,
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Riverbloom reads your day and reflects it back — gently. No streaks, no scores, no scolding.",
            style = RbType.body,
            color = RbColors.ink,
            modifier = Modifier.width(300.dp),
        )

        Spacer(Modifier.weight(1f))

        PermissionCard()

        Spacer(Modifier.height(24.dp))

        GrantButton(onClick = { onIntent(HomeIntent.NavigateToInsights) })

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Just looking? Try demo mode",
            style = RbType.demoLink.copy(textDecoration = TextDecoration.Underline),
            color = RbColors.inkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable { onIntent(HomeIntent.NavigateToInsights) }
                .padding(vertical = 10.dp),
        )
    }
}

@Composable
private fun BrandButton() {
    val transition = rememberInfiniteTransition(label = "drift")
    val dy by transition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dy",
    )
    Box(
        modifier = Modifier
            .graphicsLayer { translationY = dy }
            .size(80.dp)
            .shadow(14.dp, RoundedCornerShape(percent = 50), clip = false)
            .clip(RoundedCornerShape(percent = 50))
            .background(RbColors.primary),
        contentAlignment = Alignment.Center,
    ) {
        RbWaveMark(
            modifier = Modifier.size(40.dp, 34.dp),
            topTint = RbColors.sage,
            bottomTint = RbColors.surface,
        )
    }
}

@Composable
private fun PermissionCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(24.dp), clip = false)
            .clip(RoundedCornerShape(24.dp))
            .background(RbColors.white)
            .padding(horizontal = 22.dp, vertical = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RbColors.sageBg),
                contentAlignment = Alignment.Center,
            ) {
                RbShieldIcon(modifier = Modifier.size(17.dp), tint = RbColors.primary)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Why usage access?",
                style = RbType.permTitle,
                color = RbColors.primary,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "To notice your patterns, Riverbloom needs to see when apps open and close. " +
                "Everything stays on your phone — only an anonymous daily summary is ever shared.",
            style = RbType.permBody,
            color = RbColors.ink,
        )
    }
}

@Composable
private fun GrantButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(12.dp, RoundedCornerShape(29.dp), clip = false)
            .clip(RoundedCornerShape(29.dp))
            .background(RbColors.primary)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Grant usage access",
            style = RbType.cta,
            color = RbColors.textOnPrimary,
        )
    }
}
