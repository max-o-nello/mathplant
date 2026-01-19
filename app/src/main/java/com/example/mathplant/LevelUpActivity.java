package com.example.mathplant;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class LevelUpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_up);

        TextView tvCongratulations = findViewById(R.id.tvCongratulations);
        TextView tvDescription = findViewById(R.id.tvDescription);
        Button btnContinue = findViewById(R.id.btnContinue);
        Button btnBack = findViewById(R.id.btnBack);

        String currentLevel = getIntent().getStringExtra("currentLevel");
        String nextLevel = getIntent().getStringExtra("nextLevel");

        String levelName = "";
        String nextLevelName = "";
        String description = "";

        if (currentLevel.equals("beginner")) {
            levelName = "Начинающий";
            nextLevelName = "Любитель";
            description = "Отлично! Ты освоил базовые навыки.\n" +
                    "Теперь ты можешь выбрать любой уровень сложности!\n\n" +
                    "Что дальше?\n" +
                    "• Попробуй уровень 'Любитель' для более сложных задач\n" +
                    "• Или вернись к 'Начинающему' для повторения";
        } else if (currentLevel.equals("amateur")) {
            levelName = "Любитель";
            nextLevelName = "Продвинутый";
            description = "Потрясающе! Ты справился со средним уровнем.\n" +
                    "Теперь ты можешь выбрать любой уровень сложности!\n\n" +
                    "Что дальше?\n" +
                    "• Попробуй уровень 'Продвинутый' для настоящего вызова\n" +
                    "• Или вернись к другим уровням для практики";
        } else if (currentLevel.equals("pro")) {
            levelName = "Продвинутый";
            nextLevelName = "Мастер";
            description = "Великолепно! Ты прошел самый сложный уровень!\n" +
                    "Ты настоящий Мастер Математики!\n\n" +
                    "Что дальше?\n" +
                    "• Попробуй другие уровни для совершенствования\n" +
                    "• Или начни заново, чтобы улучшить результаты";
        }

        tvCongratulations.setText(String.format(
                "Поздравляем!\nТы успешно прошел уровень \"%s\"!",
                levelName
        ));

        tvDescription.setText(description);

        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(LevelUpActivity.this, WelcomeActivity.class);
            startActivity(intent);
            finish();
        });

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(LevelUpActivity.this, WelcomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}