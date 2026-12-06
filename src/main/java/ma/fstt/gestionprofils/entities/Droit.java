package ma.fstt.gestionprofils.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "droits")
public class Droit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String code;
    private String libelle;

    public Droit() {}
    public Droit(String code, String libelle) { this.code = code; this.libelle = libelle; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
}
