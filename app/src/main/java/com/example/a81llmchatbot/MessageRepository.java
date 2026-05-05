package com.example.a81llmchatbot;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MessageRepository {
    private final MessageDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final OkHttpClient client = new OkHttpClient();
    private final String apiKey;

    public MessageRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.dao = db.messageDao();
        this.apiKey = BuildConfig.GOOGLE_AI_API_KEY;
    }

    public LiveData<java.util.List<Message>> getAllMessages() {
        return dao.getAllMessages();
    }

    public void insertMessage(Message message) {
        executor.execute(() -> dao.insert(message));
    }

    public void sendPromptAndInsertResponse(String username, String prompt) {
        executor.execute(() -> {
            try {
                String responseText = callAiApi(prompt);
                if (responseText == null) responseText = "(no response)";
                Message aiMessage = new Message(username, responseText, false, System.currentTimeMillis());
                dao.insert(aiMessage);
            } catch (Exception e) {
                Log.e("MessageRepo", "AI request failed", e);
                Message err = new Message(username, "Error: " + e.getMessage(), false, System.currentTimeMillis());
                dao.insert(err);
            }
        });
    }

    private String callAiApi(String prompt) throws IOException {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite-preview:generateContent";
        if (apiKey != null && !apiKey.isEmpty()) {
            url = url + "?key=" + Uri.encode(apiKey);
        }

        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        Gson gson = new Gson();

        java.util.Map<String, Object> body = new java.util.HashMap<>();
        java.util.List<java.util.Map<String, Object>> contents = new java.util.ArrayList<>();
        java.util.Map<String, Object> content = new java.util.HashMap<>();
        content.put("role", "user");
        java.util.List<java.util.Map<String, Object>> parts = new java.util.ArrayList<>();
        java.util.Map<String, Object> part = new java.util.HashMap<>();
        part.put("text", prompt);
        parts.add(part);
        content.put("parts", parts);
        contents.add(content);
        body.put("contents", contents);

        java.util.Map<String, Object> generationConfig = new java.util.HashMap<>();
        generationConfig.put("temperature", 0.2);
        generationConfig.put("maxOutputTokens", 512);
        body.put("generationConfig", generationConfig);

        String jsonBody = gson.toJson(body);

        Request request = new Request.Builder().url(url).post(RequestBody.create(jsonBody, JSON)).build();

        try (Response response = client.newCall(request).execute()) {
            String respBody = response.body() != null ? response.body().string() : null;
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response + " body=" + respBody);
            }

            if (respBody == null) return null;

            try {
                com.google.gson.JsonObject root = gson.fromJson(respBody, com.google.gson.JsonObject.class);
                if (root != null && root.has("candidates")) {
                    com.google.gson.JsonArray cands = root.getAsJsonArray("candidates");
                    if (cands != null && !cands.isEmpty()) {
                        com.google.gson.JsonObject firstCandidate = cands.get(0).getAsJsonObject();
                        com.google.gson.JsonObject contentObj = firstCandidate.getAsJsonObject("content");
                        if (contentObj != null && contentObj.has("parts")) {
                            com.google.gson.JsonArray partsArray = contentObj.getAsJsonArray("parts");
                            if (partsArray != null && !partsArray.isEmpty()) {
                                com.google.gson.JsonObject firstPart = partsArray.get(0).getAsJsonObject();
                                if (firstPart.has("text")) return firstPart.get("text").getAsString();
                            }
                        }
                    }
                }
            } catch (Exception e) {
                Log.e("MessageRepo", "Failed to parse AI response", e);
            }

            return respBody;
        }
    }
}

