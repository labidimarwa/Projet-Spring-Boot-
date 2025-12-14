package com.smartcity.incident_management.controllers;

import com.smartcity.incident_management.dto.DepartementDTO;
import com.smartcity.incident_management.dto.DepartementResponseDTO;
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
import java.util.stream.Collectors;

@Controller
@RequestMapping("/superAdmin/departements")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class DepartementController {

    private final DepartementService departementService;

    @GetMapping
    public String listDepartements(Model model) {
        log.info("Affichage de la liste des départements");
        
        List<DepartementResponseDTO> departements = departementService.getAllDepartements();
        
        model.addAttribute("departements", departements);
        model.addAttribute("departementDTO", new DepartementDTO());
        
        return "superAdmin/departements/list";
    }
    
    @PostMapping("/create")
    public String createDepartement(
            @ModelAttribute("departementDTO") @Valid DepartementDTO departementDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        
        log.info("Tentative de création d'un département : {}", departementDTO.getNom());
        
        if (result.hasErrors()) {
            log.warn("Erreurs de validation lors de la création : {}", result.getAllErrors());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Veuillez corriger les erreurs dans le formulaire.");
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.departementDTO", result);
            redirectAttributes.addFlashAttribute("departementDTO", departementDTO);
            return "redirect:/superAdmin/departements";
        }
        
        try {
            DepartementResponseDTO createdDepartement = departementService.createDepartement(departementDTO);
            log.info("Département créé avec succès : {}", createdDepartement.getId());
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Département '" + createdDepartement.getNom() + "' créé avec succès !");
            
        } catch (Exception e) {
            log.error("Erreur lors de la création du département : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la création : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/departements";
    }
    
    @GetMapping("/{id}")
    public String getDepartementDetails(@PathVariable String id, Model model) {
        log.info("Affichage des détails du département ID : {}", id);
        
        try {
            DepartementResponseDTO departement = departementService.getDepartementById(id);
            model.addAttribute("departement", departement);
            return "superAdmin/departements/details";
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du département : {}", e.getMessage(), e);
            return "redirect:/superAdmin/departements";
        }
    }
    
    @PostMapping("/update/{id}")
    public String updateDepartement(
            @PathVariable String id,
            @ModelAttribute @Valid DepartementDTO departementDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        
        log.info("Tentative de mise à jour du département ID : {}", id);
        
        if (result.hasErrors()) {
            log.warn("Erreurs de validation lors de la mise à jour : {}", result.getAllErrors());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Veuillez corriger les erreurs dans le formulaire.");
            return "redirect:/superAdmin/departements";
        }
        
        try {
            DepartementResponseDTO updatedDepartement = departementService.updateDepartement(id, departementDTO);
            log.info("Département mis à jour avec succès : {}", id);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Département '" + updatedDepartement.getNom() + "' mis à jour avec succès !");
            
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du département : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la mise à jour : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/departements";
    }
    
    @PostMapping("/delete/{id}")
    public String deleteDepartement(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        
        log.info("Suppression du département ID : {}", id);
        
        try {
            DepartementResponseDTO departement = departementService.getDepartementById(id);
            departementService.deleteDepartement(id);
            
            log.info("Département supprimé avec succès : {}", id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Département '" + departement.getNom() + "' supprimé avec succès !");
            
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du département : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la suppression : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/departements";
    }
    
    @GetMapping("/search")
    @ResponseBody
    public List<DepartementResponseDTO> searchDepartements(@RequestParam String keyword) {
        log.debug("Recherche AJAX de départements avec le mot-clé : {}", keyword);
        return departementService.getAllDepartements().stream()
                .filter(d -> d.getNom().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }
}