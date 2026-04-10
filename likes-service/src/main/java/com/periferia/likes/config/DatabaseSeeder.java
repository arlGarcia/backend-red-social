package com.periferia.likes.config;

import com.periferia.likes.model.Like;
import com.periferia.likes.repository.LikeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.UUID;

@Configuration
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);
    
    private final LikeRepository likeRepository;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseSeeder(LikeRepository likeRepository, JdbcTemplate jdbcTemplate) {
        this.likeRepository = likeRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Asegurar Stored Procedures (PL/pgSQL)
        ensureStoredProcedures();

        // 2. Cargar Seeds si está vacío
        if (likeRepository.count() == 0) {
            log.info("Cargando datos de prueba (Seeder) en likes-service...");
            
            saveLike("d1111111-1111-1111-1111-111111111111", "11111111-1111-1111-1111-111111111111");
            saveLike("d1111111-1111-1111-1111-111111111111", "22222222-2222-2222-2222-222222222222");
            saveLike("d2222222-2222-2222-2222-222222222222", "33333333-3333-3333-3333-333333333333");
            
            log.info("Semillas de likes-service cargadas exitosamente.");
        }
    }

    private void saveLike(String postId, String userId) {
        Like like = Like.builder()
                .postId(UUID.fromString(postId))
                .userId(UUID.fromString(userId))
                .createdAt(Instant.now())
                .build();
        likeRepository.save(like);
    }

    private void ensureStoredProcedures() {
        log.info("Verificando existencia de Stored Procedures en likes-service...");
        
        // Procedure 1
        jdbcTemplate.execute("CREATE OR REPLACE FUNCTION clean_likes_for_post(p_post_id UUID) " +
                "RETURNS void AS $BODY$ " +
                "BEGIN DELETE FROM likes WHERE post_id = p_post_id; END; " +
                "$BODY$ LANGUAGE plpgsql");

        // Procedure 2
        jdbcTemplate.execute("CREATE OR REPLACE FUNCTION get_likes_count_for_post(p_post_id UUID, OUT o_count BIGINT) " +
                "RETURNS BIGINT AS $BODY$ " +
                "BEGIN SELECT COUNT(*) INTO o_count FROM likes WHERE post_id = p_post_id; END; " +
                "$BODY$ LANGUAGE plpgsql;");
                
        log.info("Stored Procedures verificados/creados correctamente.");
    }
}
