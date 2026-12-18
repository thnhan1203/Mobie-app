package vn.edu.vlsc.lab8a_gemini_chat_25001115586

data class ChatMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val isUser: Boolean
)
