package com.periferia.posts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostRequest {

    @NotBlank(message = "El contenido es obligatorio")
    @Size(min = 1, max = 500, message = "El contenido debe tener entre 1 y 500 caracteres")
    private String content;
}
