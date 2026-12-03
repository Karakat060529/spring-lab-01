package kz.iitu.springlab.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            LoginFailureHandler failureHandler,
            LoginAttemptService loginAttemptService
    ) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/login", "/css/**",
                                "/api/members/**", "/actuator/caches"
                        ).permitAll()

                        // Temporary H2 Console access
                        .requestMatchers(
                                "/h2-console", "/h2-console/**"
                        ).permitAll()

                        // USER and ADMIN can view books
                        .requestMatchers(
                                HttpMethod.GET, "/books", "/books/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // Only ADMIN can modify books
                        .requestMatchers(
                                "/books", "/books/**"
                        ).hasRole("ADMIN")

                        // Only ADMIN can access admin panel
                        .requestMatchers(
                                "/admin", "/admin/**"
                        ).hasRole("ADMIN")

                        .anyRequest().denyAll()
                )

                // Temporary H2 Console settings
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(
                                "/h2-console", "/h2-console/**",
                                "/api/**"
                        )
                )

                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                )

                .formLogin(form -> form
                        .defaultSuccessUrl("/books", true)
                        .failureHandler(failureHandler)
                        .successHandler((request, response, authentication) -> {
                            loginAttemptService.loginSucceeded(
                                    authentication.getName()
                            );
                            response.sendRedirect("/books");
                        })
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/?logout")
                );

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(JdbcTemplate jdbc) {
        return username -> {

            var users = jdbc.query(
                    "SELECT username, password_hash, enabled, account_locked " +
                            "FROM app_user WHERE username = ?",

                    (rs, rowNum) -> {
                        String name = rs.getString("username");
                        String hash = rs.getString("password_hash");
                        boolean enabled = rs.getBoolean("enabled");
                        boolean locked = rs.getBoolean("account_locked");

                        var roles = jdbc.queryForList(
                                "SELECT role FROM user_role " +
                                        "WHERE user_id = " +
                                        "(SELECT id FROM app_user WHERE username = ?)",
                                String.class,
                                name
                        );

                        return User.withUsername(name)
                                .password(hash)
                                .disabled(!enabled)
                                .accountLocked(locked)
                                .roles(roles.toArray(new String[0]))
                                .build();
                    },
                    username
            );

            if (users.isEmpty()) {
                throw new UsernameNotFoundException(
                        "User not found"
                );
            }

            return users.get(0);
        };
    }
}