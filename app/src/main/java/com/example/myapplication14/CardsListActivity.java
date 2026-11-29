
package com.example.myapplication14;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Locale;

public class CardsListActivity extends AppCompatActivity {

    private ListView lvCards;
    private TextView tvCount;

    private ArrayList<Card> cards = new ArrayList<>();
    private ArrayAdapter<Card> adapter;
    private final ArrayList<Card> allCards = new ArrayList<>();
    private String searchQuery = "";

    private DatabaseReference ref;
    private ValueEventListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cards_list);
        setTitle("הכרטיסים שלי");

        lvCards = findViewById(R.id.lvCards);
        tvCount = findViewById(R.id.tvCount);

        Button btnAdd = findViewById(R.id.btnAdd);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                cards
        );

        lvCards.setAdapter(adapter);

        // חיפוש כרטיסים
        SearchView searchView = findViewById(R.id.searchCards);

        searchView.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        searchQuery = query;
                        filterCards();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        searchQuery = newText;
                        filterCards();
                        return true;
                    }
                });

        // חיבור למסד הנתונים
        if (!FirebaseConfig.isConfigured()) {
            tvCount.setText("חסרים ערכים ב-FirebaseConfig.java");
            return;
        }

        ref = CardsDb.cards(this);

        // קריאת הכרטיסים
        listener = new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                allCards.clear();

                for (DataSnapshot child : snapshot.getChildren()) {

                    Card c = child.getValue(Card.class);

                    if (c != null) {
                        c.setKey(child.getKey());
                        allCards.add(c);
                    }
                }

                filterCards();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        CardsListActivity.this,
                        "שגיאה בטעינת הכרטיסים",
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        ref.addValueEventListener(listener);

        // לחיצה רגילה - פתיחת כרטיס
        lvCards.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {

                    @Override
                    public void onItemClick(AdapterView<?> parent,
                                            View view,
                                            int position,
                                            long id) {

                        Card clicked = cards.get(position);

                        Intent intent = new Intent(
                                CardsListActivity.this,
                                CardActivity.class
                        );

                        intent.putExtra("key", clicked.getKey());
                        intent.putExtra("name", clicked.getName());
                        intent.putExtra("job", clicked.getJob());
                        intent.putExtra("phone", clicked.getPhone());
                        intent.putExtra("site", clicked.getSite());

                        startActivity(intent);
                    }
                });

        // לחיצה ארוכה - מחיקת כרטיס
        lvCards.setOnItemLongClickListener(
                new AdapterView.OnItemLongClickListener() {

                    @Override
                    public boolean onItemLongClick(AdapterView<?> parent,
                                                   View view,
                                                   int position,
                                                   long id) {

                        Card target = cards.get(position);

                        new AlertDialog.Builder(CardsListActivity.this)
                                .setTitle("מחיקת כרטיס")
                                .setMessage("למחוק את הכרטיס של "
                                        + target.getName() + "?")
                                .setNegativeButton("ביטול", null)
                                .setPositiveButton("מחק", (dialog, which) -> {

                                    if (target.getKey() != null) {

                                        ref.child(target.getKey())
                                                .removeValue()
                                                .addOnSuccessListener(unused -> {
                                                    Toast.makeText(
                                                            CardsListActivity.this,
                                                            "הכרטיס נמחק",
                                                            Toast.LENGTH_SHORT
                                                    ).show();
                                                })
                                                .addOnFailureListener(e -> {
                                                    Toast.makeText(
                                                            CardsListActivity.this,
                                                            "המחיקה נכשלה",
                                                            Toast.LENGTH_SHORT
                                                    ).show();
                                                });
                                    }
                                })
                                .show();

                        return true;
                    }
                });
    }

    // סינון כרטיסים לפי שם או תפקיד
    private void filterCards() {

        String query = searchQuery.trim()
                .toLowerCase(Locale.ROOT);

        cards.clear();

        for (Card card : allCards) {

            String name = card.getName() == null
                    ? "" : card.getName();

            String job = card.getJob() == null
                    ? "" : card.getJob();

            if ((name + " " + job)
                    .toLowerCase(Locale.ROOT)
                    .contains(query)) {

                cards.add(card);
            }
        }

        adapter.notifyDataSetChanged();

        tvCount.setText("סה\"כ כרטיסים: " + cards.size());
    }

    // הסרת המאזין בעת סגירת המסך
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (ref != null && listener != null) {
            ref.removeEventListener(listener);
        }
    }
}
