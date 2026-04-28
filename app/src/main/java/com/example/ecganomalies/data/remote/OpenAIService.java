package com.example.ecganomalies.data.remote;


// OpenAIService.java


import com.ecgaianalyzer.model.ChatCompletionRequest;
import com.ecgaianalyzer.model.ChatCompletionResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface OpenAIService {

    @POST("v1/chat/completions")
    Call<ChatCompletionResponse> getChatCompletion(
            @Header("Authorization") String authHeader,
            @Body ChatCompletionRequest request
    );
}