package com.smartcity.incident_management.controllers;

import com.smartcity.incident_management.dto.*;
import com.smartcity.incident_management.entities.AdminMunicipalite;
import com.smartcity.incident_management.entities.Municipalite;
import com.smartcity.incident_management.services.admin.AdminMunicipaliteService;
import com.smartcity.incident_management.services.agent.AgentMunicipalService;
import com.smartcity.incident_management.services.departement.DepartementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin-municipal/agents")
@RequiredArgsConstructor
@Slf4j
public class AgentMunicipalController {

    private final AgentMunicipalService agentService;
    private final DepartementService departementService;
    private final AdminMunicipaliteService adminService;
    
    // Page principale des agents
    @GetMapping
    	public String listAgents(Model model) {
    	    try {
    	        // Récupérer l'username de l'utilisateur connecté
    	    	AdminMunicipalite admin = getCurrentAdmin();
    	  
            String municipaliteId = admin.getMunicipaliteAdmin().getId();
            
            // Récupérer tous les agents de la municipalité
            List<AgentMunicipalResponseDTO> agents = agentService.getAgentsByMunicipalite(municipaliteId);
            model.addAttribute("agents", agents);
            
            // Récupérer tous les départements
            List<DepartementResponseDTO> departements = departementService.getAllDepartements();
            model.addAttribute("departements", departements);
            
            // Récupérer les statistiques
            Map<String, Object> dashboardStats = agentService.getDashboardStats(municipaliteId);
            model.addAttribute("dashboardStats", dashboardStats);
            
            // DTO pour le formulaire de création
            model.addAttribute("agentDTO", new AgentMunicipalDTO());
            
            // Info de la municipalité
            model.addAttribute("municipalite", admin.getMunicipaliteAdmin());
            
            log.info("Chargement des agents pour la municipalité {} - {} agents trouvés", 
                    admin.getMunicipaliteAdmin().getNom(), agents.size());
            return "admin-municipal/agents/list";
            
        } catch (Exception e) {
            log.error("Erreur lors du chargement des agents", e);
            model.addAttribute("errorMessage", "Erreur lors du chargement des agents");
            return "admin-municipal/agents/list";
        }
    }
    
    
    private AdminMunicipalite getCurrentAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        return adminService.findByEmail(username);
    }
    
    // Créer un agent
    @PostMapping("/create")
    public String createAgent(
            @ModelAttribute @Valid AgentMunicipalDTO agentDTO,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            log.warn("Erreurs de validation lors de la création d'un agent");
            
            // Recharger les données nécessaires
            reloadModelData(model);
            
            model.addAttribute("errorMessage", "Veuillez corriger les erreurs dans le formulaire");
            model.addAttribute("agentDTO", agentDTO);
            
            return "admin-municipal/agents/list";
        }
        
        try {
            // Récupérer l'admin connecté
        	AdminMunicipalite admin = getCurrentAdmin();
            
            if (admin == null || admin.getMunicipaliteAdmin() == null) {
                throw new RuntimeException("Admin non authentifié ou municipalité non définie");
            }
            
            String municipaliteId = admin.getMunicipaliteAdmin().getId();
            
            AgentMunicipalResponseDTO createdAgent = agentService.createAgent(agentDTO, municipaliteId);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Agent municipal créé avec succès : " + createdAgent.getPrenom() + " " + createdAgent.getNom());
            
            log.info("Agent municipal créé avec succès : {} {}", 
                    createdAgent.getPrenom(), createdAgent.getNom());
            
        } catch (Exception e) {
            log.error("Erreur lors de la création de l'agent municipal", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la création : " + e.getMessage());
        }
        
        return "redirect:/admin-municipal/agents";
    }
    
    // Modifier un agent
    @PostMapping("/update/{id}")
    public String updateAgent(
            @PathVariable String id,
            @ModelAttribute @Valid AgentMunicipalUpdateDTO agentDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            log.warn("Erreurs de validation lors de la mise à jour de l'agent ID: {}", id);
            redirectAttributes.addFlashAttribute("errorMessage", "Veuillez corriger les erreurs dans le formulaire");
            return "redirect:/admin-municipal/agents";
        }
        
        try {
            AgentMunicipalResponseDTO updatedAgent = agentService.updateAgent(id, agentDTO);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Agent municipal mis à jour avec succès : " + updatedAgent.getPrenom() + " " + updatedAgent.getNom());
            
            log.info("Agent municipal mis à jour avec succès ID: {}", id);
            
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de l'agent municipal ID: {}", id, e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la mise à jour : " + e.getMessage());
        }
        
        return "redirect:/admin-municipal/agents";
    }
    
    // Supprimer un agent
    @PostMapping("/delete/{id}")
    public String deleteAgent(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Vérifier si l'agent peut être supprimé
            boolean canDelete = agentService.canDeleteAgent(id);
            
            if (!canDelete) {
                AgentMunicipalResponseDTO agent = agentService.getAgentById(id);
                redirectAttributes.addFlashAttribute("warningMessage", 
                    "Impossible de supprimer l'agent " + agent.getPrenom() + " " + agent.getNom() + 
                    " car il a des incidents en cours.");
                return "redirect:/admin-municipal/agents";
            }
            
            AgentMunicipalResponseDTO agent = agentService.getAgentById(id);
            agentService.deleteAgent(id);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Agent municipal supprimé avec succès : " + agent.getPrenom() + " " + agent.getNom());
            
            log.info("Agent municipal supprimé avec succès ID: {}", id);
            
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'agent municipal ID: {}", id, e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la suppression : " + e.getMessage());
        }
        
        return "redirect:/admin-municipal/agents";
    }
    
    // Vérifier la disponibilité d'un email
    @GetMapping("/check-email")
    @ResponseBody
    public ResponseEntity<Map<String, Boolean>> checkEmailAvailability(
            @RequestParam String email,
            @RequestParam(required = false) String id) {
        
        Map<String, Boolean> response = new HashMap<>();
        
        try {
            boolean available;
            if (id != null && !id.trim().isEmpty()) {
                available = !agentService.existsByEmailAndIdNot(email, id);
            } else {
                available = !agentService.existsByEmail(email);
            }
            
            response.put("available", available);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de l'email", e);
            response.put("available", false);
            return ResponseEntity.ok(response);
        }
    }
    
    // Vérifier la disponibilité d'un matricule
    @GetMapping("/check-matricule")
    @ResponseBody
    public ResponseEntity<Map<String, Boolean>> checkMatriculeAvailability(
            @RequestParam String matricule,
            @RequestParam(required = false) String id) {
        
        Map<String, Boolean> response = new HashMap<>();
        
        try {
            // Si le matricule est vide, il est toujours "disponible"
            if (matricule == null || matricule.trim().isEmpty()) {
                response.put("available", true);
                return ResponseEntity.ok(response);
            }
            
            boolean available;
            if (id != null && !id.trim().isEmpty()) {
                available = !agentService.existsByMatriculeAndIdNot(matricule, id);
            } else {
                available = !agentService.existsByMatricule(matricule);
            }
            
            response.put("available", available);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification du matricule", e);
            response.put("available", false);
            return ResponseEntity.ok(response);
        }
    }
    
    // Vérifier si on peut supprimer un agent
    @GetMapping("/can-delete/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> canDeleteAgent(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean canDelete = agentService.canDeleteAgent(id);
            response.put("canDelete", canDelete);
            
            if (!canDelete) {
                AgentMunicipalResponseDTO agent = agentService.getAgentById(id);
                response.put("nom", agent.getPrenom() + " " + agent.getNom());
                response.put("email", agent.getEmail());
                response.put("incidentsEnCours", agent.getIncidentsAssignesCount());
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de suppression pour l'agent ID: {}", id, e);
            response.put("error", "Erreur lors de la vérification");
            return ResponseEntity.ok(response);
        }
    }
    
    // Réinitialiser le mot de passe d'un agent
    @PostMapping("/reset-password/{id}")
    public String resetPassword(
            @PathVariable String id,
            @RequestParam String newPassword,
            RedirectAttributes redirectAttributes) {
        
        try {
            AgentMunicipalResponseDTO agent = agentService.resetPassword(id, newPassword);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Mot de passe réinitialisé pour l'agent : " + agent.getPrenom() + " " + agent.getNom());
            
            log.info("Mot de passe réinitialisé pour l'agent ID: {}", id);
            
        } catch (Exception e) {
            log.error("Erreur lors de la réinitialisation du mot de passe pour l'agent ID: {}", id, e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la réinitialisation : " + e.getMessage());
        }
        
        return "redirect:/admin-municipal/agents";
    }
    
    // Méthode privée pour recharger les données du modèle
    private void reloadModelData(Model model) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            AdminMunicipalite admin = (AdminMunicipalite) auth.getPrincipal();
            
            if (admin != null && admin.getMunicipaliteAdmin() != null) {
                String municipaliteId = admin.getMunicipaliteAdmin().getId();
                
                List<AgentMunicipalResponseDTO> agents = agentService.getAgentsByMunicipalite(municipaliteId);
                model.addAttribute("agents", agents);
                
                List<DepartementResponseDTO> departements = departementService.getAllDepartements();
                model.addAttribute("departements", departements);
                
                Map<String, Object> dashboardStats = agentService.getDashboardStats(municipaliteId);
                model.addAttribute("dashboardStats", dashboardStats);
                
                model.addAttribute("municipalite", admin.getMunicipaliteAdmin());
            }
            
        } catch (Exception e) {
            log.error("Erreur lors du rechargement des données", e);
        }
    }
}