package com.example.mathplant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BattleActivity extends AppCompatActivity {

    private TextView tvWinStreak, tvTotalWins;
    private Button btnClassicMode, btnBlitzMode;
    private SharedPreferences sharedPreferences;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_battle);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);

        tvWinStreak = findViewById(R.id.tvWinStreak);
        tvTotalWins = findViewById(R.id.tvTotalWins);
        btnClassicMode = findViewById(R.id.btnClassicMode);
        btnBlitzMode = findViewById(R.id.btnBlitzMode);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        bottomNavigation.setOnNavigationItemSelectedListener(navListener);
        bottomNavigation.setSelectedItemId(R.id.nav_battle);

        loadStats();

        btnClassicMode.setOnClickListener(v -> {
            Intent intent = new Intent(BattleActivity.this, ClassicModeActivity.class);
            startActivity(intent);
        });

        btnBlitzMode.setOnClickListener(v -> {
            Intent intent = new Intent(BattleActivity.this, BlitzModeActivity.class);
            startActivity(intent);
        });
    }

    private BottomNavigationView.OnNavigationItemSelectedListener navListener =
            new BottomNavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();

                    if (id == R.id.nav_plant) {
                        Intent intent = new Intent(BattleActivity.this, MyPlantActivity.class);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        finish();
                        return true;
                    } else if (id == R.id.nav_battle) {
                        return true;
                    } else if (id == R.id.nav_shop) {
                        Intent intent = new Intent(BattleActivity.this, ShopActivity.class);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        finish();
                        return true;
                    }
                    return false;
                }
            };

    private void loadStats() {
        int winStreak = sharedPreferences.getInt("winStreak", 0);
        int totalWins = sharedPreferences.getInt("totalWins", 0);

        tvWinStreak.setText("Побед подряд: " + winStreak);
        tvTotalWins.setText("Всего побед: " + totalWins);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }
}