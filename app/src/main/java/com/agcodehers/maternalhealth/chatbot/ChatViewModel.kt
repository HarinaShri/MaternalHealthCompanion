package com.agcodehers.maternalhealth.chatbot

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ChatMessage(val text: String, val isUser: Boolean, val isLoading: Boolean = false)

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val dialogflowService = DialogflowService(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    init {
        // Initial greeting
        _messages.value = listOf(ChatMessage("Hello! I am your Maternal Health Assistant. How can I help you today?", isUser = false))
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // Add user message
        val currentMessages = _messages.value.toMutableList()
        currentMessages.add(ChatMessage(text, isUser = true))
        
        // Add loading bot message
        currentMessages.add(ChatMessage("", isUser = false, isLoading = true))
        _messages.value = currentMessages

        viewModelScope.launch {
            val responseText = dialogflowService.sendMessage(text)
            
            // Remove loading message and add actual response
            val updatedMessages = _messages.value.toMutableList()
            if (updatedMessages.isNotEmpty() && updatedMessages.last().isLoading) {
                updatedMessages.removeLast() 
            }
            updatedMessages.add(ChatMessage(responseText, isUser = false))
            
            _messages.value = updatedMessages
        }
    }
}
