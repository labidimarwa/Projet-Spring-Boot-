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
@DiscriminatorValue("CITOYEN")
public class Citoyen extends Utilisateur {
	
	
    @OneToMany(mappedBy = "declarant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeclarationIncident> declarations = new ArrayList<>();
    
    
    public String getNomComplet() {
        return getPrenom() + " " + getNom();
    }
}