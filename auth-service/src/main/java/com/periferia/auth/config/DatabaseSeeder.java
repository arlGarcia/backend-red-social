package com.periferia.auth.config;

import com.periferia.auth.model.Credential;
import com.periferia.auth.repository.CredentialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.UUID;

@Configuration
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);
    
    private final CredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(CredentialRepository credentialRepository, PasswordEncoder passwordEncoder) {
        this.credentialRepository = credentialRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Verificando integridad de datos en auth-service...");
        String encodedPassword = passwordEncoder.encode("password123");

        seedUser("11111111-1111-1111-1111-111111111111", "demo@test.com", encodedPassword);
        seedUser("22222222-2222-2222-2222-222222222222", "admin@test.com", encodedPassword);
        seedUser("33333333-3333-3333-3333-333333333333", "user1@test.com", encodedPassword);
        seedUser("44444444-4444-4444-4444-444444444444", "user2@test.com", encodedPassword);
        seedUser("55555555-5555-5555-5555-555555555555", "user3@test.com", encodedPassword);
        seedUser("66666666-6666-6666-6666-666666666666", "user4@test.com", encodedPassword);
        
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
        Credential credential = Credential.builder()
                .id(UUID.fromString(id))
                .email(email)
                .passwordHash(passwordHash)
                .createdAt(Instant.now())
                .build();
        credentialRepository.save(credential);
    }
}
