package com.periferia.users.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponse {
    private UUID id;
    private UUID userId;
    private String firstName;
    private String lastName;
    private String alias;
    private java.time.LocalDate birthDate;
    private String bio;
    private String avatarUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
