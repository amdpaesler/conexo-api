package br.com.conexo.api.dto;

import java.time.Instant;

// Formato de mensagem consumido pelo aplicativo React Native.
public record MensagemResponse(Long id, String texto, String autor, Instant dataHora) {}
