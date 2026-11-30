package ru.autoservice.jakarta.rest;

import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ru.autoservice.jakarta.CatalogFailure;
import ru.autoservice.jakarta.web.CatalogHttpStatus;

@Provider
public class ApiErrors implements ExceptionMapper<CatalogFailure> {
    @Context
    private Request request;

    @Override
    public Response toResponse(CatalogFailure failure) {
        Variant variant = request.selectVariant(Variant.mediaTypes(
            MediaType.APPLICATION_JSON_TYPE, MediaType.APPLICATION_XML_TYPE,
            MediaType.TEXT_HTML_TYPE.withCharset("UTF-8")).build());
        MediaType type = variant == null ? MediaType.APPLICATION_JSON_TYPE : variant.getMediaType();
        int status = CatalogHttpStatus.from(failure);
        return Response.status(status)
            .type(type)
            .entity(new ApiError(status, failure.getMessage()))
            .build();
    }
}
