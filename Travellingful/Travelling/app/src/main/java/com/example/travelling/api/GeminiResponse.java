package com.example.travelling.api;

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
        private String content;

        public String getContent() {
            return content;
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
