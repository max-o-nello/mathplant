package com.example.mathplant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword;
    private Button btnRegister;
    private UserRepository userRepository;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userRepository = new UserRepository(this);
        sharedPreferences = getSharedPreferences("MathPlantPrefs", MODE_PRIVATE);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegisterSubmit);

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        String validationError = ValidationUtils.validateRegistration(
                username, email, password, userRepository);

        if (validationError != null) {
            Toast.makeText(this, validationError, Toast.LENGTH_SHORT).show();
            return;
        }

        String hashedPassword = SecurityUtils.hashPassword(password);

        User newUser = new User();
        newUser.username = username;
        newUser.email = email;
        newUser.password = hashedPassword;
        newUser.currentLevel = "beginner";
        newUser.score = 0;
        newUser.registrationDate = System.currentTimeMillis();

        long userId = userRepository.insert(newUser);

        if (userId > 0) {
            newUser.id = (int) userId;

            saveUserSession(newUser);

            Toast.makeText(RegisterActivity.this,
                    "Регистрация успешна! Добро пожаловать, " + username + "!",
                    Toast.LENGTH_SHORT).show();

            goToWelcomeActivity(newUser);
        } else {
            Toast.makeText(RegisterActivity.this,
                    "Ошибка регистрации. Попробуйте снова.",
                    Toast.LENGTH_SHORT).show();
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

    private void goToWelcomeActivity(User user) {
        Intent intent = new Intent(RegisterActivity.this, WelcomeActivity.class);
        intent.putExtra("username", user.username);
        intent.putExtra("currentLevel", user.currentLevel);
        intent.putExtra("score", user.score);
        startActivity(intent);
        finish();
    }
}