# Let's Chat

The "Let's Chat" LLM chatbot app is a Java-based Android messaging app that allows user to log in with a username and chat with an AI assistant powered by Google AI Studio. The app uses a simple Messenger/WhatsApp style chat interface and stores previous conversations locally using a Room database.

## Features

### AI Chat Interface
- Standard messaging layout with user messages on the right and AI responses on the left
- Messages get sent to the Gemini backend and are then displayed in the conversation

### Chat History Persistence
- Chat messages are stored locally using Room persistence
- Previous conversations remain available after app restarts
- Support the offline viewing of stored message history

### Timestamp Visibility
- Each message bubble includes a timestamp
- Each timestamp is shown directly in the chat for easy reading
- Tracks when each user prompt and AI reply was sent
