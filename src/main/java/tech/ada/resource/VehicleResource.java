package tech.ada.resource;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tech.ada.dto.UpdateVehicleStatusRequestBody;
import tech.ada.dto.VehicleRequestBody;
import tech.ada.dto.VehicleResponseBody;
import tech.ada.model.Vehicle;
import tech.ada.service.VehicleService;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Path("/api/v1/vehicles")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class VehicleResource {
    @Inject
    VehicleService vehicleService;
//        protected final static Map<Long, Vehicle> VEHICLES = new ConcurrentHashMap<>();

    @POST
    public Response create(
            VehicleRequestBody body
    ) {
        try{
            Vehicle vehicle = vehicleService.create(body);

            return Response.created(URI.create("/api/v1/vehicles/" + vehicle.getId())).build();
        }catch (IllegalArgumentException e){
            return Response.status( Response.Status.BAD_REQUEST).build();
        }

    }

    @GET
    public List<VehicleResponseBody> findAll(@QueryParam("page") @DefaultValue("0") Integer page,
                                             @QueryParam("size") @DefaultValue("10") Integer size) {
        return vehicleService.listAll(page,size);
    }

    @GET
    @Path("{id}")
    public Response findById(@PathParam("id") Long id) {

        Vehicle vehicle = vehicleService.findById(id);

        if (vehicle == null) {
            return Response.status(404).build();
        }

        VehicleResponseBody vehicleResponseBody = new VehicleResponseBody(vehicle);

        return Response.ok(
                vehicleResponseBody
        ).build();
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Long id) {
        Vehicle vehicle = vehicleService.findById(id);
        if (vehicle == null) {
            return Response.status(404).build();
        }

        if (vehicle.isRented()) {
            return Response.status(Response.Status.CONFLICT).build();
        }

        vehicleService.delete(id);

        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}")
    public Response changeVehicle(@PathParam("id") Long id, UpdateVehicleStatusRequestBody body) {

        Vehicle vehicle = vehicleService.findById(id);
        if (vehicle == null) {
            return Response.status(404).build();
        }

        vehicle.setStatus(body.status());

        vehicleService.update(id, vehicle);

        return Response.noContent().build();
    }

}