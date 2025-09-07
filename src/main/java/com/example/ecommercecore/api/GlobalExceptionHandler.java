// src/main/java/com/example/ecommercecore/api/GlobalExceptionHandler.java
package com.example.ecommercecore.api;

import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

import static org.springframework.context.i18n.LocaleContextHolder.getLocale;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;
    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        Locale locale = getLocale();
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fe -> fe.getDefaultMessage())
                .orElse(messageSource.getMessage("validation.error", null, "Validation error", locale));
        ApiResponse<Void> body = ApiResponse.fail("validation.error", msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<Void>> handleBind(BindException ex) {
        Locale locale = getLocale();
        String msg = ex.getAllErrors().stream()
                .findFirst()
                .map(e -> e.getDefaultMessage())
                .orElse(messageSource.getMessage("validation.error", null, "Validation error", locale));
        ApiResponse<Void> body = ApiResponse.fail("validation.error", msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArg(IllegalArgumentException ex) {
        ApiResponse<Void> body = ApiResponse.fail("bad.request", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleDenied(AccessDeniedException ex) {
        Locale locale = getLocale();
        String msg = messageSource.getMessage("auth.unauthorized", null, "Unauthorized.", locale);
        ApiResponse<Void> body = ApiResponse.fail("auth.unauthorized", msg);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleOthers(Exception ex) {
        ApiResponse<Void> body = ApiResponse.fail("server.error", "Internal Server Error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
