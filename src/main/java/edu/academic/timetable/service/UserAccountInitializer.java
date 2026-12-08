package edu.academic.timetable.service;

import edu.academic.timetable.entity.UserAccount;
import edu.academic.timetable.entity.UserRole;
import edu.academic.timetable.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
public class UserAccountInitializer implements ApplicationRunner {
    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final BootstrapAccount admin;
    private final BootstrapAccount normalUser;

    public UserAccountInitializer(
            UserAccountRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${app.auth.bootstrap-admin.email:}") String adminEmail,
            @Value("${app.auth.bootstrap-admin.name:}") String adminName,
            @Value("${app.auth.bootstrap-admin.password:}") String adminPassword,
            @Value("${app.auth.bootstrap-user.email:}") String userEmail,
            @Value("${app.auth.bootstrap-user.name:}") String userName,
            @Value("${app.auth.bootstrap-user.password:}") String userPassword) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.admin = new BootstrapAccount(adminEmail, adminName, adminPassword, UserRole.ADMIN);
        this.normalUser = new BootstrapAccount(userEmail, userName, userPassword, UserRole.USER);
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        provisionIfConfigured(admin);
        provisionIfConfigured(normalUser);
    }

    private void provisionIfConfigured(BootstrapAccount account) {
        if (account.isEmpty()) return;
        if (account.email().isBlank() || account.name().isBlank() || account.password().isBlank()) {
            throw new IllegalStateException("Each configured bootstrap account needs an email, name, and password");
        }

        String email = account.email().trim().toLowerCase(Locale.ROOT);
        if (users.findByEmailIgnoreCase(email).isPresent()) return;

        users.save(new UserAccount(account.name().trim(), passwordEncoder.encode(account.password()),
                account.role(), email));
    }

    private record BootstrapAccount(String email, String name, String password, UserRole role) {
        boolean isEmpty() {
            return email.isBlank() && name.isBlank() && password.isBlank();
        }
    }
}
