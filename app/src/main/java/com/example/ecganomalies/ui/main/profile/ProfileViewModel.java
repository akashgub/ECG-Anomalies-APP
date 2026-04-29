package com.example.ecganomalies.ui.main.profile;

// ProfileViewModel.java


import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.ecganomalies.data.local.entity.UserEntity;
import com.example.ecganomalies.data.repository.AuthRepository;

public class ProfileViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        authRepository = AuthRepository.getInstance(application);
    }

    public LiveData<UserEntity> getUserData(String uid) {
        return authRepository.getUserData(uid);
    }

    public void logout() {
        authRepository.logout();
    }
}