package com.example.myapplication14;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.*;
import java.util.ArrayList;

public class CardsListActivity extends AppCompatActivity {
    private final ArrayList<Card> cards = new ArrayList<>();
    private DatabaseReference ref;
    private ValueEventListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cards_list);
        setTitle("הכרטיסים שלי");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ListView list = findViewById(R.id.lvCards);
        TextView count = findViewById(R.id.tvCount);
        findViewById(R.id.btnAdd).setOnClickListener(v -> finish());
        ArrayAdapter<Card> adapter = new ArrayAdapter<>(this, R.layout.card_row, cards);
        list.setAdapter(adapter);
        ref = CardsDb.cards(this);
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                cards.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Card card = child.getValue(Card.class);
                    if (card != null) {
                        card.setKey(child.getKey());
                        cards.add(card);
                    }
                }
                adapter.notifyDataSetChanged();
                count.setText(cards.size() + " כרטיסים בענן");
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                count.setText("שגיאה בטעינה: " + error.getMessage());
            }
        };
        ref.addValueEventListener(listener);
        list.setOnItemClickListener((parent, view, position, id) ->
                startActivity(CardActivity.intentFor(this, cards.get(position))));
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            Card card = cards.get(position);
            new AlertDialog.Builder(this).setTitle("מחיקת כרטיס")
                    .setMessage("למחוק את הכרטיס של " + card.getName() + "?")
                    .setNegativeButton("ביטול", null)
                    .setPositiveButton("מחק", (dialog, which) ->
                            ref.child(card.getKey()).removeValue().addOnFailureListener(e ->
                                    Toast.makeText(this, "המחיקה נכשלה", Toast.LENGTH_SHORT).show()))
                    .show();
            return true;
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        if (ref != null && listener != null) ref.removeEventListener(listener);
        super.onDestroy();
    }
}
