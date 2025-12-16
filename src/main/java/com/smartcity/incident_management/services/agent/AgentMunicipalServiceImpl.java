package com.smartcity.incident_management.services.agent;

import com.smartcity.incident_management.dto.*;
import com.smartcity.incident_management.entities.*;
import com.smartcity.incident_management.enums.StatutIncident;
import com.smartcity.incident_management.exceptions.ResourceNotFoundException;
import com.smartcity.incident_management.exceptions.ValidationException;
import com.smartcity.incident_management.repository.AgentMunicipaliteRepository;
import com.smartcity.incident_management.repository.DepartementRepository;
import com.smartcity.incident_management.repository.MunicipaliteRepository;
import com.smartcity.incident_management.repository.UtilisateurRepository;
import com.smartcity.incident_management.services.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AgentMunicipalServiceImpl implements AgentMunicipalService {

    private final AgentMunicipaliteRepository agentRepository;
    private final DepartementRepository departementRepository;
    private final MunicipaliteRepository municipaliteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    
    @Override
    public AgentMunicipalResponseDTO createAgent(AgentMunicipalDTO agentDTO, String municipaliteId) {
        log.info("Création d'un nouvel agent municipal pour la municipalité : {}", municipaliteId);
        
        validateAgentDTO(agentDTO);
        
        // Vérifier l'unicité de l'email
        if (existsByEmail(agentDTO.getEmail())) {
            throw new ValidationException("Un utilisateur avec cet email existe déjà");
        }
        
        // Vérifier l'unicité du matricule (si fourni)
        if (agentDTO.getMatricule() != null && !agentDTO.getMatricule().trim().isEmpty() 
                && existsByMatricule(agentDTO.getMatricule())) {
            throw new ValidationException("Un agent avec ce matricule existe déjà");
        }
        
        // Récupérer la municipalité
        Municipalite municipalite = municipaliteRepository.findById(municipaliteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Municipalité non trouvée avec l'ID : " + municipaliteId));
        
        // Récupérer le département
        Departement departement = departementRepository.findById(agentDTO.getDepartementId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Département non trouvé avec l'ID : " + agentDTO.getDepartementId()));
        
        // Créer l'agent
        AgentMunicipalite agent = new AgentMunicipalite();
        agent.setNom(agentDTO.getNom().trim());
        agent.setPrenom(agentDTO.getPrenom().trim());
        agent.setEmail(agentDTO.getEmail().toLowerCase().trim());
        
        // Sauvegarder le mot de passe pour l'email
        String motDePasseTemporaire = agentDTO.getMotDePasse();
        agent.setMotDePasse(passwordEncoder.encode(motDePasseTemporaire));
        
        agent.setMatricule(agentDTO.getMatricule() != null ? agentDTO.getMatricule().trim() : null);
        agent.setTelephone(agentDTO.getTelephone());
        agent.setDepartement(departement);
        agent.setMunicipalite(municipalite);
        
        // Sauvegarder
        AgentMunicipalite savedAgent = agentRepository.save(agent);
        
        // Envoyer l'email de bienvenue
        try {
            emailService.sendAgentWelcomeEmail(
                savedAgent.getEmail(),
                savedAgent.getPrenom() + " " + savedAgent.getNom(),
                motDePasseTemporaire,
                departement.getNom(),
                municipalite.getNom(),
                "admin@" + municipalite.getNom().toLowerCase() + ".tn"
            );
            log.info("Email de bienvenue envoyé au nouvel agent : {}", savedAgent.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de bienvenue : {}", e.getMessage());
        }
        
        log.info("Agent municipal créé avec succès : {} - ID: {}", savedAgent.getEmail(), savedAgent.getId());
        
        return convertToResponseDTO(savedAgent);
    }

    @Override
    public AgentMunicipalResponseDTO updateAgent(String id, AgentMunicipalUpdateDTO agentDTO) {
        log.info("Mise à jour de l'agent municipal ID : {}", id);
        
        AgentMunicipalite agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent municipal non trouvé avec l'ID : " + id));
        
        validateUpdateAgentDTO(agentDTO);
        
        // Vérifier l'unicité de l'email (si modifié)
        if (!agentDTO.getEmail().equals(agent.getEmail()) 
                && existsByEmailAndIdNot(agentDTO.getEmail(), id)) {
            throw new ValidationException("Un autre utilisateur avec cet email existe déjà");
        }
        
        // Vérifier l'unicité du matricule (si modifié)
        if (agentDTO.getMatricule() != null && 
            !agentDTO.getMatricule().equals(agent.getMatricule()) 
            && existsByMatriculeAndIdNot(agentDTO.getMatricule(), id)) {
            throw new ValidationException("Un autre agent avec ce matricule existe déjà");
        }
        
        // Récupérer le département
        Departement departement = departementRepository.findById(agentDTO.getDepartementId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Département non trouvé avec l'ID : " + agentDTO.getDepartementId()));
        
        // Mettre à jour les informations
        agent.setNom(agentDTO.getNom().trim());
        agent.setPrenom(agentDTO.getPrenom().trim());
        agent.setEmail(agentDTO.getEmail().toLowerCase().trim());
        agent.setTelephone(agentDTO.getTelephone());
        agent.setMatricule(agentDTO.getMatricule());
        agent.setDepartement(departement);
        
        AgentMunicipalite updatedAgent = agentRepository.save(agent);
        log.info("Agent municipal mis à jour avec succès : {}", id);
        
        return convertToResponseDTO(updatedAgent);
    }

    @Override
    public void deleteAgent(String id) {
        log.info("Suppression de l'agent municipal ID : {}", id);
        
        AgentMunicipalite agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent municipal non trouvé avec l'ID : " + id));
        
        // Vérifier si l'agent peut être supprimé
        if (!canDeleteAgent(id)) {
            throw new ValidationException(
                "Impossible de supprimer cet agent car il est associé à des incidents en cours.");
        }
        
        // Envoyer un email de notification
        try {
            emailService.sendAgentDeletionEmail(
                agent.getEmail(),
                agent.getPrenom() + " " + agent.getNom(),
                "Suppression administrative"
            );
            log.info("Email de suppression envoyé à : {}", agent.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de suppression : {}", e.getMessage());
        }
        
        // Dissocier des incidents assignés
        if (!agent.getIncidentsAssignes().isEmpty()) {
            agent.getIncidentsAssignes().forEach(assignation -> 
                assignation.setAgentAssigne(null));
            agent.getIncidentsAssignes().clear();
        }
        
        // Supprimer
        agentRepository.delete(agent);
        log.info("Agent municipal supprimé avec succès : {}", id);
    }

    @Override
    public AgentMunicipalResponseDTO getAgentById(String id) {
        log.debug("Récupération de l'agent municipal ID : {}", id);
        
        AgentMunicipalite agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent municipal non trouvé avec l'ID : " + id));
        
        return convertToResponseDTO(agent);
    }

    @Override
    public AgentMunicipalResponseDTO getAgentByEmail(String email) {
        log.debug("Récupération de l'agent municipal par email : {}", email);
        
        AgentMunicipalite agent = agentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent municipal non trouvé avec l'email : " + email));
        
        return convertToResponseDTO(agent);
    }

    @Override
    public List<AgentMunicipalResponseDTO> getAgentsByMunicipalite(String municipaliteId) {
        log.debug("Récupération des agents pour la municipalité ID : {}", municipaliteId);
        
        List<AgentMunicipalite> agents = agentRepository.findByMunicipaliteId(municipaliteId);
        
        return agents.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AgentMunicipalResponseDTO> getAgentsByDepartement(String municipaliteId, String departementId) {
        log.debug("Récupération des agents par département {} pour municipalité {}", 
                 departementId, municipaliteId);
        
        List<AgentMunicipalite> agents = agentRepository
                .findByMunicipaliteIdAndDepartementId(municipaliteId, departementId);
        
        return agents.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AgentMunicipalResponseDTO activateAgent(String id) {
        log.info("Activation de l'agent municipal ID : {}", id);
        
        AgentMunicipalite agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent municipal non trouvé avec l'ID : " + id));
        
        // Ici vous pourriez implémenter une logique d'activation
        // Par exemple: agent.setActif(true);
        
        AgentMunicipalite updatedAgent = agentRepository.save(agent);
        log.info("Agent municipal activé : {}", id);
        
        return convertToResponseDTO(updatedAgent);
    }

    @Override
    public AgentMunicipalResponseDTO deactivateAgent(String id) {
        log.info("Désactivation de l'agent municipal ID : {}", id);
        
        AgentMunicipalite agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent municipal non trouvé avec l'ID : " + id));
        
        // Ici vous pourriez implémenter une logique de désactivation
        // Par exemple: agent.setActif(false);
        
        AgentMunicipalite updatedAgent = agentRepository.save(agent);
        log.info("Agent municipal désactivé : {}", id);
        
        return convertToResponseDTO(updatedAgent);
    }

    @Override
    public AgentMunicipalResponseDTO resetPassword(String id, String newPassword) {
        log.info("Réinitialisation du mot de passe pour l'agent ID : {}", id);
        
        AgentMunicipalite agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent municipal non trouvé avec l'ID : " + id));
        
        if (newPassword == null || newPassword.trim().length() < 8) {
            throw new ValidationException("Le mot de passe doit contenir au moins 8 caractères");
        }
        
        agent.setMotDePasse(passwordEncoder.encode(newPassword.trim()));
        
        AgentMunicipalite updatedAgent = agentRepository.save(agent);
        
        log.info("Mot de passe réinitialisé avec succès pour l'agent : {}", id);
        
        return convertToResponseDTO(updatedAgent);
    }

    @Override
    public boolean existsByEmail(String email) {
        return utilisateurRepository.existsByEmailIgnoreCase(email);
    }

    @Override
    public boolean existsByMatricule(String matricule) {
        return agentRepository.existsByMatricule(matricule);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, String id) {
        return utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
    }

    @Override
    public boolean existsByMatriculeAndIdNot(String matricule, String id) {
        return agentRepository.existsByMatriculeAndIdNot(matricule, id);
    }

    @Override
    public long countAgentsByMunicipalite(String municipaliteId) {
        return agentRepository.countByMunicipaliteId(municipaliteId);
    }

    @Override
    public Map<String, Object> getDashboardStats(String municipaliteId) {
        log.debug("Récupération des statistiques pour la municipalité ID : {}", municipaliteId);
        
        Map<String, Object> stats = new HashMap<>();
        
        // Vérifier que la municipalité existe
        municipaliteRepository.findById(municipaliteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Municipalité non trouvée avec l'ID : " + municipaliteId));
        
        // Compter les agents
        long totalAgents = countAgentsByMunicipalite(municipaliteId);
        stats.put("totalAgents", totalAgents);
        
        // Agents par département
        List<Object[]> agentsParDepartement = agentRepository.countAgentsByDepartement(municipaliteId);
        stats.put("agentsParDepartement", agentsParDepartement);
        
        // Compter les incidents assignés
        long totalIncidentsAssignes = agentRepository.countIncidentsAssignesByMunicipalite(municipaliteId);
        stats.put("totalIncidentsAssignes", totalIncidentsAssignes);
        
        // Taux de résolution
        long incidentsResolus = agentRepository.countIncidentsResolusByMunicipalite(municipaliteId);
        double tauxResolution = totalIncidentsAssignes > 0 ? 
                ((double) incidentsResolus / totalIncidentsAssignes * 100) : 0;
        stats.put("tauxResolution", Math.round(tauxResolution * 100.0) / 100.0);
        
        // Top 5 agents par incidents résolus
        List<Object[]> topAgents = agentRepository.findTopAgentsByIncidentsResolus(municipaliteId, 5);
        stats.put("topAgents", topAgents);
        
        return stats;
    }

    @Override
    public boolean canDeleteAgent(String id) {
        try {
            // Vérifier d'abord si l'agent existe
            if (!agentRepository.existsById(id)) {
                return false;
            }
            
            // Utiliser la requête optimisée
            return !agentRepository.hasIncidentsEnCours(id);
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de suppression pour l'agent ID: {}", id, e);
            return false;
        }
    }
    
    
    
    // ============ MÉTHODES PRIVÉES ============
    
    private void validateAgentDTO(AgentMunicipalDTO dto) {
        if (dto == null) {
            throw new ValidationException("Les données de l'agent sont nulles");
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
        
        if (dto.getDepartementId() == null || dto.getDepartementId().trim().isEmpty()) {
            throw new ValidationException("Le département est obligatoire");
        }
    }
    
    private void validateUpdateAgentDTO(AgentMunicipalUpdateDTO dto) {
        if (dto == null) {
            throw new ValidationException("Les données de mise à jour sont nulles");
        }
        
        if (dto.getEmail() == null || !dto.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new ValidationException("Email invalide");
        }
        
        if (dto.getTelephone() != null && !dto.getTelephone().matches("^[0-9]{8}$")) {
            throw new ValidationException("Le téléphone doit contenir 8 chiffres");
        }
        
        if (dto.getDepartementId() == null || dto.getDepartementId().trim().isEmpty()) {
            throw new ValidationException("Le département est obligatoire");
        }
    }
    
    private AgentMunicipalResponseDTO convertToResponseDTO(AgentMunicipalite agent) {
        AgentMunicipalResponseDTO dto = new AgentMunicipalResponseDTO();
        dto.setId(agent.getId());
        dto.setNom(agent.getNom());
        dto.setPrenom(agent.getPrenom());
        dto.setEmail(agent.getEmail());
        dto.setTelephone(agent.getTelephone());
        dto.setMatricule(agent.getMatricule());
        dto.setRole("AGENT_MUNICIPAL");
        
        // Département
        if (agent.getDepartement() != null) {
            dto.setDepartementId(agent.getDepartement().getId());
            dto.setDepartementNom(agent.getDepartement().getNom());
        }
        
        // Municipalité
        if (agent.getMunicipalite() != null) {
            dto.setMunicipaliteNom(agent.getMunicipalite().getNom());
            
            if (agent.getMunicipalite().getGouvernorat() != null) {
                dto.setGouvernoratNom(agent.getMunicipalite().getGouvernorat().getNom());
            }
        }
        
        // Statistiques d'incidents
        int incidentsAssignesCount = agent.getIncidentsAssignes() != null ? 
                                   agent.getIncidentsAssignes().size() : 0;
        dto.setIncidentsAssignesCount(incidentsAssignesCount);
        
        // Compter les incidents résolus
        int incidentsResolusCount = 0;
        if (agent.getIncidentsAssignes() != null) {
            incidentsResolusCount = (int) agent.getIncidentsAssignes().stream()
                    .filter(assignation -> {
                        Incident incident = assignation.getIncident();
                        return incident != null && incident.getStatut() == StatutIncident.RESOLU;
                    })
                    .count();
        }
        dto.setIncidentsResolusCount(incidentsResolusCount);
        
        // Déterminer le statut
        dto.setStatut(incidentsAssignesCount > 0 ? "ACTIF" : "INACTIF");
        
        return dto;
    }
    
    // ============ MÉTHODES SUPPLÉMENTAIRES UTILES ============
    
    /**
     * Méthode pour obtenir les détails des incidents en cours d'un agent
     */
    public Map<String, Object> getIncidentsEnCoursDetails(String agentId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            AgentMunicipalite agent = agentRepository.findById(agentId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Agent municipal non trouvé avec l'ID : " + agentId));
            
            List<Map<String, Object>> incidentsDetails = agent.getIncidentsAssignes().stream()
                    .filter(assignation -> {
                        Incident incident = assignation.getIncident();
                        if (incident != null) {
                            StatutIncident statut = incident.getStatut();
                            return statut == StatutIncident.PRIS_EN_CHARGE || 
                                   statut == StatutIncident.EN_RESOLUTION ||
                                   statut == StatutIncident.SIGNALE ||
                                   statut == StatutIncident.RESOLU ||
                                		   statut == StatutIncident.CLOTURE
                                   ;
                        }
                        return false;
                    })
                    .map(assignation -> {
                        Incident incident = assignation.getIncident();
                        Map<String, Object> details = new HashMap<>();
                        details.put("id", incident.getId());
                        details.put("titre", incident.getTitre());
                        details.put("statut", incident.getStatut().name());
                        details.put("priorite", incident.getPriorite().name());
                        details.put("dateCreation", incident.getDateCreation());
                        details.put("adresse", incident.getAdresse());
                        return details;
                    })
                    .collect(Collectors.toList());
            
            result.put("incidents", incidentsDetails);
            result.put("count", incidentsDetails.size());
            result.put("agentName", agent.getPrenom() + " " + agent.getNom());
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des incidents en cours pour l'agent ID: {}", agentId, e);
            result.put("error", "Erreur lors de la récupération des incidents");
        }
        
        return result;
    }
    
    /**
     * Méthode pour réassigner tous les incidents d'un agent à un autre agent
     */
    public void reassignIncidents(String agentSourceId, String agentDestinationId) {
        log.info("Réassignation des incidents de l'agent {} vers l'agent {}", 
                agentSourceId, agentDestinationId);
        
        AgentMunicipalite agentSource = agentRepository.findById(agentSourceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent source non trouvé avec l'ID : " + agentSourceId));
        
        AgentMunicipalite agentDestination = agentRepository.findById(agentDestinationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Agent destination non trouvé avec l'ID : " + agentDestinationId));
        
        // Vérifier qu'ils sont dans la même municipalité
        if (!agentSource.getMunicipalite().getId().equals(agentDestination.getMunicipalite().getId())) {
            throw new ValidationException("Les agents doivent appartenir à la même municipalité");
        }
        
        int incidentsReassignes = 0;
        for (AssignationIncident assignation : agentSource.getIncidentsAssignes()) {
            if (assignation.getIncident() != null) {
                assignation.setAgentAssigne(agentDestination);
                incidentsReassignes++;
            }
        }
        
        // Sauvegarder
        agentRepository.save(agentSource);
        agentRepository.save(agentDestination);
        
        log.info("{} incidents réassignés de {} vers {}", 
                incidentsReassignes, agentSourceId, agentDestinationId);
    }
    
    
 
}