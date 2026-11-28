package com.confeccontrol.exception;

import java.time.LocalDateTime;
import com.confeccontrol.controller.FuncionarioController;
import com.confeccontrol.controller.SetorController;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Tradução HTTP após a saída da transação; não captura erros genéricos de persistência. */
@RestControllerAdvice(assignableTypes = {FuncionarioController.class, SetorController.class, com.confeccontrol.controller.UsuarioController.class})
public class FuncionarioSetorLockExceptionHandler {
    @ExceptionHandler({PessimisticLockingFailureException.class,
            jakarta.persistence.LockTimeoutException.class, jakarta.persistence.PessimisticLockException.class})
    public ResponseEntity<ApiErrorResponse> conflito(HttpServletRequest request) {
        return ResponseEntity.status(409).body(new ApiErrorResponse(LocalDateTime.now(), 409,
                "Conflict", "Conflito concorrente ao alterar funcionário ou setor. Tente novamente.",
                request.getRequestURI(), null));
    }
}
