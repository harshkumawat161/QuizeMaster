package com.dailycodework.QuizeMaster.config;

import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_DEFAULT_NAME:Admin User}")
    private String defaultAdminName;

    @Value("${ADMIN_DEFAULT_EMAIL:admin@quizmaster.com}")
    private String defaultAdminEmail;

    @Value("${ADMIN_DEFAULT_PASSWORD:Admin@123}")
    private String defaultAdminPassword;

    @Override
    public void run(String... args) {
        if (userRepository.countByRole(Role.ADMIN) == 0) {
            log.info("No admin user found. Initializing default administrator account...");
            User admin = User.builder()
                    .name(defaultAdminName)
                    .email(defaultAdminEmail)
                    .password(passwordEncoder.encode(defaultAdminPassword))
                    .role(Role.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .build();
            userRepository.save(admin);
            log.info("Default administrator account initialized with email: {}", defaultAdminEmail);
        }
    }
}
