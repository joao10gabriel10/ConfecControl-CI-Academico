package com.confeccontrol.exception;

public class SessionContextInvalidException extends org.springframework.security.access.AccessDeniedException {
    public SessionContextInvalidException() { super("Autenticação necessária."); }
}
