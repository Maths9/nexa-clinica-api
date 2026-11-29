package com.nexaclinica.api.exception;

import com.nexaclinica.api.dto.ErroResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class RestExceptionHandler {

    // 404 - Recurso não encontrado
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> recursoNaoEncontrado(
            RecursoNaoEncontradoException ex, HttpServletRequest request) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // 409 - Conflito de estado / duplicações
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponseDTO> conflito(
            ConflitoException ex, HttpServletRequest request) {
        return montar(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // 400 - Regra de negócio violada
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponseDTO> regraNegocio(
            RegraNegocioException ex, HttpServletRequest request) {
        return montar(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // 400 - Erro de validação de campos (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> validacao(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ErroResponseDTO.CampoErro> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new ErroResponseDTO.CampoErro(f.getField(), f.getDefaultMessage()))
                .toList();

        ErroResponseDTO erro = new ErroResponseDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Existem campos inválidos",
                request.getRequestURI(),
                campos
        );
        return ResponseEntity.badRequest().body(erro);
    }

    // 400 - JSON malformado ou enum não reconhecido
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> jsonInvalido(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return montar(HttpStatus.BAD_REQUEST, "JSON inválido ou com valores não reconhecidos", request);
    }

    // 401 - Credenciais inválidas (login)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErroResponseDTO> credenciaisInvalidas(
            BadCredentialsException ex, HttpServletRequest request) {
        return montar(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos", request);
    }

    // 403 - Acesso proibido para a Role do usuário
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponseDTO> acessoNegado(
            AccessDeniedException ex, HttpServletRequest request) {
        return montar(HttpStatus.FORBIDDEN, "Você não tem permissão para acessar este recurso", request);
    }

    // 409 - Violação de integridade no banco de dados (Unique, FK, Not Null)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponseDTO> integridadeBanco(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        return montar(HttpStatus.CONFLICT, "Operação viola uma restrição do banco de dados", request);
    }

    // Suporte compatível a ResponseStatusException
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResponseDTO> responseStatus(
            ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;
        return montar(status, ex.getReason() != null ? ex.getReason() : status.getReasonPhrase(), request);
    }

    // 500 - Rede de segurança para qualquer erro inesperado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDTO> erroInesperado(
            Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado em {}", request.getRequestURI(), ex);
        return montar(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno no servidor. Tente novamente mais tarde.", request);
    }

    private ResponseEntity<ErroResponseDTO> montar(HttpStatus status, String mensagem, HttpServletRequest request) {
        ErroResponseDTO erro = ErroResponseDTO.of(
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(erro);
    }
}
