package ma.fstt.gestionprofils.web;

import ma.fstt.gestionprofils.entities.Droit;
import ma.fstt.gestionprofils.services.DroitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Component
@Path("/droits")
@Produces(MediaType.APPLICATION_JSON)
public class DroitResource {
    @Autowired private DroitService service;
    @GET public List<Droit> all() { return service.getAllDroits(); }
    @GET @Path("/{id}") public Droit get(@PathParam("id") Long id) { return service.getDroitById(id); }
    @POST @Consumes(MediaType.APPLICATION_JSON) public Response create(Droit droit) {
        return Response.status(Response.Status.CREATED).entity(service.createDroit(droit)).build();
    }
    @PUT @Path("/{id}") @Consumes(MediaType.APPLICATION_JSON) public Droit update(@PathParam("id") Long id, Droit droit) { return service.updateDroit(id, droit); }
    @DELETE @Path("/{id}") public Response delete(@PathParam("id") Long id) { service.deleteDroit(id); return Response.noContent().build(); }
}
