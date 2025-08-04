package tech.ada.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidDateExceptionMapper implements ExceptionMapper<InvalidDateException> {
    @Override
    public Response toResponse(InvalidDateException e) {
        return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage())
                .build();
    }
}
