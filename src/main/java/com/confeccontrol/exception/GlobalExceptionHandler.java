package com.confeccontrol.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(CadastroValidationException.class)
        public ResponseEntity<ApiErrorResponse> handleCadastroValidation(
                        CadastroValidationException exception, HttpServletRequest request) {
                return ResponseEntity.badRequest().body(new ApiErrorResponse(LocalDateTime.now(), 400,
                                "Validation Error", exception.getMessage(), request.getRequestURI(), exception.getFieldErrors()));
        }

        @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
        public ResponseEntity<ApiErrorResponse> handleInvalidJson(
                        org.springframework.http.converter.HttpMessageNotReadableException exception,
                        HttpServletRequest request) {
                return ResponseEntity.badRequest().body(new ApiErrorResponse(LocalDateTime.now(), 400,
                                "Bad Request", "JSON inválido ou valor incompatível com o contrato.", request.getRequestURI(), null));
        }

        private static final String ESTOQUE_PRODUTO_UNIQUE_CONSTRAINT =
                        "uk_estoque_produto_idProduto";
        private static final String MENSAGEM_INTEGRIDADE_GENERICA =
                        "Não foi possível concluir a operação porque o registro possui vínculos com outros dados.";

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
                        ResourceNotFoundException exception,
                        HttpServletRequest request) {

                HttpStatus status = HttpStatus.NOT_FOUND;

                ApiErrorResponse errorResponse = new ApiErrorResponse(
                                LocalDateTime.now(),
                                status.value(),
                                status.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                null);

                return ResponseEntity.status(status).body(errorResponse);
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ApiErrorResponse> handleDataIntegrityViolation(
                        DataIntegrityViolationException exception,
                        HttpServletRequest request) {

                HttpStatus status = HttpStatus.CONFLICT;
                String message = UsuarioIntegridade.vinculoDuplicado(exception)
                                ? "O funcionário já está vinculado a outro usuário, inclusive inativo."
                                : isEstoqueProdutoUniqueViolation(exception)
                                ? "Já existe estoque cadastrado para este produto."
                                : MENSAGEM_INTEGRIDADE_GENERICA;

                ApiErrorResponse errorResponse = new ApiErrorResponse(
                                LocalDateTime.now(),
                                status.value(),
                                status.getReasonPhrase(),
                                message,
                                request.getRequestURI(),
                                null);

                return ResponseEntity.status(status).body(errorResponse);
        }

        private boolean isEstoqueProdutoUniqueViolation(Throwable exception) {
                Throwable cause = exception;

                while (cause != null) {
                        if (cause instanceof org.hibernate.exception.ConstraintViolationException
                                        constraintViolation
                                        && ESTOQUE_PRODUTO_UNIQUE_CONSTRAINT.equalsIgnoreCase(
                                                        constraintViolation.getConstraintName())) {
                                return true;
                        }

                        String message = cause.getMessage();
                        if (message != null
                                        && message.toLowerCase(Locale.ROOT).contains(
                                                        ESTOQUE_PRODUTO_UNIQUE_CONSTRAINT
                                                                        .toLowerCase(Locale.ROOT))) {
                                return true;
                        }

                        Throwable nextCause = cause.getCause();
                        if (nextCause == cause) {
                                break;
                        }
                        cause = nextCause;
                }

                return false;
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiErrorResponse> handleValidation(
                        MethodArgumentNotValidException exception,
                        HttpServletRequest request) {

                HttpStatus status = HttpStatus.BAD_REQUEST;
                Map<String, String> fieldErrors = new LinkedHashMap<>();

                exception.getBindingResult()
                                .getFieldErrors()
                                .forEach(fieldError -> fieldErrors.putIfAbsent(
                                                fieldError.getField(),
                                                fieldError.getDefaultMessage()));

                ApiErrorResponse errorResponse = new ApiErrorResponse(
                                LocalDateTime.now(),
                                status.value(),
                                "Validation Error",
                                "Existem campos inválidos.",
                                request.getRequestURI(),
                                fieldErrors);

                return ResponseEntity.status(status).body(errorResponse);
        }

        @ExceptionHandler(DatabaseException.class)
        public ResponseEntity<ApiErrorResponse> handleDatabaseException(
                        DatabaseException exception,
                        HttpServletRequest request) {

                HttpStatus status = HttpStatus.CONFLICT;

                ApiErrorResponse errorResponse = new ApiErrorResponse(
                                LocalDateTime.now(),
                                status.value(),
                                status.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                null);

                return ResponseEntity.status(status).body(errorResponse);
        }

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ApiErrorResponse> handleInvalidCredentials(
                        InvalidCredentialsException exception,
                        HttpServletRequest request) {

                HttpStatus status = HttpStatus.UNAUTHORIZED;

                ApiErrorResponse errorResponse = new ApiErrorResponse(
                                LocalDateTime.now(),
                                status.value(),
                                status.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                null);

                return ResponseEntity.status(status).body(errorResponse);
        }

        @ExceptionHandler(BusinessException.class)
        public ResponseEntity<ApiErrorResponse> handleBusinessException(
                        BusinessException exception,
                        HttpServletRequest request) {

                HttpStatus status = HttpStatus.BAD_REQUEST;

                ApiErrorResponse errorResponse = new ApiErrorResponse(
                                LocalDateTime.now(),
                                status.value(),
                                status.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                null);

                return ResponseEntity.status(status).body(errorResponse);
        }
}
