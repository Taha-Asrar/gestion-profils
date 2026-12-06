package ma.fstt.gestionprofils.web;

import jakarta.persistence.EntityNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<RuntimeException> {
    @Override public Response toResponse(RuntimeException exception) {
        int status = exception instanceof EntityNotFoundException ? 404
                : exception instanceof IllegalArgumentException ? 400 : 409;
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(Map.of("message", exception.getMessage() == null ? "Requête invalide" : exception.getMessage())).build();
    }
}
