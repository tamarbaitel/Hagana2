package com.example.myapplication14;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

public class FirebaseConfig {

    public static final String API_KEY = "";
    public static final String APPLICATION_ID = "";
    public static final String DATABASE_URL = "https://card-hagana-default-rtdb.firebaseio.com/";

    public static boolean isConfigured() {
        return true;
    }

    public static void ensureInitialized(Context context) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setDatabaseUrl(DATABASE_URL.trim())
                    .build();
            FirebaseApp.initializeApp(appContext, options);
        }
    }
}