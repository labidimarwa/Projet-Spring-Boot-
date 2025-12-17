// IncidentAffectationDTO.java
package com.smartcity.incident_management.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class IncidentAffectationDTO {
    
    // Pour l'affectation manuelle
    private String municipaliteId;
    
    // Pour l'affectation automatique
    private boolean autoAffectation = false;
    
    // Commentaire optionnel
    private String commentaire;
}