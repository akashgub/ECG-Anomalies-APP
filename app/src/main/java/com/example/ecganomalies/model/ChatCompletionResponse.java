package com.example.ecganomalies.model;

// ChatCompletionResponse.java
import java.util.List;

public class ChatCompletionResponse {

    private String id;
    private List<Choice> choices;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public List<Choice> getChoices() { return choices; }
    public void setChoices(List<Choice> choices) { this.choices = choices; }

    public static class Choice {
        private int index;
        private ResponseMessage message;

        public int getIndex() { return index; }
        public void setIndex(int index) { this.index = index; }

        public ResponseMessage getMessage() { return message; }
        public void setMessage(ResponseMessage message) { this.message = message; }
    }

    public static class ResponseMessage {
        private String role;
        private String content;

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}

