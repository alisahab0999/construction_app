package com.example.seekhna;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View logo = findViewById(R.id.ivLogo);
        View name = findViewById(R.id.tvName);
        View tagline = findViewById(R.id.tvTagline);

        logo.setAlpha(0f);
        logo.setScaleX(0.6f);
        logo.setScaleY(0.6f);
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700).start();

        name.setAlpha(0f);
        name.animate().alpha(1f).setStartDelay(400).setDuration(600).start();
        tagline.setAlpha(0f);
        tagline.animate().alpha(1f).setStartDelay(700).setDuration(600).start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, DashboardActivity.class));
            finish();
        }, 2000);
    }
}