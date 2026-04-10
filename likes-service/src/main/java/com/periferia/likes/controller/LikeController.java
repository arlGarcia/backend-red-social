package com.periferia.likes.controller;

import com.periferia.likes.dto.LikeResponse;
import com.periferia.likes.service.LikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/likes")
@Tag(name = "Likes", description = "Endpoints para la gestión de likes y estado por publicación")
@SecurityRequirement(name = "Bearer Authentication")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping("/post/{postId}")
    @Operation(summary = "Dar/Quitar like a una publicación", description = "Alterna el estado del like para el usuario autenticado (toggle). Devuelve el nuevo estado.")
    public ResponseEntity<LikeResponse> toggleLike(
            Authentication authentication,
            @PathVariable UUID postId) {
        UUID userId = (UUID) authentication.getPrincipal();
        String token = (String) authentication.getCredentials();
        LikeResponse response = likeService.toggleLike(postId, userId, token);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/post/{postId}")
    @Operation(summary = "Obtener estado de likes", description = "Retorna el número de likes y si el usuario autenticado le ha dado like a la publicación.")
    public ResponseEntity<LikeResponse> getLikeStatus(
            Authentication authentication,
            @PathVariable UUID postId) {
        UUID userId = (UUID) authentication.getPrincipal();
        LikeResponse response = likeService.getLikeStatus(postId, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/post/{postId}")
    @Operation(summary = "Limpiar likes de un post (interno)", description = "Llamado internamente cuando se borra un post.")
    public ResponseEntity<Void> cleanLikes(@PathVariable UUID postId) {
        likeService.cleanLikes(postId);
        return ResponseEntity.noContent().build();
    }
}
