package com.example.seekhna;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    EditText etName, etEmail, etPassword, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
    }

    public void register(View v) {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (name.isEmpty()) { etName.setError("Enter your name"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.setError("Enter a valid email"); return; }
        if (pass.length() < 6) { etPassword.setError("Minimum 6 characters"); return; }
        if (!pass.equals(confirm)) { etConfirm.setError("Passwords do not match"); return; }

        UserStore.name = name;
        UserStore.email = email;
        UserStore.password = pass;
        Toast.makeText(this, "Account created. Please login", Toast.LENGTH_SHORT).show();
        finish();
    }

    public void goLogin(View v) {
        finish();
    }
}