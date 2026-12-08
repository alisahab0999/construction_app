package com.example.seekhna;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
    }

    public void openModule(View v) {
        Toast.makeText(this, v.getTag() + " - coming in the next assignment",
                Toast.LENGTH_SHORT).show();
    }

    public void goProfile(View v) {
        startActivity(new Intent(this, ProfileActivity.class));
    }
}