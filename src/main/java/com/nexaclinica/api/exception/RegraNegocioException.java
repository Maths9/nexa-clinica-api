package com.nexaclinica.api.exception;

// 400 - violação de regra de negócio (ex: estoque insuficiente, agendamento no passado)
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
