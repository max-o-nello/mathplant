package com.example.mathplant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private UserRepository userRepository;
    private String currentUsername;
    private String currentLevel;
    private int currentScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);
        boolean storyCompleted = sharedPreferences.getBoolean("storyCompleted", false);

        if (storyCompleted) {
            Intent intent = new Intent(WelcomeActivity.this, MainHubActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_welcome);

        userRepository = new UserRepository(this);
        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);

        getCurrentUserData();
        setupUI();
        setupButtonListeners();
    }

    private void getCurrentUserData() {
        currentUsername = sharedPreferences.getString("username", "Ковбой");
        currentLevel = sharedPreferences.getString("currentLevel", "beginner");
        currentScore = sharedPreferences.getInt("score", 0);
    }

    private void setupUI() {
        ImageView logo = findViewById(R.id.appLogoWelcome);
        TextView welcomeText = findViewById(R.id.welcomeText);

        String greeting = String.format(
                "Привет, %s! Меня зовут Мудрый Фикус.\n\n" +
                        "Текущий уровень: %s\n" +
                        "Твои очки: %d\n\n" +
                        "Выбери уровень сложности для тестирования:",
                currentUsername,
                getLevelDisplayName(currentLevel),
                currentScore
        );

        welcomeText.setText(greeting);
    }

    private String getLevelDisplayName(String level) {
        switch (level) {
            case "beginner": return "Начинающий";
            case "amateur": return "Любитель";
            case "pro": return "Продвинутый";
            default: return "Начинающий";
        }
    }

    private void setupButtonListeners() {
        findViewById(R.id.btnBeginner).setOnClickListener(v -> startTest("beginner"));
        findViewById(R.id.btnAmateur).setOnClickListener(v -> startTest("amateur"));
        findViewById(R.id.btnPro).setOnClickListener(v -> startTest("pro"));
    }

    private void startTest(String level) {
        Intent intent = new Intent(WelcomeActivity.this, AnnotationActivity.class);
        intent.putExtra("level", level);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_profile) {
            showProfile();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        } else if (id == R.id.action_settings) {
            showSettings();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        startActivity(intent);
    }

    private void logout() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти?")
                .setPositiveButton("Да", (dialog, which) -> performLogout())
                .setNegativeButton("Нет", null)
                .show();
    }

    private void performLogout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showSettings() {
        Toast.makeText(this, "Настройки (в разработке)", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean storyCompleted = sharedPreferences.getBoolean("storyCompleted", false);
        if (storyCompleted) {
            Intent intent = new Intent(WelcomeActivity.this, MainHubActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        getCurrentUserData();
        setupUI();
    }
}