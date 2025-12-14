package com.smartcity.incident_management.services.departement;

import com.smartcity.incident_management.dto.DepartementDTO;
import com.smartcity.incident_management.dto.DepartementResponseDTO;
import com.smartcity.incident_management.entities.Departement;
import com.smartcity.incident_management.exceptions.ResourceNotFoundException;
import com.smartcity.incident_management.exceptions.DuplicateResourceException;
import com.smartcity.incident_management.repository.DepartementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class DepartementServiceImpl implements DepartementService {

    private final DepartementRepository departementRepository;

    @Override
    public DepartementResponseDTO createDepartement(DepartementDTO departementDTO) {
        log.info("Création d'un nouveau département: {}", departementDTO.getNom());
        
        // Vérifier si le département existe déjà
        if (departementRepository.existsByNom(departementDTO.getNom())) {
            log.warn("Le département avec le nom '{}' existe déjà", departementDTO.getNom());
            throw new DuplicateResourceException("Un département avec le nom '" + departementDTO.getNom() + "' existe déjà");
        }
        
        // Convertir DTO en entité MANUELLEMENT
        Departement departement = new Departement();
        departement.setNom(departementDTO.getNom());
        
        // Sauvegarder le département
        Departement savedDepartement = departementRepository.save(departement);
        log.info("Département créé avec ID: {}", savedDepartement.getId());
        
        return convertToResponseDTO(savedDepartement);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartementResponseDTO getDepartementById(String id) {
        log.debug("Recherche du département avec ID: {}", id);
        
        Departement departement = departementRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Département non trouvé avec ID: {}", id);
                    return new ResourceNotFoundException("Département", "id", id);
                });
        
        return convertToResponseDTO(departement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartementResponseDTO> getAllDepartements() {
        log.debug("Récupération de tous les départements");
        
        List<Departement> departements = departementRepository.findAll();
        
        return departements.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public DepartementResponseDTO updateDepartement(String id, DepartementDTO departementDTO) {
        log.info("Mise à jour du département avec ID: {}", id);
        
        // Vérifier si le département existe
        Departement departement = departementRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Département non trouvé avec ID: {}", id);
                    return new ResourceNotFoundException("Département", "id", id);
                });
        
        // Vérifier si le nouveau nom est déjà utilisé par un autre département
        if (!departement.getNom().equals(departementDTO.getNom()) 
                && departementRepository.existsByNom(departementDTO.getNom())) {
            log.warn("Le nom '{}' est déjà utilisé par un autre département", departementDTO.getNom());
            throw new DuplicateResourceException("Le nom '" + departementDTO.getNom() + "' est déjà utilisé");
        }
        
        // Mettre à jour les informations MANUELLEMENT
        departement.setNom(departementDTO.getNom());
        
        Departement updatedDepartement = departementRepository.save(departement);
        log.info("Département mis à jour avec ID: {}", id);
        
        return convertToResponseDTO(updatedDepartement);
    }

    @Override
    public void deleteDepartement(String id) {
        log.info("Suppression du département avec ID: {}", id);
        
        // Vérifier si le département existe
        if (!departementRepository.existsById(id)) {
            log.error("Tentative de suppression d'un département inexistant avec ID: {}", id);
            throw new ResourceNotFoundException("Département", "id", id);
        }
        
        departementRepository.deleteById(id);
        log.info("Département supprimé avec ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNom(String nom) {
        return departementRepository.existsByNom(nom);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartementResponseDTO getDepartementByNom(String nom) {
        log.debug("Recherche du département par nom: {}", nom);
        
        Departement departement = departementRepository.findByNom(nom)
                .orElseThrow(() -> {
                    log.error("Département non trouvé avec le nom: {}", nom);
                    return new ResourceNotFoundException("Département", "nom", nom);
                });
        
        return convertToResponseDTO(departement);
    }

    // Méthode de conversion MANUELLE
    private DepartementResponseDTO convertToResponseDTO(Departement departement) {
        DepartementResponseDTO responseDTO = new DepartementResponseDTO();
        
        responseDTO.setId(departement.getId());
        responseDTO.setNom(departement.getNom());
        responseDTO.setNombreAgents(departement.getAgents() != null ? departement.getAgents().size() : 0);
        responseDTO.setNombreIncidents(departement.getIncidents() != null ? departement.getIncidents().size() : 0);
        
        // Note: dateCreation et dateModification ne sont pas dans l'entité
        // Vous pouvez ajouter ces champs à l'entité si nécessaire
        // responseDTO.setDateCreation(departement.getDateCreation());
        // responseDTO.setDateModification(departement.getDateModification());
        
        return responseDTO;
    }
    
    // Méthode pour convertir DTO en Entity (si besoin ailleurs)
    private Departement convertToEntity(DepartementDTO departementDTO) {
        Departement departement = new Departement();
        departement.setNom(departementDTO.getNom());
        return departement;
    }
}