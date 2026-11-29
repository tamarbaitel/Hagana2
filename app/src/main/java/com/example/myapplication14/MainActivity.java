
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
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;

public class MainActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "cards_channel";
    private static final int REQ_POST_NOTIFICATIONS = 101;

    private EditText etName, etJob, etPhone, etSite;
    private Button btnCreate, btnCancelNotif;
    private String editKey = null;

    private int nextNotifId = 201;
    private int lastNotifId = -1;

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
        btnCancelNotif = findViewById(R.id.btnCancelNotif);

        createNotificationChannel();
        requestNotificationPermissionIfNeeded();

        // כפתור שמירת כרטיס
        if (btnCreate != null) {
            btnCreate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    saveCard();
                }
            });
        }

        // כפתור ביטול התראה
        if (btnCancelNotif != null) {
            btnCancelNotif.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    if (lastNotifId != -1) {

                        NotificationManagerCompat
                                .from(MainActivity.this)
                                .cancel(lastNotifId);

                        lastNotifId = -1;

                        Toast.makeText(
                                MainActivity.this,
                                "ההתראה בוטלה",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                MainActivity.this,
                                "אין התראה פעילה לביטול",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
            });
        }

        // בדיקה אם מדובר בעריכת כרטיס קיים
        editKey = getIntent().getStringExtra("key");

        if (editKey != null) {

            if (etName != null)
                etName.setText(getIntent().getStringExtra("name"));

            if (etJob != null)
                etJob.setText(getIntent().getStringExtra("job"));

            if (etPhone != null)
                etPhone.setText(getIntent().getStringExtra("phone"));

            if (etSite != null)
                etSite.setText(getIntent().getStringExtra("site"));

            if (btnCreate != null)
                btnCreate.setText("שמור שינויים");

            setTitle("עריכת כרטיס");
        }
    }

    // יצירת ערוץ התראות
    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "כרטיסים חדשים",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            channel.setDescription(
                    "התראות כאשר נשמר כרטיס ביקור חדש"
            );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    // בקשת הרשאה להצגת התראות
    private void requestNotificationPermissionIfNeeded() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQ_POST_NOTIFICATIONS
                );
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );
    }

    // שליחת התראה לאחר שמירת כרטיס
    private void notifyCardSaved(Card c) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                return;
            }
        }

        int notifId = nextNotifId++;
        lastNotifId = notifId;

        Intent intent = new Intent(this, CardActivity.class);

        intent.putExtra("key", c.getKey());
        intent.putExtra("name", c.getName());
        intent.putExtra("job", c.getJob());
        intent.putExtra("phone", c.getPhone());
        intent.putExtra("site", c.getSite());

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        PendingIntent pi = PendingIntent.getActivity(
                this,
                notifId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_email)
                        .setContentTitle("כרטיס חדש נשמר")
                        .setContentText("הכרטיס של " + c.getName())
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pi)
                        .setAutoCancel(true);

        NotificationManagerCompat.from(this)
                .notify(notifId, builder.build());
    }

    // שמירת כרטיס במסד הנתונים
    private void saveCard() {

        String name = etName != null
                ? etName.getText().toString().trim() : "";

        String job = etJob != null
                ? etJob.getText().toString().trim() : "";

        String phone = etPhone != null
                ? etPhone.getText().toString().trim() : "";

        String site = etSite != null
                ? etSite.getText().toString().trim() : "";

        // בדיקה שהשם אינו ריק
        if (name.isEmpty()) {

            Toast.makeText(
                    this,
                    "חובה למלא שם",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // בדיקת תקינות מספר הטלפון
        if (!phone.isEmpty() &&
                !phone.matches("\\+?[0-9][0-9 -]{5,18}[0-9]")) {

            etPhone.setError("מספר הטלפון אינו תקין");
            return;
        }

        if (!phone.isEmpty()) {

            int digits = phone.replaceAll("[^0-9]", "").length();

            if (digits < 7 || digits > 15) {
                etPhone.setError("מספר הטלפון אינו תקין");
                return;
            }
        }

        // בדיקת תקינות כתובת האתר
        if (!site.isEmpty() &&
                !android.util.Patterns.WEB_URL.matcher(site).matches()) {

            etSite.setError("כתובת האתר אינה תקינה");
            return;
        }

        final Card card = new Card(name, job, phone, site);

        DatabaseReference ref = CardsDb.cards(this);

        // מניעת שמירה כפולה
        if (btnCreate != null) {
            btnCreate.setEnabled(false);
        }

        // יצירת כרטיס חדש
        if (editKey == null) {

            DatabaseReference newRef = ref.push();

            final String key = newRef.getKey();

            card.setKey(key);

            newRef.setValue(card)

                    .addOnSuccessListener(new OnSuccessListener<Void>() {

                        @Override
                        public void onSuccess(Void unused) {

                            if (btnCreate != null) {
                                btnCreate.setEnabled(true);
                            }

                            Toast.makeText(
                                    MainActivity.this,
                                    "נשמר בענן",
                                    Toast.LENGTH_SHORT
                            ).show();

                            notifyCardSaved(card);
                            clearForm();
                            openCard(card);
                        }
                    })

                    .addOnFailureListener(new OnFailureListener() {

                        @Override
                        public void onFailure(@NonNull Exception e) {

                            if (btnCreate != null) {
                                btnCreate.setEnabled(true);
                            }

                            Toast.makeText(
                                    MainActivity.this,
                                    "השמירה נכשלה: " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });

        } else {

            // עדכון כרטיס קיים
            card.setKey(editKey);

            ref.child(editKey).setValue(card)

                    .addOnSuccessListener(new OnSuccessListener<Void>() {

                        @Override
                        public void onSuccess(Void unused) {

                            if (btnCreate != null) {
                                btnCreate.setEnabled(true);
                            }

                            Toast.makeText(
                                    MainActivity.this,
                                    "הכרטיס עודכן",
                                    Toast.LENGTH_SHORT
                            ).show();

                            finish();
                        }
                    })

                    .addOnFailureListener(new OnFailureListener() {

                        @Override
                        public void onFailure(@NonNull Exception e) {

                            if (btnCreate != null) {
                                btnCreate.setEnabled(true);
                            }

                            Toast.makeText(
                                    MainActivity.this,
                                    "העדכון נכשל: " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        }
    }

    // פתיחת מסך כרטיס הביקור
    private void openCard(Card c) {

        Intent intent = new Intent(this, CardActivity.class);

        intent.putExtra("key", c.getKey());
        intent.putExtra("name", c.getName());
        intent.putExtra("job", c.getJob());
        intent.putExtra("phone", c.getPhone());
        intent.putExtra("site", c.getSite());

        startActivity(intent);
    }

    // ניקוי שדות הטופס
    private void clearForm() {

        if (etName != null) etName.setText("");
        if (etJob != null) etJob.setText("");
        if (etPhone != null) etPhone.setText("");
        if (etSite != null) etSite.setText("");

        if (etName != null) etName.requestFocus();
    }

    // יצירת תפריט
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.main_menu, menu);

        return true;
    }

    // טיפול בלחיצה על אפשרות בתפריט
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.action_list) {

            startActivity(
                    new Intent(this, CardsListActivity.class)
            );

            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
