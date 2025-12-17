// IncidentAffectationService.java
package com.smartcity.incident_management.services;

import com.smartcity.incident_management.entities.*;
import com.smartcity.incident_management.enums.StatutIncident;
import com.smartcity.incident_management.repository.IncidentRepository;
import com.smartcity.incident_management.repository.MunicipaliteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentAffectationService {
    
    private final IncidentRepository incidentRepository;
    private final MunicipaliteRepository municipaliteRepository;
    private final DistanceCalculatorService distanceCalculatorService;
    
    /**
     * Récupère tous les incidents non affectés
     */
    public List<Incident> getIncidentsNonAffectes() {
        return incidentRepository.findByAffecteMunicipalite(0);
    }
    
    /**
     * Récupère les incidents par municipalité
     */
    public List<Incident> getIncidentsByMunicipalite(String municipaliteId) {
        return incidentRepository.findByAffecteMunicipaliteAndMunicipaliteId(municipaliteId);
    }
    
    /**
     * Affecte un incident à une municipalité
     */
    @Transactional
    public void affecterIncidentAMunicipalite(String incidentId, String municipaliteId) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident non trouvé"));
        
        Municipalite municipalite = municipaliteRepository.findById(municipaliteId)
                .orElseThrow(() -> new RuntimeException("Municipalité non trouvée"));
        
        // Mettre à jour l'incident
        incident.setAffecteMunicipalite(1);
        incident.setStatut(StatutIncident.PRIS_EN_CHARGE);
        incident.setDatePriseEnCharge(LocalDateTime.now());
        

        
        // Enregistrer
        incidentRepository.save(incident);
        
        log.info("Incident {} affecté à la municipalité {}", incidentId, municipalite.getNom());
    }
    
    /**
     * Affichage auto d'un incident à la municipalité la plus proche
     */
    @Transactional
    public void autoAffecterIncident(String incidentId) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident non trouvé"));
        
        List<Municipalite> municipalites = municipaliteRepository.findAll();
        
        if (municipalites.isEmpty()) {
            throw new RuntimeException("Aucune municipalité disponible");
        }
        
        // Trouver la municipalité la plus proche
        var recommendations = distanceCalculatorService.findClosestMunicipalities(
            incident, municipalites, 1
        );
        
        if (!recommendations.isEmpty()) {
            Municipalite municipalite = recommendations.get(0).getMunicipalite();
            affecterIncidentAMunicipalite(incidentId, municipalite.getId());
        }
    }
    
    /**
     * Statistiques d'affectation
     */
    public Map<String, Object> getAffectationStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalIncidents = incidentRepository.count();
        long incidentsAffectes = incidentRepository.countByAffecteMunicipalite(1);
        long incidentsNonAffectes = incidentRepository.countByAffecteMunicipalite(0);
        
        stats.put("totalIncidents", totalIncidents);
        stats.put("incidentsAffectes", incidentsAffectes);
        stats.put("incidentsNonAffectes", incidentsNonAffectes);
        stats.put("tauxAffectation", totalIncidents > 0 ? 
            (incidentsAffectes * 100.0 / totalIncidents) : 0);
        
        return stats;
    }
}