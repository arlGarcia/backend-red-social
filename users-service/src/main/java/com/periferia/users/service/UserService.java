package com.periferia.users.service;

import com.periferia.users.dto.CreateProfileInternalRequest;
import com.periferia.users.dto.ProfileResponse;
import com.periferia.users.dto.UpdateProfileRequest;
import com.periferia.users.exception.ResourceNotFoundException;
import com.periferia.users.model.Profile;
import com.periferia.users.repository.ProfileRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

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

        if (request.getName() != null && !request.getName().isBlank()) {
            profile.setName(request.getName());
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
            // Already exists, do nothing or throw exception
            return;
        }

        Profile profile = Profile.builder()
                .userId(userId)
                .name(request.getName())
                .bio("")
                .build();

        profileRepository.save(profile);
    }

    private ProfileResponse mapToDto(Profile profile) {
        return ProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .name(profile.getName())
                .bio(profile.getBio())
                .avatarUrl(profile.getAvatarUrl())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
