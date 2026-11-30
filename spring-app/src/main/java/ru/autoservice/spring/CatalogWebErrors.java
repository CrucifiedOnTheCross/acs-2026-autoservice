package ru.autoservice.spring;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.autoservice.domain.CatalogException;

@ControllerAdvice
class CatalogWebErrors {
    @ExceptionHandler(CatalogException.class)
    ResponseEntity<String> handle(CatalogException ex) {
        HttpStatus status = switch (ex.getReason()) {
            case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
        };
        return ResponseEntity.status(status)
            .contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
            .body(ex.getMessage());
    }
}
