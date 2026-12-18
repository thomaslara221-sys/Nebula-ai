package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NebulaModel
import com.example.ui.theme.CyberAlert
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MistBlue
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.VoidBlack

@Composable
fun PromptComposerBar(
    promptText: String,
    selectedModel: NebulaModel,
    attachedImages: List<Uri>,
    isGenerating: Boolean,
    isExhausted: Boolean,
    onPromptChange: (String) -> Unit,
    onPlusClick: () -> Unit,
    onSendClick: () -> Unit,
    onRemoveImage: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val canSend = !isGenerating &&
        !isExhausted &&
        (promptText.isNotBlank() || attachedImages.isNotEmpty())

    Surface(
        color = ObsidianSurface.copy(alpha = 0.94f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                if (isExhausted) CyberAlert.copy(alpha = 0.55f) else NeonCyan.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Attached image previews
                AnimatedVisibility(visible = attachedImages.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(attachedImages, key = { it.toString() }) { uri ->
                            Box(modifier = Modifier.size(72.dp)) {
                                UriImageThumbnail(
                                    uri = uri,
                                    contentDescription = "Imagen adjunta",
                                    modifier = Modifier
                                        .size(64.dp)
                                        .align(Alignment.BottomStart)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = 1.dp,
                                            color = NeonCyan.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                )
                                // 48.dp touch target around remove icon
                                IconButton(
                                    onClick = { onRemoveImage(uri) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .testTag("remove_image_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(VoidBlack)
                                            .border(1.dp, NeonCyan, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(id = R.string.cd_remove_image),
                                            tint = IceWhite,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active model micro-row (tappable to open the + menu)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onPlusClick)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedModel == NebulaModel.RHYSON_35) {
                                Icons.Rounded.AutoAwesome
                            } else {
                                Icons.Rounded.Bolt
                            },
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = selectedModel.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Text(
                            text = "• ${selectedModel.tag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistBlue
                        )
                    }
                }

                // Main input capsule
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(CyberSlate)
                        .border(
                            width = 1.2.dp,
                            color = if (isExhausted) {
                                CyberAlert.copy(alpha = 0.6f)
                            } else {
                                NeonCyan.copy(alpha = 0.45f)
                            },
                            shape = RoundedCornerShape(26.dp)
                        )
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left '+' button for images & model selector (48.dp touch target)
                    IconButton(
                        onClick = onPlusClick,
                        modifier = Modifier.testTag("plus_menu_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue.copy(alpha = 0.16f))
                                .border(
                                    width = 1.dp,
                                    color = NeonCyan.copy(alpha = 0.75f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(id = R.string.cd_plus_menu),
                                tint = NeonCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (promptText.isEmpty()) {
                            Text(
                                text = stringResource(
                                    id = if (isExhausted) {
                                        R.string.prompt_exhausted_placeholder
                                    } else {
                                        R.string.prompt_placeholder
                                    }
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSteel
                            )
                        }
                        BasicTextField(
                            value = promptText,
                            onValueChange = onPromptChange,
                            enabled = !isExhausted,
                            maxLines = 4,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = IceWhite),
                            cursorBrush = SolidColor(NeonCyan),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = { if (canSend) onSendClick() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prompt_input")
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Neon Send button (48.dp touch target)
                    IconButton(
                        onClick = onSendClick,
                        enabled = canSend,
                        modifier = Modifier.testTag("send_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canSend) {
                                        Brush.linearGradient(listOf(NeonCyan, ElectricBlue))
                                    } else {
                                        Brush.linearGradient(
                                            listOf(
                                                MutedSteel.copy(alpha = 0.25f),
                                                MutedSteel.copy(alpha = 0.25f)
                                            )
                                        )
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(id = R.string.cd_send_prompt),
                                tint = if (canSend) VoidBlack else MutedSteel,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
