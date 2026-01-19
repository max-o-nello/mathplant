package com.example.mathplant;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BlitzModeActivity extends AppCompatActivity {

    private TextView tvTimer;
    private TextView tvQuestion;
    private TextView tvQuestionNumber;
    private EditText etAnswer;
    private Button btnSubmit;
    private TextView tvScore;
    private TextView tvResult;

    private List<MathTaskCSV> tasks;
    private MathTaskCSV currentTask;
    private int currentQuestionIndex = 0;
    private int totalQuestions = 6;
    private int correctAnswers = 0;
    private int score = 0;
    private CountDownTimer timer;
    private long timeLeftMillis = 60000;
    private boolean isRunning = false;
    private boolean gameEnded = false;

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blitz_mode);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);

        tvTimer = findViewById(R.id.tvTimer);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        etAnswer = findViewById(R.id.etAnswer);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvScore = findViewById(R.id.tvScore);
        tvResult = findViewById(R.id.tvResult);

        tasks = loadTasksFromCSV();

        if (tasks.isEmpty()) {
            Toast.makeText(this, "Ошибка загрузки задач", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        updateTimerDisplay();

        loadNextQuestion();

        startTimer();

        btnSubmit.setOnClickListener(v -> {
            if (!gameEnded) {
                checkAnswer();
            } else {
                finish();
            }
        });
    }

    private List<MathTaskCSV> loadTasksFromCSV() {
        List<MathTaskCSV> taskList = new ArrayList<>();
        try {
            InputStream is = getResources().openRawResource(R.raw.math);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));

            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length >= 5) {
                    MathTaskCSV task = new MathTaskCSV();
                    task.difficulty = Integer.parseInt(parts[0]);
                    task.formulation = decodeMathSymbols(parts[1]);
                    task.hint = decodeMathSymbols(parts[2]);
                    task.explanation = decodeMathSymbols(parts[3]);
                    task.answer = decodeMathSymbols(parts[4]);

                    taskList.add(task);
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return taskList;
    }

    private String decodeMathSymbols(String text) {
        if (text == null) return "";

        String decoded = text;
        decoded = decoded.replace("\\n", "\n");
        decoded = decoded.replace("\\t", "\t");
        decoded = decoded.replace("\\u221A", "√");
        decoded = decoded.replace("sqrt(", "√(");
        decoded = decoded.replace("^2", "²");
        decoded = decoded.replace("^3", "³");
        decoded = decoded.replace("\\u00B2", "²");
        decoded = decoded.replace("\\u00B3", "³");
        decoded = decoded.replace("\\u03C0", "π");
        decoded = decoded.replace("pi", "π");
        decoded = decoded.replace("\\u00B0", "°");
        decoded = decoded.replace("deg", "°");
        decoded = decoded.replace("1/2", "½");
        decoded = decoded.replace("1/3", "⅓");
        decoded = decoded.replace("2/3", "⅔");
        decoded = decoded.replace("1/4", "¼");
        decoded = decoded.replace("3/4", "¾");
        decoded = decoded.replace("\\u00D7", "×");
        decoded = decoded.replace("\\u00F7", "÷");
        decoded = decoded.replace("*", "×");
        decoded = decoded.replace("/", "÷");

        return decoded;
    }

    private void startTimer() {
        if (timer != null) {
            timer.cancel();
        }

        timer = new CountDownTimer(timeLeftMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                updateTimerDisplay();
            }

            @Override
            public void onFinish() {
                timeLeftMillis = 0;
                updateTimerDisplay();
                endGame();
            }
        }.start();

        isRunning = true;
    }

    private void updateTimerDisplay() {
        int seconds = (int) (timeLeftMillis / 1000);
        tvTimer.setText(String.format("Осталось: %02d:%02d", seconds / 60, seconds % 60));

        if (seconds <= 10) {
            tvTimer.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else {
            tvTimer.setTextColor(getResources().getColor(android.R.color.black));
        }
    }

    private void loadNextQuestion() {
        if (currentQuestionIndex >= totalQuestions) {
            endGame();
            return;
        }

        Random random = new Random();
        currentTask = tasks.get(random.nextInt(tasks.size()));

        tvQuestionNumber.setText(String.format("Вопрос %d/%d", currentQuestionIndex + 1, totalQuestions));
        tvQuestion.setText(currentTask.formulation);
        etAnswer.setText("");
        etAnswer.setEnabled(true);
        btnSubmit.setEnabled(true);
        btnSubmit.setText("Ответить");
        tvResult.setVisibility(View.GONE);
    }

    private void checkAnswer() {
        String userAnswer = etAnswer.getText().toString().trim();

        if (userAnswer.isEmpty()) {
            Toast.makeText(this, "Введите ответ!", Toast.LENGTH_SHORT).show();
            return;
        }

        String normalizedUserAnswer = normalizeAnswer(userAnswer);
        String normalizedCorrectAnswer = normalizeAnswer(currentTask.answer);

        boolean isCorrect = false;

        try {
            double userValue = parseMathAnswer(normalizedUserAnswer);
            double correctValue = parseMathAnswer(normalizedCorrectAnswer);

            double tolerance = 0.001;
            if (Math.abs(userValue - correctValue) < tolerance) {
                isCorrect = true;
            }
        } catch (NumberFormatException e) {
            if (normalizedUserAnswer.equals(normalizedCorrectAnswer)) {
                isCorrect = true;
            }
        }

        if (isCorrect) {
            correctAnswers++;
            tvResult.setText("✓ Правильно!");
            tvResult.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

            int points = calculateBlitzPoints(correctAnswers);
            score = Math.max(0, points);
            tvScore.setText("Очки: " + score);
        } else {
            tvResult.setText("✗ Неверно! Правильный ответ: " + currentTask.answer);
            tvResult.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }

        tvResult.setVisibility(View.VISIBLE);
        etAnswer.setEnabled(false);

        new android.os.Handler().postDelayed(() -> {
            currentQuestionIndex++;
            if (currentQuestionIndex < totalQuestions && timeLeftMillis > 0) {
                loadNextQuestion();
            } else {
                endGame();
            }
        }, 1500);
    }

    private String normalizeAnswer(String answer) {
        if (answer == null) return "";

        String normalized = answer.replace(',', '.');
        normalized = normalized.replaceAll("\\s+", "");
        normalized = normalized.toLowerCase();
        normalized = normalized.replace("√", "sqrt");
        normalized = normalized.replace("²", "^2");
        normalized = normalized.replace("³", "^3");
        normalized = normalized.replace("π", "pi");
        normalized = normalized.replace("°", "");

        return normalized;
    }

    private double parseMathAnswer(String answer) throws NumberFormatException {
        String simpleAnswer = answer
                .replace("sqrt(", "")
                .replace(")", "")
                .replace("pi", String.valueOf(Math.PI))
                .replace("^2", "")
                .replace("^3", "");

        try {
            return Double.parseDouble(simpleAnswer);
        } catch (NumberFormatException e) {
            if (simpleAnswer.contains("/")) {
                String[] parts = simpleAnswer.split("/");
                if (parts.length == 2) {
                    double numerator = Double.parseDouble(parts[0]);
                    double denominator = Double.parseDouble(parts[1]);
                    if (denominator != 0) {
                        return numerator / denominator;
                    }
                }
            }
            throw e;
        }
    }

    private int calculateBlitzPoints(int correctCount) {
        switch (correctCount) {
            case 0: return -200;
            case 1: return -200;
            case 2: return -100;
            case 3: return 0;
            case 4: return 100;
            case 5: return 200;
            case 6: return 300;
            default: return 0;
        }
    }

    private void endGame() {
        gameEnded = true;

        if (timer != null) {
            timer.cancel();
            isRunning = false;
        }

        boolean won = (score >= 0);

        updateWinStats(won);

        int currentTotalScore = sharedPreferences.getInt("score", 0);
        int newTotalScore = currentTotalScore + score;

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("score", Math.max(0, newTotalScore));
        editor.apply();

        String resultMessage = String.format(
                "Блиц завершен!\n\n" +
                        "Правильных ответов: %d из %d\n" +
                        "Заработано очков: %d\n" +
                        "Общий счет: %d",
                correctAnswers, totalQuestions, score, Math.max(0, newTotalScore)
        );

        tvResult.setText(resultMessage);
        tvResult.setVisibility(View.VISIBLE);
        etAnswer.setEnabled(false);

        btnSubmit.setText("Завершить");
        btnSubmit.setEnabled(true);

        tvQuestionNumber.setText("Игра завершена");
        tvQuestion.setText("");
    }

    private void updateWinStats(boolean won) {
        int winStreak = sharedPreferences.getInt("winStreak", 0);
        int totalWins = sharedPreferences.getInt("totalWins", 0);

        if (won) {
            winStreak++;
            totalWins++;
        } else {
            winStreak = 0;
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("winStreak", winStreak);
        editor.putInt("totalWins", totalWins);
        editor.apply();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}