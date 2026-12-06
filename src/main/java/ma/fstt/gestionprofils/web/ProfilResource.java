package ma.fstt.gestionprofils.web;

import ma.fstt.gestionprofils.entities.Profil;
import ma.fstt.gestionprofils.services.ProfilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Component
@Path("/profils")
@Produces(MediaType.APPLICATION_JSON)
public class ProfilResource {
    @Autowired private ProfilService service;
    @GET public List<Profil> all() { return service.getAllProfils(); }
    @GET @Path("/{id}") public Profil get(@PathParam("id") Long id) { return service.getProfilById(id); }
    @POST @Consumes(MediaType.APPLICATION_JSON) public Response create(Profil profil) {
        return Response.status(Response.Status.CREATED).entity(service.createProfil(profil)).build();
    }
    @PUT @Path("/{id}") @Consumes(MediaType.APPLICATION_JSON) public Profil update(@PathParam("id") Long id, Profil profil) { return service.updateProfil(id, profil); }
    @DELETE @Path("/{id}") public Response delete(@PathParam("id") Long id) { service.deleteProfil(id); return Response.noContent().build(); }
    @PUT @Path("/{id}/droits") @Consumes(MediaType.APPLICATION_JSON)
    public Profil assignDroits(@PathParam("id") Long id, DroitIds request) { return service.assignDroitsToProfil(id, request == null ? List.of() : request.droitIds()); }
    public record DroitIds(List<Long> droitIds) {}
}
