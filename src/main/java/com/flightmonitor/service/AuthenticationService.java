package com.flightmonitor.service;

import com.flightmonitor.dao.UserDAO;
import com.flightmonitor.exception.AuthenticationException;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.exception.ValidationException;
import com.flightmonitor.model.User;
import com.flightmonitor.util.PasswordUtil;
import com.flightmonitor.util.ValidationUtil;

/** Business logic for registration and login. Controllers call this, never UserDAO directly. */
public class AuthenticationService {

    private final UserDAO userDAO;

    public AuthenticationService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(String username, String password)
            throws ValidationException, AuthenticationException, DatabaseException {
        ValidationUtil.validateUsername(username);
        ValidationUtil.validatePassword(password);

        if (userDAO.existsByUsername(username)) {
            throw new AuthenticationException("Username already taken: " + username);
        }

        String hash = PasswordUtil.hash(password);
        return userDAO.insert(new User(username, hash));
    }

    public void deleteAccount(int userId) throws DatabaseException {
        userDAO.delete(userId);
    }

    public User login(String username, String password) throws AuthenticationException, DatabaseException {
        User user = userDAO.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException("Invalid username or password"));

        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password");
        }
        return user;
    }
}
