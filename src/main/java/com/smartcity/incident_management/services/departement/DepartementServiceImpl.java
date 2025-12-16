package com.smartcity.incident_management.services.departement;

import com.smartcity.incident_management.dto.DepartementDTO;
import com.smartcity.incident_management.dto.DepartementResponseDTO;
import com.smartcity.incident_management.dto.DepartementStatsDTO;
import com.smartcity.incident_management.entities.Departement;
import com.smartcity.incident_management.entities.Municipalite;
import com.smartcity.incident_management.exceptions.ResourceNotFoundException;
import com.smartcity.incident_management.exceptions.ValidationException;
import com.smartcity.incident_management.repository.DepartementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DepartementServiceImpl implements DepartementService {

    private final DepartementRepository departementRepository;

    @Override
    public DepartementResponseDTO createDepartement(DepartementDTO departementDTO) {
        log.info("Création d'un nouveau département : {}", departementDTO.getNom());
        
        validateDepartementDTO(departementDTO);
        
        // Vérifier l'unicité du nom
        if (departementRepository.existsByNom(departementDTO.getNom())) {
            throw new ValidationException("Un département avec ce nom existe déjà");
        }
        
        // Créer le département
        Departement departement = new Departement();
        departement.setNom(departementDTO.getNom().trim());
        
        // Sauvegarder
        Departement savedDepartement = departementRepository.save(departement);
        log.info("Département créé avec succès : {}", savedDepartement.getId());
        
        return convertToResponseDTO(savedDepartement);
    }

    @Override
    public DepartementResponseDTO updateDepartement(String id, DepartementDTO departementDTO) {
        log.info("Mise à jour du département ID : {}", id);
        
        // Vérifier l'existence
        Departement departement = departementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Département non trouvé avec l'ID : " + id));
        
        validateDepartementDTO(departementDTO);
        
        // Vérifier l'unicité (sauf pour le département en cours de modification)
        if (departementRepository.existsByNomAndIdNot(departementDTO.getNom(), id)) {
            throw new ValidationException("Un autre département avec ce nom existe déjà");
        }
        
        // Mettre à jour
        departement.setNom(departementDTO.getNom().trim());
        
        Departement updatedDepartement = departementRepository.save(departement);
        log.info("Département mis à jour avec succès : {}", id);
        
        return convertToResponseDTO(updatedDepartement);
    }

    @Override
    public void deleteDepartement(String id) {
        log.info("Suppression du département ID : {}", id);
        
        // Vérifier l'existence
        Departement departement = departementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Département non trouvé avec l'ID : " + id));
        
        // Vérifier les dépendances avec les méthodes de comptage
        long agentsCount = departementRepository.countAgentsByDepartementId(id);
        long incidentsCount = departementRepository.countIncidentsByDepartementId(id);
        
        if (agentsCount > 0 || incidentsCount > 0) {
            StringBuilder errorMessage = new StringBuilder("Impossible de supprimer le département. ");
            
            if (agentsCount > 0) {
                errorMessage.append(agentsCount)
                           .append(" agent(s) municipal(aux) y sont associé(s). ");
            }
            
            if (incidentsCount > 0) {
                errorMessage.append(incidentsCount)
                           .append(" incident(s) y sont associé(s). ");
            }
            
            errorMessage.append("Réaffectez-les avant suppression.");
            throw new ValidationException(errorMessage.toString());
        }
        
        // Supprimer
        departementRepository.delete(departement);
        log.info("Département supprimé avec succès : {}", id);
    }

    @Override
    public DepartementResponseDTO getDepartementById(String id) {
        log.debug("Récupération du département ID : {}", id);
        
        // Utiliser findById() simple au lieu de findByIdWithDetails()
        Departement departement = departementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Département non trouvé avec l'ID : " + id));
        
        return convertToResponseDTO(departement);
    }

    @Override
    public List<DepartementResponseDTO> getAllDepartements() {
        log.debug("Récupération de tous les départements");
        
        List<Departement> departements = departementRepository.findAllByOrderByNom();
        
        return departements.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<DepartementResponseDTO> getDepartementsActifs() {
        log.debug("Récupération des départements avec des agents");
        
        return departementRepository.findDepartementsWithAgents().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public DepartementStatsDTO getDepartementStats(String id) {
        log.debug("Récupération des statistiques du département ID : {}", id);
        
        // Vérifier que le département existe
        if (!departementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Département non trouvé avec l'ID : " + id);
        }
        
        DepartementStatsDTO stats = new DepartementStatsDTO();
        
        // Utiliser les méthodes de comptage au lieu de charger les collections
        long agentsCount = departementRepository.countAgentsByDepartementId(id);
        long incidentsCount = departementRepository.countIncidentsByDepartementId(id);
        
        stats.setTotalAgents((int) agentsCount);
        stats.setTotalIncidents((int) incidentsCount);
        
        // Pour compter les municipalités couvertes, on doit charger les agents
        // Mais on le fait de manière optimisée
        int municipalitesCouvertes = 0;
        if (agentsCount > 0) {
            // Charger uniquement les agents avec leur municipalité
            Departement departement = departementRepository.findByIdWithAgents(id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Département non trouvé avec l'ID : " + id));
            
            municipalitesCouvertes = compterMunicipalitesCouvertes(departement);
        }
        stats.setMunicipalitesCouvertes(municipalitesCouvertes);
        
        // Compter les incidents par statut (à implémenter si nécessaire)
        Map<String, Long> incidentsParStatut = new HashMap<>();
        // Si vous avez besoin de cette fonctionnalité, ajoutez une méthode dans IncidentRepository
        // incidentsParStatut = incidentRepository.countIncidentsByDepartementAndStatut(id);
        
        stats.setIncidentsParStatut(incidentsParStatut);
        
        return stats;
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        log.debug("Récupération des statistiques dashboard");
        
        Map<String, Object> stats = new HashMap<>();
        
        // Statistiques générales
        long totalDepartements = departementRepository.count();
        long departementsAvecAgents = departementRepository.countDepartementsWithAgents();
        long totalAgents = departementRepository.countTotalAgents();
        long totalIncidents = departementRepository.countTotalIncidents();
        
        stats.put("totalDepartements", totalDepartements);
        stats.put("departementsAvecAgents", departementsAvecAgents);
        stats.put("departementsSansAgents", totalDepartements - departementsAvecAgents);
        stats.put("totalAgents", totalAgents);
        stats.put("totalIncidents", totalIncidents);
        
        // Top 5 départements avec le plus d'agents
        List<Object[]> topDepartements = departementRepository.findTopDepartementsByAgents(5);
        stats.put("topDepartements", topDepartements);
        
        return stats;
    }

    @Override
    public boolean existsByNom(String nom) {
        return departementRepository.existsByNom(nom);
    }

    @Override
    public boolean existsByNomAndIdNot(String nom, String id) {
        return departementRepository.existsByNomAndIdNot(nom, id);
    }

    @Override
    public boolean canDeleteDepartement(String id) {
        log.debug("Vérification si département ID {} peut être supprimé", id);
        
        try {
            // Vérifier d'abord si le département existe
            if (!departementRepository.existsById(id)) {
                log.warn("Département ID {} n'existe pas", id);
                return false;
            }
            
            // Utiliser les méthodes de comptage
            long agentsCount = departementRepository.countAgentsByDepartementId(id);
            long incidentsCount = departementRepository.countIncidentsByDepartementId(id);
            
            boolean canDelete = (agentsCount == 0 && incidentsCount == 0);
            
            log.debug("Résultat canDelete - ID: {}, agents: {}, incidents: {}, canDelete: {}", 
                    id, agentsCount, incidentsCount, canDelete);
            
            return canDelete;
            
        } catch (Exception e) {
            log.error("Erreur dans canDeleteDepartement pour ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    // ============ MÉTHODES PRIVÉES ============
    
    private void validateDepartementDTO(DepartementDTO dto) {
        if (dto == null) {
            throw new ValidationException("Les données du département sont nulles");
        }
        
        String nom = dto.getNom() != null ? dto.getNom().trim() : "";
        
        if (nom.isEmpty()) {
            throw new ValidationException("Le nom du département est obligatoire");
        }
        
        if (nom.length() < 2) {
            throw new ValidationException("Le nom du département doit contenir au moins 2 caractères");
        }
        
        if (nom.length() > 100) {
            throw new ValidationException("Le nom du département ne peut pas dépasser 100 caractères");
        }
        
        // Validation des noms interdits
        String[] nomsInterdits = {"test", "admin", "system", "root"};
        for (String interdit : nomsInterdits) {
            if (nom.equalsIgnoreCase(interdit)) {
                throw new ValidationException("Ce nom de département n'est pas autorisé");
            }
        }
    }
    
    private int compterMunicipalitesCouvertes(Departement departement) {
        if (departement.getAgents() == null || departement.getAgents().isEmpty()) {
            return 0;
        }
        
        return (int) departement.getAgents().stream()
                .map(agent -> agent.getMunicipalite())
                .filter(municipalite -> municipalite != null)
                .map(Municipalite::getId)
                .distinct()
                .count();
    }
    
    private DepartementResponseDTO convertToResponseDTO(Departement departement) {
        DepartementResponseDTO dto = new DepartementResponseDTO();
        dto.setId(departement.getId());
        dto.setNom(departement.getNom());
        
        // Utiliser les méthodes de comptage au lieu de charger les collections
        String id = departement.getId();
        long agentsCount = departementRepository.countAgentsByDepartementId(id);
        long incidentsCount = departementRepository.countIncidentsByDepartementId(id);
        
        dto.setNombreAgents((int) agentsCount);
        dto.setNombreIncidents((int) incidentsCount);
        dto.setActif(agentsCount > 0);
        
        // Pour les municipalités couvertes, charger les agents si nécessaire
        if (agentsCount > 0) {
            // Charger les agents avec leur municipalité
            Departement deptWithAgents = departementRepository.findByIdWithAgents(id)
                    .orElse(departement); // Fallback sur le département sans agents chargés
            dto.setMunicipalitesCouvertes(compterMunicipalitesCouvertes(deptWithAgents));
        } else {
            dto.setMunicipalitesCouvertes(0);
        }
        
        return dto;
    }
}