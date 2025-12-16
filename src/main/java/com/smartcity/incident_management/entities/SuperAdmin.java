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
@DiscriminatorValue("SUPER_ADMIN")
public class SuperAdmin extends Utilisateur {
	
	
    
    public SuperAdmin(String nom, String prenom, String email, String motDePasse, String matricule) {
		super(nom, prenom, email, motDePasse);
		this.matricule = matricule;
	}

	@Column(unique = true, nullable = true)
    private String matricule;
}