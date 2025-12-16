package com.smartcity.incident_management.services;



import com.smartcity.incident_management.entities.AdminMunicipalite;
import com.smartcity.incident_management.entities.AgentMunicipalite;
import com.smartcity.incident_management.entities.Citoyen;
import com.smartcity.incident_management.entities.SuperAdmin;
import com.smartcity.incident_management.entities.Utilisateur;
import com.smartcity.incident_management.enums.TypeUtilisateur;
import com.smartcity.incident_management.repository.UtilisateurRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import java.util.Random;


@Service
@Transactional
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Créer un utilisateur
    public Utilisateur creerUtilisateur(Utilisateur utilisateur) {

        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }

        utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));


        return utilisateurRepository.save(utilisateur);
    }


    // Créer un administrateur
   /* public Utilisateur creerAdministrateur(String nom, String prenom, String email, String motDePasse, String telephone) {
    	AdminMunicipalite admin = new AdminMunicipalite(nom, prenom, email, motDePasse);
        admin.setTelephone(telephone);
        return creerUtilisateur(admin);
    }*/

    public Utilisateur creerSuperAdministrateur(String nom, String prenom, String email, String motDePasse, String telephone, String matricule) {
    	SuperAdmin admin = new SuperAdmin(nom, prenom, email, motDePasse, matricule);
        admin.setTelephone(telephone);
        return creerUtilisateur(admin);
    }


    // Mettre à jour
    public Utilisateur mettreAJourUtilisateur(String id, Utilisateur details) {

        Utilisateur u = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        u.setNom(details.getNom());
        u.setPrenom(details.getPrenom());
        u.setTelephone(details.getTelephone());

        if (details.getMotDePasse() != null && !details.getMotDePasse().isEmpty()) {
            u.setMotDePasse(passwordEncoder.encode(details.getMotDePasse()));
        }

        return utilisateurRepository.save(u);
    }

    // Récupération
    public Optional<Utilisateur> trouverParId(String id) { return utilisateurRepository.findById(id); }

    public Optional<Utilisateur> trouverParEmail(String email) { return utilisateurRepository.findByEmail(email); }

    public boolean emailExiste(String email) { return utilisateurRepository.existsByEmail(email); }

    public List<Utilisateur> trouverTous() { return utilisateurRepository.findAll(); }



    public List<Utilisateur> rechercherParNom(String r) {
        return utilisateurRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(r, r);
    }





    // Login
    public boolean verifierIdentifiants(String email, String motDePasse) {
        Optional<Utilisateur> opt = utilisateurRepository.findByEmail(email);

        if (opt.isPresent()) {
            Utilisateur u = opt.get();
            return passwordEncoder.matches(motDePasse, u.getMotDePasse());
        }
        return false;
    }
    
    
    
    

    public void supprimerUtilisateur(String id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new RuntimeException("Utilisateur non trouvé");
        }
        utilisateurRepository.deleteById(id);
    }



    // Méthode utilitaire pour créer un admin rapidement
   public void initialiserAdminParDefaut() {
      /*  String emailAdmin = "admin@ville-intelligente.com";
        if (!emailExiste(emailAdmin)) {
            creerAdministrateur(
                "Administrateur", 
                "System", 
                emailAdmin, 
                "admin123", 
                "99999999"
            );
            System.out.println("🔄 Compte administrateur initialisé");
        }
        */
        
        
        String emailSuperAdmin = "superAdmin@ville-intelligente.com";
        if (!emailExiste(emailSuperAdmin)) {
            creerSuperAdministrateur(
                "Administrateur", 
                "System", 
                emailSuperAdmin, 
                "admin123", 
                "99999999", 
                "5555555555"
            );
            System.out.println("🔄 Compte Super administrateur initialisé");
        }
        
    }
    
    


    // Ajoutez ces méthodes dans la classe UtilisateurService
    public String generateVerificationCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    public void updatePassword(String email, String newPassword) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        utilisateur.setMotDePasse(passwordEncoder.encode(newPassword));
        utilisateurRepository.save(utilisateur);
    }
}