package com.example.seekhna;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.os.LocaleListCompat;

public class DashboardActivity extends AppCompatActivity {
    TextView tvWeather;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        tvWeather = findViewById(R.id.tvWeather);

        // Android 13+ asks permission before showing notifications
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        WeatherHelper.load(this, tvWeather); // refreshes after the city changes in Settings
    }

    public void openModule(View v) {
        String module = v.getTag().toString();
        switch (module) {
            case "estimator":
                startActivity(new Intent(this, EstimatorHubActivity.class));
                break;
            case "converter":
                startActivity(new Intent(this, UnitConverterActivity.class));
                break;
            case "prices":
                openHome(0);
                break;
            case "projects":
                openHome(1);
                break;
            case "tasks":
                openHome(2);
                break;
            case "expenses":
                openHome(3);
                break;
            case "resources":
                startActivity(new Intent(this, WebActivity.class));
                break;
            case "settings":
                startActivity(new Intent(this, SettingsActivity.class));
                break;
        }
    }

    void openHome(int tab) {
        Intent i = new Intent(this, HomeActivity.class);
        i.putExtra("tab", tab);
        startActivity(i);
    }

    public void toggleLanguage(View v) {
        LocaleListCompat current = AppCompatDelegate.getApplicationLocales();
        boolean isUrdu = !current.isEmpty() && "ur".equals(current.get(0).getLanguage());
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(isUrdu ? "en" : "ur"));
    }
}