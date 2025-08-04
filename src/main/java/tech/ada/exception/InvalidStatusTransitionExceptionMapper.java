package tech.ada.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidStatusTransitionExceptionMapper implements ExceptionMapper<InvalidStatusTransitionException> {
    @Override
    public Response toResponse(InvalidStatusTransitionException e) {
        return Response.status(Response.Status.CONFLICT).entity(e.getMessage())
                .build();
    }
}
