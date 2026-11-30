package com.plotwise.config;

import com.plotwise.model.AccountStatus;
import com.plotwise.model.User;
import com.plotwise.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminFullName;
    private final String adminPhone;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${plotwise.admin.email:}") String adminEmail,
            @Value("${plotwise.admin.password:}") String adminPassword,
            @Value("${plotwise.admin.full-name:PlotWise Admin}") String adminFullName,
            @Value("${plotwise.admin.phone:9999999999}") String adminPhone) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminFullName = adminFullName;
        this.adminPhone = adminPhone;
    }

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            return;
        }

        User admin = new User(
                adminFullName,
                normalizedEmail,
                passwordEncoder.encode(adminPassword),
                adminPhone,
                "ADMIN"
        );
        admin.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(admin);
    }
}

