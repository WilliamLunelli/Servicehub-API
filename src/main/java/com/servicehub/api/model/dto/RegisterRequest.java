package com.servicehub.api.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(description = "Dados de entrada para cadastro de um novo usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @Schema(description = "Nome completo", example = "Maria Oliveira")
    @NotBlank(message = "O nome e obrigatorio")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
    private String fullName;

    @Schema(description = "E-mail usado para login", example = "maria@example.com")
    @NotBlank(message = "O e-mail e obrigatorio")
    @Email(message = "O e-mail informado nao e valido")
    @Size(max = 150, message = "O e-mail deve ter no maximo 150 caracteres")
    private String email;

    @Schema(description = "Senha com 8 a 72 caracteres, uma maiuscula e um numero", example = "SenhaForte123")
    @NotBlank(message = "A senha e obrigatoria")
    @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).+$", message = "A senha precisa de uma letra maiuscula e um numero")
    private String password;

    @Schema(description = "Papel da conta: CLIENT ou PROVIDER", example = "CLIENT")
    @NotNull(message = "O papel e obrigatorio")
    private AccountType role;
}
