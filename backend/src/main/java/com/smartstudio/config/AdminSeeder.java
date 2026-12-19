package com.smartstudio.config;

import com.smartstudio.modules.accounts.Account;
import com.smartstudio.modules.accounts.AccountRepository;
import com.smartstudio.modules.accounts.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String seedPassword;

    public AdminSeeder(
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.admin-password:}") String seedPassword) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedPassword = seedPassword;
    }

    @Override
    public void run(String... args) {
        if (seedPassword == null || seedPassword.isBlank()) {
            return;
        }
        String adminEmail = "admin@smartstudio.local";
        if (!accountRepository.existsByEmailIgnoreCase(adminEmail)) {
            Account admin = new Account();
            admin.setFullName("Studio Owner (Admin)");
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode(seedPassword));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            accountRepository.save(admin);
        }
    }
}
