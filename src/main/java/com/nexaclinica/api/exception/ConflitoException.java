package com.nexaclinica.api.exception;

// 409 - conflito com estado atual do recurso (ex: e-mail já cadastrado, duplicidade)
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
