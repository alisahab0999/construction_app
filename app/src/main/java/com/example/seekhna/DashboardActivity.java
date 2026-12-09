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
        String module = v.getTag().toString();
        if (module.equals(getString(R.string.mod_prices))) {
            startActivity(new Intent(this, HomeActivity.class));
        } else {
            Toast.makeText(this, module + " - coming in the next assignment",
                    Toast.LENGTH_SHORT).show();
        }
    }

    public void goProfile(View v) {
        startActivity(new Intent(this, ProfileActivity.class));
    }
}