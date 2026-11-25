// השאירי כאן את שורת ה-package שלך, למשל:
 package com.example.myapplication14;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class CardsListActivity extends AppCompatActivity {

    private ListView lvCards;
    private TextView tvCount;

    private ArrayList<Card> cards = new ArrayList<>();
    private ArrayAdapter<Card> adapter;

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

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, cards);
        lvCards.setAdapter(adapter);

        if (!FirebaseConfig.isConfigured()) {
            tvCount.setText("חסרים ערכים ב-FirebaseConfig.java");
            return;
        }
        ref = CardsDb.cards(this);

        // ===== קריאה (Read) =====
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                cards.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    Card c = child.getValue(Card.class);
                    if (c != null) {
                        c.setKey(child.getKey());
                        cards.add(c);
                    }
                }

                adapter.notifyDataSetChanged();
                tvCount.setText("סה\"כ כרטיסים: " + cards.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CardsListActivity.this,
                        "הקריאה נכשלה: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        ref.addValueEventListener(listener);

        // ===== לחיצה רגילה: פתיחת כרטיס =====
        lvCards.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Card clicked = cards.get(position);
                Intent intent = new Intent(CardsListActivity.this, CardActivity.class);
                intent.putExtra("key", clicked.getKey());
                intent.putExtra("name", clicked.getName());
                intent.putExtra("job", clicked.getJob());
                intent.putExtra("phone", clicked.getPhone());
                intent.putExtra("site", clicked.getSite());
                startActivity(intent);
            }
        });

        // ===== לחיצה ארוכה: מחיקה =====
        lvCards.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final Card target = cards.get(position);
                new AlertDialog.Builder(CardsListActivity.this)
                        .setTitle("מחיקת כרטיס")
                        .setMessage("למחוק את הכרטיס של " + target.getName() + "?")
                        .setPositiveButton("מחק", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (target.getKey() != null) {
                                    ref.child(target.getKey()).removeValue()
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    Toast.makeText(CardsListActivity.this,
                                                            "הכרטיס נמחק", Toast.LENGTH_SHORT).show();
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Toast.makeText(CardsListActivity.this,
                                                            "המחיקה נכשלה: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                                }
                                            });
                                }
                            }
                        })
                        .setNegativeButton("ביטול", null)
                        .show();
                return true;
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ref != null && listener != null) {
            ref.removeEventListener(listener);
        }
    }
}