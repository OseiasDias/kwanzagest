package com.kwanzagest.utilizador.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserRequest {

    @Size(min = 3, max = 150, message = "O nome completo deve ter entre 3 e 150 caracteres")
    private String fullName;

    @Email(message = "Email inválido")
    @Size(max = 150, message = "O email deve ter no máximo 150 caracteres")
    private String email;

    @Size(max = 30, message = "O número de telefone deve ter no máximo 30 caracteres")
    private String phoneNumber;

    @Size(max = 500, message = "A URL da imagem deve ter no máximo 500 caracteres")
    private String profileImage;
}