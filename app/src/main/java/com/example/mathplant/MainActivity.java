package com.example.mathplant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin, btnRegister;
    private TextView tvError;
    private UserRepository userRepository;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userRepository = new UserRepository(this);

        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);

        checkAutoLogin();

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvError = findViewById(R.id.tvError);

        btnLogin.setOnClickListener(v -> handleLogin());

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        etUsername.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvError.setText("");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvError.setText("");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void checkAutoLogin() {
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        boolean storyCompleted = sharedPreferences.getBoolean("storyCompleted", false);

        if (isLoggedIn) {
            if (storyCompleted) {
                Intent intent = new Intent(MainActivity.this, MainHubActivity.class);
                startActivity(intent);
                finish();
            } else {
                String username = sharedPreferences.getString("username", "");
                String currentLevel = sharedPreferences.getString("currentLevel", "beginner");
                int score = sharedPreferences.getInt("score", 0);

                goToWelcomeActivity(username, currentLevel, score);
            }
        }
    }

    private void handleLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        String validationError = ValidationUtils.validateLogin(username, password);
        if (validationError != null) {
            tvError.setText(validationError);
            return;
        }

        String hashedPassword = SecurityUtils.hashPassword(password);
        User user = userRepository.login(username, hashedPassword);

        if (user != null) {
            saveUserSession(user);

            Toast.makeText(MainActivity.this,
                    "Добро пожаловать, " + user.username + "!",
                    Toast.LENGTH_SHORT).show();

            boolean storyCompleted = sharedPreferences.getBoolean("storyCompleted", false);

            if (storyCompleted) {
                Intent intent = new Intent(MainActivity.this, MainHubActivity.class);
                startActivity(intent);
            } else {
                goToWelcomeActivity(user.username, user.currentLevel, user.score);
            }
            finish();
        } else {
            tvError.setText("Неверное имя пользователя или пароль");
            etPassword.setText("");
        }
    }

    private void saveUserSession(User user) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("username", user.username);
        editor.putString("email", user.email);
        editor.putString("currentLevel", user.currentLevel);
        editor.putInt("score", user.score);
        editor.putInt("userId", user.id);
        editor.apply();
    }

    private void goToWelcomeActivity(String username, String currentLevel, int score) {
        Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
        intent.putExtra("username", username);
        intent.putExtra("currentLevel", currentLevel);
        intent.putExtra("score", score);
        startActivity(intent);
        finish();
    }
}