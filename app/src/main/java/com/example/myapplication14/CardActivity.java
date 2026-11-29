
package com.example.myapplication14;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class CardActivity extends AppCompatActivity {

    private String key, name, job, phone, site;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card);
        setTitle("הכרטיס");

        key = getIntent().getStringExtra("key");
        name = getIntent().getStringExtra("name");
        job = getIntent().getStringExtra("job");
        phone = getIntent().getStringExtra("phone");
        site = getIntent().getStringExtra("site");

        TextView tvName = findViewById(R.id.tvName);
        TextView tvJob = findViewById(R.id.tvJob);
        TextView tvPhone = findViewById(R.id.tvPhone);
        TextView tvSite = findViewById(R.id.tvSite);

        if (tvName != null) tvName.setText(name);
        if (tvJob != null) tvJob.setText(job);
        if (tvPhone != null) tvPhone.setText(phone);
        if (tvSite != null) tvSite.setText(site);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.card_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_edit) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("key", key);
            intent.putExtra("name", name);
            intent.putExtra("job", job);
            intent.putExtra("phone", phone);
            intent.putExtra("site", site);
            startActivity(intent);
            finish();
            return true;
        } else if (id == R.id.action_share) {
            String text = "שם: " + name + "\nתפקיד: " + job + "\nטלפון: " + phone + "\nאתר: " + site;
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(shareIntent, "שתף כרטיס"));
            return true;
        } else if (id == R.id.action_call) {
            if (phone != null && !phone.trim().isEmpty()) {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.trim()));
                try {
                    startActivity(dialIntent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, "לא ניתן לפתוח את החייגן", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "אין מספר טלפון", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.action_web) {
            if (site != null && !site.trim().isEmpty()) {
                String url = site.trim();
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://" + url;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, "לא ניתן לפתוח את האתר", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "אין כתובת אתר", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}