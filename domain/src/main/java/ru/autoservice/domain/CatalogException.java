package ru.autoservice.domain;

public class CatalogException extends RuntimeException {
    public enum Reason {
        INVALID_INPUT, NOT_FOUND, CONFLICT
    }

    private final Reason reason;

    public CatalogException(Reason reason, String message) {
        this(reason, message, null);
    }

    public CatalogException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
