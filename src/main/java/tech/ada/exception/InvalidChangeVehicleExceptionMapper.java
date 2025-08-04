package tech.ada.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidChangeVehicleExceptionMapper implements ExceptionMapper<InvalidChangeVehicleStatusException> {
    @Override
    public Response toResponse(InvalidChangeVehicleStatusException e) {
        return Response.status(Response.Status.CONFLICT).entity(e.getMessage())
                .build();
    }
}
