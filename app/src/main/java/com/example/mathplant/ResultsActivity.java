package com.example.mathplant;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        TextView tvResults = findViewById(R.id.tvResults);
        TextView tvMessage = findViewById(R.id.tvMessage);
        Button btnTryAgain = findViewById(R.id.btnTryAgain);
        Button btnOtherLevel = findViewById(R.id.btnOtherLevel);

        int correct = getIntent().getIntExtra("correct", 0);
        int total = getIntent().getIntExtra("total", 5);
        String level = getIntent().getStringExtra("level");

        String levelName = getLevelName(level);
        double percentage = (correct * 100.0) / total;

        tvResults.setText(String.format(
                "Результаты теста\nУровень: %s\n\n" +
                        "Правильных ответов: %d из %d\n" +
                        "Процент выполнения: %.1f%%",
                levelName, correct, total, percentage
        ));

        String message;
        if (percentage >= 80) {
            message = "Хороший результат! Почти получилось!\n" +
                    "Попробуй еще раз - у тебя обязательно получится!";
        } else if (percentage >= 50) {
            message = "Неплохо, но есть куда расти!\n" +
                    "Повтори материал и попробуй снова!";
        } else {
            message = "Нужно подтянуть знания!\n" +
                    "Попробуй более легкий уровень для тренировки.";
        }
        tvMessage.setText(message);

        btnTryAgain.setOnClickListener(v -> {
            Intent intent = new Intent(ResultsActivity.this, TestActivity.class);
            intent.putExtra("level", level);
            startActivity(intent);
            finish();
        });

        btnOtherLevel.setOnClickListener(v -> {
            Intent intent = new Intent(ResultsActivity.this, WelcomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private String getLevelName(String level) {
        switch (level) {
            case "beginner": return "Начинающий";
            case "amateur": return "Любитель";
            case "pro": return "Продвинутый";
            default: return "Неизвестный";
        }
    }
}