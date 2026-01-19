package com.example.mathplant;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AnnotationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annotation);

        TextView annotationText = findViewById(R.id.annotationText);
        Button btnStart = findViewById(R.id.btnStart);
        Button btnBack = findViewById(R.id.btnBack);

        String level = getIntent().getStringExtra("level");
        String levelName = getLevelName(level);
        String annotation = getAnnotationForLevel(level);

        annotationText.setText(annotation);

        btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(AnnotationActivity.this, TestActivity.class);
            intent.putExtra("level", level);
            startActivity(intent);
            finish();
        });

        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    private String getLevelName(String level) {
        switch (level) {
            case "beginner": return "Начинающий";
            case "amateur": return "Любитель";
            case "pro": return "Продвинутый";
            default: return "Начинающий";
        }
    }

    private String getAnnotationForLevel(String level) {
        switch (level) {
            case "beginner":
                return "Уровень: Начинающий\n\n" +
                        "Тебе предстоит решить 5 заданий.\n" +
                        "Тема: сложение и вычитание выражений.\n" +
                        "У тебя есть 2 попытки на каждый вопрос.\n\n" +
                        "Мудрый Фикус верит в тебя!";

            case "amateur":
                return "Уровень: Любитель\n\n" +
                        "Тебе предстоит решить 5 заданий.\n" +
                        "Темы: умножение, деление, степени, дроби, корни.\n" +
                        "У тебя есть 2 попытки на каждый вопрос.\n\n" +
                        "Покажи, на что ты способен!";

            case "pro":
                return "Уровень: Продвинутый\n\n" +
                        "Тебе предстоит решить 5 заданий.\n" +
                        "Темы: тригонометрия, сложные выражения.\n" +
                        "У тебя есть 2 попытки на каждый вопрос.\n\n" +
                        "Это настоящий вызов для мастера!";

            default:
                return "Выбери уровень и начнем тестирование!";
        }
    }
}