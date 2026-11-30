
package com.example.myapplication14;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.database.DatabaseReference;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etJob, etPhone, etSite;
    private Button btnCreate;
    private String editKey;
    private boolean saving = false;

    private static final String CHANNEL_ID = "cards_channel";
    private static final int NOTIFICATION_ID = 201;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseConfig.ensureInitialized(this);

        etName = findViewById(R.id.etName);
        etJob = findViewById(R.id.etJob);
        etPhone = findViewById(R.id.etPhone);
        etSite = findViewById(R.id.etSite);
        btnCreate = findViewById(R.id.btnCreate);

        btnCreate.setEnabled(true);
        btnCreate.setOnClickListener(v -> saveCard());

        // בדיקה אם מדובר בעריכת כרטיס
        editKey = getIntent().getStringExtra("key");

        if (editKey != null) {
            setTitle("עריכת כרטיס");
            btnCreate.setText("שמור שינויים");

            etName.setText(getIntent().getStringExtra("name"));
            etJob.setText(getIntent().getStringExtra("job"));
            etPhone.setText(getIntent().getStringExtra("phone"));
            etSite.setText(getIntent().getStringExtra("site"));

            if (getSupportActionBar() != null) {
                getSupportActionBar()
                        .setDisplayHomeAsUpEnabled(true);
            }
        }

        createNotificationChannel();
        requestNotificationPermissionIfNeeded();
    }

    // שמירת כרטיס ב-Firebase
    private void saveCard() {

        if (saving) {
            Toast.makeText(this,
                    "ממתין לאישור השמירה מ-Firebase",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etName.getText().toString().trim();
        String job = etJob.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String site = etSite.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("חובה למלא שם");
            return;
        }

        Card card = new Card(name, job, phone, site);

        DatabaseReference ref = CardsDb.cards(this);

        boolean isNew = editKey == null;

        DatabaseReference target;

        if (isNew) {
            target = ref.push();
        } else {
            target = ref.child(editKey);
        }

        card.setKey(target.getKey());

        saving = true;

        Toast.makeText(this,
                "שומר כרטיס...",
                Toast.LENGTH_SHORT).show();

        target.setValue(card)

                .addOnSuccessListener(unused -> {

                    saving = false;

                    Toast.makeText(this,
                            "הכרטיס נשמר בהצלחה",
                            Toast.LENGTH_SHORT).show();

                    if (isNew) {

                        notifyCardSaved(card);
                        clearForm();

                        startActivity(
                                CardActivity.intentFor(this, card)
                        );

                    } else {
                        finish();
                    }
                })

                .addOnFailureListener(e -> {

                    saving = false;

                    Toast.makeText(this,
                            "השמירה נכשלה: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // ניקוי השדות
    private void clearForm() {
        etName.setText("");
        etJob.setText("");
        etPhone.setText("");
        etSite.setText("");
    }

    // מילוי כרטיס לדוגמה
    private void fillExample() {
        etName.setText("יוסף דאהר");
        etJob.setText("מעצב גרפי");
        etPhone.setText("052-7654321");
        etSite.setText("yosef.design");
    }

    // יצירת ערוץ התראות
    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= 26) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "כרטיסים חדשים",
                            NotificationManager.IMPORTANCE_DEFAULT
                    );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    // בקשת הרשאה להתראות
    private void requestNotificationPermissionIfNeeded() {

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(
                        Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{
                            Manifest.permission.POST_NOTIFICATIONS
                    },
                    101
            );
        }
    }

    // שליחת התראה
    private void notifyCardSaved(Card card) {

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(
                        Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {

            return;
        }

        Intent intent =
                CardActivity.intentFor(this, card);

        PendingIntent pending =
                PendingIntent.getActivity(
                        this,
                        NOTIFICATION_ID,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE
                );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_info
                        )
                        .setContentTitle("כרטיס חדש נשמר")
                        .setContentText(card.getName())
                        .setContentIntent(pending)
                        .setAutoCancel(true);

        NotificationManagerCompat.from(this)
                .notify(NOTIFICATION_ID, builder.build());
    }

    // ביטול התראה
    private void cancelNotification() {

        NotificationManagerCompat.from(this)
                .cancel(NOTIFICATION_ID);

        Toast.makeText(this,
                "ההתראה בוטלה",
                Toast.LENGTH_SHORT).show();
    }

    // יצירת תפריט
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.main_menu, menu);

        if (editKey != null) {
            menu.findItem(R.id.action_list).setVisible(false);
        }

        return true;
    }

    // טיפול בלחיצה על התפריט
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == android.R.id.home) {

            finish();

        } else if (id == R.id.action_list) {

            startActivity(
                    new Intent(this, CardsListActivity.class)
            );

        } else if (id == R.id.action_about) {

            startActivity(
                    new Intent(this, AboutActivity.class)
            );

        } else if (id == R.id.action_clear) {

            clearForm();

        } else if (id == R.id.action_demo) {

            fillExample();

        } else if (id == R.id.action_cancel) {

            cancelNotification();

        } else {

            return super.onOptionsItemSelected(item);
        }

        return true;
    }
}
