package com.example.seekhna;

import android.content.Context;
import android.widget.TextView;
import org.json.JSONObject;
import java.util.Locale;

public class WeatherHelper {

    public static void load(Context ctx, TextView target) {
        int city = Prefs.getCity(ctx);
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + Prefs.LAT[city]
                + "&longitude=" + Prefs.LON[city]
                + "&current=temperature_2m,precipitation,wind_speed_10m";
        target.setText(R.string.weather_loading);
        HttpHelper.request("GET", url, null, null, (ok, code, body) -> {
            if (!ok) {
                target.setText(R.string.weather_error);
                return;
            }
            try {
                JSONObject cur = new JSONObject(body).getJSONObject("current");
                double temp = cur.getDouble("temperature_2m");
                double rain = cur.getDouble("precipitation");
                double wind = cur.getDouble("wind_speed_10m");
                String advice;
                if (rain > 0) advice = "Rain now: avoid pouring concrete.";
                else if (wind > 30) advice = "Strong wind: take care at height.";
                else if (temp > 35) advice = "Very hot: keep concrete well cured.";
                else advice = "Good conditions for site work.";
                target.setText(String.format(Locale.US, "%s: %.0f C, wind %.0f km/h. %s",
                        Prefs.CITIES[city], temp, wind, advice));
            } catch (Exception e) {
                target.setText(R.string.weather_error);
            }
        });
    }
}