package com.example.myapplication14;

import android.content.Context;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class CardActivity extends AppCompatActivity {
    private String key, name, job, phone, site;

    public static Intent intentFor(Context context, Card card) {
        Intent intent = new Intent(context, CardActivity.class);
        intent.putExtra("key", card.getKey());
        intent.putExtra("name", card.getName());
        intent.putExtra("job", card.getJob());
        intent.putExtra("phone", card.getPhone());
        intent.putExtra("site", card.getSite());
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card);
        setTitle("הכרטיס");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        key = getIntent().getStringExtra("key");
        name = getIntent().getStringExtra("name");
        job = getIntent().getStringExtra("job");
        phone = getIntent().getStringExtra("phone");
        site = getIntent().getStringExtra("site");
        ((TextView) findViewById(R.id.tvName)).setText(name);
        ((TextView) findViewById(R.id.tvJob)).setText(job);
        ((TextView) findViewById(R.id.tvPhone)).setText("📞 " + phone);
        ((TextView) findViewById(R.id.tvSite)).setText("🌐 " + site);
        findViewById(R.id.tvPhone).setOnClickListener(v -> dial());
        findViewById(R.id.tvSite).setOnClickListener(v -> website());
    }

    private void dial() {
        if (phone != null && !phone.isEmpty())
            launch(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)));
    }

    private void website() {
        if (site == null || site.isEmpty()) return;
        String url = site.startsWith("https://") || site.startsWith("http://") ? site : "https://" + site;
        launch(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void launch(Intent intent) {
        try { startActivity(intent); }
        catch (ActivityNotFoundException e) {
            Toast.makeText(this, "לא נמצאה אפליקציה מתאימה", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.card_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) finish();
        else if (id == R.id.action_call) dial();
        else if (id == R.id.action_web) website();
        else if (id == R.id.action_share) {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, name + "\n" + job + "\n" + phone + "\n" + site);
            launch(Intent.createChooser(share, "שתף כרטיס"));
        } else if (id == R.id.action_edit) {
            if (key == null) return true;
            Intent edit = new Intent(this, MainActivity.class);
            edit.putExtras(getIntent());
            startActivity(edit);
            finish();
        } else return super.onOptionsItemSelected(item);
        return true;
    }
}
