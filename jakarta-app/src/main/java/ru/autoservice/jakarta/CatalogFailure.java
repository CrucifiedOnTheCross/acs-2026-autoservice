package ru.autoservice.jakarta;

import jakarta.ejb.ApplicationException;
import ru.autoservice.domain.CatalogException;

@ApplicationException(rollback = true)
public class CatalogFailure extends CatalogException {
    public CatalogFailure(CatalogException cause) {
        super(cause.getStatus(), cause.getMessage());
        initCause(cause);
    }
}
