package com.periferia.users.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {

    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String firstName;

    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String lastName;

    @Size(min = 3, max = 50, message = "El alias debe tener entre 3 y 50 caracteres")
    private String alias;

    private java.time.LocalDate birthDate;

    @Size(max = 500, message = "La biografía no puede exceder los 500 caracteres")
    private String bio;

    @URL(message = "El formato de la URL del avatar es inválido")
    private String avatarUrl;
}
