package com.example.mathplant;

import android.content.Context;

public class UserRepository {
    private UserDao userDao;

    public UserRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        userDao = db.userDao();
    }

    public long insert(User user) {
        return userDao.insert(user);
    }

    public void update(User user) {
        userDao.update(user);
    }

    public User login(String username, String password) {
        return userDao.login(username, password);
    }

    public boolean checkUsernameExists(String username) {
        return userDao.checkUsernameExists(username) > 0;
    }

    public boolean checkEmailExists(String email) {
        return userDao.checkEmailExists(email) > 0;
    }

    public User getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }

    public void updateUserProgress(int userId, String level, int score) {
        userDao.updateUserProgress(userId, level, score);
    }
}