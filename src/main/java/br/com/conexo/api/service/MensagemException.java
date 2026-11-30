package br.com.conexo.api.service;

import org.springframework.http.HttpStatus;

public class MensagemException extends RuntimeException {

    private final HttpStatus status;

    public MensagemException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}