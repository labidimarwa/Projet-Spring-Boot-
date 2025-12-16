package com.smartcity.incident_management.controllers;

import com.smartcity.incident_management.dto.*;
import com.smartcity.incident_management.entities.AdminMunicipalite;
import com.smartcity.incident_management.entities.Municipalite;
import com.smartcity.incident_management.services.admin.AdminMunicipaliteService;
import com.smartcity.incident_management.services.municipalite.MunicipaliteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/superAdmin/admins-municipaux")
@RequiredArgsConstructor
@Slf4j
public class AdminMunicipalController {

    private final AdminMunicipaliteService adminMunicipaliteService;
    private final MunicipaliteService municipaliteService;

    // Page principale
    @GetMapping
    public String listAdminsMunicipaux(Model model) {
        try {
            // Récupérer tous les admins
            List<AdminMunicipaliteResponseDTO> admins = adminMunicipaliteService.getAllAdminsMunicipaux();
            model.addAttribute("admins", admins);
            
            // Récupérer toutes les municipalités
            List<MunicipaliteResponseDTO> allMunicipalites = municipaliteService.getAllMunicipalites();
            model.addAttribute("allMunicipalites", allMunicipalites);
            
            // Récupérer les municipalités sans admin
            List<MunicipaliteResponseDTO> municipalitesSansAdmin = municipaliteService.getMunicipalitesSansAdmin();
            model.addAttribute("municipalitesSansAdmin", municipalitesSansAdmin);
            
            // Récupérer les municipalités avec admin
            List<MunicipaliteResponseDTO> municipalitesAvecAdmin = municipaliteService.getMunicipalitesAvecAdmin();
            model.addAttribute("municipalitesAvecAdmin", municipalitesAvecAdmin);
            
            // Récupérer les statistiques
            Map<String, Object> dashboardStats = adminMunicipaliteService.getDashboardStats();
            model.addAttribute("dashboardStats", dashboardStats);
            
            // DTO pour le formulaire de création
            model.addAttribute("adminDTO", new AdminMunicipaliteDTO());
            
            log.info("Chargement de la liste des administrateurs municipaux - {} admins trouvés", admins.size());
            return "superadmin/admins-municipaux/list";
            
        } catch (Exception e) {
            log.error("Erreur lors du chargement des administrateurs municipaux", e);
            model.addAttribute("errorMessage", "Erreur lors du chargement des administrateurs municipaux");
            return "superadmin/admins-municipaux/list";
        }
    }

    // Créer un admin municipal
    @PostMapping("/create")
    public String createAdminMunicipal(
            @ModelAttribute @Valid AdminMunicipaliteDTO adminDTO,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            log.warn("Erreurs de validation lors de la création d'un admin municipal");
            
            // Recharger les données nécessaires
            reloadModelData(model);
            
            // Ajouter les erreurs au modèle
            model.addAttribute("errorMessage", "Veuillez corriger les erreurs dans le formulaire");
            model.addAttribute("adminDTO", adminDTO);
            
            return "superadmin/admins-municipaux";
        }
        
        try {
            AdminMunicipaliteResponseDTO createdAdmin = adminMunicipaliteService.createAdminMunicipal(adminDTO);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Administrateur municipal créé avec succès : " + createdAdmin.getPrenom() + " " + createdAdmin.getNom());
            
            log.info("Administrateur municipal créé avec succès : {} {}", 
                    createdAdmin.getPrenom(), createdAdmin.getNom());
            
        } catch (Exception e) {
            log.error("Erreur lors de la création de l'administrateur municipal", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la création : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/admins-municipaux";
    }

  

 // Modifier un admin municipal
    @PostMapping("/update/{id}")
    public String updateAdminMunicipal(
            @PathVariable String id,
            @ModelAttribute @Valid AdminMunicipaliteUpdateDTO adminDTO,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            log.warn("Erreurs de validation lors de la mise à jour de l'admin municipal ID: {}", id);
            redirectAttributes.addFlashAttribute("errorMessage", "Veuillez corriger les erreurs dans le formulaire");
            return "redirect:/superAdmin/admins-municipaux";
        }
        
        try {
            AdminMunicipaliteResponseDTO updatedAdmin = adminMunicipaliteService.updateAdminMunicipal(id, adminDTO);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Administrateur municipal mis à jour avec succès : " + updatedAdmin.getPrenom() + " " + updatedAdmin.getNom());
            
            log.info("Administrateur municipal mis à jour avec succès ID: {}", id);
            
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de l'administrateur municipal ID: {}", id, e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la mise à jour : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/admins-municipaux";
    }
    
    

    // Supprimer un admin municipal
    @PostMapping("/delete/{id}")
    public String deleteAdminMunicipal(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Vérifier d'abord si l'admin peut être supprimé
            boolean canDelete = adminMunicipaliteService.canDeleteAdministrateur(id);
            
            if (!canDelete) {
                AdminMunicipaliteResponseDTO admin = adminMunicipaliteService.getAdminMunicipalById(id);
                redirectAttributes.addFlashAttribute("warningMessage", 
                    "Impossible de supprimer l'administrateur " + admin.getPrenom() + " " + admin.getNom() + 
                    " car il est associé à des données importantes.");
                return "redirect:/superAdmin/admins-municipaux";
            }
            
            AdminMunicipaliteResponseDTO admin = adminMunicipaliteService.getAdminMunicipalById(id);
            adminMunicipaliteService.deleteAdminMunicipal(id);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Administrateur municipal supprimé avec succès : " + admin.getPrenom() + " " + admin.getNom());
            
            log.info("Administrateur municipal supprimé avec succès ID: {}", id);
            
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'administrateur municipal ID: {}", id, e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la suppression : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/admins-municipaux";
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
                // Vérification pour la modification
                available = !adminMunicipaliteService.existsByEmailAndIdNot(email, id);
            } else {
                // Vérification pour la création
                available = !adminMunicipaliteService.existsByEmail(email);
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
                // Vérification pour la modification
                available = !adminMunicipaliteService.existsByMatriculeAndIdNot(matricule, id);
            } else {
                // Vérification pour la création
                available = !adminMunicipaliteService.existsByMatricule(matricule);
            }
            
            response.put("available", available);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification du matricule", e);
            response.put("available", false);
            return ResponseEntity.ok(response);
        }
    }

    // Vérifier si on peut supprimer un admin
    @GetMapping("/can-delete/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> canDeleteAdmin(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean canDelete = adminMunicipaliteService.canDeleteAdministrateur(id);
            response.put("canDelete", canDelete);
            
            if (!canDelete) {
                // Ajouter des informations supplémentaires
                AdminMunicipaliteResponseDTO admin = adminMunicipaliteService.getAdminMunicipalById(id);
                response.put("nom", admin.getPrenom() + " " + admin.getNom());
                response.put("email", admin.getEmail());
                
                // Ici vous pouvez ajouter d'autres vérifications spécifiques
                response.put("hasIncidents", false); // À implémenter selon vos besoins
                response.put("hasReports", false); // À implémenter selon vos besoins
                response.put("isOnlyAdmin", true); // À implémenter selon vos besoins
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de suppression pour l'admin ID: {}", id, e);
            response.put("error", "Erreur lors de la vérification");
            return ResponseEntity.ok(response);
        }
    }

    // Méthode privée pour recharger les données du modèle
    private void reloadModelData(Model model) {
        try {
            List<AdminMunicipaliteResponseDTO> admins = adminMunicipaliteService.getAllAdminsMunicipaux();
            model.addAttribute("admins", admins);
            
            List<MunicipaliteResponseDTO> allMunicipalites = municipaliteService.getAllMunicipalites();
            model.addAttribute("allMunicipalites", allMunicipalites);
            
            List<MunicipaliteResponseDTO> municipalitesSansAdmin = municipaliteService.getMunicipalitesSansAdmin();
            model.addAttribute("municipalitesSansAdmin", municipalitesSansAdmin);
            
            List<MunicipaliteResponseDTO> municipalitesAvecAdmin = municipaliteService.getMunicipalitesAvecAdmin();
            model.addAttribute("municipalitesAvecAdmin", municipalitesAvecAdmin);
            
            Map<String, Object> dashboardStats = adminMunicipaliteService.getDashboardStats();
            model.addAttribute("dashboardStats", dashboardStats);
            
        } catch (Exception e) {
            log.error("Erreur lors du rechargement des données", e);
        }
    }
}