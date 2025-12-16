package com.smartcity.incident_management.entities;

import com.smartcity.incident_management.enums.TypeUtilisateur;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING)
@Table(name = "utilisateurs")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String nom;
    
    @Column(nullable = false)
    private String prenom;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String motDePasse;
    
    @Column(nullable = true)
    private String telephone;
    
    
    @ManyToOne
    @JoinColumn(name = "municipalite_residence_id", nullable = true)
    private Municipalite municipaliteResidence;
    
    

    public Utilisateur(String nom, String prenom, String email, String motDePasse) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
    }
    

    
    @Transient
    public String getRole() {
        // Hibernate met automatiquement la valeur du discriminator dans le type réel
        if (this instanceof AdminMunicipalite) return "ADMIN_MUNICIPAL";
        if (this instanceof AgentMunicipalite) return "AGENT_MUNICIPAL";
        if (this instanceof Citoyen) return "CITOYEN";
        if (this instanceof SuperAdmin) return "SUPER_ADMIN";
        return "UTILISATEUR";
    }
    
    @Transient
    public String getNomComplet() {
        return prenom + " " + nom;
    }
    

}