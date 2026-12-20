package com.example.sohararena;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;


public class BookingActivity extends AppCompatActivity {


    private static final List<String> COURTS = Arrays.asList("Football", "Basketball", "Tennis");
    private static final double[] PRICES = {15.0, 8.0, 6.0};
    private static final int MAX_HOURS = 8;
    private static final int DISCOUNT_FROM_HOURS = 3;
    private static final double DISCOUNT_RATE = 0.10;

    private TextInputLayout tilName, tilPhone, tilDate, tilHours;
    private TextInputEditText etName, etPhone, etDate, etHours;
    private Spinner spCourt;
    private TextView tvMode, tvPrice, tvTotal;
    private Button btnCalculate, btnInsert, btnUpdate, btnDelete, btnReset, btnReport, btnClose;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String role = "user";
    private String bookingId = null;
    private String ownerUid = null;
    private boolean editing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();


        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String r = getIntent().getStringExtra("role");
        if (r != null) role = r;
        bookingId = getIntent().getStringExtra("bookingId");

        bindViews();
        setupSpinner();
        setupDatePicker();
        setupButtons();

        if (bookingId == null) {

            tvMode.setText("New Booking");
            setFieldsEnabled(true);
            btnUpdate.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
        } else {

            tvMode.setText("Booking Details");
            btnInsert.setVisibility(View.GONE);
            setFieldsEnabled(false);
            loadBooking();
        }
    }

    private void bindViews() {
        tilName = findViewById(R.id.tilName);
        tilPhone = findViewById(R.id.tilPhone);
        tilDate = findViewById(R.id.tilDate);
        tilHours = findViewById(R.id.tilHours);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etDate = findViewById(R.id.etDate);
        etHours = findViewById(R.id.etHours);
        spCourt = findViewById(R.id.spCourt);
        tvMode = findViewById(R.id.tvMode);
        tvPrice = findViewById(R.id.tvPrice);
        tvTotal = findViewById(R.id.tvTotal);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnInsert = findViewById(R.id.btnInsert);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnReset = findViewById(R.id.btnReset);
        btnReport = findViewById(R.id.btnReport);
        btnClose = findViewById(R.id.btnClose);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, COURTS);
        spCourt.setAdapter(adapter);
        spCourt.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tvPrice.setText(String.format(Locale.US,
                        "Price per hour: %.3f OMR", PRICES[position]));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }


    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, day) -> etDate.setText(
                            String.format(Locale.US, "%02d/%02d/%04d", day, month + 1, year)),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000); // no past dates
            dialog.show();
        });
    }


    private void setupButtons() {

        btnCalculate.setOnClickListener(v -> {
            if (validateInput()) {
                calculateTotal();
            }
        });


        btnInsert.setOnClickListener(v -> insertBooking());


        btnUpdate.setOnClickListener(v -> {
            if (!editing) {
                editing = true;
                setFieldsEnabled(true);
                btnUpdate.setText("Save Changes");
                Toast.makeText(this, "Edit the fields, then press Save Changes",
                        Toast.LENGTH_SHORT).show();
            } else {
                updateBooking();
            }
        });


        btnDelete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete booking")
                .setMessage("Are you sure you want to delete this booking?")
                .setPositiveButton("Delete", (d, w) -> deleteBooking())
                .setNegativeButton("Cancel", null)
                .show());


        btnReset.setOnClickListener(v -> {
            if (bookingId != null && !editing) {
                Toast.makeText(this, "Press Update first to edit this booking",
                        Toast.LENGTH_SHORT).show();
            } else {
                resetFields();
            }
        });


        btnReport.setOnClickListener(v -> {
            Intent i = new Intent(this, ReportActivity.class);
            i.putExtra("role", role);
            startActivity(i);
        });


        btnClose.setOnClickListener(v -> finishAffinity());
    }



    private boolean validateInput() {
        boolean valid = true;
        String name = getText(etName);
        String phone = getText(etPhone);
        String date = getText(etDate);
        String hoursText = getText(etHours);

        if (name.isEmpty()) {
            tilName.setError("Customer name is required");
            valid = false;
        } else if (!name.matches("^[\\p{L} ]+$")) {
            tilName.setError("Name must contain letters only");
            valid = false;
        } else {
            tilName.setError(null);
        }

        if (phone.isEmpty()) {
            tilPhone.setError("Phone number is required");
            valid = false;
        } else if (!phone.matches("^[79][0-9]{7}$")) {
            tilPhone.setError("Enter 8 digits starting with 7 or 9");
            valid = false;
        } else {
            tilPhone.setError(null);
        }

        if (date.isEmpty()) {
            tilDate.setError("Please select a date");
            valid = false;
        } else {
            tilDate.setError(null);
        }

        if (hoursText.isEmpty()) {
            tilHours.setError("Number of hours is required");
            valid = false;
        } else {
            try {
                int h = Integer.parseInt(hoursText);
                if (h < 1 || h > MAX_HOURS) {
                    tilHours.setError("Hours must be between 1 and " + MAX_HOURS);
                    valid = false;
                } else {
                    tilHours.setError(null);
                }
            } catch (NumberFormatException e) {
                tilHours.setError("Enter a valid number");
                valid = false;
            }
        }
        return valid;
    }


    private double calculateTotal() {
        int index = spCourt.getSelectedItemPosition();
        double price = PRICES[index];
        int hours = Integer.parseInt(getText(etHours));

        double subtotal = price * hours;
        double discount = (hours >= DISCOUNT_FROM_HOURS) ? subtotal * DISCOUNT_RATE : 0;
        double total = subtotal - discount;

        tvPrice.setText(String.format(Locale.US, "Price per hour: %.3f OMR", price));
        tvTotal.setText(String.format(Locale.US,
                "Subtotal: %.3f OMR\nDiscount (10%%): -%.3f OMR\nTOTAL: %.3f OMR",
                subtotal, discount, total));
        return total;
    }

    private Booking buildBooking() {
        Booking b = new Booking();
        int index = spCourt.getSelectedItemPosition();
        b.setCustomerName(getText(etName));
        b.setPhone(getText(etPhone));
        b.setCourt(COURTS.get(index));
        b.setDate(getText(etDate));
        b.setHours(Integer.parseInt(getText(etHours)));
        b.setPricePerHour(PRICES[index]);
        b.setTotalAmount(calculateTotal());
        return b;
    }



    private void insertBooking() {
        if (!validateInput()) return;

        Booking b = buildBooking();
        b.setOwnerUid(auth.getCurrentUser().getUid());

        DocumentReference ref = db.collection("bookings").document(); // auto id
        b.setBookingId(ref.getId());

        ref.set(b)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Booking saved successfully", Toast.LENGTH_SHORT).show();
                    resetFields();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void loadBooking() {
        db.collection("bookings").document(bookingId).get()
                .addOnSuccessListener(doc -> {
                    Booking b = doc.toObject(Booking.class);
                    if (b == null) {
                        Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    ownerUid = b.getOwnerUid();
                    etName.setText(b.getCustomerName());
                    etPhone.setText(b.getPhone());
                    etDate.setText(b.getDate());
                    etHours.setText(String.valueOf(b.getHours()));
                    int pos = COURTS.indexOf(b.getCourt());
                    spCourt.setSelection(Math.max(pos, 0));
                    calculateTotal();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Load failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void updateBooking() {
        if (!validateInput()) return;

        Booking b = buildBooking();
        b.setBookingId(bookingId);
        b.setOwnerUid(ownerUid);

        db.collection("bookings").document(bookingId).set(b)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Booking updated", Toast.LENGTH_SHORT).show();
                    editing = false;
                    setFieldsEnabled(false);
                    btnUpdate.setText("Update");
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void deleteBooking() {
        db.collection("bookings").document(bookingId).delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Booking deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }



    private void resetFields() {
        etName.setText("");
        etPhone.setText("");
        etDate.setText("");
        etHours.setText("");
        spCourt.setSelection(0);
        tvTotal.setText("");
        tilName.setError(null);
        tilPhone.setError(null);
        tilDate.setError(null);
        tilHours.setError(null);
    }

    private void setFieldsEnabled(boolean enabled) {
        etName.setEnabled(enabled);
        etPhone.setEnabled(enabled);
        etDate.setEnabled(enabled);
        etHours.setEnabled(enabled);
        spCourt.setEnabled(enabled);
        btnCalculate.setEnabled(enabled);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}