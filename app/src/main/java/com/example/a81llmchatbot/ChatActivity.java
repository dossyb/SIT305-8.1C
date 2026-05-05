package com.example.a81llmchatbot;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

public class ChatActivity extends AppCompatActivity {

    private ChatViewModel viewModel;
    private MessageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        String username = getIntent().getStringExtra("username");
        if (username == null) username = "User";

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageAdapter(this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this, new ChatViewModel.Factory(getApplication(), username)).get(ChatViewModel.class);

        viewModel.getAllMessages().observe(this, messages -> {
            adapter.setMessages(messages);
            recyclerView.scrollToPosition(Math.max(0, messages.size() - 1));
        });

        EditText input = findViewById(R.id.input_text);
        Button sendButton = findViewById(R.id.send_button);

        sendButton.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (TextUtils.isEmpty(text)) return;
            viewModel.sendUserMessage(text);
            input.setText("");
        });
    }
}

