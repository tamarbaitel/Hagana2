package com.example.myapplication14;


import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CardActivity extends AppCompatActivity {

    private TextView tvName, tvJob, tvPhone, tvSite;
    private Button btnDial, btnWebsite, btnShare, btnBack;

    private String name, job, phone, site;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card);

        tvName = findViewById(R.id.tvName);
        tvJob = findViewById(R.id.tvJob);
        tvPhone = findViewById(R.id.tvPhone);
        tvSite = findViewById(R.id.tvSite);

        btnDial = findViewById(R.id.btnDial);
        btnWebsite = findViewById(R.id.btnWebsite);
        btnShare = findViewById(R.id.btnShare);
        btnBack = findViewById(R.id.btnBack);

        Intent intent = getIntent();

        name = intent.getStringExtra(MainActivity.KEY_NAME);
        job = intent.getStringExtra(MainActivity.KEY_JOB);
        phone = intent.getStringExtra(MainActivity.KEY_PHONE);
        site = intent.getStringExtra(MainActivity.KEY_SITE);

        if (name == null) name = "";
        if (job == null) job = "";
        if (phone == null) phone = "";
        if (site == null) site = "";

        tvName.setText("שם מלא: " + name);
        tvJob.setText("תפקיד: " + job);
        tvPhone.setText("טלפון: " + phone);
        tvSite.setText("אתר: " + site);

        // חיוג
        btnDial.setOnClickListener(v -> {
            if (phone.trim().isEmpty()) {
                Toast.makeText(this, "לא הוזן מספר טלפון",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Intent dial = new Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:" + phone));
                startActivity(dial);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "אין אפליקציה מתאימה",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // פתיחת אתר
        btnWebsite.setOnClickListener(v -> {
            if (site.trim().isEmpty()) {
                Toast.makeText(this, "לא הוזן אתר",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String url = site.trim();

            if (!url.startsWith("http://")
                    && !url.startsWith("https://")) {
                url = "https://" + url;
            }

            try {
                Intent web = new Intent(
                        Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(web);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "אין אפליקציה מתאימה",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // שיתוף הכרטיס
        btnShare.setOnClickListener(v -> {
            String cardText =
                    "כרטיס ביקור\n"
                            + "שם: " + name + "\n"
                            + "תפקיד: " + job + "\n"
                            + "טלפון: " + phone + "\n"
                            + "אתר: " + site;

            try {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, cardText);

                startActivity(Intent.createChooser(
                        share, "שתף כרטיס עם..."));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "אין אפליקציה מתאימה",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // חזרה למסך הקודם
        btnBack.setOnClickListener(v -> finish());
    }
}
