package com.example.ecganomalies.ui.auth;

// AuthViewModel.java

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.example.ecganomalies.data.repository.AuthRepository;
import com.example.ecganomalies.util.NetworkUtils;

public class AuthViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<Boolean> loginSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        authRepository = AuthRepository.getInstance(application);
    }

    public void registerUser(String email, String password, String fullName) {
        if (!validateInput(email, password, fullName)) {
            return;
        }

        if (!NetworkUtils.isNetworkAvailable()) {
            errorMessage.setValue("No internet connection. Please check your network.");
            return;
        }

        isLoading.setValue(true);

        authRepository.registerUser(email, password, fullName, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                isLoading.setValue(false);
                if (task.isSuccessful()) {
                    loginSuccess.setValue(true);
                } else {
                    errorMessage.setValue(task.getException() != null ?
                            task.getException().getMessage() : "Registration failed");
                }
            }
        });
    }

    public void loginUser(String email, String password) {
        if (!validateInput(email, password)) {
            return;
        }

        if (!NetworkUtils.isNetworkAvailable()) {
            errorMessage.setValue("No internet connection. Please check your network.");
            return;
        }

        isLoading.setValue(true);

        authRepository.loginUser(email, password, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                isLoading.setValue(false);
                if (task.isSuccessful()) {
                    loginSuccess.setValue(true);
                } else {
                    errorMessage.setValue(task.getException() != null ?
                            task.getException().getMessage() : "Login failed");
                }
            }
        });
    }

    private boolean validateInput(String email, String password) {
        if (email == null || email.isEmpty()) {
            errorMessage.setValue("Email cannot be empty");
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            errorMessage.setValue("Please enter a valid email address");
            return false;
        }
        if (password == null || password.length() < 6) {
            errorMessage.setValue("Password must be at least 6 characters");
            return false;
        }
        return true;
    }

    private boolean validateInput(String email, String password, String fullName) {
        if (!validateInput(email, password)) {
            return false;
        }
        if (fullName == null || fullName.isEmpty()) {
            errorMessage.setValue("Full name cannot be empty");
            return false;
        }
        return true;
    }

    public LiveData<Boolean> getLoginSuccess() { return loginSuccess; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    public void resetState() {
        loginSuccess.setValue(null);
        errorMessage.setValue(null);
        isLoading.setValue(false);
    }
}
