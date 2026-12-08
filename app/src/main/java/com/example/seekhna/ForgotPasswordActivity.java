package com.example.seekhna;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {
    EditText etEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        etEmail = findViewById(R.id.etEmail);
    }

    public void sendLink(View v) {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) { etEmail.setError("Enter your email"); return; }
        if (!email.equals(UserStore.email)) { etEmail.setError("Email not found"); return; }
        Toast.makeText(this, "Recovery link sent (simulated)", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, ResetPasswordActivity.class));
        finish();
    }
}