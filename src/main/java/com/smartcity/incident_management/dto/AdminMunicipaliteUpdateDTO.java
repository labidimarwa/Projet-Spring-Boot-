package com.smartcity.incident_management.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AdminMunicipaliteUpdateDTO {
    
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String nom;
    
    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    private String prenom;
    
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    private String email;
    
    @Pattern(regexp = "^[0-9]{8}$", message = "Le téléphone doit contenir 8 chiffres")
    private String telephone;
    
    private String matricule;
    
    @NotBlank(message = "La municipalité d'affectation est obligatoire")
    private String municipaliteId;
    
    @NotBlank(message = "La municipalité de résidence est obligatoire")
    private String municipaliteResidenceId;
}