// DeclarationIncidentResponseDTO.java
package com.smartcity.incident_management.dto;

import com.smartcity.incident_management.enums.PrioriteIncident;
import com.smartcity.incident_management.enums.StatutIncident;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeclarationIncidentResponseDTO {
    private String incidentId;
    private String titre;
    private String description;
    private String adresse;
    private Double latitude;
    private Double longitude;
    private String commentaire;
    private LocalDateTime dateDeclaration;
    private StatutIncident statut;
    private PrioriteIncident priorite;
    private String departementNom;
    private Integer nombreDeclarations;
    private List<PhotoDTO> photos;
    private boolean estRegroupe;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhotoDTO {
        private String id;
        private String nomFichier;
        private String url;
        private LocalDateTime dateUpload;
    }
    
    
    public String getPrioriteLibelle() {
        return switch (priorite) {
            case URGENTE -> "Urgente";
            case HAUTE -> "Haute";
            case MOYENNE -> "Moyenne";
            case BASSE -> "Basse";
        };
    }
}