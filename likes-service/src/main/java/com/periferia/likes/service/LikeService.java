package com.periferia.likes.service;

import com.periferia.likes.dto.LikeResponse;
import com.periferia.likes.dto.NotificationMessage;
import com.periferia.likes.model.Like;
import com.periferia.likes.repository.LikeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.UUID;

@Service
public class LikeService {

    private static final Logger log = LoggerFactory.getLogger(LikeService.class);

    private final LikeRepository likeRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final RestTemplate restTemplate;

    @Value("${services.posts-url:http://localhost:8083}")
    private String postsUrl;

    public LikeService(LikeRepository likeRepository, SimpMessagingTemplate messagingTemplate) {
        this.likeRepository = likeRepository;
        this.messagingTemplate = messagingTemplate;
        this.restTemplate = new RestTemplate();
    }

    public LikeResponse toggleLike(UUID postId, UUID userId, String token) {
        // Validar que el post existe en posts-service
        validarPostExistente(postId, token);

        Optional<Like> existingLike = likeRepository.findByPostIdAndUserId(postId, userId);
        boolean isLiked;

        if (existingLike.isPresent()) {
            likeRepository.delete(existingLike.get());
            isLiked = false;
        } else {
            Like like = Like.builder()
                    .postId(postId)
                    .userId(userId)
                    .build();
            likeRepository.save(like);
            isLiked = true;
        }

        long count = likeRepository.countByPostId(postId);
        
        // Emitir evento vía WebSocket
        emitirEvento(postId, userId, isLiked, count);

        return LikeResponse.builder()
                .liked(isLiked)
                .likesCount(count)
                .postId(postId)
                .build();
    }

    public LikeResponse getLikeStatus(UUID postId, UUID userId) {
        boolean isLiked = likeRepository.existsByPostIdAndUserId(postId, userId);
        long count = likeRepository.countByPostId(postId);

        return LikeResponse.builder()
                .liked(isLiked)
                .likesCount(count)
                .postId(postId)
                .build();
    }

    public void cleanLikes(UUID postId) {
        likeRepository.deleteByPostId(postId);
        log.info("Likes eliminados para publicación {}", postId);
    }

    private void validarPostExistente(UUID postId, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    postsUrl + "/api/posts/" + postId,
                    HttpMethod.GET,
                    requestEntity,
                    String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalArgumentException("La publicación no existe o no se pudo acceder");
            }
        } catch (Exception e) {
            log.error("Error al validar post {}: {}", postId, e.getMessage());
            throw new IllegalArgumentException("No se pudo validar la publicación");
        }
    }

    private void emitirEvento(UUID postId, UUID userId, boolean isLiked, long count) {
        NotificationMessage msg = NotificationMessage.builder()
                .type(isLiked ? "LIKE" : "UNLIKE")
                .postId(postId)
                .userName("Usuario") // Ideally, fetch the proper name from users-service, keeping simple for demo
                .totalLikes(count)
                .message(isLiked ? "Alguien le dio like a una publicación" : "Alguien quitó su like de una publicación")
                .build();

        messagingTemplate.convertAndSend("/topic/likes/" + postId, msg);
        log.debug("Evento STOMP emitido a /topic/likes/{}: {}", postId, msg.getType());
    }
}
