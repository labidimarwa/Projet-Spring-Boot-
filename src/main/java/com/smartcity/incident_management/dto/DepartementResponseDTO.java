package com.smartcity.incident_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartementResponseDTO {
    private String id;
    private String nom;
    private int nombreAgents;
    private int nombreIncidents;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
}