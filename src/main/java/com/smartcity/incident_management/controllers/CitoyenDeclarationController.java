// CitoyenDeclarationController.java
package com.smartcity.incident_management.controllers;

import com.smartcity.incident_management.dto.DeclarationIncidentDTO;
import com.smartcity.incident_management.dto.DeclarationIncidentResponseDTO;
import com.smartcity.incident_management.dto.GeocodeResponseDTO;
import com.smartcity.incident_management.entities.Citoyen;
import com.smartcity.incident_management.entities.Departement;
import com.smartcity.incident_management.repository.DepartementRepository;
import com.smartcity.incident_management.services.citoyen.CitoyenService;
import com.smartcity.incident_management.services.incident.DeclarationIncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;

@Slf4j
@Controller
@RequestMapping("/citoyen/declarations")
@RequiredArgsConstructor
public class CitoyenDeclarationController {
    
    private final DeclarationIncidentService declarationService;
    private final DepartementRepository departementRepository;
    private final CitoyenService citoyenService; // Ajoutez ce service
    
    
    
    // Méthode utilitaire pour récupérer le citoyen connecté
    private Citoyen getCurrentCitoyen() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal() instanceof String) {
            // Vérifie si c'est l'utilisateur anonyme
            if (auth != null && "anonymousUser".equals(auth.getPrincipal())) {
                throw new IllegalStateException("Utilisateur non authentifié");
            }
            throw new IllegalStateException("Utilisateur non authentifié");
        }
        
        String username = auth.getName();
        return citoyenService.findByEmail(username)
            .orElseThrow(() -> new IllegalStateException("Citoyen non trouvé avec l'email: " + username));
    }
    
    // Page des signalements
    @GetMapping
    public String mesSignalements(Model model) {
        try {
            // Récupérer le citoyen connecté
            Citoyen citoyen = getCurrentCitoyen();
            
            List<DeclarationIncidentResponseDTO> declarations = 
                declarationService.getDeclarationsByCitoyen(citoyen.getId());
            
            model.addAttribute("declarations", declarations);
            model.addAttribute("totalDeclarations", declarations.size());
            model.addAttribute("declarationDTO", new DeclarationIncidentDTO());

            
            
            
            
            model.addAttribute("declarationDTO", new DeclarationIncidentDTO());
            
            // Charger la liste des départements
            List<Departement> departements = departementRepository.findAll();
      
            log.info("Nombre de départements récupérés: {}", departements.size());
            
            // 3. Log détaillé de chaque département
            if (departements.isEmpty()) {
                log.warn("AUCUN DÉPARTEMENT TROUVÉ DANS LA BASE DE DONNÉES!");
            } else {
                log.info("Liste des départements:");
                for (Departement dept : departements) {
                    log.info("  - ID: {}, Nom: '{}'", dept.getId(), dept.getNom());
                }
            }
            
            
            
            model.addAttribute("departements", departements);
            
            
            
            // Statistiques
            long total = declarationService.countDeclarationsByCitoyen(citoyen.getId());
            long enCours = declarations.stream()
                .filter(d -> d.getStatut().toString().equals("SIGNALE") || 
                            d.getStatut().toString().equals("PRIS_EN_CHARGE"))
                .count();
            long resolus = declarations.stream()
                .filter(d -> d.getStatut().toString().equals("RESOLU") || 
                            d.getStatut().toString().equals("CLOTURE"))
                .count();
            
            model.addAttribute("stats", Map.of(
                "total", total,
                "enCours", enCours,
                "resolus", resolus
            ));
            
            // Ajouter les informations du citoyen au modèle
            model.addAttribute("citoyenNom", citoyen.getPrenom() + " " + citoyen.getNom());
            model.addAttribute("citoyenEmail", citoyen.getEmail());
            
            return "citoyen/declarations/list";
            
        } catch (IllegalStateException e) {
            log.error("Erreur d'authentification: {}", e.getMessage());
            return "redirect:/login";
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des signalements: {}", e.getMessage(), e);
            model.addAttribute("error", "Une erreur est survenue");
            return "citoyen/declarations/list";
        }
    }
    
    
    
    
    
    // Page de création d'un signalement
    @GetMapping("/nouveau")
    public String nouveauSignalement(Model model) {
        // Ajoutez le DTO au modèle
        model.addAttribute("declarationDTO", new DeclarationIncidentDTO());
        
        // Charger la liste des départements
        List<Departement> departements = departementRepository.findAll();
  
        log.info("Nombre de départements récupérés: {}", departements.size());
        
        // 3. Log détaillé de chaque département
        if (departements.isEmpty()) {
            log.warn("AUCUN DÉPARTEMENT TROUVÉ DANS LA BASE DE DONNÉES!");
        } else {
            log.info("Liste des départements:");
            for (Departement dept : departements) {
                log.info("  - ID: {}, Nom: '{}'", dept.getId(), dept.getNom());
            }
        }
        
        
        
        model.addAttribute("departements", departements);
        
        return "citoyen/declarations/nouveau";
    }
    
    // Création d'un signalement
    @PostMapping("/nouveau")
    public String creerSignalement(
            @Valid @ModelAttribute DeclarationIncidentDTO declarationDTO,
            BindingResult result,
            @RequestParam(value = "photos", required = false) List<MultipartFile> photos,
            RedirectAttributes redirectAttributes,
            Model model) {
        
    	
    	   // Récupérer le citoyen connecté
        Citoyen citoyen = getCurrentCitoyen();
        // Recharger les départements en cas d'erreur
        List<Departement> departements = departementRepository.findAll();
        model.addAttribute("departements", departements);
        
        if (result.hasErrors()) {
            model.addAttribute("error", "Veuillez corriger les erreurs");
            return "citoyen/declarations/nouveau";
        }
        
        // Vérifier que les coordonnées sont présentes
        if (declarationDTO.getLatitude() == null || declarationDTO.getLongitude() == null) {
            model.addAttribute("error", "Veuillez sélectionner une localisation sur la carte");
            return "citoyen/declarations/nouveau";
        }
        
        try {
            // Ajouter les photos au DTO
            declarationDTO.setPhotos(photos);
            
            // Créer la déclaration
            DeclarationIncidentResponseDTO declaration = 
                declarationService.declarerIncident(citoyen.getId(), declarationDTO);
            
            redirectAttributes.addFlashAttribute("success", 
                "Signalement créé avec succès! Référence: #" + declaration.getIncidentId().substring(0, 8));
            
            // Afficher un message si l'incident a été regroupé
            if (declaration.isEstRegroupe()) {
                redirectAttributes.addFlashAttribute("info", 
                    "Votre signalement a été regroupé avec d'autres signalements similaires. " +
                    "Nombre total de signalements pour cet incident: " + declaration.getNombreDeclarations());
            }
            
            return "redirect:/citoyen/declarations";
            
        } catch (Exception e) {
            log.error("Erreur lors de la création du signalement: {}", e.getMessage(), e);
            model.addAttribute("error", "Erreur lors de la création: " + e.getMessage());
            return "citoyen/declarations/nouveau";
        }
    }
    
    // Détails d'un signalement
    @GetMapping("/{incidentId}")
    public String detailsSignalement(
            @PathVariable String incidentId,
            Model model) {
        Citoyen citoyen = getCurrentCitoyen();

        DeclarationIncidentResponseDTO declaration = 
            declarationService.getDeclarationById(citoyen.getId(), incidentId);
        
        model.addAttribute("declaration", declaration);
        return "citoyen/declarations/details";
    }
    
    // API pour la recherche de localisation
    @GetMapping("/api/search-location")
    @ResponseBody
    public List<GeocodeResponseDTO> searchLocation(@RequestParam String query) {
        return declarationService.searchLocation(query);
    }
    
    // API pour le géocodage inverse
    @GetMapping("/api/reverse-geocode")
    @ResponseBody
    public GeocodeResponseDTO reverseGeocode(@RequestParam Double lat, @RequestParam Double lng) {
        return declarationService.reverseGeocode(lat, lng);
    }
}