package com.example.ecganomalies.data.remote;

import com.example.ecganomalies.model.ECGAnalysisResult;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {
    @Multipart
    @POST("api/v1/analyze-ecg")
    Call<ECGAnalysisResult> analyzeECG(@Part MultipartBody.Part image);
}