// SuperAdminIncidentController.java
package com.smartcity.incident_management.controllers;

import com.smartcity.incident_management.dto.IncidentAffectationDTO;
import com.smartcity.incident_management.entities.Incident;
import com.smartcity.incident_management.entities.Municipalite;
import com.smartcity.incident_management.services.DistanceCalculatorService;
import com.smartcity.incident_management.services.IncidentAffectationService;
import com.smartcity.incident_management.services.IncidentService;
import com.smartcity.incident_management.services.municipalite.MunicipaliteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/superAdmin/incidents")
@RequiredArgsConstructor
public class SuperAdminIncidentController {
    
    private final IncidentService incidentService;
    private final IncidentAffectationService affectationService;
    private final MunicipaliteService municipaliteService;
    private final DistanceCalculatorService distanceCalculatorService;
    
    /**
     * Page principale des incidents
     */
    @GetMapping
    public String listeIncidents(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String priorite,
            @RequestParam(required = false) Boolean affecte,
            Model model) {
        
        // Récupérer tous les incidents
        List<Incident> incidents = incidentService.getAllIncidents();
        
        // Filtrer si nécessaire
        if (statut != null || priorite != null || affecte != null) {
            incidents = incidents.stream()
                .filter(i -> statut == null || i.getStatut().toString().equals(statut))
                .filter(i -> priorite == null || i.getPriorite().toString().equals(priorite))
                .filter(i -> affecte == null || i.getAffecteMunicipalite() == (affecte ? 1 : 0))
                .toList();
        }
        
        // Statistiques
        Map<String, Object> stats = affectationService.getAffectationStats();
        
        // Préparer le modèle
        model.addAttribute("incidents", incidents);
        model.addAttribute("stats", stats);
        model.addAttribute("totalIncidents", incidents.size());
        
        // Pour les filtres
        model.addAttribute("currentStatut", statut);
        model.addAttribute("currentPriorite", priorite);
        model.addAttribute("currentAffecte", affecte);
        
        return "superAdmin/incidents/list";
    }
    
    /**
     * Page de détail d'un incident
     */
    @GetMapping("/{incidentId}")
    public String detailIncident(@PathVariable String incidentId, Model model) {
        Incident incident = incidentService.getIncidentById(incidentId);
        
        // Récupérer les recommandations si l'incident n'est pas affecté
        List<DistanceCalculatorService.MunicipaliteRecommandationDTO> recommendations = null;
        if (incident.getAffecteMunicipalite() == 0) {
            List<Municipalite> municipalites = municipaliteService.getAllMunicipalites();
            recommendations = distanceCalculatorService.findClosestMunicipalities(
                incident, municipalites, 5
            );
        }
        
        model.addAttribute("incident", incident);
        model.addAttribute("recommendations", recommendations);
        
        return "superAdmin/incidents/detail";
    }
    
    /**
     * Page d'affectation d'un incident
     */
    @GetMapping("/{incidentId}/affecter")
    public String pageAffecterIncident(@PathVariable String incidentId, Model model) {
        Incident incident = incidentService.getIncidentById(incidentId);
        
        // Vérifier si déjà affecté
        if (incident.getAffecteMunicipalite() == 1) {
            return "redirect:/superAdmin/incidents/" + incidentId + "?error=dejaAffecte";
        }
        
        // Récupérer toutes les municipalités
        List<Municipalite> municipalites = municipaliteService.getAllMunicipalites();
        
        // Calculer les recommandations
        List<DistanceCalculatorService.MunicipaliteRecommandationDTO> recommendations = 
            distanceCalculatorService.findClosestMunicipalities(incident, municipalites, 5);
        
        model.addAttribute("incident", incident);
        model.addAttribute("municipalites", municipalites);
        model.addAttribute("recommendations", recommendations);
        model.addAttribute("affectationDTO", new IncidentAffectationDTO());
        
        return "superAdmin/incidents/affecter";
    }
    
    /**
     * Traitement de l'affectation manuelle
     */
    @PostMapping("/{incidentId}/affecter")
    public String affecterIncident(
            @PathVariable String incidentId,
            @ModelAttribute IncidentAffectationDTO affectationDTO,
            RedirectAttributes redirectAttributes) {
        
        try {
            if (affectationDTO.isAutoAffectation()) {
                // Affectation automatique
                affectationService.autoAffecterIncident(incidentId);
                redirectAttributes.addFlashAttribute("success", 
                    "Incident affecté automatiquement à la municipalité la plus proche");
            } else {
                // Affectation manuelle
                affectationService.affecterIncidentAMunicipalite(
                    incidentId, 
                    affectationDTO.getMunicipaliteId()
                );
                redirectAttributes.addFlashAttribute("success", 
                    "Incident affecté avec succès à la municipalité sélectionnée");
            }
            
            return "redirect:/superAdmin/incidents";
            
        } catch (Exception e) {
            log.error("Erreur lors de l'affectation: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de l'affectation: " + e.getMessage());
            return "redirect:/superAdmin/incidents/" + incidentId + "/affecter";
        }
    }
    
    /**
     * Affectation rapide (AJAX)
     */
    @PostMapping("/{incidentId}/affecter-rapide")
    @ResponseBody
    public Map<String, Object> affecterRapide(
            @PathVariable String incidentId,
            @RequestParam(required = false) String municipaliteId) {
        
        try {
            if (municipaliteId != null) {
                // Affectation à une municipalité spécifique
                affectationService.affecterIncidentAMunicipalite(incidentId, municipaliteId);
                return Map.of("success", true, "message", "Affectation réussie");
            } else {
                // Affectation automatique
                affectationService.autoAffecterIncident(incidentId);
                return Map.of("success", true, "message", "Affectation automatique réussie");
            }
        } catch (Exception e) {
            return Map.of("success", false, "error", e.getMessage());
        }
    }
    
    /**
     * Désaffecter un incident
     */
    @PostMapping("/{incidentId}/desaffecter")
    public String desaffecterIncident(
            @PathVariable String incidentId,
            RedirectAttributes redirectAttributes) {
        
        try {
            Incident incident = incidentService.getIncidentById(incidentId);
            incident.setAffecteMunicipalite(0);
            incidentService.saveIncident(incident);
            
            redirectAttributes.addFlashAttribute("success", 
                "Incident désaffecté avec succès");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de la désaffectation: " + e.getMessage());
        }
        
        return "redirect:/superAdmin/incidents/" + incidentId;
    }
    
    /**
     * Tableau de bord des affectations
     */
    @GetMapping("/dashboard")
    public String dashboardAffectations(Model model) {
        // Statistiques générales
        Map<String, Object> stats = affectationService.getAffectationStats();
        
        // Incidents non affectés
        List<Incident> incidentsNonAffectes = affectationService.getIncidentsNonAffectes();
        
        // Municipalités avec le nombre d'incidents
        List<Municipalite> municipalites = municipaliteService.getAllMunicipalites();
        List<Map<String, Object>> municipaliteStats = municipalites.stream()
            .map(m -> {
                List<Incident> incidents = affectationService.getIncidentsByMunicipalite(m.getId());
                return Map.of(
                    "municipalite", m,
                    "incidentCount", incidents.size(),
                    "incidentsRecents", incidents.stream()
                        .sorted((i1, i2) -> i2.getDateCreation().compareTo(i1.getDateCreation()))
                        .limit(5)
                        .toList()
                );
            })
            .toList();
        
        model.addAttribute("stats", stats);
        model.addAttribute("incidentsNonAffectes", incidentsNonAffectes);
        model.addAttribute("municipaliteStats", municipaliteStats);
        
        return "superAdmin/incidents/dashboard";
    }
}