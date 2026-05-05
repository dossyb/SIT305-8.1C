package com.example.a81llmchatbot;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText usernameInput = findViewById(R.id.username_input);
        Button goButton = findViewById(R.id.go_button);

        goButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            if (username.isEmpty()) {
                usernameInput.setError("Please enter a username");
                return;
            }
            Intent intent = new Intent(LoginActivity.this, ChatActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });
    }
}

