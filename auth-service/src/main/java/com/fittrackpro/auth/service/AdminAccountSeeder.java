package com.fittrackpro.auth.service;

import com.fittrackpro.auth.entity.AppUser;
import com.fittrackpro.auth.entity.Role;
import com.fittrackpro.auth.repository.AppUserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountSeeder {

    private static final String LEGACY_ADMIN_EMAIL = "admin@fittrack.com";
    private static final String ADMIN_EMAIL = "admin@fittrackpro.com";
    private static final String ADMIN_PASSWORD = "admin123";

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public AdminAccountSeeder(AppUserRepository appUserRepository,
                              PasswordEncoder passwordEncoder,
                              JdbcTemplate jdbcTemplate) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void seedDefaultAdminAccount() {
        ensureRoleColumnAcceptsAdmin();
        appUserRepository.findByEmail(LEGACY_ADMIN_EMAIL).ifPresent(legacyAdmin -> {
            if (appUserRepository.findByEmail(ADMIN_EMAIL).isEmpty()) {
                legacyAdmin.setEmail(ADMIN_EMAIL);
                appUserRepository.save(legacyAdmin);
            }
        });
        appUserRepository.findByEmail(ADMIN_EMAIL).map(admin -> {
            admin.setName("FitTrack Admin");
            admin.setRole(Role.ADMIN);
            admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
            admin.setTrainerCode(null);
            admin.setGymCode(null);
            admin.setGymName(null);
            admin.setPasswordResetCode(null);
            admin.setPasswordResetExpiresAt(null);
            return appUserRepository.save(admin);
        }).orElseGet(() -> {
            AppUser admin = new AppUser();
            admin.setName("FitTrack Admin");
            admin.setEmail(ADMIN_EMAIL);
            admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
            admin.setRole(Role.ADMIN);
            return appUserRepository.save(admin);
        });
    }

    private void ensureRoleColumnAcceptsAdmin() {
        jdbcTemplate.execute("ALTER TABLE users MODIFY role VARCHAR(20) NOT NULL");
    }
}
