package com.example.mathplant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class TestActivity extends AppCompatActivity {

    private TextView tvQuestion;
    private TextView tvQuestionNumber;
    private EditText etAnswer;
    private Button btnSubmit;
    private LinearLayout layoutResult;
    private TextView tvResult;
    private Button btnNext;
    private Button btnHint;
    private Button btnSolution;
    private TextView tvAttempts;
    private TextView tvLevelInfo;

    private List<MathTask> tasks;
    private int currentTaskIndex = 0;
    private int correctAnswers = 0;
    private int attempts = 2;
    private int currentAttempts = 0;
    private String selectedLevel;
    private MathTaskGenerator generator;

    private UserRepository userRepository;
    private SharedPreferences sharedPreferences;
    private int userId;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        userRepository = new UserRepository(getApplication());
        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);

        userId = sharedPreferences.getInt("userId", -1);
        username = sharedPreferences.getString("username", "Ковбой");

        selectedLevel = getIntent().getStringExtra("level");
        generator = new MathTaskGenerator();
        tasks = generateTasks(5);

        tvQuestion = findViewById(R.id.tvQuestion);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        etAnswer = findViewById(R.id.etAnswer);
        btnSubmit = findViewById(R.id.btnSubmit);
        layoutResult = findViewById(R.id.layoutResult);
        tvResult = findViewById(R.id.tvResult);
        btnNext = findViewById(R.id.btnNext);
        btnHint = findViewById(R.id.btnHint);
        btnSolution = findViewById(R.id.btnSolution);
        tvAttempts = findViewById(R.id.tvAttempts);
        tvLevelInfo = findViewById(R.id.tvLevelInfo);

        btnHint.setVisibility(View.GONE);
        btnSolution.setVisibility(View.GONE);

        updateLevelInfo();

        showCurrentTask();

        btnSubmit.setOnClickListener(v -> checkAnswer());

        btnNext.setOnClickListener(v -> {
            if (currentTaskIndex < tasks.size() - 1) {
                currentTaskIndex++;
                attempts = 2;
                currentAttempts = 0;
                layoutResult.setVisibility(View.GONE);
                btnHint.setVisibility(View.GONE);
                btnSolution.setVisibility(View.GONE);
                showCurrentTask();
            } else {
                showFinalResults();
            }
        });

        btnHint.setOnClickListener(v -> {
            MathTask currentTask = tasks.get(currentTaskIndex);
            Toast.makeText(this, currentTask.getHint(), Toast.LENGTH_LONG).show();
        });

        btnSolution.setOnClickListener(v -> {
            MathTask currentTask = tasks.get(currentTaskIndex);
            tvResult.setText(currentTask.getSolution());
            layoutResult.setVisibility(View.VISIBLE);
            btnSubmit.setEnabled(false);
        });
    }

    private void updateLevelInfo() {
        if (tvLevelInfo != null && selectedLevel != null) {
            String levelName = getLevelDisplayName(selectedLevel);
            tvLevelInfo.setText("Уровень теста: " + levelName);
        }
    }

    private String getLevelDisplayName(String level) {
        switch (level) {
            case "beginner": return "Начинающий";
            case "amateur": return "Любитель";
            case "pro": return "Продвинутый";
            default: return "Начинающий";
        }
    }

    private List<MathTask> generateTasks(int count) {
        List<MathTask> taskList = new ArrayList<>();
        int level = getLevelNumber(selectedLevel);

        for (int i = 0; i < count; i++) {
            taskList.add(generator.generateTask(level));
        }

        return taskList;
    }

    private int getLevelNumber(String level) {
        switch (level) {
            case "beginner": return 1;
            case "amateur": return 2;
            case "pro": return 3;
            default: return 1;
        }
    }

    private void showCurrentTask() {
        if (currentTaskIndex < tasks.size()) {
            MathTask task = tasks.get(currentTaskIndex);

            tvQuestionNumber.setText(String.format("Вопрос %d из %d",
                    currentTaskIndex + 1, tasks.size()));
            tvQuestion.setText(task.getExpression());
            tvAttempts.setText(String.format("Попыток осталось: %d", attempts));
            etAnswer.setText("");
            etAnswer.setEnabled(true);
            btnSubmit.setEnabled(true);
            btnNext.setVisibility(View.GONE);
            layoutResult.setVisibility(View.GONE);

            btnHint.setVisibility(View.GONE);
            btnSolution.setVisibility(View.GONE);
        }
    }

    private void checkAnswer() {
        String answerText = etAnswer.getText().toString().trim();

        if (answerText.isEmpty()) {
            Toast.makeText(this, "Введите ответ! Нельзя сдать пустое задание.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            MathTask currentTask = tasks.get(currentTaskIndex);
            double userAnswer = parseAnswer(answerText);
            double correctAnswer = currentTask.getAnswer();

            double tolerance = 0.001;
            if (correctAnswer != Math.round(correctAnswer)) {
                tolerance = 0.01;
            }

            boolean isCorrect = Math.abs(userAnswer - correctAnswer) < tolerance;

            currentAttempts++;

            if (isCorrect) {
                correctAnswers++;
                tvResult.setText("✓ Правильно!\nПравильный ответ: " +
                        formatAnswer(correctAnswer));
                layoutResult.setVisibility(View.VISIBLE);
                etAnswer.setEnabled(false);
                btnSubmit.setEnabled(false);
                btnHint.setVisibility(View.GONE);
                btnSolution.setVisibility(View.GONE);
                btnNext.setVisibility(View.VISIBLE);

                if (currentTaskIndex == tasks.size() - 1) {
                    btnNext.setText("Завершить");
                }

                updateUserScore(10 * getLevelNumber(selectedLevel));

            } else {
                attempts--;

                if (attempts > 0) {
                    if (currentAttempts == 1) {
                        btnHint.setVisibility(View.VISIBLE);
                    }

                    Toast.makeText(this,
                            String.format("Неверно! Осталось попыток: %d", attempts),
                            Toast.LENGTH_SHORT).show();
                    tvAttempts.setText(String.format("Попыток осталось: %d", attempts));
                    etAnswer.setText("");

                    if (attempts == 0) {
                        btnSolution.setVisibility(View.VISIBLE);
                    }
                } else {
                    tvResult.setText("✗ Неверно!\nПравильный ответ: " +
                            formatAnswer(correctAnswer));
                    layoutResult.setVisibility(View.VISIBLE);
                    etAnswer.setEnabled(false);
                    btnSubmit.setEnabled(false);
                    btnHint.setVisibility(View.GONE);
                    btnSolution.setVisibility(View.GONE);
                    btnNext.setVisibility(View.VISIBLE);

                    if (currentTaskIndex == tasks.size() - 1) {
                        btnNext.setText("Завершить");
                    }
                }
            }
        } catch (NumberFormatException e) {
            if (e.getMessage() != null && e.getMessage().contains("корнем")) {
                Toast.makeText(this, "Пожалуйста, вычислите выражение и введите числовой ответ",
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Введите число или дробь (например: 0.5 или 1/2)!",
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка при проверке ответа",
                    Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private double parseAnswer(String answerText) throws NumberFormatException {
        answerText = answerText.replace(',', '.').trim();

        answerText = answerText.replaceAll("\\s+", "");

        if (answerText.contains("/")) {
            String[] parts = answerText.split("/");
            if (parts.length != 2) {
                throw new NumberFormatException("Неправильный формат дроби");
            }
            double numerator = Double.parseDouble(parts[0].trim());
            double denominator = Double.parseDouble(parts[1].trim());
            if (denominator == 0) {
                throw new NumberFormatException("Деление на ноль");
            }
            return numerator / denominator;
        }

        try {
            return Double.parseDouble(answerText);
        } catch (NumberFormatException e) {
            if (answerText.contains("√") || answerText.contains("sqrt")) {
                throw new NumberFormatException("Введите числовое значение, а не выражение с корнем");
            }
            throw e;
        }
    }

    private String formatAnswer(double answer) {
        double rounded = Math.round(answer * 10000.0) / 10000.0;

        if (Math.abs(rounded - Math.round(rounded)) < 0.0001) {
            return String.valueOf((int) Math.round(rounded));
        }

        if (Math.abs(rounded - 0.5) < 0.001) return "1/2";
        if (Math.abs(rounded + 0.5) < 0.001) return "-1/2";
        if (Math.abs(rounded - 0.25) < 0.001) return "1/4";
        if (Math.abs(rounded + 0.25) < 0.001) return "-1/4";
        if (Math.abs(rounded - 0.75) < 0.001) return "3/4";
        if (Math.abs(rounded + 0.75) < 0.001) return "-3/4";
        if (Math.abs(rounded - 0.333) < 0.001) return "1/3";
        if (Math.abs(rounded + 0.333) < 0.001) return "-1/3";
        if (Math.abs(rounded - 0.667) < 0.001) return "2/3";
        if (Math.abs(rounded + 0.667) < 0.001) return "-2/3";

        return String.format("%.3f", rounded).replace(',', '.');
    }

    private void updateUserScore(int pointsToAdd) {
        int currentScore = sharedPreferences.getInt("score", 0);
        int newScore = currentScore + pointsToAdd;

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("score", newScore);
        editor.apply();

        if (userId != -1) {
            String currentUserLevel = sharedPreferences.getString("currentLevel", "beginner");
            userRepository.updateUserProgress(userId, currentUserLevel, newScore);
        }
    }

    private void showFinalResults() {
        if (correctAnswers == tasks.size()) {
            SharedPreferences.Editor editor = sharedPreferences.edit();

            if (selectedLevel.equals("beginner")) {
                editor.putString("currentLevel", "amateur");
            } else if (selectedLevel.equals("amateur")) {
                editor.putString("currentLevel", "pro");
            } else if (selectedLevel.equals("pro")) {
                editor.putString("currentLevel", "pro");
            }
            editor.apply();

            if (selectedLevel.equals("pro")) {
                Intent intent = new Intent(this, FinalCongratulationsActivity.class);
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(this, LevelUpActivity.class);
                intent.putExtra("currentLevel", selectedLevel);

                String nextLevel = "beginner";
                switch (selectedLevel) {
                    case "beginner": nextLevel = "amateur"; break;
                    case "amateur": nextLevel = "pro"; break;
                }

                intent.putExtra("nextLevel", nextLevel);
                startActivity(intent);
                finish();
            }
        } else {
            Intent intent = new Intent(this, ResultsActivity.class);
            intent.putExtra("correct", correctAnswers);
            intent.putExtra("total", tasks.size());
            intent.putExtra("level", selectedLevel);
            startActivity(intent);
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Выход из теста")
                .setMessage("Вы уверены, что хотите выйти? Весь прогресс текущего теста будет потерян.")
                .setPositiveButton("Выйти", (dialog, which) -> {
                    super.onBackPressed();
                })
                .setNegativeButton("Остаться", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tasks != null) {
            tasks.clear();
        }
    }
}