package com.periferia.posts.dto;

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
public class PostResponse {

    private UUID id;
    private UUID authorId;
    private String authorName; // enriched from users-service
    private String content;
    private long likesCount; // enriched from likes-service
    private boolean likedByMe; // enriched from likes-service
    private Instant createdAt;
    private Instant updatedAt;
}
