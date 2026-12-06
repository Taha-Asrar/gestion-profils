package ma.fstt.gestionprofils.graphql;

import ma.fstt.gestionprofils.entities.Utilisateur;
import ma.fstt.gestionprofils.services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import java.util.List;

@Controller
public class UtilisateurGraphQLController {
    @Autowired private UtilisateurService service;

    @QueryMapping public List<Utilisateur> allUtilisateurs() { return service.getAllUtilisateurs(); }
    @QueryMapping public Utilisateur utilisateurById(@Argument Long id) { return service.getUtilisateurById(id); }

    @MutationMapping @PreAuthorize("hasRole('ADMIN')")
    public Utilisateur createUtilisateur(@Argument UtilisateurInput input) {
        return service.createUtilisateur(input.toUtilisateur(), input.getProfilIds());
    }
    @MutationMapping @PreAuthorize("hasRole('ADMIN')")
    public Utilisateur updateUtilisateur(@Argument Long id, @Argument UtilisateurInput input) {
        return service.updateUtilisateur(id, input.toUtilisateur(), input.getProfilIds());
    }
    @MutationMapping @PreAuthorize("hasRole('ADMIN')")
    public Boolean deleteUtilisateur(@Argument Long id) { service.deleteUtilisateur(id); return true; }
    @MutationMapping @PreAuthorize("hasRole('ADMIN')")
    public Utilisateur assignProfilsToUtilisateur(@Argument Long utilisateurId, @Argument List<Long> profilIds) {
        return service.assignProfilsToUtilisateur(utilisateurId, profilIds);
    }

    public static class UtilisateurInput {
        private String username;
        private String password;
        private String email;
        private Boolean actif;
        private List<Long> profilIds;
        public UtilisateurInput() {}
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public Boolean getActif() { return actif; }
        public void setActif(Boolean actif) { this.actif = actif; }
        public List<Long> getProfilIds() { return profilIds; }
        public void setProfilIds(List<Long> profilIds) { this.profilIds = profilIds; }
        public Utilisateur toUtilisateur() {
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setUsername(username); utilisateur.setPassword(password); utilisateur.setEmail(email); utilisateur.setActif(actif);
            return utilisateur;
        }
    }
}
