package ru.autoservice.jakarta.rest;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import ru.autoservice.domain.RepairData;
import ru.autoservice.jakarta.CatalogService;

@Path("/repairs")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public class RepairResource {
    @EJB
    private CatalogService catalog;

    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, "text/html;charset=UTF-8"})
    public RepairList list() {
        return new RepairList(catalog.repairs().stream().map(RepairData::from).toList());
    }

    @GET
    @Path("/{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, "text/html;charset=UTF-8"})
    public RepairData get(@PathParam("id") long id) {
        return RepairData.from(catalog.repair(id));
    }

    @POST
    public Response create(RepairData value, @Context UriInfo uri) {
        requireBody(value);
        RepairData saved = RepairData.from(catalog.saveRepair(null, value));
        return Response.created(uri.getAbsolutePathBuilder().path(saved.getId().toString()).build())
            .entity(saved).build();
    }

    @PUT
    @Path("/{id}")
    public RepairData update(@PathParam("id") long id, RepairData value) {
        requireBody(value);
        return RepairData.from(catalog.saveRepair(id, value));
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") long id) {
        catalog.deleteRepair(id);
        return Response.noContent().build();
    }

    private static void requireBody(RepairData value) {
        if (value == null) {
            throw new BadRequestException("Требуется тело запроса");
        }
    }
}
