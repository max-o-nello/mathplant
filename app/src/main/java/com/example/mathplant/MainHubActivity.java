package com.example.mathplant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainHubActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private SharedPreferences sharedPreferences;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_hub);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);
        tvWelcome = findViewById(R.id.tvWelcome);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        // Устанавливаем приветствие
        String username = sharedPreferences.getString("username", "Ковбой");
        tvWelcome.setText("Добро пожаловать, " + username + "!");

        bottomNavigation.setOnNavigationItemSelectedListener(navListener);

        // По умолчанию открываем "Мои растения"
        if (getIntent().getBooleanExtra("openPlant", false) ||
                sharedPreferences.getBoolean("storyCompleted", false)) {
            bottomNavigation.setSelectedItemId(R.id.nav_plant);
            Intent intent = new Intent(MainHubActivity.this, MyPlantActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        } else {
            bottomNavigation.setSelectedItemId(R.id.nav_battle);
        }
    }

    private BottomNavigationView.OnNavigationItemSelectedListener navListener =
            new BottomNavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();

                    if (id == R.id.nav_plant) {
                        Intent intent = new Intent(MainHubActivity.this, MyPlantActivity.class);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        finish();
                        return true;
                    } else if (id == R.id.nav_battle) {
                        Intent intent = new Intent(MainHubActivity.this, BattleActivity.class);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        finish();
                        return true;
                    } else if (id == R.id.nav_shop) {
                        Intent intent = new Intent(MainHubActivity.this, ShopActivity.class);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        finish();
                        return true;
                    }
                    return false;
                }
            };

    @Override
    protected void onResume() {
        super.onResume();
        // Обновляем приветствие при возвращении
        String username = sharedPreferences.getString("username", "Ковбой");
        tvWelcome.setText("Добро пожаловать, " + username + "!");
    }
}