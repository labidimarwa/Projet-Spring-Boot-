package com.smartcity.incident_management.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AdminMunicipaliteDTO {
    
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String nom;
    
    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    private String prenom;
    
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    private String email;
    
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    private String motDePasse;
    
    @Pattern(regexp = "^[0-9]{8}$", message = "Le téléphone doit contenir 8 chiffres")
    private String telephone;
    
    private String matricule;
    
    @NotBlank(message = "La municipalité est obligatoire")
    private String municipaliteId;
    
    @NotBlank(message = "La municipalité de résidence est obligatoire")
    private String municipaliteResidenceId;
}