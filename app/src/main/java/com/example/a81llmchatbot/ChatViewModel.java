package com.example.a81llmchatbot;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

public class ChatViewModel extends AndroidViewModel {
    private final MessageRepository repository;
    private final String username;

    public ChatViewModel(@NonNull Application application, String username) {
        super(application);
        this.repository = new MessageRepository(application.getApplicationContext());
        this.username = username;
    }

    public LiveData<List<Message>> getAllMessages() {
        return repository.getAllMessages();
    }

    public void sendUserMessage(String text) {
        long ts = System.currentTimeMillis();
        Message userMessage = new Message(username, text, true, ts);
        repository.insertMessage(userMessage);
        // Send to AI and insert response when available
        repository.sendPromptAndInsertResponse(username, text);
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application application;
        private final String username;

        public Factory(Application application, String username) {
            this.application = application;
            this.username = username;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new ChatViewModel(application, username);
        }
    }
}

