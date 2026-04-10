package com.periferia.users.config;

import com.periferia.users.model.Profile;
import com.periferia.users.repository.ProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);
    
    private final ProfileRepository profileRepository;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseSeeder(ProfileRepository profileRepository, JdbcTemplate jdbcTemplate) {
        this.profileRepository = profileRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Verificando integridad de perfiles en users-service...");
        
        seedProfile("11111111-1111-1111-1111-111111111111", "Demo User", "Soy un usuario de demo", "https://api.dicebear.com/7.x/avataaars/svg?seed=demo");
        seedProfile("22222222-2222-2222-2222-222222222222", "Admin User", "Administrador del sistema", "https://api.dicebear.com/7.x/avataaars/svg?seed=admin");
        seedProfile("33333333-3333-3333-3333-333333333333", "User One", "Primer usuario de prueba", "https://api.dicebear.com/7.x/avataaars/svg?seed=user1");
        seedProfile("44444444-4444-4444-4444-444444444444", "User Two", "Segundo usuario de prueba", "https://api.dicebear.com/7.x/avataaars/svg?seed=user2");
        seedProfile("55555555-5555-5555-5555-555555555555", "User Three", "Tercer usuario de prueba", "https://api.dicebear.com/7.x/avataaars/svg?seed=user3");
        seedProfile("66666666-6666-6666-6666-666666666666", "User Four", "Cuarto usuario de prueba", "https://api.dicebear.com/7.x/avataaars/svg?seed=user4");
        
        log.info("Proceso de Seeder en users-service finalizado.");
    }

    private void seedProfile(String userId, String name, String bio, String avatarUrl) {
        UUID uId = UUID.fromString(userId);
        if (!profileRepository.existsByUserId(uId)) {
            log.info("[SEEDER] Creando perfil para: {}", name);
            saveProfile(userId, name, bio, avatarUrl);
        }
    }

    private void saveProfile(String userId, String name, String bio, String avatarUrl) {
        String[] parts = name.split(" ");
        String firstName = parts[0];
        String lastName = parts.length > 1 ? parts[1] : "Demo";
        String alias = (firstName + "_" + lastName).toLowerCase() + "_demo";

        jdbcTemplate.update(
            "INSERT INTO profiles (id, user_id, first_name, last_name, alias, birth_date, bio, avatar_url, created_at, updated_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (user_id) DO NOTHING",
            UUID.randomUUID(), // Profile ID can be random
            UUID.fromString(userId), // BUT user_id MUST be fixed
            firstName,
            lastName,
            alias,
            java.time.LocalDate.of(1993, 1, 1),
            bio,
            avatarUrl,
            Timestamp.from(Instant.now()),
            Timestamp.from(Instant.now())
        );
    }
}
