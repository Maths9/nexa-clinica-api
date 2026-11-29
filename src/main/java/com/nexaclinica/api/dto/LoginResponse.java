package com.nexaclinica.api.dto;

import com.nexaclinica.api.entity.enums.RoleUsuario;

public record LoginResponse(
        Long id,
        String token,
        String tipo,
        String nome,
        String email,
        RoleUsuario role,
        Boolean ativo
) {
    public LoginResponse(Long id, String token, String nome, String email, RoleUsuario role, Boolean ativo) {
        this(id, token, "Bearer", nome, email, role, ativo);
    }
}
