package com.smartcity.incident_management.controllers;

import com.smartcity.incident_management.dto.MunicipaliteDTO;
import com.smartcity.incident_management.dto.MunicipaliteResponseDTO;
import com.smartcity.incident_management.entities.Gouvernorat;
import com.smartcity.incident_management.repository.GouvernoratRepository;
import com.smartcity.incident_management.services.municipalite.MunicipaliteService;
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

@Controller
@RequestMapping("/superAdmin/municipalites")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class MunicipaliteController {
    
    private final MunicipaliteService municipaliteService;
    private final GouvernoratRepository gouvernoratRepository;
    
    @GetMapping
    public String listMunicipalites(Model model) {
        log.info("Affichage de la liste des municipalités");
        
        List<MunicipaliteResponseDTO> municipalites = municipaliteService.getAllMunicipalites();
        List<Gouvernorat> gouvernorats = gouvernoratRepository.findAllOrderByNom();
        
        model.addAttribute("municipalites", municipalites);
        model.addAttribute("gouvernorats", gouvernorats);
        model.addAttribute("municipaliteDTO", new MunicipaliteDTO());
        
        return "superAdmin/municipalites/list";
    }
    
    @PostMapping("/create")
    public String createMunicipalite(
            @ModelAttribute("municipaliteDTO") @Valid MunicipaliteDTO municipaliteDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        
        log.info("Tentative de création d'une municipalité : {}", municipaliteDTO.getNom());
        
        if (result.hasErrors()) {
            log.warn("Erreurs de validation lors de la création : {}", result.getAllErrors());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Veuillez corriger les erreurs dans le formulaire.");
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.municipaliteDTO", result);
            redirectAttributes.addFlashAttribute("municipaliteDTO", municipaliteDTO);
            return "redirect:/superAdmin/municipalites";
        }
        
        try {
            MunicipaliteResponseDTO createdMunicipalite = municipaliteService.createMunicipalite(municipaliteDTO);
            log.info("Municipalité créée avec succès : {}", createdMunicipalite.getId());
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Municipalité '" + createdMunicipalite.getNom() + "' créée avec succès !");
            
        } catch (Exception e) {
            log.error("Erreur lors de la création de la municipalité : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la création : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/municipalites";
    }
    
    @PostMapping("/update")
    public String updateMunicipalite(
            @RequestParam String id,
            @ModelAttribute @Valid MunicipaliteDTO municipaliteDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        
        log.info("Tentative de mise à jour de la municipalité ID : {}", id);
        
        if (result.hasErrors()) {
            log.warn("Erreurs de validation lors de la mise à jour : {}", result.getAllErrors());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Veuillez corriger les erreurs dans le formulaire.");
            return "redirect:/superAdmin/municipalites";
        }
        
        try {
            MunicipaliteResponseDTO updatedMunicipalite = municipaliteService.updateMunicipalite(id, municipaliteDTO);
            log.info("Municipalité mise à jour avec succès : {}", id);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Municipalité '" + updatedMunicipalite.getNom() + "' mise à jour avec succès !");
            
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de la municipalité : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la mise à jour : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/municipalites";
    }
    
    // MODIFIER LA SUPPRESSION POUR UTILISER LA CONFIRMATION
    @PostMapping("/delete/{id}")
    public String deleteMunicipalite(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        
        log.info("Suppression de la municipalité ID : {}", id);
        
        try {
            MunicipaliteResponseDTO municipalite = municipaliteService.getMunicipaliteById(id);
            municipaliteService.deleteMunicipalite(id);
            
            log.info("Municipalité supprimée avec succès : {}", id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Municipalité '" + municipalite.getNom() + "' supprimée avec succès !");
            
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de la municipalité : {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la suppression : " + e.getMessage());
        }
        
        return "redirect:/superAdmin/municipalites";
    }
    
    @GetMapping("/search")
    @ResponseBody
    public List<MunicipaliteResponseDTO> searchMunicipalites(@RequestParam String keyword) {
        log.debug("Recherche AJAX de municipalités avec le mot-clé : {}", keyword);
        return municipaliteService.searchMunicipalites(keyword);
    }
    
    @GetMapping("/by-gouvernorat/{gouvernoratId}")
    @ResponseBody
    public List<MunicipaliteResponseDTO> getMunicipalitesByGouvernorat(@PathVariable String gouvernoratId) {
        log.debug("Récupération AJAX des municipalités du gouvernorat ID : {}", gouvernoratId);
        return municipaliteService.getMunicipalitesByGouvernorat(gouvernoratId);
    }
}