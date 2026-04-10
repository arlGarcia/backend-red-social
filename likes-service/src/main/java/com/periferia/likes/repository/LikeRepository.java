package com.periferia.likes.repository;

import com.periferia.likes.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LikeRepository extends JpaRepository<Like, UUID> {
    
    Optional<Like> findByPostIdAndUserId(UUID postId, UUID userId);
    
    long countByPostId(UUID postId);
    
    boolean existsByPostIdAndUserId(UUID postId, UUID userId);
    
    @Modifying
    @Transactional
    void deleteByPostId(UUID postId);

    @Transactional
    @org.springframework.data.jpa.repository.Query(value = "SELECT * FROM sp_toggle_like(:postId, :userId)", nativeQuery = true)
    java.util.List<Object[]> toggleLikeProcedure(UUID postId, UUID userId);

    @org.springframework.data.jpa.repository.Query(value = "SELECT sp_get_post_with_likes_count(:postId)", nativeQuery = true)
    long getLikesCountProcedure(UUID postId);
}
