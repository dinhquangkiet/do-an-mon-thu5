package com.example.travelling.api;

import com.example.travelling.BuildConfig;
import com.google.gson.annotations.SerializedName;

public class GeminiRequest {

    private String model;
    private Message[] messages;
    
    @SerializedName("max_tokens")
    private int maxTokens;

    public GeminiRequest(String prompt) {
        this.model = getModel();
        this.messages = new Message[]{
                new Message("user", prompt)
        };
        this.maxTokens = 4096;
    }

    public GeminiRequest(Message[] messages) {
        this.model = getModel();
        this.messages = messages;
        this.maxTokens = 4096;
    }

    public GeminiRequest(String model, Message[] messages) {
        this.model = model;
        this.messages = messages;
        this.maxTokens = 4096;
    }

    private static String getModel() {
        String configured = BuildConfig.OPENROUTER_MODEL;
        return configured == null || configured.trim().isEmpty()
                ? "qwen/qwen3.6-plus:free"
                : configured.trim();
    }

    public static class Message {
        private String role;
        private String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() {
            return role;
        }

        public String getContent() {
            return content;
        }
    }
}
