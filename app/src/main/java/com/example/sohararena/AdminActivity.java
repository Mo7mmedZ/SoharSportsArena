package com.example.sohararena;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class AdminActivity extends AppCompatActivity {

    private TextView tvCount, tvRevenue;
    private Button btnNewBooking, btnReport, btnLogout;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        tvCount = findViewById(R.id.tvCount);
        tvRevenue = findViewById(R.id.tvRevenue);
        btnNewBooking = findViewById(R.id.btnNewBooking);
        btnReport = findViewById(R.id.btnReport);
        btnLogout = findViewById(R.id.btnLogout);

        btnNewBooking.setOnClickListener(v -> {
            Intent i = new Intent(this, BookingActivity.class);
            i.putExtra("role", "admin");
            startActivity(i);
        });

        btnReport.setOnClickListener(v -> {
            Intent i = new Intent(this, ReportActivity.class);
            i.putExtra("role", "admin");
            startActivity(i);
        });

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }


    private void loadStatistics() {
        db.collection("bookings").get()
                .addOnSuccessListener(snapshot -> {
                    double revenue = 0;
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Double amount = doc.getDouble("totalAmount");
                        if (amount != null) revenue += amount;
                    }
                    tvCount.setText(String.valueOf(snapshot.size()));
                    tvRevenue.setText(String.format(Locale.US, "%.3f OMR", revenue));
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Could not load statistics: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}