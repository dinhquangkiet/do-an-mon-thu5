package com.example.travelling.api;

import com.google.gson.annotations.SerializedName;

public class GeminiRequest {

    private String model;
    private Message[] messages;
    
    @SerializedName("max_tokens")
    private int maxTokens;

    public GeminiRequest(String prompt) {
        this.model = "google/gemini-2.0-flash-exp:free";
        this.messages = new Message[]{
                new Message("user", prompt)
        };
        this.maxTokens = 4096;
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
