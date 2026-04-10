package com.periferia.users.repository;

import com.periferia.users.model.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, UUID> {
    Optional<Profile> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Query(value = "CALL sp_create_profile(:userId, :firstName, :lastName, :alias, :birthDate)", nativeQuery = true)
    void createProfileProcedure(java.util.UUID userId, String firstName, String lastName, String alias, java.time.LocalDate birthDate);
}
