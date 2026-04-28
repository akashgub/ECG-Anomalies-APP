// ECGApplication.java
package com.example.ecganomalies;

import android.app.Application;
import com.google.firebase.FirebaseApp;
import com.ecgaianalyzer.data.local.AppDatabase;
import com.ecgaianalyzer.util.NetworkUtils;

public class ECGApplication extends Application {

    private static ECGApplication instance;
    private AppDatabase appDatabase;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // Initialize Firebase
        FirebaseApp.initializeApp(this);

        // Initialize Room Database
        appDatabase = AppDatabase.getInstance(this);

        // Initialize Network monitoring
        NetworkUtils.init(this);
    }

    public static ECGApplication getInstance() {
        return instance;
    }

    public AppDatabase getAppDatabase() {
        return appDatabase;
    }
}