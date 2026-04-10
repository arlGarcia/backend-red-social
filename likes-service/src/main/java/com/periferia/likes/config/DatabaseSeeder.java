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
            
            // Alejandro (00...01) le dio like al post de Valentina (f0...02)
            saveLike("f0000000-0000-0000-0000-000000000002", "00000000-0000-0000-0000-000000000001");
            // Valentina (00...02) le dio like al post de Alejandro (f0...01)
            saveLike("f0000000-0000-0000-0000-000000000001", "00000000-0000-0000-0000-000000000002");
            // Mateo (00...03) le dio like al post de Alejandro (f0...01)
            saveLike("f0000000-0000-0000-0000-000000000001", "00000000-0000-0000-0000-000000000003");
            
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
