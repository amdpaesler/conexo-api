package br.com.conexo.api.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Converte erros das regras de mensagens em respostas HTTP apropriadas.
public class MensagemException extends ResponseStatusException {
    public MensagemException(HttpStatus status, String mensagem) {
        super(status, mensagem);
    }
}
