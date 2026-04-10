package com.periferia.posts.config;

import com.periferia.posts.model.Post;
import com.periferia.posts.repository.PostRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Configuration
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);
    
    private final PostRepository postRepository;

    public DatabaseSeeder(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Verificando integridad de publicaciones en posts-service...");
        
        seedPost("d1111111-1111-1111-1111-111111111111", "11111111-1111-1111-1111-111111111111", "¡Hola a todos! Este es mi primer post en la red social.", 5);
        seedPost("d2222222-2222-2222-2222-222222222222", "22222222-2222-2222-2222-222222222222", "Bienvenidos al sistema. Espero que les guste el diseño glassmorphism.", 4);
        seedPost("d3333333-3333-3333-3333-333333333333", "33333333-3333-3333-3333-333333333333", "Probando el feed desde la cuenta de User One.", 3);
        seedPost("d4444444-4444-4444-4444-444444444444", "44444444-4444-4444-4444-444444444444", "¡Genial! Todo funciona fluido con WebSockets.", 2);
        seedPost("d5555555-5555-5555-5555-555555555555", "55555555-5555-5555-5555-555555555555", "Mensaje desde la cuenta de User Three.", 1);
        seedPost("d6666666-6666-6666-6666-666666666666", "66666666-6666-6666-6666-666666666666", "Octubre es un gran mes para desarrollar microservicios.", 0);
        
        log.info("Proceso de Seeder en posts-service finalizado.");
    }

    private void seedPost(String id, String authorId, String content, int daysAgo) {
        UUID pId = UUID.fromString(id);
        if (!postRepository.existsById(pId)) {
            log.info("[SEEDER] Creando post para autor: {}", authorId);
            savePost(id, authorId, content, daysAgo);
        }
    }

    private void savePost(String id, String authorId, String content, int daysAgo) {
        Instant now = Instant.now().minus(daysAgo, ChronoUnit.DAYS);
        Post post = Post.builder()
                .id(UUID.fromString(id))
                .authorId(UUID.fromString(authorId))
                .content(content)
                .createdAt(now)
                .updatedAt(now)
                .build();
        postRepository.save(post);
    }
}
