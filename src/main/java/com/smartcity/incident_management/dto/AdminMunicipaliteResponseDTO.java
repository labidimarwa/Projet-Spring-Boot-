package com.smartcity.incident_management.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AdminMunicipaliteResponseDTO {
    private String id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String matricule;
    private String role;
    private LocalDateTime dateCreation;
    private LocalDateTime dateDerniereConnexion;
    
    // Référence à la municipalité
    private MunicipaliteSimpleDTO municipaliteAdmin;
    
    // Référence à la municipalité de résidence
    private MunicipaliteSimpleDTO municipaliteResidence;
}