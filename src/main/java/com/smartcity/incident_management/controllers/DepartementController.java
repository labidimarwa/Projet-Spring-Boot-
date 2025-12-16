package com.smartcity.incident_management.controllers;

import com.smartcity.incident_management.dto.DepartementDTO;
import com.smartcity.incident_management.dto.DepartementResponseDTO;
import com.smartcity.incident_management.dto.DepartementStatsDTO;
import com.smartcity.incident_management.entities.Departement;
import com.smartcity.incident_management.repository.DepartementRepository;
import com.smartcity.incident_management.services.departement.DepartementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/superAdmin/departements")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class DepartementController {
    
    private final DepartementService departementService;
    private final DepartementRepository departementRepository;
    
    @GetMapping
    public String listDepartements(Model model) {
        log.info("Affichage de la liste des départements");
        
        // Récupérer tous les départements
        List<DepartementResponseDTO> departements = departementService.getAllDepartements();
        
        // Récupérer les statistiques dashboard
        Map<String, Object> dashboardStats = departementService.getDashboardStats();
        
        model.addAttribute("departements", departements);
        model.addAttribute("dashboardStats", dashboardStats);
        model.addAttribute("departementDTO", new DepartementDTO());
        
        return "superAdmin/departements/list";
    }
    
    @GetMapping("/actifs")
    public String getDepartementsActifs(Model model) {
        log.info("Affichage des départements actifs");
        
        List<DepartementResponseDTO> departementsActifs = departementService.getDepartementsActifs();
        model.addAttribute("departements", departementsActifs);
        model.addAttribute("actifsOnly", true);
        
        return "superAdmin/departements/list";
    }
    
    @GetMapping("/{id}")
    public String getDepartementDetails(@PathVariable String id, Model model) {
        log.info("Affichage des détails du département ID : {}", id);
        
        try {
            DepartementResponseDTO departement = departementService.getDepartementById(id);
            DepartementStatsDTO stats = departementService.getDepartementStats(id);
            boolean canDelete = departementService.canDeleteDepartement(id);
            
            model.addAttribute("departement", departement);
            model.addAttribute("stats", stats);
            model.addAttribute("canDelete", canDelete);
            
            return "superAdmin/departements/details";
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des détails : {}", e.getMessage());
            return "redirect:/superAdmin/departements";
        }
    }
    
    @PostMapping("/create")
    public String createDepartement(
            @ModelAttribute("departementDTO") @Valid DepartementDTO departementDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        
        log.info("Tentative de création d'un département : {}", departementDTO.getNom());
        
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur de validation : " + getValidationErrors(result));
            redirectAttributes.addFlashAttribute("departementDTO", departementDTO);
            return "redirect:/superAdmin/departements";
        }
        
        try {
            DepartementResponseDTO createdDepartement = departementService.createDepartement(departementDTO);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                String.format("Département '%s' créé avec succès !", createdDepartement.getNom()));
            
        } catch (Exception e) {
            log.error("Erreur lors de la création : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/superAdmin/departements";
    }
    
    @PostMapping("/update/{id}")
    public String updateDepartement(
            @PathVariable String id,
            @ModelAttribute @Valid DepartementDTO departementDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        
        log.info("Tentative de mise à jour du département ID : {}", id);
        
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur de validation : " + getValidationErrors(result));
            return "redirect:/superAdmin/departements/" + id;
        }
        
        try {
            DepartementResponseDTO updatedDepartement = departementService.updateDepartement(id, departementDTO);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                String.format("Département '%s' mis à jour avec succès !", updatedDepartement.getNom()));
            
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        // Rediriger vers la liste après mise à jour
        return "redirect:/superAdmin/departements";
    }
    
    @PostMapping("/delete/{id}")
    public String deleteDepartement(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        
        log.info("Suppression du département ID : {}", id);
        
        try {
            // Récupérer le nom avant suppression
            Optional<Departement> departementOpt = departementRepository.findById(id);
            String nom = departementOpt.map(Departement::getNom).orElse("Inconnu");
            
            departementService.deleteDepartement(id);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                String.format("Département '%s' supprimé avec succès !", nom));
            
        } catch (Exception e) {
            log.error("Erreur lors de la suppression : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/superAdmin/departements";
    }
    
    @GetMapping("/check-name")
    @ResponseBody
    public Map<String, Boolean> checkNameAvailability(@RequestParam String nom, 
                                                     @RequestParam(required = false) String id) {
        boolean exists;
        
        if (id != null && !id.isEmpty()) {
            exists = departementService.existsByNomAndIdNot(nom, id);
        } else {
            exists = departementService.existsByNom(nom);
        }
        
        return Map.of("available", !exists);
    }
    
    @GetMapping("/can-delete/{id}")
    @ResponseBody
    public Map<String, Object> canDeleteDepartement(@PathVariable String id) {
        log.info("Vérification si département peut être supprimé - ID: {}", id);
        
        try {
            // Vérifier d'abord si le département existe
            Optional<Departement> departementOpt = departementRepository.findById(id);
            
            if (!departementOpt.isPresent()) {
                log.warn("Département non trouvé avec ID: {}", id);
                return Map.of("error", "Département non trouvé");
            }
            
            Departement departement = departementOpt.get();
            
            // Utiliser les méthodes de comptage du repository
            long agentsCount = departementRepository.countAgentsByDepartementId(id);
            long incidentsCount = departementRepository.countIncidentsByDepartementId(id);
            boolean canDelete = (agentsCount == 0 && incidentsCount == 0);
            
            log.info("Résultat - Nom: {}, Agents: {}, Incidents: {}, CanDelete: {}",
                    departement.getNom(), agentsCount, incidentsCount, canDelete);
            
            return Map.of(
                "canDelete", canDelete,
                "nom", departement.getNom(),
                "agents", agentsCount,
                "incidents", incidentsCount
            );
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de suppression: {}", e.getMessage(), e);
            return Map.of("error", "Erreur interne: " + e.getMessage());
        }
    }
    
    // Méthode utilitaire pour extraire les erreurs de validation
    private String getValidationErrors(BindingResult result) {
        if (result.hasErrors()) {
            return result.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Erreur de validation");
        }
        return "";
    }
}