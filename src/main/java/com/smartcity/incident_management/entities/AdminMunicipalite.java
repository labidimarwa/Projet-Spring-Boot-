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
    
    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinColumn(name = "municipalite_admin_id", unique = true)
    private Municipalite municipaliteAdmin;
    
    
    

	public AdminMunicipalite(String nom, String prenom, String email, String motDePasse, String matricule,
			Municipalite municipaliteAdmin) {
		super(nom, prenom, email, motDePasse);
		this.matricule = matricule;
		this.municipaliteAdmin = municipaliteAdmin;
	}
    
 
}