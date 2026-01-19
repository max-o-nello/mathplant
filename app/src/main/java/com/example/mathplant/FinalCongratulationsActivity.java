package com.example.mathplant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class FinalCongratulationsActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_final_congratulations);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvMessage = findViewById(R.id.tvMessage);
        Button btnContinue = findViewById(R.id.btnContinue);

        tvTitle.setText("ПОБЕДА!");
        tvMessage.setText(
                "Поздравляем! Ты прошел все уровни сложности!\n\n" +
                        "✅ Начинающий - освоен\n" +
                        "✅ Любитель - пройден\n" +
                        "✅ Продвинутый - покорен!\n\n" +
                        "Теперь доступен классический режим в разделе 'Сражение'!"
        );

        btnContinue.setText("Продолжить");
        btnContinue.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("storyCompleted", true);
            editor.apply();

            Intent intent = new Intent(FinalCongratulationsActivity.this, MainHubActivity.class);
            startActivity(intent);
            finish();
        });
    }
}