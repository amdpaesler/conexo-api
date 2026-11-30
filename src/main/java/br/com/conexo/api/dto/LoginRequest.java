package br.com.conexo.api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "CPF é obrigatório") String cpf,
        @NotBlank(message = "Senha é obrigatória") String senha) {
}
