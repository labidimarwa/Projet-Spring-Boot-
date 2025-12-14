package com.smartcity.incident_management.services.departement;


import com.smartcity.incident_management.dto.DepartementDTO;
import com.smartcity.incident_management.dto.DepartementResponseDTO;
import java.util.List;

public interface DepartementService {
    DepartementResponseDTO createDepartement(DepartementDTO departementDTO);
    DepartementResponseDTO getDepartementById(String id);
    List<DepartementResponseDTO> getAllDepartements();
    DepartementResponseDTO updateDepartement(String id, DepartementDTO departementDTO);
    void deleteDepartement(String id);
    boolean existsByNom(String nom);
    DepartementResponseDTO getDepartementByNom(String nom);
}