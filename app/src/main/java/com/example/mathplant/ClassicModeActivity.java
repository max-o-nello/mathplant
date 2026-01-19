package com.example.mathplant;

import android.content.SharedPreferences;
import android.os.Bundle;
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

public class ClassicModeActivity extends AppCompatActivity {

    private TextView tvQuestion;
    private TextView tvQuestionNumber;
    private EditText etAnswer;
    private Button btnSubmit;
    private TextView tvResult;
    private Button btnNext;
    private Button btnSolution;
    private List<MathTaskCSV> tasks;
    private MathTaskCSV currentTask;
    private int attempts = 2;
    private int currentAttempt = 0;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_classic_mode);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);

        tvQuestion = findViewById(R.id.tvQuestion);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        etAnswer = findViewById(R.id.etAnswer);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvResult = findViewById(R.id.tvResult);
        btnNext = findViewById(R.id.btnNext);
        btnSolution = findViewById(R.id.btnSolution);

        tasks = loadTasksFromCSV();

        if (!tasks.isEmpty()) {
            currentTask = getRandomTask();
            displayTask();
        } else {
            Toast.makeText(this, "Ошибка загрузки задач", Toast.LENGTH_SHORT).show();
            finish();
        }

        setupButtonListeners();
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

        decoded = decoded.replace("\\n", "\n"); // Новая строка
        decoded = decoded.replace("\\t", "\t"); // Табуляция

        // Корни и степени (если в CSV они записаны символами)
        decoded = decoded.replace("\\u221A", "√"); // Квадратный корень
        decoded = decoded.replace("sqrt(", "√("); // Альтернативная запись корня
        decoded = decoded.replace("^2", "²"); // Квадрат
        decoded = decoded.replace("^3", "³"); // Куб
        decoded = decoded.replace("\\u00B2", "²"); // Квадрат (Unicode)
        decoded = decoded.replace("\\u00B3", "³"); // Куб (Unicode)

        // Греческие буквы
        decoded = decoded.replace("\\u03C0", "π"); // Пи
        decoded = decoded.replace("pi", "π"); // Альтернативная запись пи

        // Степени и индексы
        decoded = decoded.replace("\\u00B0", "°"); // Градусы
        decoded = decoded.replace("deg", "°"); // Альтернативная запись градусов

        // Дроби (если записаны как 1/2, заменяем на правильный символ)
        decoded = decoded.replace("1/2", "½");
        decoded = decoded.replace("1/3", "⅓");
        decoded = decoded.replace("2/3", "⅔");
        decoded = decoded.replace("1/4", "¼");
        decoded = decoded.replace("3/4", "¾");

        // Математические операторы
        decoded = decoded.replace("\\u00D7", "×"); // Умножение
        decoded = decoded.replace("\\u00F7", "÷"); // Деление
        decoded = decoded.replace("*", "×"); // Умножение (альтернатива)
        decoded = decoded.replace("/", "÷"); // Деление (альтернатива)

        // Тригонометрические функции
        decoded = decoded.replace("sin(", "sin(");
        decoded = decoded.replace("cos(", "cos(");
        decoded = decoded.replace("tg(", "tg(");
        decoded = decoded.replace("ctg(", "ctg(");
        decoded = decoded.replace("tan(", "tg(");
        decoded = decoded.replace("cot(", "ctg(");
        decoded = decoded.replace("log(", "log(");

        // Убираем лишние обратные слэши, которые могли появиться при экспорте
        decoded = decoded.replace("\\\\", "\\");
        decoded = decoded.replace("\\\"", "\"");

        return decoded;
    }

    private MathTaskCSV getRandomTask() {
        Random random = new Random();
        return tasks.get(random.nextInt(tasks.size()));
    }

    private void displayTask() {
        tvQuestionNumber.setText("Классический режим");

        // Устанавливаем текст с поддержкой HTML для математических символов
        tvQuestion.setText(currentTask.formulation);

        etAnswer.setText("");
        etAnswer.setEnabled(true);
        btnSubmit.setEnabled(true);
        btnSubmit.setText("Ответить");
        btnSolution.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
        tvResult.setVisibility(View.GONE);
        currentAttempt = 0;
        attempts = 2;
    }

    private void setupButtonListeners() {
        btnSubmit.setOnClickListener(v -> checkAnswer());

        btnSolution.setOnClickListener(v -> {
            String solutionText = "Решение:\n" + currentTask.explanation +
                    "\n\nПравильный ответ: " + currentTask.answer;
            tvResult.setText(solutionText);
            tvResult.setVisibility(View.VISIBLE);
            btnSolution.setVisibility(View.GONE);
            btnNext.setVisibility(View.VISIBLE);
            btnSubmit.setEnabled(false);
        });

        btnNext.setOnClickListener(v -> finish());
    }

    private void checkAnswer() {
        String userAnswer = etAnswer.getText().toString().trim();

        if (userAnswer.isEmpty()) {
            Toast.makeText(this, "Введите ответ!", Toast.LENGTH_SHORT).show();
            return;
        }

        currentAttempt++;

        // Нормализация ответа для сравнения
        String normalizedUserAnswer = normalizeAnswer(userAnswer);
        String normalizedCorrectAnswer = normalizeAnswer(currentTask.answer);

        // Парсим числовые значения для сравнения
        try {
            double userValue = parseMathAnswer(normalizedUserAnswer);
            double correctValue = parseMathAnswer(normalizedCorrectAnswer);

            // Допустимая погрешность для сравнения
            double tolerance = 0.001;

            if (Math.abs(userValue - correctValue) < tolerance) {
                // Правильный ответ
                handleCorrectAnswer();
            } else {
                // Неправильный ответ
                handleIncorrectAnswer();
            }
        } catch (NumberFormatException e) {
            // Если не удалось распарсить как число, сравниваем строки
            if (normalizedUserAnswer.equals(normalizedCorrectAnswer)) {
                handleCorrectAnswer();
            } else {
                handleIncorrectAnswer();
            }
        }
    }

    private String normalizeAnswer(String answer) {
        if (answer == null) return "";

        // Заменяем запятые на точки для десятичных чисел
        String normalized = answer.replace(',', '.');

        // Убираем пробелы
        normalized = normalized.replaceAll("\\s+", "");

        // Приводим к нижнему регистру
        normalized = normalized.toLowerCase();

        // Заменяем математические символы на их текстовые представления
        normalized = normalized.replace("√", "sqrt");
        normalized = normalized.replace("²", "^2");
        normalized = normalized.replace("³", "^3");
        normalized = normalized.replace("π", "pi");
        normalized = normalized.replace("°", "");

        return normalized;
    }

    private double parseMathAnswer(String answer) throws NumberFormatException {
        // Упрощаем ответ для парсинга
        String simpleAnswer = answer
                .replace("sqrt(", "")
                .replace(")", "")
                .replace("pi", String.valueOf(Math.PI))
                .replace("^2", "")
                .replace("^3", "");

        // Пытаемся распарсить как число
        try {
            return Double.parseDouble(simpleAnswer);
        } catch (NumberFormatException e) {
            // Пробуем распарсить дробь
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

    private void handleCorrectAnswer() {
        int scoreToAdd = calculateScore();
        calculateAndAddScore(scoreToAdd);
        updateWinStats(true);

        String message;
        if (currentAttempt == 1) {
            message = "Правильно с первой попытки! +" + scoreToAdd + " очков";
        } else {
            message = "Правильно! +" + scoreToAdd + " очков";
        }

        tvResult.setText(message + "\n\nПравильный ответ: " + currentTask.answer);
        tvResult.setVisibility(View.VISIBLE);
        etAnswer.setEnabled(false);
        btnSubmit.setEnabled(false);
        btnSolution.setVisibility(View.GONE);
        btnNext.setVisibility(View.VISIBLE);
    }

    private void handleIncorrectAnswer() {
        attempts--;

        if (attempts > 0) {
            // Показываем подсказку после первой неудачной попытки
            if (currentAttempt == 1) {
                Toast.makeText(this, currentTask.hint, Toast.LENGTH_LONG).show();
            }

            Toast.makeText(this, "Неверно! Осталось попыток: " + attempts,
                    Toast.LENGTH_SHORT).show();
            etAnswer.setText("");

            if (attempts == 0) {
                // После второй неудачной попытки показываем кнопку решения
                btnSolution.setVisibility(View.VISIBLE);
            }
        } else {
            // Кончились все попытки
            tvResult.setText("✗ Неверно!\nПравильный ответ: " + currentTask.answer);
            tvResult.setVisibility(View.VISIBLE);
            etAnswer.setEnabled(false);
            btnSubmit.setEnabled(false);
            btnSolution.setVisibility(View.GONE);
            btnNext.setVisibility(View.VISIBLE);

            // Сбрасываем счетчик побед подряд при проигрыше
            updateWinStats(false);
        }
    }

    private int calculateScore() {
        int baseScore = 50;
        return baseScore * currentTask.difficulty;
    }

    private void calculateAndAddScore(int scoreToAdd) {
        int currentScore = sharedPreferences.getInt("score", 0);

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("score", currentScore + scoreToAdd);
        editor.apply();
    }

    private void updateWinStats(boolean won) {
        int winStreak = sharedPreferences.getInt("winStreak", 0);
        int totalWins = sharedPreferences.getInt("totalWins", 0);

        if (won) {
            winStreak++;
            totalWins++;
        } else {
            winStreak = 0; // Сбрасываем счетчик побед подряд при проигрыше
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("winStreak", winStreak);
        editor.putInt("totalWins", totalWins);
        editor.apply();
    }
}

class MathTaskCSV {
    int difficulty;
    String formulation;
    String hint;
    String explanation;
    String answer;
}