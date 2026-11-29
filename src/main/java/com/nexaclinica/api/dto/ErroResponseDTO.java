package com.nexaclinica.api.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ErroResponseDTO(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<CampoErro> campos
) {
    public record CampoErro(
            String campo,
            String mensagem
    ) {}

    public static ErroResponseDTO of(int status, String erro, String mensagem, String caminho) {
        return new ErroResponseDTO(
                LocalDateTime.now(),
                status,
                erro,
                mensagem,
                caminho,
                List.of()
        );
    }
}
