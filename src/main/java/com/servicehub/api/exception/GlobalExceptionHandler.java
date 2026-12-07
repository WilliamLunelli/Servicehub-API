package com.servicehub.api.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Todos os erros saem como application/problem+json (ProblemDetail). */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ProviderNotFoundException.class, ResourceNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "not-found", "Recurso nao encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler(EmailAlreadyUsedException.class)
    public ProblemDetail handleEmailAlreadyUsed(EmailAlreadyUsedException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "email-already-exists", "E-mail ja cadastrado", ex.getMessage(), request);
    }

    @ExceptionHandler({DuplicateProviderException.class, BusinessRuleException.class})
    public ProblemDetail handleBusinessRule(RuntimeException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "business-rule", "Regra de negocio violada", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidTransitionException.class)
    public ProblemDetail handleTransition(InvalidTransitionException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "invalid-transition", "Transicao de status invalida",
                ex.getMessage(), request);
    }

    // corrida entre duas requisicoes: a constraint do banco barra a duplicata
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "business-rule", "Regra de negocio violada",
                "A operacao viola uma restricao do banco de dados", request);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail handleInvalidSort(PropertyReferenceException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "validation-error", "Dados invalidos",
                "Campo de ordenacao invalido: " + ex.getPropertyName(), request);
    }

    // Login com e-mail ou senha incorretos: mensagem unica, sem revelar qual dos dois falhou
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return problem(HttpStatus.UNAUTHORIZED, "unauthorized", "Nao autenticado", "Credenciais invalidas", request);
    }

    // @PreAuthorize lanca AccessDeniedException dentro do controller. Sem este handler, o
    // handler generico de Exception abaixo transformaria o 403 em 500.
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return problem(HttpStatus.FORBIDDEN, "forbidden", "Acesso negado",
                "Acesso negado: voce nao tem permissao para esta operacao", request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado em {}", request.getRequestURI(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Erro interno",
                "Ocorreu um erro interno inesperado", request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = validation("Um ou mais campos estao invalidos.", request);
        problem.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
                .map(e -> Map.of("field", e.getField(), "message", String.valueOf(e.getDefaultMessage())))
                .toList());
        problem.setProperty("details", ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList());
        return ResponseEntity.badRequest().body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        String detail = "O corpo da requisicao esta ausente ou mal formatado";
        if (ex.getCause() instanceof InvalidFormatException invalid && invalid.getTargetType().isEnum()) {
            detail = "Valor invalido. Valores aceitos: " + List.of(invalid.getTargetType().getEnumConstants());
        }
        return ResponseEntity.badRequest().body(validation(detail, request));
    }

    /** Erros do proprio Spring MVC (405, 415, rota inexistente etc.) tambem saem com type e timestamp. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ResponseEntity<Object> response = super.handleExceptionInternal(ex, body, headers, status, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem) {
            String type = status.value() == 404 ? "not-found"
                    : status.is5xxServerError() ? "internal-error" : "validation-error";
            problem.setType(URI.create("urn:servicehub:problem:" + type));
            problem.setProperty("timestamp", Instant.now().toString());
        }
        return response;
    }

    private ProblemDetail validation(String detail, WebRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "validation-error", "Dados invalidos", detail,
                ((ServletWebRequest) request).getRequest());
    }

    private ProblemDetail problem(HttpStatus status, String type, String title, String detail,
                                  HttpServletRequest request) {
        return Problems.of(status, type, title, detail, request.getRequestURI());
    }
}
