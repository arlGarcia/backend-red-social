package com.periferia.posts.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.periferia.posts.dto.CreatePostRequest;
import com.periferia.posts.dto.PostResponse;
import com.periferia.posts.dto.UpdatePostRequest;
import com.periferia.posts.exception.ResourceNotFoundException;
import com.periferia.posts.exception.UnauthorizedAccessException;
import com.periferia.posts.model.Post;
import com.periferia.posts.repository.PostRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
public class PostService {

    private static final Logger log = LoggerFactory.getLogger(PostService.class);

    private final PostRepository postRepository;
    private final RestTemplate restTemplate;

    @Value("${services.users-url}")
    private String usersUrl;

    @Value("${services.likes-url}")
    private String likesUrl;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
        this.restTemplate = new RestTemplate();
    }

    public PostResponse createPost(UUID authorId, CreatePostRequest request, String token) {
        postRepository.createPostProcedure(authorId, request.getContent());
        
        // Fetch the newly created post (latest from this author)
        Page<Post> posts = postRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 1));
        Post savedPost = posts.getContent().get(0);

        log.info("Publicación creada vía Stored Procedure: {}", savedPost.getId());
        return mapToDto(savedPost, token);
    }

    public Page<PostResponse> getPosts(int page, int size, String token) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts = postRepository.findAllByOrderByCreatedAtDesc(pageable);
        return posts.map(post -> mapToDto(post, token));
    }

    public PostResponse getPostById(UUID id, String token) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publicación", id.toString()));
        return mapToDto(post, token);
    }

    public PostResponse updatePost(UUID id, UUID authorId, UpdatePostRequest request, String token) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publicación", id.toString()));

        if (!post.getAuthorId().equals(authorId)) {
            throw new UnauthorizedAccessException("No tienes permiso para editar esta publicación");
        }

        post.setContent(request.getContent());
        Post updatedPost = postRepository.save(post);
        log.info("Publicación actualizada: {}", updatedPost.getId());
        return mapToDto(updatedPost, token);
    }

    public void deletePost(UUID id, UUID authorId, String token) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publicación", id.toString()));

        if (!post.getAuthorId().equals(authorId)) {
            throw new UnauthorizedAccessException("No tienes permiso para eliminar esta publicación");
        }

        // Eliminar likes en cascada (llamando a likes-service internamente, o dejando que likes-service exponga un endpoint, en este caso likes-service expone DELETE /api/likes/post/{postId})
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
            
            restTemplate.exchange(
                    likesUrl + "/api/likes/post/" + id,
                    HttpMethod.DELETE,
                    requestEntity,
                    Void.class);
            log.info("Likes eliminados en cascada para publicación: {}", id);
        } catch (Exception e) {
            log.error("Error al eliminar likes para post {}: {}", id, e.getMessage());
        }

        postRepository.delete(post);
        log.info("Publicación eliminada: {}", id);
    }

    private PostResponse mapToDto(Post post, String token) {
        String authorName = "Usuario";
        long likesCount = 0;
        boolean likedByMe = false;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.set("x-internal", "true"); // Optional internal tag
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // Fetch author info 
        try {
            ResponseEntity<JsonNode> userResponse = restTemplate.exchange(
                    usersUrl + "/api/users/" + post.getAuthorId(),
                    HttpMethod.GET,
                    requestEntity,
                    JsonNode.class);
            
            if (userResponse.getStatusCode().is2xxSuccessful() && userResponse.getBody() != null) {
                JsonNode body = userResponse.getBody();
                String firstName = body.has("firstName") ? body.get("firstName").asText() : "";
                String lastName = body.has("lastName") ? body.get("lastName").asText() : "";
                authorName = (firstName + " " + lastName).trim();
                
                if (authorName.isEmpty() && body.has("alias")) {
                    authorName = body.get("alias").asText();
                }
            }
        } catch (Exception e) {
            log.warn("No se pudo obtener el nombre del autor para post {}: {}", post.getId(), e.getMessage());
        }

        // Fetch likes info
        try {
            ResponseEntity<JsonNode> likesResponse = restTemplate.exchange(
                    likesUrl + "/api/likes/post/" + post.getId(),
                    HttpMethod.GET,
                    requestEntity,
                    JsonNode.class);
            
            if (likesResponse.getStatusCode().is2xxSuccessful() && likesResponse.getBody() != null) {
                likesCount = likesResponse.getBody().get("likesCount").asLong();
                likedByMe = likesResponse.getBody().get("liked").asBoolean();
            }
        } catch (Exception e) {
            log.warn("No se pudo obtener información de likes para post {}: {}", post.getId(), e.getMessage());
        }

        return PostResponse.builder()
                .id(post.getId())
                .authorId(post.getAuthorId())
                .authorName(authorName)
                .content(post.getContent())
                .likesCount(likesCount)
                .likedByMe(likedByMe)
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}
