package com.vulmo.app.feature.chat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulmo.app.data.DashboardRepository
import com.vulmo.app.data.remote.dto.ChatMessageDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessageDto> = listOf(
        ChatMessageDto(
            role = "assistant",
            content = "Hi! I'm your Vulmo assistant. Ask me about your balance, transfers, or how to improve your VulmoScore.",
        ),
    ),
    val sending: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repo: DashboardRepository,
) : ViewModel() {

    var ui by mutableStateOf(ChatUiState())
        private set

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || ui.sending) return
        val outgoing = ui.messages + ChatMessageDto("user", trimmed)
        ui = ui.copy(messages = outgoing, sending = true, error = null)
        viewModelScope.launch {
            repo.chat(outgoing)
                .onSuccess { reply ->
                    ui = ui.copy(
                        messages = ui.messages + ChatMessageDto("assistant", reply),
                        sending = false,
                    )
                }
                .onFailure { ui = ui.copy(sending = false, error = it.message) }
        }
    }
}
