package com.flightmonitor.dao;

import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.model.User;
import com.flightmonitor.util.PasswordUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs against test_flightmonitor.db (see src/test/resources/config.properties),
 * a throwaway SQLite file kept separate from the application's real database.
 */
class UserDAOTest {

    private static final UserDAO userDAO = new UserDAO();

    @BeforeAll
    static void setUpDatabase() throws Exception {
        DatabaseManager.initializeSchema();
    }

    @Test
    void insertAndFindByUsername() throws Exception {
        String username = "test_" + UUID.randomUUID();
        User inserted = userDAO.insert(new User(username, PasswordUtil.hash("password123")));

        assertTrue(inserted.getId() > 0);

        Optional<User> found = userDAO.findByUsername(username);
        assertTrue(found.isPresent());
        assertEquals(username, found.get().getUsername());
    }

    @Test
    void existsByUsernameReturnsFalseForAnUnknownUser() throws Exception {
        assertFalse(userDAO.existsByUsername("definitely_does_not_exist_" + UUID.randomUUID()));
    }
}
