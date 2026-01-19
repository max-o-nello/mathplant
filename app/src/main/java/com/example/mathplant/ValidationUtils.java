package com.example.mathplant;

import android.util.Patterns;
import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{6,}$");

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isStrongPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static String validateRegistration(
            String username,
            String email,
            String password,
            UserRepository repository
    ) {
        if (username == null || username.isEmpty()) {
            return "Введите имя пользователя";
        }

        if (email == null || email.isEmpty()) {
            return "Введите email";
        }

        if (password == null || password.isEmpty()) {
            return "Введите пароль";
        }

        if (!isValidUsername(username)) {
            return "Имя пользователя должно содержать 3-20 символов (буквы, цифры, _)";
        }

        if (!isValidEmail(email)) {
            return "Введите корректный email";
        }

        if (!isValidPassword(password)) {
            return "Пароль должен содержать минимум 6 символов";
        }

        if (repository.checkUsernameExists(username)) {
            return "Это имя пользователя уже занято";
        }

        if (repository.checkEmailExists(email)) {
            return "Этот email уже зарегистрирован";
        }

        return null;
    }

    public static String validateLogin(String username, String password) {
        if (username == null || username.isEmpty()) {
            return "Введите имя пользователя";
        }

        if (password == null || password.isEmpty()) {
            return "Введите пароль";
        }

        if (!isValidUsername(username)) {
            return "Некорректное имя пользователя";
        }

        return null;
    }

    public static String getPasswordStrengthMessage(String password) {
        if (password == null || password.isEmpty()) {
            return "Введите пароль";
        }

        if (password.length() < 6) {
            return "Слишком короткий пароль";
        }

        if (isStrongPassword(password)) {
            return "Надежный пароль ✓";
        }

        return "Пароль средней сложности";
    }
}