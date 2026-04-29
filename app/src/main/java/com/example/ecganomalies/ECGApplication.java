package com.example.ecganomalies;

import android.app.Application;
import com.google.firebase.FirebaseApp;
import com.example.ecganomalies.data.local.AppDatabase;
import com.example.ecganomalies.util.NetworkUtils;

public class ECGApplication extends Application {

    private static ECGApplication instance;
    private AppDatabase appDatabase;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        FirebaseApp.initializeApp(this);
        appDatabase = AppDatabase.getInstance(this);
        NetworkUtils.init(this);
    }

    public static ECGApplication getInstance() {
        return instance;
    }

    public AppDatabase getAppDatabase() {
        return appDatabase;
    }
}