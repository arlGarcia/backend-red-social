package com.periferia.users.config;

import com.periferia.users.model.Profile;
import com.periferia.users.repository.ProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.UUID;

@Configuration
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);
    
    private final ProfileRepository profileRepository;

    public DatabaseSeeder(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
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
        Profile profile = Profile.builder()
                .userId(UUID.fromString(userId))
                .name(name)
                .bio(bio)
                .avatarUrl(avatarUrl)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        profileRepository.save(profile);
    }
}
