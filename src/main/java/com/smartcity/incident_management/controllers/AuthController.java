package com.smartcity.incident_management.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartcity.incident_management.dto.CitoyenInscriptionDTO;
import com.smartcity.incident_management.entities.Utilisateur;
import com.smartcity.incident_management.enums.TypeUtilisateur;
import com.smartcity.incident_management.services.UtilisateurService;
import com.smartcity.incident_management.services.citoyen.CitoyenService;
import com.smartcity.incident_management.services.municipalite.MunicipaliteService;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;


@Controller
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private UtilisateurService utilisateurService;
    
    private final CitoyenService citoyenService;
    private final MunicipaliteService municipaliteService;


    @GetMapping("/login")
    public String login(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "success", required = false) String success,
            Model model) {
        
        if (error != null) {
            model.addAttribute("error", "Email ou mot de passe incorrect");
        }
        
        if (logout != null) {
            model.addAttribute("message", "Vous avez été déconnecté avec succès");
        }
        
        if (success != null) {
            model.addAttribute("success", "Compte créé avec succès! Vous pouvez maintenant vous connecter.");
        }
        
        return "auth/login";
    }
    
    @GetMapping("/inscription")
    public String showInscriptionForm(Model model) {
        model.addAttribute("citoyenDTO", new CitoyenInscriptionDTO());
        model.addAttribute("municipalites", municipaliteService.getAllMunicipalites());
        return "auth/inscription";
    }
  
    
    
    
    @PostMapping("/inscription")
    public String processInscription(
            @Valid @ModelAttribute("citoyenDTO") CitoyenInscriptionDTO dto,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("municipalites", municipaliteService.getAllMunicipalites());
            return "auth/inscription";
        }

        citoyenService.inscrireCitoyen(dto);
        return "redirect:/login?registered=true";
    }
    
    
    
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
    
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
    
}