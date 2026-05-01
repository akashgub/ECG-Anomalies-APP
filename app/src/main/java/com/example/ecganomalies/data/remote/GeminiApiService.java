package com.example.ecganomalies.data.remote;

import com.example.ecganomalies.model.GeminiRequest;
import com.example.ecganomalies.model.GeminiResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface GeminiApiService {
    @POST("v1/models/gemini-pro:generateContent")
    Call<GeminiResponse> generateContent(
            @Query("key") String apiKey,
            @Body GeminiRequest request
    );
}