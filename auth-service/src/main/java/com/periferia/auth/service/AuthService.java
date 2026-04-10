package com.periferia.auth.service;

import com.periferia.auth.dto.LoginRequest;
import com.periferia.auth.dto.RegisterRequest;
import com.periferia.auth.dto.AuthResponse;
import com.periferia.auth.exception.EmailAlreadyExistsException;
import com.periferia.auth.exception.InvalidCredentialsException;
import com.periferia.auth.model.Credential;
import com.periferia.auth.repository.CredentialRepository;
import com.periferia.auth.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final CredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RestTemplate restTemplate;
    
    @Value("${services.users-url}")
    private String usersServiceUrl;

    public AuthService(CredentialRepository credentialRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.credentialRepository = credentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.restTemplate = new RestTemplate();
    }

    public AuthResponse register(RegisterRequest request) {
        log.info("Iniciando registro para email: {}", request.getEmail());

        if (credentialRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        Credential credential = Credential.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();

        credential = credentialRepository.save(credential);
        log.info("Credenciales guardadas para usuario ID: {}", credential.getId());

        // Create profile in users-service
        try {
            createProfile(credential.getId().toString(), request.getName());
            log.info("Perfil creado exitosamente en users-service para usuario ID: {}", credential.getId());
        } catch (Exception e) {
            log.error("Error al crear perfil en users-service: {}", e.getMessage());
            // En un caso real, implementaríamos sagas o un mechanism de compensación/reintento. 
            // Para este demo, logueamos el error.
        }

        return AuthResponse.builder()
                .id(credential.getId())
                .email(credential.getEmail())
                .message("Usuario registrado exitosamente")
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        log.info("Intento de login para email: {}", request.getEmail());

        Credential credential = credentialRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), credential.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtTokenProvider.generateToken(credential.getId(), credential.getEmail());

        log.info("Login exitoso para usuario ID: {}", credential.getId());

        return AuthResponse.builder()
                .id(credential.getId())
                .email(credential.getEmail())
                .token(token)
                .type("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationMs())
                .message("Login exitoso")
                .build();
    }

    private void createProfile(String userId, String name) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // Generate a temporary internal token to call users-service if needed, 
        // or configure internal endpoints to accept internal calls.
        // For simplicity in this demo, users-service will have an endpoint that doesn't need JWT 
        // specifically for internal profile creation, or we can use the newly generated user's token.
        // Let's generate a temporary token for the call.
        String internalToken = jwtTokenProvider.generateToken(java.util.UUID.fromString(userId), "internal_call");
        headers.set("Authorization", "Bearer " + internalToken);

        Map<String, String> body = new HashMap<>();
        body.put("userId", userId);
        body.put("name", name);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(body, headers);

        // Llamamos al endpoint interno /api/users/internal/create-profile
        // Asumiremos que crearemos este endpoint en el users-service.
        ResponseEntity<String> response = restTemplate.postForEntity(
                usersServiceUrl + "/api/users/internal/create-profile",
                requestEntity,
                String.class);
                
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Respuesta fallida del users-service");
        }
    }
}
