package com.example.myapplication14;

import android.content.Context;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class CardsDb {

    public static DatabaseReference cards(Context context) {
        FirebaseConfig.ensureInitialized(context);
        String url = FirebaseConfig.DATABASE_URL != null ? FirebaseConfig.DATABASE_URL.trim() : "";
        FirebaseDatabase db = url.isEmpty()
                ? FirebaseDatabase.getInstance()
                : FirebaseDatabase.getInstance(url);
        return db.getReference("cards");
    }
}