package ru.autoservice.spring;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.autoservice.domain.CatalogException;

@ControllerAdvice
class CatalogWebErrors {
    @ExceptionHandler(CatalogException.class)
    ResponseEntity<String> handle(CatalogException ex) {
        return ResponseEntity.status(ex.getStatus())
            .contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
            .body(ex.getMessage());
    }
}
