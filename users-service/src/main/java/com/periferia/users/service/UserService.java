package com.periferia.users.service;

import com.periferia.users.dto.CreateProfileInternalRequest;
import com.periferia.users.dto.ProfileResponse;
import com.periferia.users.dto.UpdateProfileRequest;
import com.periferia.users.exception.ResourceNotFoundException;
import com.periferia.users.model.Profile;
import com.periferia.users.repository.ProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final ProfileRepository profileRepository;

    public UserService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public ProfileResponse getProfileByUserId(UUID userId) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil", userId.toString()));
        return mapToDto(profile);
    }

    public ProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil", userId.toString()));

        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            profile.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            profile.setLastName(request.getLastName());
        }
        if (request.getAlias() != null && !request.getAlias().isBlank()) {
            profile.setAlias(request.getAlias());
        }
        if (request.getBirthDate() != null) {
            profile.setBirthDate(request.getBirthDate());
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }
        if (request.getAvatarUrl() != null) {
            profile.setAvatarUrl(request.getAvatarUrl());
        }

        Profile updatedProfile = profileRepository.save(profile);
        return mapToDto(updatedProfile);
    }

    public void createProfileInternal(CreateProfileInternalRequest request) {
        UUID userId = UUID.fromString(request.getUserId());
        if (profileRepository.existsByUserId(userId)) {
            return;
        }

        profileRepository.createProfileProcedure(
                userId,
                request.getFirstName(),
                request.getLastName(),
                request.getAlias(),
                request.getBirthDate()
        );
        
        log.info("Perfil creado vía Stored Procedure para usuario: {}", userId);
    }

    private ProfileResponse mapToDto(Profile profile) {
        return ProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .alias(profile.getAlias())
                .birthDate(profile.getBirthDate())
                .bio(profile.getBio())
                .avatarUrl(profile.getAvatarUrl())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
