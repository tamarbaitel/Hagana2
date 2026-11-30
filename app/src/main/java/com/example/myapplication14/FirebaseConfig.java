package com.example.myapplication14;

import android.content.Context;
import com.google.firebase.FirebaseApp;

public class FirebaseConfig {
    public static final String API_KEY = "AIzaSyCWlSuVQuCCl030CYPxiOORLvolwVEbOo0";
    public static final String APPLICATION_ID = "1:194356923184:android:6b06d543d1b16c07f896f5";
    public static final String DATABASE_URL = "https://card-hagana-default-rtdb.firebaseio.com/";

    public static void ensureInitialized(Context context) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context);
        }
    }
}
