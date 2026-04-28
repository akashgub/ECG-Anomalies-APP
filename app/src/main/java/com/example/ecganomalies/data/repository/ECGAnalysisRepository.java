package com.example.ecganomalies.data.repository;

// ECGAnalysisRepository.java


import android.content.Context;
import android.net.Uri;
import androidx.lifecycle.LiveData;
import com.example.ecganomalies.data.local.AppDatabase;
import com.example.ecganomalies.data.local.entity.ECGAnalysisEntity;
import com.example.ecganomalies.data.remote.ApiClient;
import com.example.ecganomalies.data.remote.ApiService;
import com.example.ecganomalies.model.ECGAnalysisResult;
import com.example.ecganomalies.util.ImageUtils;
import java.io.File;
import java.util.Date;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ECGAnalysisRepository {

    private final ApiService apiService;
    private final AppDatabase appDatabase;
    private final Context context;
    private static ECGAnalysisRepository instance;

    private ECGAnalysisRepository(Context context) {
        this.context = context.getApplicationContext();
        this.apiService = ApiClient.getClient().create(ApiService.class);
        this.appDatabase = AppDatabase.getInstance(context);
    }

    public static synchronized ECGAnalysisRepository getInstance(Context context) {
        if (instance == null) {
            instance = new ECGAnalysisRepository(context.getApplicationContext());
        }
        return instance;
    }

    public void analyzeECGImage(Uri imageUri, String userUid, AnalysisCallback callback) {
        // Preprocess image
        File processedImageFile = ImageUtils.preprocessImage(context, imageUri);
        if (processedImageFile == null) {
            callback.onError("Failed to process image");
            return;
        }

        // Create request body
        RequestBody requestFile = RequestBody.create(
                MediaType.parse("image/*"),
                processedImageFile
        );
        MultipartBody.Part imagePart = MultipartBody.Part.createFormData(
                "ecg_image",
                processedImageFile.getName(),
                requestFile
        );

        // Make API call
        Call<ECGAnalysisResult> call = apiService.analyzeECG(imagePart);
        call.enqueue(new Callback<ECGAnalysisResult>() {
            @Override
            public void onResponse(Call<ECGAnalysisResult> call, Response<ECGAnalysisResult> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ECGAnalysisResult result = response.body();

                    // Save to local database
                    ECGAnalysisEntity entity = new ECGAnalysisEntity();
                    entity.setUserUid(userUid);
                    entity.setImagePath(processedImageFile.getAbsolutePath());
                    entity.setResult(result.getPrediction());
                    entity.setConfidenceScore(result.getConfidenceScore());
                    entity.setDetailedAnalysis(result.getDetailedAnalysis());
                    entity.setAnomalyDetected(result.isAnomalyDetected());
                    entity.setTimestamp(new Date());

                    new Thread(() -> appDatabase.ecgAnalysisDao().insertAnalysis(entity)).start();

                    callback.onSuccess(result);
                } else {
                    callback.onError("Analysis failed. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<ECGAnalysisResult> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public LiveData<List<ECGAnalysisEntity>> getAnalysisHistory(String userUid) {
        return appDatabase.ecgAnalysisDao().getAnalysisByUser(userUid);
    }

    public interface AnalysisCallback {
        void onSuccess(ECGAnalysisResult result);
        void onError(String errorMessage);
    }
}