package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ChatMessageItem
import com.example.ui.components.CyberpunkCanvasBackground
import com.example.ui.components.FirebaseLiveStatusPill
import com.example.ui.components.NebulaTopBar
import com.example.ui.components.NebulaTypingIndicator
import com.example.ui.components.NebulaWelcomeHero
import com.example.ui.components.PlusActionModelSheet
import com.example.ui.components.PromptComposerBar
import com.example.ui.components.QuotaPlansSheet
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.IceWhite
import com.example.ui.theme.NeonCyan
import com.example.viewmodel.NebulaViewModel

@Composable
fun NebulaAiScreen(
    viewModel: NebulaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(
            maxItems = NebulaViewModel.MAX_ATTACHED_IMAGES
        )
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onAddAttachedImages(uris)
        }
    }

    val awaitingFirstChunk = state.isGenerating &&
        state.messages.lastOrNull()?.role != com.example.model.ChatRole.ASSISTANT
    val lastMessageLength = state.messages.lastOrNull()?.text?.length ?: 0
    LaunchedEffect(state.messages.size, awaitingFirstChunk, lastMessageLength) {
        val totalItems = state.messages.size + if (awaitingFirstChunk) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    LaunchedEffect(state.snackMessage) {
        state.snackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.onClearSnackMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CyberpunkCanvasBackground()

        Column(modifier = Modifier.fillMaxSize()) {
            NebulaTopBar(
                quota = state.quota,
                onQuotaClick = { viewModel.onToggleQuotaSheet(true) },
                onNewChatClick = viewModel::onStartNewConversation
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                ) {
                    FirebaseLiveStatusPill()

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (state.messages.isEmpty()) {
                            item(key = "welcome_hero") {
                                NebulaWelcomeHero(
                                    selectedModel = state.selectedModel,
                                    onSuggestionClick = viewModel::onUseSuggestion
                                )
                            }
                        } else {
                            items(
                                items = state.messages,
                                key = { it.id }
                            ) { message ->
                                ChatMessageItem(
                                    message = message,
                                    onOpenPlansClick = { viewModel.onToggleQuotaSheet(true) }
                                )
                            }
                        }

                        if (awaitingFirstChunk) {
                            item(key = "typing_indicator") {
                                NebulaTypingIndicator(model = state.selectedModel)
                            }
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CyberSlate,
                        contentColor = IceWhite,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = NeonCyan.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp)
                        )
                    )
                }
            }

            PromptComposerBar(
                promptText = state.promptText,
                selectedModel = state.selectedModel,
                attachedImages = state.attachedImages,
                isGenerating = state.isGenerating,
                isExhausted = state.quota.isExhausted,
                onPromptChange = viewModel::onPromptChanged,
                onPlusClick = { viewModel.onTogglePlusSheet(true) },
                onSendClick = viewModel::onSendPrompt,
                onRemoveImage = viewModel::onRemoveAttachedImage,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (state.showPlusSheet) {
        PlusActionModelSheet(
            selectedModel = state.selectedModel,
            onDismiss = { viewModel.onTogglePlusSheet(false) },
            onAttachImageClick = {
                viewModel.onTogglePlusSheet(false)
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onSelectModel = viewModel::onSelectModel
        )
    }

    if (state.showQuotaSheet) {
        QuotaPlansSheet(
            quota = state.quota,
            onDismiss = { viewModel.onToggleQuotaSheet(false) },
            onResetDemoQuota = viewModel::onResetWeeklyQuotaDemo
        )
    }
}
