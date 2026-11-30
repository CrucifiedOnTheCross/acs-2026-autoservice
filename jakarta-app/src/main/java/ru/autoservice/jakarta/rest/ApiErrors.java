package ru.autoservice.jakarta.rest;

import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import ru.autoservice.jakarta.CatalogFailure;

@Provider
public class ApiErrors implements ExceptionMapper<CatalogFailure> {
    @Context
    private Request request;

    @Override
    public Response toResponse(CatalogFailure failure) {
        Variant variant = request.selectVariant(Variant.mediaTypes(
            MediaType.APPLICATION_JSON_TYPE, MediaType.APPLICATION_XML_TYPE).build());
        MediaType type = variant == null ? MediaType.APPLICATION_JSON_TYPE : variant.getMediaType();
        return Response.status(failure.getStatus())
            .type(type)
            .header(HttpHeaders.VARY, HttpHeaders.ACCEPT)
            .entity(new ApiError(failure.getStatus(), failure.getMessage()))
            .build();
    }
}
