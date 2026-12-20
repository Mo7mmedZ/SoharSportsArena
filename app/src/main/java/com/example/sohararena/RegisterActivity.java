package com.example.sohararena;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;


public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilFullName, tilEmail, tilPhone, tilPassword, tilConfirm;
    private TextInputEditText etFullName, etEmail, etPhone, etPassword, etConfirm;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TextView tvGoLogin;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tilFullName = findViewById(R.id.tilFullName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBar);
        tvGoLogin = findViewById(R.id.tvGoLogin);

        btnRegister.setOnClickListener(v -> {
            if (validateInput()) {
                registerUser();
            }
        });

        tvGoLogin.setOnClickListener(v -> finish());
    }


    private boolean validateInput() {
        boolean valid = true;
        String name = getText(etFullName);
        String email = getText(etEmail);
        String phone = getText(etPhone);
        String password = getText(etPassword);
        String confirm = getText(etConfirm);

        if (name.isEmpty()) {
            tilFullName.setError("Full name is required");
            valid = false;
        } else if (!name.matches("^[\\p{L} ]+$")) {
            tilFullName.setError("Name must contain letters only");
            valid = false;
        } else {
            tilFullName.setError(null);
        }

        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address");
            valid = false;
        } else {
            tilEmail.setError(null);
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

        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            valid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            valid = false;
        } else {
            tilPassword.setError(null);
        }

        if (confirm.isEmpty()) {
            tilConfirm.setError("Please confirm your password");
            valid = false;
        } else if (!confirm.equals(password)) {
            tilConfirm.setError("Passwords do not match");
            valid = false;
        } else {
            tilConfirm.setError(null);
        }
        return valid;
    }

    private void registerUser() {
        setLoading(true);
        String email = getText(etEmail);
        String password = getText(etPassword);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && auth.getCurrentUser() != null) {
                        saveUserProfile(auth.getCurrentUser().getUid());
                    } else {
                        setLoading(false);
                        String msg = task.getException() != null
                                ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(this, "Registration failed: " + msg,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserProfile(String uid) {
        Map<String, Object> user = new HashMap<>();
        user.put("uid", uid);
        user.put("fullName", getText(etFullName));
        user.put("email", getText(etEmail));
        user.put("phone", getText(etPhone));
        user.put("role", "user");

        db.collection("users").document(uid).set(user)
                .addOnSuccessListener(unused -> {
                    setLoading(false);
                    auth.signOut();
                    Toast.makeText(this, "Account created successfully. Please log in.",
                            Toast.LENGTH_LONG).show();
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Could not save profile: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}