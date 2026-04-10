package com.periferia.auth.config;

import com.periferia.auth.model.Credential;
import com.periferia.auth.repository.CredentialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);
    
    private final CredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseSeeder(CredentialRepository credentialRepository, PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate) {
        this.credentialRepository = credentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Verificando integridad de datos en auth-service...");
        String encodedPassword = passwordEncoder.encode("password123");

        seedUser("00000000-0000-0000-0000-000000000001", "alejandro@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000002", "valentina@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000003", "mateo@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000004", "ximena@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000005", "santiago@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000006", "lucia@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000007", "diego@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000008", "mariana@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000009", "joaquin@social.com", encodedPassword);
        seedUser("00000000-0000-0000-0000-000000000010", "camila@social.com", encodedPassword);
        
        // Usuarios de soporte/test antiguos
        seedUser("11111111-1111-1111-1111-111111111111", "demo@test.com", encodedPassword);
        seedUser("22222222-2222-2222-2222-222222222222", "admin@test.com", encodedPassword);
        
        log.info("Proceso de Seeder en auth-service finalizado.");
    }

    private void seedUser(String id, String email, String passwordHash) {
        if (!credentialRepository.existsByEmail(email)) {
            log.info("[SEEDER] Creando usuario: {}", email);
            saveCredential(id, email, passwordHash);
        } else {
            log.debug("[SEEDER] Usuario {} ya existe, saltando...", email);
        }
    }

    private void saveCredential(String id, String email, String passwordHash) {
        jdbcTemplate.update(
            "INSERT INTO credentials (id, email, password_hash, created_at) VALUES (?, ?, ?, ?) ON CONFLICT (email) DO NOTHING",
            UUID.fromString(id),
            email,
            passwordHash,
            Timestamp.from(Instant.now())
        );
    }
}
