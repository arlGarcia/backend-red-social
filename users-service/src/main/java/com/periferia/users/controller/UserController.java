package com.periferia.users.controller;

import com.periferia.users.dto.CreateProfileInternalRequest;
import com.periferia.users.dto.ProfileResponse;
import com.periferia.users.dto.UpdateProfileRequest;
import com.periferia.users.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Endpoints para perfiles de usuario")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Obtener perfil propio", description = "Retorna el perfil del usuario autenticado.")
    public ResponseEntity<ProfileResponse> getMyProfile(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        ProfileResponse response = userService.getProfileByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Obtener perfil público", description = "Retorna el perfil público de otro usuario.")
    public ResponseEntity<ProfileResponse> getProfile(@PathVariable UUID userId) {
        ProfileResponse response = userService.getProfileByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Actualizar perfil", description = "Actualiza el perfil del usuario autenticado.")
    public ResponseEntity<ProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        ProfileResponse response = userService.updateProfile(userId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/internal/create-profile")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Crear perfil (interno)", description = "Llamado internamente por el auth-service al registrar.")
    public ResponseEntity<Void> createProfileInternal(@Valid @RequestBody CreateProfileInternalRequest request) {
        userService.createProfileInternal(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
