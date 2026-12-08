package com.example.seekhna;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ResetPasswordActivity extends AppCompatActivity {
    EditText etNew, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);
        etNew = findViewById(R.id.etNew);
        etConfirm = findViewById(R.id.etConfirm);
    }

    public void resetPassword(View v) {
        String pass = etNew.getText().toString();
        String confirm = etConfirm.getText().toString();
        if (pass.length() < 6) { etNew.setError("Minimum 6 characters"); return; }
        if (!pass.equals(confirm)) { etConfirm.setError("Passwords do not match"); return; }

        UserStore.password = pass;
        Toast.makeText(this, "Password updated. Please login", Toast.LENGTH_SHORT).show();
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}