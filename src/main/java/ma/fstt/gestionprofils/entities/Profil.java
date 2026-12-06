package ma.fstt.gestionprofils.entities;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "profils")
public class Profil {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String nom;
    private String description;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "profil_droits", joinColumns = @JoinColumn(name = "profil_id"), inverseJoinColumns = @JoinColumn(name = "droit_id"))
    private Set<Droit> droits = new LinkedHashSet<>();

    public Profil() {}
    public Profil(String nom, String description) { this.nom = nom; this.description = description; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Set<Droit> getDroits() { return droits; }
    public void setDroits(Set<Droit> droits) { this.droits = droits == null ? new LinkedHashSet<>() : new LinkedHashSet<>(droits); }
}
