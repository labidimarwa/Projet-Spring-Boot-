package com.smartcity.incident_management.services.municipalite;

import com.smartcity.incident_management.entities.Municipalite;
import com.smartcity.incident_management.dto.MunicipaliteDTO;
import com.smartcity.incident_management.dto.MunicipaliteResponseDTO;
import com.smartcity.incident_management.entities.Gouvernorat;

import java.util.List;

public interface MunicipaliteService {
    
    // Création
    MunicipaliteResponseDTO createMunicipalite(MunicipaliteDTO municipaliteDTO);
    
    // Mise à jour
    MunicipaliteResponseDTO updateMunicipalite(String id, MunicipaliteDTO municipaliteDTO);
    
    // Suppression
    void deleteMunicipalite(String id);
    
    // Consultation
    MunicipaliteResponseDTO getMunicipaliteById(String id);
    MunicipaliteResponseDTO getMunicipaliteByNom(String nom);
    List<MunicipaliteResponseDTO> getAllMunicipalites();
    List<MunicipaliteResponseDTO> getMunicipalitesByGouvernorat(String gouvernoratId);
    List<MunicipaliteResponseDTO> searchMunicipalites(String keyword);
    
    // Gestion des coordonnées
    MunicipaliteResponseDTO updateMunicipaliteCoordinates(String id, Double latitude, Double longitude);
    
    // Statistiques
    long countMunicipalites();
    long countMunicipalitesByGouvernorat(String gouvernoratId);
    
    // Validation
    boolean existsByNom(String nom);
    boolean existsByEmail(String email);
    boolean existsByTelephone(String telephone);
    
    
 // Ajoutez ces méthodes à votre MunicipaliteService

    List<MunicipaliteResponseDTO> getMunicipalitesSansAdmin();
    List<MunicipaliteResponseDTO> getMunicipalitesAvecAdmin();
    long countMunicipalitesWithAdmin();
}