package tech.ada.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class UnavailableVehicleExceptionMapper  implements ExceptionMapper<UnavailableVehicleException> {
    @Override
    public Response toResponse(UnavailableVehicleException exception){
        return Response.status(Response.Status.BAD_REQUEST).entity(exception.getMessage())
                .build();
    }
}
