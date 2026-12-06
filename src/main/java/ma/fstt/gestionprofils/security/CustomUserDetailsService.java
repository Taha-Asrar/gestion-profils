package ma.fstt.gestionprofils.security;

import ma.fstt.gestionprofils.entities.Utilisateur;
import ma.fstt.gestionprofils.repositories.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired private UtilisateurRepository repository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utilisateur utilisateur = repository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
        var authorities = utilisateur.getProfils().stream().flatMap(profil -> Stream.concat(
                Stream.of(new SimpleGrantedAuthority("ROLE_" + profil.getNom())),
                profil.getDroits().stream().map(droit -> new SimpleGrantedAuthority(droit.getCode()))))
                .collect(Collectors.toSet());
        return User.withUsername(utilisateur.getUsername()).password(utilisateur.getPassword()).authorities(authorities)
                .disabled(!Boolean.TRUE.equals(utilisateur.getActif())).build();
    }
}
