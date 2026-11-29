package com.nexaclinica.api.config;

import com.nexaclinica.api.entity.Usuario;
import com.nexaclinica.api.entity.enums.RoleUsuario;
import com.nexaclinica.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DadosIniciais implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        atualizarOuCriarUsuario("Clarissa Rocha", "clarissa@clinica.com.br", "admin123", RoleUsuario.ADMIN);
        atualizarOuCriarUsuario("Mariana Costa", "mariana@clinica.com.br", "secretaria123", RoleUsuario.SECRETARIA);
        atualizarOuCriarUsuario("Camila Silva", "camila@clinica.com.br", "secretaria123", RoleUsuario.SECRETARIA);
    }

    private void atualizarOuCriarUsuario(String nome, String email, String senhaPlana, RoleUsuario role) {
        usuarioRepository.findByEmail(email).ifPresentOrElse(
                usuario -> {
                    // Se a senha não estiver no formato de hash BCrypt ($2a$ ou $2b$), atualiza com hash
                    if (!usuario.getSenha().startsWith("$2a$") && !usuario.getSenha().startsWith("$2b$")) {
                        usuario.setSenha(passwordEncoder.encode(senhaPlana));
                        usuarioRepository.save(usuario);
                        log.info("Senha do usuário {} atualizada com hash BCrypt com sucesso.", email);
                    }
                },
                () -> {
                    Usuario novo = Usuario.builder()
                            .nome(nome)
                            .email(email)
                            .senha(passwordEncoder.encode(senhaPlana))
                            .role(role)
                            .ativo(true)
                            .build();
                    usuarioRepository.save(novo);
                    log.info("Usuário inicial {} criado com senha BCrypt.", email);
                }
        );
    }
}
