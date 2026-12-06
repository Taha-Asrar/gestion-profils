package ma.fstt.gestionprofils.web;

import ma.fstt.gestionprofils.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import java.util.Map;

@Component
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtUtils jwtUtils;

    @POST @Path("/login") @Consumes(MediaType.APPLICATION_JSON)
    public Response login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
            String token = jwtUtils.generateToken((org.springframework.security.core.userdetails.UserDetails) authentication.getPrincipal());
            var roles = authentication.getAuthorities().stream().map(a -> a.getAuthority())
                    .filter(a -> a.startsWith("ROLE_")).toList();
            return Response.ok(Map.of("token", token, "username", request.username(), "roles", roles)).build();
        } catch (org.springframework.security.core.AuthenticationException ex) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(Map.of("message", "Identifiants invalides")).build();
        }
    }
    public record LoginRequest(String username, String password) {}
}
