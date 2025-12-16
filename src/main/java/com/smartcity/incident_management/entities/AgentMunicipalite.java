package com.smartcity.incident_management.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@DiscriminatorValue("AGENT_MUNICIPAL")
public class AgentMunicipalite extends Utilisateur {
	

    
    public AgentMunicipalite(String nom, String prenom, String email, String motDePasse, String matricule,
			Departement departement, Municipalite municipalite) {
		super(nom, prenom, email, motDePasse);
		this.matricule = matricule;
		this.departement = departement;
		this.municipalite = municipalite;
	}


	@Column(unique = true, nullable = true)
    private String matricule;
    
    @ManyToOne
    @JoinColumn(name = "departement_id", nullable = true)
    private Departement departement;
    
    
    
    @ManyToOne
    @JoinColumn(name = "municipalite_id", nullable = true)  // AJOUTÉ
    private Municipalite municipalite;
    
    
    @OneToMany(mappedBy = "agentAssigne", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssignationIncident> incidentsAssignes = new ArrayList<>();
}