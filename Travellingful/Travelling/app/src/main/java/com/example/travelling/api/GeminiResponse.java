package com.example.travelling.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class GeminiResponse {

    private Choice[] choices;

    public Choice[] getChoices() {
        return choices;
    }

    // For backward compatibility
    public Candidate[] getCandidates() {
        if (choices == null || choices.length == 0) {
            return new Candidate[0];
        }
        Candidate[] candidates = new Candidate[choices.length];
        for (int i = 0; i < choices.length; i++) {
            candidates[i] = new Candidate(choices[i]);
        }
        return candidates;
    }

    public static class Choice {
        private Message message;

        public Message getMessage() {
            return message;
        }
    }

    public static class Message {
        private JsonElement content;

        public String getContent() {
            if (content == null || content.isJsonNull()) {
                return null;
            }
            if (content.isJsonPrimitive()) {
                return content.getAsString();
            }
            if (content.isJsonArray()) {
                JsonArray array = content.getAsJsonArray();
                StringBuilder builder = new StringBuilder();
                for (JsonElement element : array) {
                    if (!element.isJsonObject()) {
                        continue;
                    }
                    JsonObject object = element.getAsJsonObject();
                    JsonElement text = object.get("text");
                    if (text != null && !text.isJsonNull()) {
                        if (builder.length() > 0) {
                            builder.append('\n');
                        }
                        builder.append(text.getAsString());
                    }
                }
                return builder.length() == 0 ? null : builder.toString();
            }
            return content.toString();
        }
    }

    public static class Candidate {
        private Content content;

        public Candidate(Choice choice) {
            this.content = new Content(choice.getMessage());
        }

        public Content getContent() {
            return content;
        }
    }

    public static class Content {
        private Part[] parts;

        public Content(Message message) {
            if (message != null && message.getContent() != null) {
                this.parts = new Part[]{new Part(message.getContent())};
            } else {
                this.parts = new Part[0];
            }
        }

        public Part[] getParts() {
            return parts;
        }
    }

    public static class Part {
        private String text;

        public Part(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }
}
