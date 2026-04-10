package com.periferia.posts.controller;

import com.periferia.posts.dto.CreatePostRequest;
import com.periferia.posts.dto.PostResponse;
import com.periferia.posts.dto.UpdatePostRequest;
import com.periferia.posts.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
@Tag(name = "Posts", description = "Endpoints para la gestión de publicaciones")
@SecurityRequirement(name = "Bearer Authentication")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    @Operation(summary = "Crear publicación", description = "Crea un nuevo post.")
    public ResponseEntity<PostResponse> createPost(
            Authentication authentication,
            @Valid @RequestBody CreatePostRequest request) {
        UUID authorId = (UUID) authentication.getPrincipal();
        String token = (String) authentication.getCredentials();
        PostResponse response = postService.createPost(authorId, request, token);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Obtener publicaciones (Feed)", description = "Retorna una página de publicaciones ordenadas por fecha descendente.")
    public ResponseEntity<Page<PostResponse>> getPosts(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String token = (String) authentication.getCredentials();
        Page<PostResponse> response = postService.getPosts(page, size, token);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener publicación por ID", description = "Retorna el detalle completo de un post específico.")
    public ResponseEntity<PostResponse> getPost(
            Authentication authentication,
            @PathVariable UUID id) {
        String token = (String) authentication.getCredentials();
        PostResponse response = postService.getPostById(id, token);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar publicación", description = "Actualiza un post. El usuario debe ser el autor.")
    public ResponseEntity<PostResponse> updatePost(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePostRequest request) {
        UUID authorId = (UUID) authentication.getPrincipal();
        String token = (String) authentication.getCredentials();
        PostResponse response = postService.updatePost(id, authorId, request, token);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar publicación", description = "Elimina un post. El usuario debe ser el autor.")
    public ResponseEntity<Void> deletePost(
            Authentication authentication,
            @PathVariable UUID id) {
        UUID authorId = (UUID) authentication.getPrincipal();
        String token = (String) authentication.getCredentials();
        postService.deletePost(id, authorId, token);
        return ResponseEntity.noContent().build();
    }
}
