package com.smartcity.incident_management.services.departement;

import com.smartcity.incident_management.dto.DepartementDTO;
import com.smartcity.incident_management.dto.DepartementResponseDTO;
import com.smartcity.incident_management.dto.DepartementStatsDTO;

import java.util.List;
import java.util.Map;

public interface DepartementService {
    
    DepartementResponseDTO createDepartement(DepartementDTO departementDTO);
    
    DepartementResponseDTO updateDepartement(String id, DepartementDTO departementDTO);
    
    void deleteDepartement(String id);
    
    DepartementResponseDTO getDepartementById(String id);
    
    List<DepartementResponseDTO> getAllDepartements();
    
    List<DepartementResponseDTO> getDepartementsActifs();
    
    DepartementStatsDTO getDepartementStats(String id);
    
    Map<String, Object> getDashboardStats();
    
    boolean existsByNom(String nom);
    
    boolean existsByNomAndIdNot(String nom, String id); // Cette méthode manquait
    
    boolean canDeleteDepartement(String id);
}