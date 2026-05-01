package com.example.ecganomalies.ui.main.chatbot;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.ecganomalies.data.remote.ApiClient;
import com.example.ecganomalies.data.remote.GeminiApiService;
import com.example.ecganomalies.model.ChatMessage;
import com.example.ecganomalies.model.GeminiRequest;
import com.example.ecganomalies.model.GeminiResponse;
import com.example.ecganomalies.util.Constants;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatBotViewModel extends AndroidViewModel {

    private final GeminiApiService geminiApiService;
    private final MutableLiveData<List<ChatMessage>> messages = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final List<ChatMessage> messageList = new ArrayList<>();

    public ChatBotViewModel(@NonNull Application application) {
        super(application);
        geminiApiService = ApiClient.getGeminiClient().create(GeminiApiService.class);

        // Add welcome message
        ChatMessage welcome = new ChatMessage(
                "Hello! I'm your ECG Medical Assistant. How can I help you today?",
                "bot"
        );
        messageList.add(welcome);
        messages.setValue(new ArrayList<>(messageList));
    }

    public void sendMessage(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) return;

        // Add user message
        ChatMessage userMsg = new ChatMessage(userMessage, "user");
        messageList.add(userMsg);
        messages.setValue(new ArrayList<>(messageList));

        // Show typing indicator
        ChatMessage typingMsg = new ChatMessage("", "bot");
        typingMsg.setTyping(true);
        messageList.add(typingMsg);
        messages.setValue(new ArrayList<>(messageList));

        isLoading.setValue(true);

        // Build Gemini request
        // Include system prompt as the first user message (Gemini has no system role)
        String systemPrompt = Constants.CHAT_SYSTEM_PROMPT;
        String fullUserMessage = systemPrompt + "\n\nUser: " + userMessage;

        GeminiRequest.Content userContent = new GeminiRequest.Content(
                "user",
                Collections.singletonList(new GeminiRequest.Part(fullUserMessage))
        );

        GeminiRequest request = new GeminiRequest(
                Collections.singletonList(userContent)
        );

        geminiApiService.generateContent(Constants.GEMINI_API_KEY, request)
                .enqueue(new Callback<GeminiResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<GeminiResponse> call,
                                           @NonNull Response<GeminiResponse> response) {
                        isLoading.setValue(false);
                        // Remove typing indicator
                        messageList.remove(typingMsg);

                        if (response.isSuccessful() && response.body() != null) {
                            GeminiResponse geminiResponse = response.body();
                            List<GeminiResponse.Candidate> candidates = geminiResponse.getCandidates();
                            if (candidates != null && !candidates.isEmpty()) {
                                GeminiResponse.Candidate firstCandidate = candidates.get(0);
                                GeminiResponse.Content content = firstCandidate.getContent();
                                if (content != null && content.getParts() != null &&
                                        !content.getParts().isEmpty()) {
                                    String botText = content.getParts().get(0).getText();
                                    ChatMessage botMsg = new ChatMessage(botText, "bot");
                                    messageList.add(botMsg);
                                    messages.setValue(new ArrayList<>(messageList));
                                    return;
                                }
                            }
                            // If no valid response, show fallback
                            ChatMessage fallback = new ChatMessage(
                                    "I'm sorry, I couldn't generate a response. Please try again.",
                                    "bot");
                            messageList.add(fallback);
                            messages.setValue(new ArrayList<>(messageList));
                        } else {
                            errorMessage.setValue("API error: " + response.code());
                            ChatMessage errMsg = new ChatMessage(
                                    "Sorry, something went wrong. Please try again.", "bot");
                            messageList.add(errMsg);
                            messages.setValue(new ArrayList<>(messageList));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<GeminiResponse> call,
                                          @NonNull Throwable t) {
                        isLoading.setValue(false);
                        messageList.remove(typingMsg);
                        errorMessage.setValue("Network error: " + t.getMessage());
                        ChatMessage errMsg = new ChatMessage(
                                "Connection failed. Please check your internet.", "bot");
                        messageList.add(errMsg);
                        messages.setValue(new ArrayList<>(messageList));
                    }
                });
    }

    public LiveData<List<ChatMessage>> getMessages() { return messages; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void clearChat() {
        messageList.clear();
        ChatMessage welcome = new ChatMessage(
                "Hello! I'm your ECG Medical Assistant. How can I help you today?",
                "bot");
        messageList.add(welcome);
        messages.setValue(new ArrayList<>(messageList));
    }
}