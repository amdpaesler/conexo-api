package br.com.conexo.api.dto;

import java.time.Instant;

public record MensagemResponse(Long id, String texto, String autor, Instant dataHora) {
}