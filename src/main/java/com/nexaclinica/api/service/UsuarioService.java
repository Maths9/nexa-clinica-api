package com.nexaclinica.api.service;

import com.nexaclinica.api.dto.LoginResponse;
import com.nexaclinica.api.entity.Usuario;
import com.nexaclinica.api.exception.ConflitoException;
import com.nexaclinica.api.exception.RecursoNaoEncontradoException;
import com.nexaclinica.api.exception.RegraNegocioException;
import com.nexaclinica.api.repository.UsuarioRepository;
import com.nexaclinica.api.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + id));
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public LoginResponse autenticar(String email, String senha) {
        var emailSenha = new UsernamePasswordAuthenticationToken(email, senha);
        // BadCredentialsException é lançada aqui e capturada no RestExceptionHandler (401)
        Authentication auth = authenticationManager.authenticate(emailSenha);

        Usuario usuario = (Usuario) auth.getPrincipal();
        if (Boolean.FALSE.equals(usuario.getAtivo())) {
            throw new RegraNegocioException("Usuário desativado. Contate a administração.");
        }

        String token = tokenService.gerarToken(usuario);

        return new LoginResponse(
                usuario.getId(),
                token,
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getRole(),
                usuario.getAtivo()
        );
    }

    public Usuario salvar(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new ConflitoException("E-mail já cadastrado: " + usuario.getEmail());
        }
        if (usuario.getSenha() != null && !usuario.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario atualizar(Long id, Usuario dados) {
        Usuario existente = buscarPorId(id);
        existente.setNome(dados.getNome());
        existente.setEmail(dados.getEmail());
        existente.setRole(dados.getRole());
        if (dados.getSenha() != null && !dados.getSenha().isBlank()) {
            existente.setSenha(passwordEncoder.encode(dados.getSenha()));
        }
        return usuarioRepository.save(existente);
    }

    public Usuario ativarDesativar(Long id) {
        Usuario existente = buscarPorId(id);
        existente.setAtivo(!existente.getAtivo());
        return usuarioRepository.save(existente);
    }

    public void deletar(Long id) {
        buscarPorId(id); // garante 404 se não existir
        usuarioRepository.deleteById(id);
    }
}
