package com.nexaclinica.api.exception;

// 404 - o recurso procurado não existe no banco
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
