package com.example.ecganomalies.ui.main.chatbot;

// ChatBotViewModel.java
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.ecganomalies.data.remote.ApiClient;
import com.example.ecganomalies.data.remote.OpenAIService;
import com.example.ecganomalies.model.ChatCompletionRequest;
import com.example.ecganomalies.model.ChatCompletionResponse;
import com.example.ecganomalies.model.ChatMessage;
import com.example.ecganomalies.util.Constants;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatBotViewModel extends AndroidViewModel {

    private final OpenAIService openAIService;
    private final MutableLiveData<List<ChatMessage>> messages = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final List<ChatMessage> messageList = new ArrayList<>();
    private final List<ChatCompletionRequest.Message> conversationHistory = new ArrayList<>();

    public ChatBotViewModel(@NonNull Application application) {
        super(application);
        openAIService = ApiClient.getOpenAIClient().create(OpenAIService.class);

        // Initialize with system message
        conversationHistory.add(new ChatCompletionRequest.Message(
                "system",
                Constants.CHAT_SYSTEM_PROMPT
        ));

        // Add welcome message
        ChatMessage welcomeMessage = new ChatMessage(
                "Hello! I'm your ECG Medical Assistant. I can help you understand " +
                        "ECG concepts, interpret results, and answer questions about heart health. " +
                        "Please note: I'm not a substitute for professional medical advice.\n\n" +
                        "How can I help you today?",
                "bot"
        );
        messageList.add(welcomeMessage);
        messages.setValue(new ArrayList<>(messageList));
    }

    public void sendMessage(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return;
        }

        // Add user message
        ChatMessage userChatMessage = new ChatMessage(userMessage, "user");
        messageList.add(userChatMessage);
        messages.setValue(new ArrayList<>(messageList));

        // Add to conversation history
        conversationHistory.add(new ChatCompletionRequest.Message("user", userMessage));

        // Show typing indicator
        ChatMessage typingMessage = new ChatMessage("", "bot");
        typingMessage.setTyping(true);
        messageList.add(typingMessage);
        messages.setValue(new ArrayList<>(messageList));

        isLoading.setValue(true);

        // Create API request
        ChatCompletionRequest request = new ChatCompletionRequest(
                Constants.CHAT_MODEL,
                conversationHistory
        );

        String authHeader = "Bearer " + Constants.OPENAI_API_KEY;

        openAIService.getChatCompletion(authHeader, request).enqueue(new Callback<ChatCompletionResponse>() {
            @Override
            public void onResponse(Call<ChatCompletionResponse> call, Response<ChatCompletionResponse> response) {
                isLoading.setValue(false);

                // Remove typing indicator
                messageList.remove(typingMessage);

                if (response.isSuccessful() && response.body() != null) {
                    ChatCompletionResponse completionResponse = response.body();
                    if (completionResponse.getChoices() != null && !completionResponse.getChoices().isEmpty()) {
                        String botResponse = completionResponse.getChoices().get(0).getMessage().getContent();

                        // Add bot response
                        ChatMessage botChatMessage = new ChatMessage(botResponse, "bot");
                        messageList.add(botChatMessage);
                        messages.setValue(new ArrayList<>(messageList));

                        // Add to conversation history
                        conversationHistory.add(new ChatCompletionRequest.Message("assistant", botResponse));
                    } else {
                        errorMessage.setValue("No response received. Please try again.");
                    }
                } else {
                    errorMessage.setValue("Failed to get response. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<ChatCompletionResponse> call, Throwable t) {
                isLoading.setValue(false);

                // Remove typing indicator
                messageList.remove(typingMessage);
                messages.setValue(new ArrayList<>(messageList));

                errorMessage.setValue("Network error: " + t.getMessage());
            }
        });
    }

    public LiveData<List<ChatMessage>> getMessages() { return messages; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void clearChat() {
        messageList.clear();
        conversationHistory.clear();

        // Re-initialize with system message
        conversationHistory.add(new ChatCompletionRequest.Message(
                "system",
                Constants.CHAT_SYSTEM_PROMPT
        ));

        // Add welcome message again
        ChatMessage welcomeMessage = new ChatMessage(
                "Hello! I'm your ECG Medical Assistant. How can I help you today?",
                "bot"
        );
        messageList.add(welcomeMessage);
        messages.setValue(new ArrayList<>(messageList));
    }
}
