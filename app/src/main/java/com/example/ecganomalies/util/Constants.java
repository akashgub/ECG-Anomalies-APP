package com.example.ecganomalies.util;

// Constants.java


public class Constants {

    // API Configuration
    public static final String BASE_URL = "https://api.ecganalyzer.com/";
    public static final String GEMINI_API_KEY = "AIzaSyDMn0YnRexcSTmQp8Mu_ZI7Jr8oVz_PaaA";

    // Network Timeout
    public static final int CONNECT_TIMEOUT = 30;
    public static final int READ_TIMEOUT = 30;
    public static final int WRITE_TIMEOUT = 30;

    // Firebase Collections
    public static final String USERS_COLLECTION = "users";
    public static final String ANALYSIS_COLLECTION = "ecg_analysis";

    // ECG Analysis Types
    public static final String NORMAL = "Normal";
    public static final String ARRHYTHMIA = "Arrhythmia";
    public static final String ISCHEMIA = "Ischemia";

    // Image Processing
    public static final int MAX_IMAGE_SIZE = 1024;
    public static final int IMAGE_QUALITY = 85;

    // Chat Configuration
    public static final String CHAT_MODEL = "gpt-3.5-turbo";
    public static final String CHAT_SYSTEM_PROMPT = "You are a medical assistant specializing in ECG interpretation. " +
            "Only answer questions related to ECG, heart conditions, and cardiovascular health. " +
            "If asked about non-ECG topics, politely redirect to ECG-related questions. " +
            "Always include a disclaimer that you are not a substitute for professional medical advice.";

    // Shared Preferences
    public static final String PREF_NAME = "ECG_Analyzer_Prefs";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
}
