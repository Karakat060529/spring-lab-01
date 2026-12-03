
package kz.iitu.springlab.security;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class LoginAttemptService {

    private final JdbcTemplate jdbc;

    public LoginAttemptService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void loginFailed(String username) {
        jdbc.update("""
            UPDATE app_user
            SET failed_attempts = failed_attempts + 1,
                account_locked = CASE
                    WHEN failed_attempts + 1 >= 5 THEN TRUE
                    ELSE FALSE
                END
            WHERE username = ?
            """, username);
    }

    public void loginSucceeded(String username) {
        jdbc.update("""
            UPDATE app_user
            SET failed_attempts = 0
            WHERE username = ?
              AND account_locked = FALSE
            """, username);
    }

    public void resetLock(String username) {
        jdbc.update("""
            UPDATE app_user
            SET failed_attempts = 0,
                account_locked = FALSE
            WHERE username = ?
            """, username);
    }
}

