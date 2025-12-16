package com.smartcity.incident_management.services.municipalite;


import com.smartcity.incident_management.dto.AdminMunicipaliteSimpleDTO;
import com.smartcity.incident_management.dto.GouvernoratSimpleDTO;
import com.smartcity.incident_management.dto.MunicipaliteDTO;
import com.smartcity.incident_management.dto.MunicipaliteResponseDTO;
import com.smartcity.incident_management.entities.*;
import com.smartcity.incident_management.exceptions.ResourceNotFoundException;
import com.smartcity.incident_management.exceptions.ValidationException;
import com.smartcity.incident_management.repository.GouvernoratRepository;
import com.smartcity.incident_management.repository.MunicipaliteRepository;
import com.smartcity.incident_management.services.municipalite.MunicipaliteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MunicipaliteServiceImpl implements MunicipaliteService {

    private final MunicipaliteRepository municipaliteRepository;
    private final GouvernoratRepository gouvernoratRepository;
    
    // Constantes pour la validation
    private static final double TUNISIA_MIN_LAT = 30.0;
    private static final double TUNISIA_MAX_LAT = 37.0;
    private static final double TUNISIA_MIN_LNG = 7.0;
    private static final double TUNISIA_MAX_LNG = 12.0;

    @Override
    public MunicipaliteResponseDTO createMunicipalite(MunicipaliteDTO municipaliteDTO) {
        log.info("Création d'une nouvelle municipalité : {}", municipaliteDTO.getNom());
        
        // Validation des données
        validateMunicipaliteDTO(municipaliteDTO);
        
        // Vérifier l'unicité
        if (municipaliteRepository.existsByNom(municipaliteDTO.getNom())) {
            throw new ValidationException("Une municipalité avec ce nom existe déjà");
        }
        
        if (existsByEmail(municipaliteDTO.getEmail())) {
            throw new ValidationException("Une municipalité avec cet email existe déjà");
        }
        
        if (existsByTelephone(municipaliteDTO.getTelephone())) {
            throw new ValidationException("Une municipalité avec ce téléphone existe déjà");
        }
        
        // Récupérer le gouvernorat
        Gouvernorat gouvernorat = gouvernoratRepository.findById(municipaliteDTO.getGouvernoratId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Gouvernorat non trouvé avec l'ID : " + municipaliteDTO.getGouvernoratId()));
        
        // Créer la municipalité
        Municipalite municipalite = new Municipalite();
        municipalite.setNom(municipaliteDTO.getNom().trim());
        municipalite.setAdresse(municipaliteDTO.getAdresse().trim());
        municipalite.setLatitude(municipaliteDTO.getLatitude());
        municipalite.setLongitude(municipaliteDTO.getLongitude());
        municipalite.setGouvernorat(gouvernorat);
        
        // Créer les détails
        DetailMunicipalite detail = new DetailMunicipalite();
        detail.setTelephone(municipaliteDTO.getTelephone());
        detail.setEmail(municipaliteDTO.getEmail());
        detail.setMunicipalite(municipalite);
        municipalite.setDetailMunicipalite(detail);
        
        // Sauvegarder
        Municipalite savedMunicipalite = municipaliteRepository.save(municipalite);
        log.info("Municipalité créée avec succès : {}", savedMunicipalite.getId());
        
        return convertToResponseDTO(savedMunicipalite);
    }

    @Override
    public MunicipaliteResponseDTO updateMunicipalite(String id, MunicipaliteDTO municipaliteDTO) {
        log.info("Mise à jour de la municipalité ID : {}", id);
        
        // Vérifier l'existence
        Municipalite municipalite = municipaliteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Municipalité non trouvée avec l'ID : " + id));
        
        // Validation des données
        validateMunicipaliteDTO(municipaliteDTO);
        
        // Vérifier l'unicité (sauf pour la municipalité en cours de modification)
        if (municipaliteRepository.existsByNomAndIdNot(municipaliteDTO.getNom(), id)) {
            throw new ValidationException("Une autre municipalité avec ce nom existe déjà");
        }
        
        // Vérifier l'unicité de l'email et téléphone
        if (!municipalite.getDetailMunicipalite().getEmail().equals(municipaliteDTO.getEmail()) 
                && existsByEmail(municipaliteDTO.getEmail())) {
            throw new ValidationException("Une municipalité avec cet email existe déjà");
        }
        
        if (!municipalite.getDetailMunicipalite().getTelephone().equals(municipaliteDTO.getTelephone()) 
                && existsByTelephone(municipaliteDTO.getTelephone())) {
            throw new ValidationException("Une municipalité avec ce téléphone existe déjà");
        }
        
        // Récupérer le gouvernorat si changé
        if (!municipalite.getGouvernorat().getId().equals(municipaliteDTO.getGouvernoratId())) {
            Gouvernorat gouvernorat = gouvernoratRepository.findById(municipaliteDTO.getGouvernoratId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Gouvernorat non trouvé avec l'ID : " + municipaliteDTO.getGouvernoratId()));
            municipalite.setGouvernorat(gouvernorat);
        }
        
        // Mettre à jour les informations
        municipalite.setNom(municipaliteDTO.getNom().trim());
        municipalite.setAdresse(municipaliteDTO.getAdresse().trim());
        municipalite.setLatitude(municipaliteDTO.getLatitude());
        municipalite.setLongitude(municipaliteDTO.getLongitude());
        
        // Mettre à jour les détails
        DetailMunicipalite detail = municipalite.getDetailMunicipalite();
        detail.setTelephone(municipaliteDTO.getTelephone());
        detail.setEmail(municipaliteDTO.getEmail());
        
        // Sauvegarder
        Municipalite updatedMunicipalite = municipaliteRepository.save(municipalite);
        log.info("Municipalité mise à jour avec succès : {}", id);
        
        return convertToResponseDTO(updatedMunicipalite);
    }

    @Override
    public void deleteMunicipalite(String id) {
        log.info("Suppression de la municipalité ID : {}", id);
        
        // Vérifier l'existence
        Municipalite municipalite = municipaliteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Municipalité non trouvée avec l'ID : " + id));
        
        // Vérifier s'il y a des utilisateurs associés
        if (!municipalite.getUtilisateurs().isEmpty()) {
            throw new ValidationException(
                "Impossible de supprimer la municipalité. Elle a " + 
                municipalite.getUtilisateurs().size() + " utilisateur(s) associé(s).");
        }
        
        // Vérifier s'il y a un admin associé
        if (municipalite.getAdminMunicipalite() != null) {
            throw new ValidationException(
                "Impossible de supprimer la municipalité. Un administrateur municipal y est associé.");
        }
        
        // Supprimer
        municipaliteRepository.delete(municipalite);
        log.info("Municipalité supprimée avec succès : {}", id);
    }

    @Override
    public MunicipaliteResponseDTO getMunicipaliteById(String id) {
        log.debug("Récupération de la municipalité ID : {}", id);
        
        Municipalite municipalite = municipaliteRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Municipalité non trouvée avec l'ID : " + id));
        
        return convertToResponseDTO(municipalite);
    }

    @Override
    public MunicipaliteResponseDTO getMunicipaliteByNom(String nom) {
        log.debug("Récupération de la municipalité par nom : {}", nom);
        
        Municipalite municipalite = municipaliteRepository.findByNomIgnoreCase(nom)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Municipalité non trouvée avec le nom : " + nom));
        
        return convertToResponseDTO(municipalite);
    }

    @Override
    public List<MunicipaliteResponseDTO> getAllMunicipalites() {
        log.debug("Récupération de toutes les municipalités");
        
        List<Municipalite> municipalites = municipaliteRepository.findAllWithGouvernorat();
        
        return municipalites.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MunicipaliteResponseDTO> getMunicipalitesByGouvernorat(String gouvernoratId) {
        log.debug("Récupération des municipalités du gouvernorat ID : {}", gouvernoratId);
        
        // Vérifier que le gouvernorat existe
        gouvernoratRepository.findById(gouvernoratId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Gouvernorat non trouvé avec l'ID : " + gouvernoratId));
        
        List<Municipalite> municipalites = municipaliteRepository.findByGouvernorat_Id(gouvernoratId);
        
        return municipalites.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MunicipaliteResponseDTO> searchMunicipalites(String keyword) {
        log.debug("Recherche de municipalités avec le mot-clé : {}", keyword);
        
        List<Municipalite> municipalites = municipaliteRepository.searchByNom(keyword);
        
        return municipalites.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MunicipaliteResponseDTO updateMunicipaliteCoordinates(String id, Double latitude, Double longitude) {
        log.info("Mise à jour des coordonnées de la municipalité ID : {}", id);
        
        // Validation des coordonnées
        validateCoordinates(latitude, longitude);
        
        // Vérifier l'existence
        Municipalite municipalite = municipaliteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Municipalité non trouvée avec l'ID : " + id));
        
        // Mettre à jour
        municipalite.setLatitude(latitude);
        municipalite.setLongitude(longitude);
        
        Municipalite updatedMunicipalite = municipaliteRepository.save(municipalite);
        
        return convertToResponseDTO(updatedMunicipalite);
    }

    @Override
    public long countMunicipalites() {
        return municipaliteRepository.count();
    }

    @Override
    public long countMunicipalitesByGouvernorat(String gouvernoratId) {
        return municipaliteRepository.findByGouvernorat_Id(gouvernoratId).size();
    }

    @Override
    public boolean existsByNom(String nom) {
        return municipaliteRepository.existsByNom(nom);
    }

    @Override
    public boolean existsByEmail(String email) {
        return municipaliteRepository.findByDetailMunicipalite_Email(email).isPresent();
    }

    @Override
    public boolean existsByTelephone(String telephone) {
        return municipaliteRepository.findByDetailMunicipalite_Telephone(telephone).isPresent();
    }
    
    // ============ MÉTHODES PRIVÉES ============
    
    /**
     * Validation des données DTO
     */
    private void validateMunicipaliteDTO(MunicipaliteDTO dto) {
        if (dto == null) {
            throw new ValidationException("Les données de la municipalité sont nulles");
        }
        
        // Validation des coordonnées
        validateCoordinates(dto.getLatitude(), dto.getLongitude());
        
        // Validation de l'email
        if (dto.getEmail() == null || !dto.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new ValidationException("Email invalide");
        }
        
        // Validation du téléphone
        if (dto.getTelephone() != null && !dto.getTelephone().matches("^[0-9]{8}$")) {
            throw new ValidationException("Le téléphone doit contenir 8 chiffres");
        }
        
        // Validation du gouvernorat
        if (dto.getGouvernoratId() == null || dto.getGouvernoratId().trim().isEmpty()) {
            throw new ValidationException("Le gouvernorat est obligatoire");
        }
    }
    
    /**
     * Validation des coordonnées géographiques
     */
    private void validateCoordinates(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            throw new ValidationException("Les coordonnées géographiques sont obligatoires");
        }
        
        if (latitude < TUNISIA_MIN_LAT || latitude > TUNISIA_MAX_LAT) {
            throw new ValidationException(
                String.format("La latitude doit être entre %f et %f (Tunisie)", 
                    TUNISIA_MIN_LAT, TUNISIA_MAX_LAT));
        }
        
        if (longitude < TUNISIA_MIN_LNG || longitude > TUNISIA_MAX_LNG) {
            throw new ValidationException(
                String.format("La longitude doit être entre %f et %f (Tunisie)", 
                    TUNISIA_MIN_LNG, TUNISIA_MAX_LNG));
        }
    }
    
    /**
     * Conversion d'une entité Municipalite en DTO de réponse
     */
    private MunicipaliteResponseDTO convertToResponseDTO(Municipalite municipalite) {
        MunicipaliteResponseDTO dto = new MunicipaliteResponseDTO();
        dto.setId(municipalite.getId());
        dto.setNom(municipalite.getNom());
        dto.setAdresse(municipalite.getAdresse());
        dto.setLatitude(municipalite.getLatitude());
        dto.setLongitude(municipalite.getLongitude());
        
        // Détails
        if (municipalite.getDetailMunicipalite() != null) {
            dto.setTelephone(municipalite.getDetailMunicipalite().getTelephone());
            dto.setEmail(municipalite.getDetailMunicipalite().getEmail());
        }
        
        // Gouvernorat
        if (municipalite.getGouvernorat() != null) {
            GouvernoratSimpleDTO gouvernoratDTO = new GouvernoratSimpleDTO();
            gouvernoratDTO.setId(municipalite.getGouvernorat().getId());
            gouvernoratDTO.setNom(municipalite.getGouvernorat().getNom());
            dto.setGouvernorat(gouvernoratDTO);
        }
        
        // Admin municipal
        if (municipalite.getAdminMunicipalite() != null) {
            AdminMunicipaliteSimpleDTO adminDTO = new AdminMunicipaliteSimpleDTO();
            adminDTO.setId(municipalite.getAdminMunicipalite().getId());
            adminDTO.setNomComplet(municipalite.getAdminMunicipalite().getPrenom() + " " + 
                                   municipalite.getAdminMunicipalite().getNom());
            adminDTO.setEmail(municipalite.getAdminMunicipalite().getEmail());
            adminDTO.setMatricule(municipalite.getAdminMunicipalite().getMatricule());
            dto.setAdmin(adminDTO);
        }
        
        // Nombre d'utilisateurs
        dto.setNombreUtilisateurs(municipalite.getUtilisateurs() != null ? 
            municipalite.getUtilisateurs().size() : 0);
        
        return dto;
    }
    
    
    @Override
    public List<MunicipaliteResponseDTO> getMunicipalitesSansAdmin() {
        List<Municipalite> municipalites = municipaliteRepository.findByAdminMunicipaliteIsNull();
        return municipalites.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MunicipaliteResponseDTO> getMunicipalitesAvecAdmin() {
        List<Municipalite> municipalites = municipaliteRepository.findByAdminMunicipaliteIsNotNull();
        return municipalites.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public long countMunicipalitesWithAdmin() {
        return municipaliteRepository.countByAdminMunicipaliteIsNotNull();
    }
}