package com.example.seekhna;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
    }

    public void login(View v) {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        if (email.isEmpty()) { etEmail.setError("Enter email"); return; }
        if (pass.isEmpty()) { etPassword.setError("Enter password"); return; }
        if (email.equals(UserStore.email) && pass.equals(UserStore.password)) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Wrong email or password", Toast.LENGTH_SHORT).show();
        }
    }

    public void goRegister(View v) {
        startActivity(new Intent(this, RegisterActivity.class));
    }

    public void goForgot(View v) {
        startActivity(new Intent(this, ForgotPasswordActivity.class));
    }
}