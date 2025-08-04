package tech.ada.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;
import java.util.stream.Collectors;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<String> errors = exception.getConstraintViolations()
                .stream()
                .map(violation -> {
                    return violation.getPropertyPath() + ": " + violation.getMessage();
                })
                .collect(Collectors.toList());

        return Response.status(Response.Status.BAD_REQUEST) // ← você escolhe o status aqui (ex: 422)
                .entity(errors)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
