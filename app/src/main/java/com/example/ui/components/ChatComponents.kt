package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChatMessage
import com.example.model.ChatRole
import com.example.model.NebulaModel
import com.example.ui.theme.CyberAlert
import com.example.ui.theme.CyberAlertSurface
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.CyberSlateHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MistBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianSurface

@Composable
fun FirebaseLiveStatusPill(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(CyberSlate.copy(alpha = 0.85f))
                .border(
                    width = 1.dp,
                    color = NeonCyan.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(com.example.ui.theme.CyberSuccess)
            )
            Text(
                text = stringResource(id = R.string.live_status_badge),
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NebulaWelcomeHero(
    selectedModel: NebulaModel,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "logo_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val suggestions = listOf(
        "¿Quién eres y quién es tu creador?",
        "Dame un concepto de app cyberpunk",
        "Ayúdame con estructura de código Kotlin"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(124.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .alpha(glowAlpha)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = 0.38f),
                                ElectricBlue.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(NeonCyan, ElectricBlue, NeonCyan)
                        ),
                        shape = CircleShape
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.nebula_hub_logo),
                    contentDescription = stringResource(id = R.string.cd_nebula_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(96.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = stringResource(id = R.string.welcome_title),
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            color = IceWhite
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(id = R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MistBlue
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Active model badge
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(CyberSlate)
                .border(
                    width = 1.dp,
                    color = NeonCyan.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (selectedModel == NebulaModel.RHYSON_35) {
                    Icons.Rounded.AutoAwesome
                } else {
                    Icons.Rounded.Bolt
                },
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${selectedModel.displayName} • ${selectedModel.tag}",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            suggestions.forEach { prompt ->
                Surface(
                    color = CyberSlate,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSuggestionClick(prompt) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = IceWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    onOpenPlansClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (message.role) {
        ChatRole.USER -> UserMessageBubble(message = message, modifier = modifier)
        ChatRole.ASSISTANT -> AssistantMessageBubble(message = message, modifier = modifier)
        ChatRole.SYSTEM_SWITCH -> SystemSwitchCard(message = message, modifier = modifier)
        ChatRole.SYSTEM_EXHAUSTED -> SystemExhaustedCard(
            message = message,
            onOpenPlansClick = onOpenPlansClick,
            modifier = modifier
        )
        ChatRole.SYSTEM_ERROR -> SystemErrorCard(
            message = message,
            modifier = modifier
        )
    }
}

@Composable
private fun UserMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 4.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 18.dp
                    )
                )
                .background(
                    Brush.linearGradient(
                        listOf(CyberSlateHigh, Color(0xFF0A2242))
                    )
                )
                .border(
                    width = 1.dp,
                    color = ElectricBlue.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 4.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 18.dp
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (message.attachedImages.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    message.attachedImages.take(4).forEach { uri ->
                        UriImageThumbnail(
                            uri = uri,
                            contentDescription = "Imagen enviada",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = 1.dp,
                                    color = NeonCyan.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        )
                    }
                }
            }

            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = IceWhite
            )

            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                message.model?.let { model ->
                    Text(
                        text = model.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan.copy(alpha = 0.8f)
                    )
                }
                message.slotUsed?.let { slot ->
                    Text(
                        text = "• ${slot.badgeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistBlue.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = NeonCyan.copy(alpha = 0.8f),
                    shape = CircleShape
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.nebula_hub_logo),
                contentDescription = stringResource(id = R.string.cd_nebula_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 320.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 18.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 18.dp
                    )
                )
                .background(ObsidianSurface.copy(alpha = 0.94f))
                .border(
                    width = 1.dp,
                    color = NeonCyan.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 18.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 18.dp
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "NEBULA AI",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan
                )
                message.model?.let { model ->
                    Text(
                        text = "• ${model.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistBlue
                    )
                }
            }

            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = IceWhite
            )

            if (message.isSampleResponse) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElectricBlue.copy(alpha = 0.12f))
                        .border(
                            width = 1.dp,
                            color = ElectricBlue.copy(alpha = 0.32f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.sample_response_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemSwitchCard(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CyberAmber.copy(alpha = 0.1f))
            .border(
                width = 1.dp,
                color = CyberAmber.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.SwapHoriz,
            contentDescription = null,
            tint = CyberAmber,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodySmall,
            color = IceWhite
        )
    }
}

@Composable
private fun SystemExhaustedCard(
    message: ChatMessage,
    onOpenPlansClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CyberAlertSurface)
            .border(
                width = 1.5.dp,
                color = CyberAlert.copy(alpha = 0.8f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = CyberAlert,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(id = R.string.free_plan_exhausted_title),
                style = MaterialTheme.typography.titleMedium,
                color = CyberAlert
            )
        }

        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium,
            color = IceWhite
        )

        OutlinedButton(
            onClick = onOpenPlansClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(
                text = "Ver planes y reinicio semanal",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun SystemErrorCard(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CyberAlertSurface)
            .border(
                width = 1.dp,
                color = CyberAlert.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = CyberAlert,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(id = R.string.error_card_title),
                style = MaterialTheme.typography.titleSmall,
                color = CyberAlert
            )
        }

        Text(
            text = message.text,
            style = MaterialTheme.typography.bodySmall,
            color = IceWhite
        )
    }
}

@Composable
fun NebulaTypingIndicator(
    model: NebulaModel,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "typing_dots")
    val dot1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "dot1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 150), RepeatMode.Reverse),
        label = "dot2"
    )
    val dot3 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 300), RepeatMode.Reverse),
        label = "dot3"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .border(1.dp, NeonCyan.copy(alpha = 0.7f), CircleShape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.nebula_hub_logo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianSurface)
                .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${model.displayName} procesando",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(dot1)
                    .clip(CircleShape)
                    .background(NeonCyan)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(dot2)
                    .clip(CircleShape)
                    .background(NeonCyan)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(dot3)
                    .clip(CircleShape)
                    .background(NeonCyan)
            )
        }
    }
}
