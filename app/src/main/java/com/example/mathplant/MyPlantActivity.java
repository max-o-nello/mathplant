package com.example.mathplant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MyPlantActivity extends AppCompatActivity {

    private TextView tvScore;
    private SharedPreferences sharedPreferences;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_plant);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);
        tvScore = findViewById(R.id.tvScore);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        bottomNavigation.setOnNavigationItemSelectedListener(navListener);
        bottomNavigation.setSelectedItemId(R.id.nav_plant);

        loadScore();
    }

    private BottomNavigationView.OnNavigationItemSelectedListener navListener =
            new BottomNavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();

                    if (id == R.id.nav_plant) {
                        return true;
                    } else if (id == R.id.nav_battle) {
                        Intent intent = new Intent(MyPlantActivity.this, BattleActivity.class);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        finish();
                        return true;
                    } else if (id == R.id.nav_shop) {
                        Intent intent = new Intent(MyPlantActivity.this, ShopActivity.class);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        finish();
                        return true;
                    }
                    return false;
                }
            };

    private void loadScore() {
        int score = sharedPreferences.getInt("score", 0);
        tvScore.setText("Очки: " + score);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadScore();
    }
}