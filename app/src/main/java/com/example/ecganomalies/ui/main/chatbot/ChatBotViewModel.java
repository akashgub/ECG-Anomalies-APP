package com.example.ecganomalies.ui.main.chatbot;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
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
        conversationHistory.add(new ChatCompletionRequest.Message("system", Constants.CHAT_SYSTEM_PROMPT));
        messageList.add(new ChatMessage("Hello! I'm your ECG Medical Assistant...", "bot"));
        messages.setValue(new ArrayList<>(messageList));
    }

    public void sendMessage(String userMessage) {
        // ... your existing sendMessage logic (unchanged) ...
    }

    public LiveData<List<ChatMessage>> getMessages() { return messages; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void clearChat() {
        messageList.clear();
        conversationHistory.clear();
        // re-init system message and welcome
    }
}