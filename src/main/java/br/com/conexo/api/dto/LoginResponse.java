package br.com.conexo.api.dto;

import br.com.conexo.api.entity.Perfil;

public record LoginResponse(String token, Long id, String nome, Perfil perfil) {
}
