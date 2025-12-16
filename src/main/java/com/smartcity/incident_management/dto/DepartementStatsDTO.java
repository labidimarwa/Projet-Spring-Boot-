package com.smartcity.incident_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepartementStatsDTO {
    
    private int totalAgents;
    private int totalIncidents;
    private int municipalitesCouvertes;
    private Map<String, Long> incidentsParStatut;
}