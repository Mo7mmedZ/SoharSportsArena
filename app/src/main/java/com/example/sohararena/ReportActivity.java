package com.example.sohararena;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class ReportActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvSummary, tvEmpty;
    private Button btnBack;

    private final List<Booking> bookings = new ArrayList<>();
    private BookingAdapter adapter;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String role = "user";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String r = getIntent().getStringExtra("role");
        if (r != null) role = r;

        recyclerView = findViewById(R.id.recyclerView);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);

        adapter = new BookingAdapter(bookings, booking -> {
            Intent i = new Intent(ReportActivity.this, BookingActivity.class);
            i.putExtra("bookingId", booking.getBookingId());
            i.putExtra("role", role);
            startActivity(i);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        Query query;
        if ("admin".equals(role)) {
            query = db.collection("bookings");
        } else {
            query = db.collection("bookings")
                    .whereEqualTo("ownerUid", auth.getCurrentUser().getUid());
        }

        query.get()
                .addOnSuccessListener(snapshot -> {
                    bookings.clear();
                    double total = 0;
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Booking b = doc.toObject(Booking.class);
                        if (b != null) {
                            b.setBookingId(doc.getId());
                            bookings.add(b);
                            total += b.getTotalAmount();
                        }
                    }
                    adapter.notifyDataSetChanged();
                    tvSummary.setText(String.format(Locale.US,
                            "Bookings: %d   |   Total: %.3f OMR", bookings.size(), total));
                    tvEmpty.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Could not load data: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}