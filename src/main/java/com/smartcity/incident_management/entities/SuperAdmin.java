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
    
    @Column(unique = true, nullable = false)
    private String matricule;
}