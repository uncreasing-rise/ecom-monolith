// src/main/java/com/example/ecommercecore/helper/Helper.java
package com.example.ecommercecore.helper;

import com.example.ecommercecore.api.ApiResponse;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Locale;

import static org.springframework.context.i18n.LocaleContextHolder.getLocale;

@Component
public class Helper {
    private final MessageSource messageSource;

    public Helper(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public <T> ResponseEntity<ApiResponse<T>> unauthorized() {
        Locale locale = getLocale();
        String msg = messageSource.getMessage("auth.unauthorized", null, "Unauthorized.", locale);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.fail("auth.unauthorized", msg));
    }

    public <T> ResponseEntity<ApiResponse<T>> ok(String code, Object[] args, T data) {
        Locale locale = getLocale();
        String msg = messageSource.getMessage(code, args, code, locale);
        return ResponseEntity.ok(ApiResponse.ok(code, msg, data));
    }

    public ResponseEntity<ApiResponse<Void>> ok(String code, Object[] args) {
        return ok(code, args, null);
    }

    public <T> ResponseEntity<ApiResponse<T>> created(String code, Object[] args, T data) {
        Locale locale = getLocale();
        String msg = messageSource.getMessage(code, args, code, locale);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(code, msg, data));
    }

    public ResponseEntity<ApiResponse<Void>> created(String code, Object[] args) {
        return created(code, args, null);
    }
}
