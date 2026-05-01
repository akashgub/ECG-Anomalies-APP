package com.example.ecganomalies.ui.main.ecg;

import android.app.Application;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.ecganomalies.data.local.entity.ECGAnalysisEntity;
import com.example.ecganomalies.data.repository.ECGAnalysisRepository;
import com.example.ecganomalies.model.ECGAnalysisResult;
import com.example.ecganomalies.util.NetworkUtils;
import java.util.List;

public class ECGAnalysisViewModel extends AndroidViewModel {

    private final ECGAnalysisRepository ecgAnalysisRepository;
    private final MutableLiveData<ECGAnalysisResult> analysisResult = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<Boolean> anomalyDetected = new MutableLiveData<>();

    public ECGAnalysisViewModel(@NonNull Application application) {
        super(application);
        ecgAnalysisRepository = ECGAnalysisRepository.getInstance(application);
    }

    public void analyzeECG(Uri imageUri, String userUid) {
        if (imageUri == null) {
            errorMessage.setValue("No image selected");
            return;
        }
        if (!NetworkUtils.isNetworkAvailable()) {
            errorMessage.setValue("No internet connection. Please check your network.");
            return;
        }
        isLoading.setValue(true);
        ecgAnalysisRepository.analyzeECGImage(imageUri, userUid, new ECGAnalysisRepository.AnalysisCallback() {
            @Override
            public void onSuccess(ECGAnalysisResult result) {
                isLoading.setValue(false);
                analysisResult.setValue(result);
                anomalyDetected.setValue(result.isAnomalyDetected());
            }

            @Override
            public void onError(String error) {
                isLoading.setValue(false);
                errorMessage.setValue(error);
            }
        });
    }

    public LiveData<List<ECGAnalysisEntity>> getAnalysisHistory(String userUid) {
        return ecgAnalysisRepository.getAnalysisHistory(userUid);
    }

    // Explicit refresh method – Room LiveData updates automatically, but this keeps the fragment call safe.
    public void refreshHistory(String userUid) {
        // Re-observe is not needed; the LiveData from getAnalysisHistory already emits updates.
        // This method is intentionally left blank.
    }

    public LiveData<ECGAnalysisResult> getAnalysisResult() { return analysisResult; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getAnomalyDetected() { return anomalyDetected; }

    public void resetState() {
        analysisResult.setValue(null);
        errorMessage.setValue(null);
        isLoading.setValue(false);
        anomalyDetected.setValue(false);
    }
}