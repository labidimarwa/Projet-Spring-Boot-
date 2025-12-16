package com.smartcity.incident_management.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;




@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentMunicipalResponseDTO {
    private String id;
    private String nom;
    private String prenom;
    private String email;
    private String matricule;
    private String telephone;
    private String role = "AGENT_MUNICIPAL";
    private String departementNom;
    private String municipaliteNom;
    private String gouvernoratNom;
    private int incidentsAssignesCount;
    private int incidentsResolusCount;
    private String statut; // ACTIF, INACTIF
    private String dateCreation;
    private String derniereConnexion;
    private String departementId;
}