package com.example.seekhna;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
    }

    public void openModule(View v) {
        String module = v.getTag().toString();
        switch (module) {
            case "estimator":
                startActivity(new Intent(this, EstimatorActivity.class));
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