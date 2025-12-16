package com.smartcity.incident_management.services.admin;

import com.smartcity.incident_management.dto.*;
import com.smartcity.incident_management.entities.*;
import com.smartcity.incident_management.exceptions.ResourceNotFoundException;
import com.smartcity.incident_management.exceptions.ValidationException;
import com.smartcity.incident_management.repository.AdminMunicipaliteRepository;
import com.smartcity.incident_management.repository.MunicipaliteRepository;
import com.smartcity.incident_management.repository.UtilisateurRepository;
import com.smartcity.incident_management.services.EmailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdminMunicipaliteServiceImpl implements AdminMunicipaliteService {
	  private final AdminMunicipaliteRepository adminMunicipaliteRepository;
	    private final MunicipaliteRepository municipaliteRepository;
	    private final UtilisateurRepository utilisateurRepository;
	    private final PasswordEncoder passwordEncoder;
	    private final EmailService emailService; // Ajout du service email
	    
	    @Override
	    public AdminMunicipaliteResponseDTO createAdminMunicipal(AdminMunicipaliteDTO adminDTO) {
	        log.info("Création d'un nouvel administrateur municipal : {} {}", 
	                adminDTO.getPrenom(), adminDTO.getNom());
	        
	        validateAdminDTO(adminDTO);
	        
	        // Vérifier l'unicité
	        if (existsByEmail(adminDTO.getEmail())) {
	            throw new ValidationException("Un utilisateur avec cet email existe déjà");
	        }
	        
	        if (adminDTO.getMatricule() != null && existsByMatricule(adminDTO.getMatricule())) {
	            throw new ValidationException("Un utilisateur avec ce matricule existe déjà");
	        }
	        
	        // Vérifier les municipalités
	        Municipalite municipaliteAdmin = municipaliteRepository.findById(adminDTO.getMunicipaliteId())
	                .orElseThrow(() -> new ResourceNotFoundException(
	                    "Municipalité non trouvée avec l'ID : " + adminDTO.getMunicipaliteId()));
	        
	        // Vérifier que la municipalité n'a pas déjà un admin
	        if (municipaliteAdmin.getAdminMunicipalite() != null) {
	            AdminMunicipalite existingAdmin = municipaliteAdmin.getAdminMunicipalite();
	            throw new ValidationException(
	                "Cette municipalité a déjà un administrateur municipal. " +
	                "Nom: " + existingAdmin.getPrenom() + " " + existingAdmin.getNom() +
	                " (Email: " + existingAdmin.getEmail() + ")");
	        }
	        
	        Municipalite municipaliteResidence = municipaliteRepository.findById(adminDTO.getMunicipaliteResidenceId())
	                .orElseThrow(() -> new ResourceNotFoundException(
	                    "Municipalité de résidence non trouvée avec l'ID : " + adminDTO.getMunicipaliteResidenceId()));
	        
	        // Créer l'admin
	        AdminMunicipalite admin = new AdminMunicipalite();
	        admin.setNom(adminDTO.getNom().trim());
	        admin.setPrenom(adminDTO.getPrenom().trim());
	        admin.setEmail(adminDTO.getEmail().toLowerCase().trim());
	        
	        String motDePasseTemporaire = adminDTO.getMotDePasse();
	        admin.setMotDePasse(passwordEncoder.encode(motDePasseTemporaire));
	        
	        admin.setTelephone(adminDTO.getTelephone());
	        admin.setMatricule(adminDTO.getMatricule());
	        admin.setMunicipaliteResidence(municipaliteResidence);
	        
	        // CORRECTION : Associer la municipalité à l'admin (pas l'inverse)
	        admin.setMunicipaliteAdmin(municipaliteAdmin);
	        
	        // Sauvegarder d'abord l'admin pour qu'il ait un ID
	        AdminMunicipalite savedAdmin = adminMunicipaliteRepository.save(admin);
	        
	        // Ensuite associer l'admin à la municipalité
	        municipaliteAdmin.setAdminMunicipalite(savedAdmin);
	        municipaliteRepository.save(municipaliteAdmin);
	        
	        // Envoyer l'email de bienvenue
	        try {
	            emailService.sendAdminWelcomeEmail(
	                savedAdmin.getEmail(),
	                savedAdmin.getPrenom() + " " + savedAdmin.getNom(),
	                motDePasseTemporaire,
	                municipaliteAdmin.getNom(),
	                "superadmin@villesmart.tn" // À configurer dans vos properties
	            );
	            log.info("Email de bienvenue envoyé au nouvel admin : {}", savedAdmin.getEmail());
	        } catch (Exception e) {
	            log.error("Erreur lors de l'envoi de l'email de bienvenue : {}", e.getMessage());
	            // Ne pas bloquer la création si l'email échoue
	        }
	        
	        log.info("Administrateur municipal créé avec succès : {} - ID: {}", 
	                savedAdmin.getEmail(), savedAdmin.getId());
	        
	        return convertToResponseDTO(savedAdmin);
	    }

	    @Override
	    public AdminMunicipaliteResponseDTO updateAdminMunicipal(String id, AdminMunicipaliteUpdateDTO adminDTO) {
	        log.info("Mise à jour de l'administrateur municipal ID : {}", id);
	        
	        AdminMunicipalite admin = adminMunicipaliteRepository.findById(id)
	                .orElseThrow(() -> new ResourceNotFoundException(
	                    "Administrateur municipal non trouvé avec l'ID : " + id));
	        
	        validateUpdateAdminDTO(adminDTO);
	        
	        // Vérifier l'unicité de l'email (si modifié)
	        if (!adminDTO.getEmail().equals(admin.getEmail()) 
	                && existsByEmailAndIdNot(adminDTO.getEmail(), id)) {
	            throw new ValidationException("Un autre utilisateur avec cet email existe déjà");
	        }
	        
	        // Vérifier l'unicité du matricule (si modifié)
	        if (adminDTO.getMatricule() != null && 
	            !adminDTO.getMatricule().equals(admin.getMatricule()) 
	            && existsByMatriculeAndIdNot(adminDTO.getMatricule(), id)) {
	            throw new ValidationException("Un autre utilisateur avec ce matricule existe déjà");
	        }
	        
	        // Vérifier la municipalité d'affectation
	        Municipalite nouvelleMunicipalite = municipaliteRepository.findById(adminDTO.getMunicipaliteId())
	                .orElseThrow(() -> new ResourceNotFoundException(
	                    "Municipalité d'affectation non trouvée avec l'ID : " + adminDTO.getMunicipaliteId()));
	        
	        // Vérifier la municipalité de résidence
	        Municipalite municipaliteResidence = municipaliteRepository.findById(adminDTO.getMunicipaliteResidenceId())
	                .orElseThrow(() -> new ResourceNotFoundException(
	                    "Municipalité de résidence non trouvée avec l'ID : " + adminDTO.getMunicipaliteResidenceId()));
	        
	        // Sauvegarder l'ancienne municipalité pour l'email de notification
	        Municipalite ancienneMunicipalite = admin.getMunicipaliteAdmin();
	        boolean municipaliteChange = false;
	        
	        // Si changement de municipalité d'affectation
	        if (ancienneMunicipalite != null && !ancienneMunicipalite.getId().equals(nouvelleMunicipalite.getId())) {
	            municipaliteChange = true;
	            
	            // Vérifier si la nouvelle municipalité a déjà un admin
	            if (nouvelleMunicipalite.getAdminMunicipalite() != null) {
	                throw new ValidationException(
	                    "Cette municipalité a déjà un administrateur : " +
	                    nouvelleMunicipalite.getAdminMunicipalite().getNomComplet());
	            }
	            
	            // Dissocier l'admin de l'ancienne municipalité
	            ancienneMunicipalite.setAdminMunicipalite(null);
	            admin.setMunicipaliteAdmin(null);
	            municipaliteRepository.save(ancienneMunicipalite);
	            
	            // Associer l'admin à la nouvelle municipalité
	            nouvelleMunicipalite.setAdminMunicipalite(admin);
	            admin.setMunicipaliteAdmin(nouvelleMunicipalite);
	            
	            // Sauvegarder
	            municipaliteRepository.save(nouvelleMunicipalite);
	            
	            log.info("Admin {} réaffecté de {} à {}", 
	                    admin.getNomComplet(), 
	                    ancienneMunicipalite.getNom(), 
	                    nouvelleMunicipalite.getNom());
	        } else if (ancienneMunicipalite == null) {
	            // Cas où l'admin n'avait pas encore de municipalité d'affectation
	            nouvelleMunicipalite.setAdminMunicipalite(admin);
	            admin.setMunicipaliteAdmin(nouvelleMunicipalite);
	            municipaliteRepository.save(nouvelleMunicipalite);
	        }
	        
	        // Mettre à jour les informations de base
	        admin.setNom(adminDTO.getNom().trim());
	        admin.setPrenom(adminDTO.getPrenom().trim());
	        admin.setEmail(adminDTO.getEmail().toLowerCase().trim());
	        admin.setTelephone(adminDTO.getTelephone());
	        admin.setMatricule(adminDTO.getMatricule());
	        admin.setMunicipaliteResidence(municipaliteResidence);
	        
	        // Sauvegarder l'admin
	        AdminMunicipalite updatedAdmin = adminMunicipaliteRepository.save(admin);
	        
	        // Envoyer un email de notification si la municipalité a changé
	        if (municipaliteChange && ancienneMunicipalite != null) {
	            try {
	                emailService.sendReassignmentEmail(
	                    updatedAdmin.getEmail(),
	                    updatedAdmin.getPrenom() + " " + updatedAdmin.getNom(),
	                    ancienneMunicipalite.getNom(),
	                    nouvelleMunicipalite.getNom()
	                );
	                log.info("Email de réaffectation envoyé à : {}", updatedAdmin.getEmail());
	            } catch (Exception e) {
	                log.error("Erreur lors de l'envoi de l'email de réaffectation : {}", e.getMessage());
	            }
	        }
	        
	        log.info("Administrateur municipal mis à jour avec succès : {}", id);
	        
	        return convertToResponseDTO(updatedAdmin);
	    }
	    
	 @Override
public void deleteAdminMunicipal(String id) {
    log.info("Suppression de l'administrateur municipal ID : {}", id);
    
    AdminMunicipalite admin = adminMunicipaliteRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Administrateur municipal non trouvé avec l'ID : " + id));
    
    // Vérifier si l'admin est associé à une municipalité
    Municipalite municipalite = admin.getMunicipaliteAdmin();
    if (municipalite != null) {
        // Dissocier l'admin de la municipalité
        municipalite.setAdminMunicipalite(null);
        municipaliteRepository.save(municipalite);
        log.info("Admin dissocié de la municipalité : {}", municipalite.getNom());
    }
    
    // Envoyer un email de notification avant suppression
    try {
        emailService.sendAdminDeletionEmail( // CORRECTION : sendAdminDeletionEmail au lieu de sendAccountDeletionEmail
            admin.getEmail(),
            admin.getPrenom() + " " + admin.getNom(),
            "Suppression administrative par le super administrateur"
        );
        log.info("Email de suppression envoyé à : {}", admin.getEmail());
    } catch (Exception e) {
        log.error("Erreur lors de l'envoi de l'email de suppression : {}", e.getMessage());
    }
    
    // Supprimer
    adminMunicipaliteRepository.delete(admin);
    log.info("Administrateur municipal supprimé avec succès : {}", id);
}
	
	
	
	
	
 
    @Override
    public AdminMunicipaliteResponseDTO getAdminMunicipalById(String id) {
        log.debug("Récupération de l'administrateur municipal ID : {}", id);
        
        AdminMunicipalite admin = adminMunicipaliteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Administrateur municipal non trouvé avec l'ID : " + id));
        
        return convertToResponseDTO(admin);
    }

    @Override
    public AdminMunicipaliteResponseDTO getAdminMunicipalByEmail(String email) {
        log.debug("Récupération de l'administrateur municipal par email : {}", email);
        
        AdminMunicipalite admin = adminMunicipaliteRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Administrateur municipal non trouvé avec l'email : " + email));
        
        return convertToResponseDTO(admin);
    }

    @Override
    public List<AdminMunicipaliteResponseDTO> getAllAdminsMunicipaux() {
        log.debug("Récupération de tous les administrateurs municipaux");
        
        List<AdminMunicipalite> admins = adminMunicipaliteRepository.findAll();
        
        return admins.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminMunicipaliteResponseDTO> getAdminsMunicipauxByMunicipalite(String municipaliteId) {
        log.debug("Récupération des administrateurs municipaux pour la municipalité ID : {}", municipaliteId);
        
        // Vérifier que la municipalité existe
        municipaliteRepository.findById(municipaliteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Municipalité non trouvée avec l'ID : " + municipaliteId));
        
        // Normalement, une municipalité n'a qu'un seul admin, mais on retourne une liste pour l'API
        AdminMunicipalite admin = adminMunicipaliteRepository.findByMunicipaliteAdmin_Id(municipaliteId)
                .orElse(null);
        
        if (admin == null) {
            return List.of();
        }
        
        return List.of(convertToResponseDTO(admin));
    }

    @Override
    public AdminMunicipaliteResponseDTO resetPassword(String id, String newPassword) {
        log.info("Réinitialisation du mot de passe pour l'admin ID : {}", id);
        
        AdminMunicipalite admin = adminMunicipaliteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Administrateur municipal non trouvé avec l'ID : " + id));
        
        if (newPassword == null || newPassword.trim().length() < 8) {
            throw new ValidationException("Le mot de passe doit contenir au moins 8 caractères");
        }
        
        admin.setMotDePasse(passwordEncoder.encode(newPassword.trim()));
        
        AdminMunicipalite updatedAdmin = adminMunicipaliteRepository.save(admin);
        
        log.info("Mot de passe réinitialisé avec succès pour l'admin : {}", id);
        
        return convertToResponseDTO(updatedAdmin);
    }

    @Override
    public AdminMunicipaliteResponseDTO activateAdmin(String id) {
        log.info("Activation de l'administrateur municipal ID : {}", id);
        
        AdminMunicipalite admin = adminMunicipaliteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Administrateur municipal non trouvé avec l'ID : " + id));
        
        // Ici vous pourriez implémenter une logique d'activation
        // Par exemple, mettre un champ "actif" à true
        
        AdminMunicipalite updatedAdmin = adminMunicipaliteRepository.save(admin);
        
        log.info("Administrateur municipal activé : {}", id);
        
        return convertToResponseDTO(updatedAdmin);
    }

    @Override
    public AdminMunicipaliteResponseDTO deactivateAdmin(String id) {
        log.info("Désactivation de l'administrateur municipal ID : {}", id);
        
        AdminMunicipalite admin = adminMunicipaliteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Administrateur municipal non trouvé avec l'ID : " + id));
        
        // Ici vous pourriez implémenter une logique de désactivation
        // Par exemple, mettre un champ "actif" à false
        
        AdminMunicipalite updatedAdmin = adminMunicipaliteRepository.save(admin);
        
        log.info("Administrateur municipal désactivé : {}", id);
        
        return convertToResponseDTO(updatedAdmin);
    }

    @Override
    public long countAdminsMunicipaux() {
        return adminMunicipaliteRepository.count();
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        log.debug("Récupération des statistiques dashboard des admins municipaux");
        
        Map<String, Object> stats = new HashMap<>();
        
        long totalAdmins = countAdminsMunicipaux();
        long totalMunicipalites = municipaliteRepository.count();
        long municipalitesSansAdmin = totalMunicipalites - municipaliteRepository.countMunicipalitesWithAdmin();
        
        stats.put("totalAdmins", totalAdmins);
        stats.put("totalMunicipalites", totalMunicipalites);
        stats.put("municipalitesAvecAdmin", totalMunicipalites - municipalitesSansAdmin);
        stats.put("municipalitesSansAdmin", municipalitesSansAdmin);
        stats.put("pourcentageMunicipalitesAvecAdmin", 
                totalMunicipalites > 0 ? 
                ((double)(totalMunicipalites - municipalitesSansAdmin) / totalMunicipalites * 100) : 0);
        
        return stats;
    }

    @Override
    public boolean existsByEmail(String email) {
        return utilisateurRepository.existsByEmailIgnoreCase(email);
    }

    @Override
    public boolean existsByMatricule(String matricule) {
        return adminMunicipaliteRepository.existsByMatricule(matricule);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, String id) {
        return utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
    }

    @Override
    public boolean existsByMatriculeAndIdNot(String matricule, String id) {
        return adminMunicipaliteRepository.existsByMatriculeAndIdNot(matricule, id);
    }
    
    // ============ MÉTHODES PRIVÉES ============
    
    private void validateAdminDTO(AdminMunicipaliteDTO dto) {
        if (dto == null) {
            throw new ValidationException("Les données de l'administrateur sont nulles");
        }
        
        if (dto.getEmail() == null || !dto.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new ValidationException("Email invalide");
        }
        
        if (dto.getMotDePasse() == null || dto.getMotDePasse().length() < 8) {
            throw new ValidationException("Le mot de passe doit contenir au moins 8 caractères");
        }
        
        if (dto.getTelephone() != null && !dto.getTelephone().matches("^[0-9]{8}$")) {
            throw new ValidationException("Le téléphone doit contenir 8 chiffres");
        }
        
        if (dto.getMunicipaliteId() == null || dto.getMunicipaliteId().trim().isEmpty()) {
            throw new ValidationException("La municipalité est obligatoire");
        }
        
        if (dto.getMunicipaliteResidenceId() == null || dto.getMunicipaliteResidenceId().trim().isEmpty()) {
            throw new ValidationException("La municipalité de résidence est obligatoire");
        }
    }
    
    
    
    private AdminMunicipaliteResponseDTO convertToResponseDTO(AdminMunicipalite admin) {
        AdminMunicipaliteResponseDTO dto = new AdminMunicipaliteResponseDTO();
        dto.setId(admin.getId());
        dto.setNom(admin.getNom());
        dto.setPrenom(admin.getPrenom());
        dto.setEmail(admin.getEmail());
        dto.setTelephone(admin.getTelephone());
        dto.setMatricule(admin.getMatricule());
        dto.setRole("ADMIN_MUNICIPAL");
        
        // Municipalité admin
        if (admin.getMunicipaliteAdmin() != null) {
            MunicipaliteSimpleDTO municipaliteDTO = new MunicipaliteSimpleDTO();
            municipaliteDTO.setId(admin.getMunicipaliteAdmin().getId());
            municipaliteDTO.setNom(admin.getMunicipaliteAdmin().getNom());
            
            if (admin.getMunicipaliteAdmin().getGouvernorat() != null) {
                municipaliteDTO.setGouvernoratNom(admin.getMunicipaliteAdmin().getGouvernorat().getNom());
            }
            
            dto.setMunicipaliteAdmin(municipaliteDTO);
        }
        
        // Municipalité de résidence
        if (admin.getMunicipaliteResidence() != null) {
            MunicipaliteSimpleDTO residenceDTO = new MunicipaliteSimpleDTO();
            residenceDTO.setId(admin.getMunicipaliteResidence().getId());
            residenceDTO.setNom(admin.getMunicipaliteResidence().getNom());
            
            if (admin.getMunicipaliteResidence().getGouvernorat() != null) {
                residenceDTO.setGouvernoratNom(admin.getMunicipaliteResidence().getGouvernorat().getNom());
            }
            
            dto.setMunicipaliteResidence(residenceDTO);
        }
        
        return dto;
    }
    
 // Ajoutez ces méthodes à votre AdminMunicipaliteServiceImpl

    @Override
    public boolean canDeleteAdministrateur(String id) {
        try {
            AdminMunicipalite admin = adminMunicipaliteRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Administrateur municipal non trouvé avec l'ID : " + id));
            
            // Vérifier s'il y a des incidents associés
            boolean hasIncidents = false; // À implémenter avec votre service d'incidents
            
            // Vérifier s'il y a des rapports associés
            boolean hasReports = false; // À implémenter avec votre service de rapports
            
            // Vérifier si c'est le seul admin de la municipalité
            boolean isOnlyAdmin = true; // Par défaut, une municipalité n'a qu'un admin
            
            // Retourner true si aucune dépendance n'empêche la suppression
            return !(hasIncidents || hasReports || isOnlyAdmin);
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de suppression pour l'admin ID: {}", id, e);
            return false;
        }
    }

 
  
    
    
    
    
    
    private void validateUpdateAdminDTO(AdminMunicipaliteUpdateDTO dto) {
        if (dto == null) {
            throw new ValidationException("Les données de mise à jour sont nulles");
        }
        
        if (dto.getTelephone() != null && !dto.getTelephone().matches("^[0-9]{8}$")) {
            throw new ValidationException("Le téléphone doit contenir 8 chiffres");
        }
        
        if (dto.getMunicipaliteId() == null || dto.getMunicipaliteId().trim().isEmpty()) {
            throw new ValidationException("La municipalité d'affectation est obligatoire");
        }
        
        if (dto.getMunicipaliteResidenceId() == null || dto.getMunicipaliteResidenceId().trim().isEmpty()) {
            throw new ValidationException("La municipalité de résidence est obligatoire");
        }
    }
    
    
    
    @Override
    public AdminMunicipalite findByEmail(String email) {
        return adminMunicipaliteRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Administrateur municipal non trouvé avec l'email : " + email));
    }
}