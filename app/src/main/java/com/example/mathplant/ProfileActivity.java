package com.example.mathplant;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private UserRepository userRepository;
    private TextView tvUsername, tvEmail, tvLevel, tvScore, tvRegistrationDate;
    private Button btnBack, btnResetProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);
        userRepository = new UserRepository(getApplication());

        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvLevel = findViewById(R.id.tvLevel);
        tvScore = findViewById(R.id.tvScore);
        tvRegistrationDate = findViewById(R.id.tvRegistrationDate);
        btnBack = findViewById(R.id.btnBack);
        btnResetProgress = findViewById(R.id.btnResetProgress);

        loadProfileData();

        btnBack.setOnClickListener(v -> finish());

        btnResetProgress.setOnClickListener(v -> showResetConfirmation());
    }

    private void loadProfileData() {
        String username = sharedPreferences.getString("username", "Пользователь");
        String email = sharedPreferences.getString("email", "Не указан");
        String level = sharedPreferences.getString("currentLevel", "beginner");
        int score = sharedPreferences.getInt("score", 0);
        int userId = sharedPreferences.getInt("userId", -1);

        tvUsername.setText("Имя: " + username);
        tvEmail.setText("Email: " + email);
        tvLevel.setText("Текущий уровень: " + getLevelDisplayName(level));
        tvScore.setText("Очки: " + score);

        if (userId != -1) {
            loadAdditionalUserData(userId);
        }
    }

    private void loadAdditionalUserData(int userId) {
        new Thread(() -> {
            User user = userRepository.getUserByUsername(
                    sharedPreferences.getString("username", ""));

            if (user != null) {
                runOnUiThread(() -> {
                    String regDate = formatDate(user.registrationDate);
                    tvRegistrationDate.setText("Дата регистрации: " + regDate);
                });
            }
        }).start();
    }

    private String getLevelDisplayName(String level) {
        switch (level) {
            case "beginner": return "Начинающий";
            case "amateur": return "Любитель";
            case "pro": return "Продвинутый";
            default: return "Начинающий";
        }
    }

    private String formatDate(long timestamp) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm");
        return sdf.format(new java.util.Date(timestamp));
    }

    private void showResetConfirmation() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Сброс прогресса")
                .setMessage("Вы уверены, что хотите сбросить весь прогресс?\n" +
                        "Это действие нельзя отменить.")
                .setPositiveButton("Сбросить", (dialog, which) -> resetProgress())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void resetProgress() {
        int userId = sharedPreferences.getInt("userId", -1);

        if (userId != -1) {
            new Thread(() -> {
                userRepository.updateUserProgress(userId, "beginner", 0);

                runOnUiThread(() -> {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("currentLevel", "beginner");
                    editor.putInt("score", 0);
                    editor.apply();

                    tvLevel.setText("Текущий уровень: Начинающий");
                    tvScore.setText("Очки: 0");

                    android.widget.Toast.makeText(this,
                            "Прогресс сброшен",
                            android.widget.Toast.LENGTH_SHORT).show();
                });
            }).start();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
    }
}