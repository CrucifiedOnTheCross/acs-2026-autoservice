package ru.autoservice.jakarta.rest;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import ru.autoservice.domain.CarData;
import ru.autoservice.jakarta.CatalogService;

@Path("/cars")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public class CarResource {
    @EJB
    private CatalogService catalog;

    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, "text/html;charset=UTF-8"})
    public CarList list() {
        return new CarList(catalog.cars().stream().map(CarData::from).toList());
    }

    @GET
    @Path("/{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, "text/html;charset=UTF-8"})
    public CarData get(@PathParam("id") long id) {
        return CarData.from(catalog.car(id));
    }

    @POST
    public Response create(CarData value, @Context UriInfo uri) {
        requireBody(value);
        CarData saved = CarData.from(catalog.saveCar(null, value));
        return Response.created(uri.getAbsolutePathBuilder().path(saved.getId().toString()).build())
            .entity(saved).build();
    }

    @PUT
    @Path("/{id}")
    public CarData update(@PathParam("id") long id, CarData value) {
        requireBody(value);
        return CarData.from(catalog.saveCar(id, value));
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") long id) {
        catalog.deleteCar(id);
        return Response.noContent().build();
    }

    private static void requireBody(CarData value) {
        if (value == null) {
            throw new BadRequestException("Требуется тело запроса");
        }
    }
}
