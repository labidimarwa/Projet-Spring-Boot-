package com.smartcity.incident_management.entities;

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
@DiscriminatorValue("ADMIN_MUNICIPAL")
public class AdminMunicipalite extends Utilisateur {
    
    @Column(unique = true, nullable = true)
    private String matricule;
    
    @OneToOne(mappedBy = "adminMunicipalite")
    private Municipalite municipaliteAdmin;
    
    
    public AdminMunicipalite(String nom, String prenom, String email, String motDePasse) {
        super(nom, prenom, email, motDePasse);
    }

}