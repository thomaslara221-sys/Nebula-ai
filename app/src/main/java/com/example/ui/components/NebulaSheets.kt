package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WeeklyQuotaManager
import com.example.model.NebulaModel
import com.example.model.QuotaSlotState
import com.example.model.WeeklyQuotaSnapshot
import com.example.ui.theme.CyberAlert
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.CyberSlateHigh
import com.example.ui.theme.CyberSuccess
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MistBlue
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlusActionModelSheet(
    selectedModel: NebulaModel,
    onDismiss: () -> Unit,
    onAttachImageClick: () -> Unit,
    onSelectModel: (NebulaModel) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = IceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.menu_title),
                style = MaterialTheme.typography.headlineSmall,
                color = IceWhite
            )

            // Attach image action card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(CyberSlateHigh, Color(0xFF09213E))
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = NeonCyan.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(onClick = onAttachImageClick)
                    .padding(16.dp)
                    .testTag("attach_image_option"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NeonCyan.copy(alpha = 0.14f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.menu_attach_image),
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite
                    )
                    Text(
                        text = stringResource(id = R.string.menu_attach_image_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MistBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(id = R.string.menu_models_section),
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan
            )

            NebulaModel.entries.forEach { model ->
                val isSelected = model == selectedModel
                val testTag = if (model == NebulaModel.RHYSON_35) {
                    "model_rhyson_option"
                } else {
                    "model_jss_option"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) CyberSlateHigh else CyberSlate)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                NeonCyan
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectModel(model) }
                        .padding(14.dp)
                        .testTag(testTag),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) {
                                    ElectricBlue.copy(alpha = 0.25f)
                                } else {
                                    ObsidianSurface
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) NeonCyan else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (model == NebulaModel.RHYSON_35) {
                                Icons.Rounded.AutoAwesome
                            } else {
                                Icons.Rounded.Bolt
                            },
                            contentDescription = null,
                            tint = if (isSelected) NeonCyan else MistBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = model.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite
                            )
                            Text(
                                text = model.tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) NeonCyan else MutedSteel
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = model.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MistBlue
                        )
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Modelo seleccionado",
                            tint = NeonCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotaPlansSheet(
    quota: WeeklyQuotaSnapshot,
    onDismiss: () -> Unit,
    onResetDemoQuota: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val remainingMillis = (quota.nextResetMillis - System.currentTimeMillis()).coerceAtLeast(0L)
    val remainingDays = remainingMillis / (24L * 60L * 60L * 1000L)
    val remainingHours = (remainingMillis % (24L * 60L * 60L * 1000L)) / (60L * 60L * 1000L)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = IceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(id = R.string.quota_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = IceWhite
            )
            Text(
                text = stringResource(id = R.string.quota_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MistBlue
            )

            // Reset countdown pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberSlate)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Reinicio automático en ${remainingDays}d ${remainingHours}h",
                    style = MaterialTheme.typography.labelMedium,
                    color = IceWhite
                )
            }

            // Slot #1 card
            QuotaSlotCard(
                label = stringResource(id = R.string.slot_one_label),
                maskedId = WeeklyQuotaManager.SLOT_1_MASKED_ID,
                remaining = quota.slot1Remaining,
                max = quota.slot1Max,
                statusText = when {
                    quota.slot1Remaining > 0 -> stringResource(id = R.string.status_active)
                    else -> stringResource(id = R.string.status_exhausted)
                },
                accentColor = if (quota.slot1Remaining > 0) NeonCyan else CyberAlert
            )

            // Slot #2 card
            QuotaSlotCard(
                label = stringResource(id = R.string.slot_two_label),
                maskedId = WeeklyQuotaManager.SLOT_2_MASKED_ID,
                remaining = quota.slot2Remaining,
                max = quota.slot2Max,
                statusText = when (quota.activeSlot) {
                    QuotaSlotState.SLOT_ONE -> stringResource(id = R.string.status_standby)
                    QuotaSlotState.SLOT_TWO -> stringResource(id = R.string.status_active)
                    QuotaSlotState.EXHAUSTED -> stringResource(id = R.string.status_exhausted)
                },
                accentColor = when (quota.activeSlot) {
                    QuotaSlotState.SLOT_ONE -> MistBlue
                    QuotaSlotState.SLOT_TWO -> CyberAmber
                    QuotaSlotState.EXHAUSTED -> CyberAlert
                }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(id = R.string.plans_section_title),
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan
            )

            PlanTierRow(
                name = "Gratis Semanal",
                detail = "2 cuotas semanales • RHYSON 3.5 & JSS 1.1",
                badge = "ACTUAL",
                accent = CyberSuccess
            )
            PlanTierRow(
                name = "Nebula Pro",
                detail = "Mayor capacidad semanal y prioridad turbo",
                badge = "PRÓXIMAMENTE",
                accent = ElectricBlue
            )
            PlanTierRow(
                name = "Nebula Ultra",
                detail = "Uso extendido para visión y proyectos grandes",
                badge = "PRÓXIMAMENTE",
                accent = NeonCyan
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(
                onClick = onResetDemoQuota,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("reset_quota_demo_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.reset_demo_quota),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun QuotaSlotCard(
    label: String,
    maskedId: String,
    remaining: Int,
    max: Int,
    statusText: String,
    accentColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CyberSlate)
            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = IceWhite
                )
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = maskedId,
                style = MaterialTheme.typography.labelMedium,
                color = MutedSteel
            )
            Text(
                text = "$remaining / $max intentos",
                style = MaterialTheme.typography.labelMedium,
                color = IceWhite
            )
        }

        // Segmented neon bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(max) { index ->
                val filled = index < remaining
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (filled) accentColor else ObsidianSurface
                        )
                )
            }
        }
    }
}

@Composable
private fun PlanTierRow(
    name: String,
    detail: String,
    badge: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CyberSlate)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = IceWhite
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MistBlue
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
    }
}
