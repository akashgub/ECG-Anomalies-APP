package com.example.ecganomalies.data.repository;

/// AuthRepository.java

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.ecganomalies.data.local.AppDatabase;
import com.example.ecganomalies.data.local.entity.UserEntity;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class AuthRepository {

    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;
    private final AppDatabase appDatabase;
    private static AuthRepository instance;

    private AuthRepository(Context context) {
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        appDatabase = AppDatabase.getInstance(context);
    }

    public static synchronized AuthRepository getInstance(Context context) {
        if (instance == null) {
            instance = new AuthRepository(context.getApplicationContext());
        }
        return instance;
    }

    public void registerUser(String email, String password, String fullName,
                             OnCompleteListener<AuthResult> listener) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            saveUserToFirestore(user.getUid(), fullName, email);
                            saveUserToLocal(user.getUid(), fullName, email);
                        }
                    }
                    listener.onComplete(task);
                });
    }

    public void loginUser(String email, String password,
                          OnCompleteListener<AuthResult> listener) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            updateLocalUser(user.getUid());
                        }
                    }
                    listener.onComplete(task);
                });
    }

    private void saveUserToFirestore(String uid, String fullName, String email) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("uid", uid);
        userMap.put("fullName", fullName);
        userMap.put("email", email);
        userMap.put("createdAt", System.currentTimeMillis());

        firestore.collection("users")
                .document(uid)
                .set(userMap);
    }

    private void saveUserToLocal(String uid, String fullName, String email) {
        UserEntity userEntity = new UserEntity(uid, fullName, email);
        new Thread(() -> appDatabase.userDao().insertUser(userEntity)).start();
    }

    private void updateLocalUser(String uid) {
        new Thread(() -> {
            UserEntity user = appDatabase.userDao().getUserByUid(uid).getValue();
            if (user != null) {
                user.setLastLoginAt(new java.util.Date());
                appDatabase.userDao().updateUser(user);
            }
        }).start();
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public LiveData<UserEntity> getUserData(String uid) {
        return appDatabase.userDao().getUserByUid(uid);
    }

    public void logout() {
        firebaseAuth.signOut();
    }

    public void updateUserProfile(UserEntity user) {
        // Update Firestore
        Map<String, Object> updates = new HashMap<>();
        updates.put("phone", user.getPhoneNumber());
        updates.put("age", user.getAge());
        updates.put("gender", user.getGender());
        updates.put("bloodGroup", user.getBloodGroup());
        updates.put("bloodPressure", user.getBloodPressure());
        updates.put("allergies", user.getAllergies());
        updates.put("conditions", user.getConditions());
        updates.put("diabetesFlag", user.isDiabetesFlag());
        firestore.collection("users").document(user.getUid()).set(updates, SetOptions.merge());

        // Update local Room database
        new Thread(() -> appDatabase.userDao().updateUser(user)).start();
    }
}
