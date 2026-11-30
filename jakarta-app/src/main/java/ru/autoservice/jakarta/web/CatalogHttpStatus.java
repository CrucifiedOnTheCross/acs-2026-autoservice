package ru.autoservice.jakarta.web;

import jakarta.servlet.http.HttpServletResponse;
import ru.autoservice.domain.CatalogException;

public final class CatalogHttpStatus {
    private CatalogHttpStatus() {
    }

    public static int from(CatalogException failure) {
        return switch (failure.getReason()) {
            case INVALID_INPUT -> HttpServletResponse.SC_BAD_REQUEST;
            case NOT_FOUND -> HttpServletResponse.SC_NOT_FOUND;
            case CONFLICT -> HttpServletResponse.SC_CONFLICT;
        };
    }
}
