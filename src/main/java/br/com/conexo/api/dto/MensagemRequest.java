package br.com.conexo.api.dto;

// O remetente é definido pelo JWT, não pelo corpo da solicitação.
public record MensagemRequest(String texto) {}
