package com.confeccontrol.security;
import java.io.IOException;
import java.time.LocalDateTime;
import com.confeccontrol.exception.ApiErrorResponse;
import jakarta.servlet.http.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
@Component
public class SecurityJsonErrors {
    private final ObjectMapper json;
    public SecurityJsonErrors(ObjectMapper json) { this.json = json; }
    public void write(HttpServletRequest req, HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status); res.setContentType("application/json"); res.setCharacterEncoding("UTF-8");
        json.writeValue(res.getWriter(), new ApiErrorResponse(LocalDateTime.now(), status,
                HttpStatus.valueOf(status).getReasonPhrase(), message, req.getRequestURI(), null));
    }
}
