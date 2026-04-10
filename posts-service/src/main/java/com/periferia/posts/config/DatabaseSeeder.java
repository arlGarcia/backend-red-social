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
        
        seedPost("f0000000-0000-0000-0000-000000000001", "00000000-0000-0000-0000-000000000001", "¡Hola a todos! Este es mi primer post en la red social.", 5);
        seedPost("f0000000-0000-0000-0000-000000000002", "00000000-0000-0000-0000-000000000002", "Bienvenidos al sistema. Espero que les guste el diseño glassmorphism.", 4);
        seedPost("f0000000-0000-0000-0000-000000000003", "00000000-0000-0000-0000-000000000003", "Probando el feed desde la cuenta de Alejandro.", 3);
        seedPost("f0000000-0000-0000-0000-000000000004", "00000000-0000-0000-0000-000000000004", "¡Genial! Todo funciona fluido con WebSockets.", 2);
        seedPost("f0000000-0000-0000-0000-000000000005", "00000000-0000-0000-0000-000000000005", "Mensaje desde la cuenta de Santiago.", 1);
        seedPost("f0000000-0000-0000-0000-000000000006", "00000000-0000-0000-0000-000000000006", "Octubre es un gran mes para desarrollar microservicios.", 0);
        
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
