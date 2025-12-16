package com.smartcity.incident_management.services.admin;

import com.smartcity.incident_management.dto.AdminMunicipaliteDTO;
import com.smartcity.incident_management.dto.AdminMunicipaliteResponseDTO;
import com.smartcity.incident_management.dto.AdminMunicipaliteUpdateDTO;
import com.smartcity.incident_management.entities.AdminMunicipalite;

import java.util.List;
import java.util.Map;

public interface AdminMunicipaliteService {
    
    AdminMunicipaliteResponseDTO createAdminMunicipal(AdminMunicipaliteDTO adminDTO);
    
    AdminMunicipaliteResponseDTO updateAdminMunicipal(String id, AdminMunicipaliteUpdateDTO adminDTO);
    
    void deleteAdminMunicipal(String id);
    
    AdminMunicipaliteResponseDTO getAdminMunicipalById(String id);
    
    AdminMunicipaliteResponseDTO getAdminMunicipalByEmail(String email);
    
    List<AdminMunicipaliteResponseDTO> getAllAdminsMunicipaux();
    
    List<AdminMunicipaliteResponseDTO> getAdminsMunicipauxByMunicipalite(String municipaliteId);
    
    AdminMunicipaliteResponseDTO resetPassword(String id, String newPassword);
    
    AdminMunicipaliteResponseDTO activateAdmin(String id);
    
    AdminMunicipaliteResponseDTO deactivateAdmin(String id);
    
    long countAdminsMunicipaux();
    
    Map<String, Object> getDashboardStats();
    
    boolean existsByEmail(String email);
    
    boolean existsByMatricule(String matricule);
    
    boolean existsByEmailAndIdNot(String email, String id);
    
    boolean existsByMatriculeAndIdNot(String matricule, String id);
    
    boolean canDeleteAdministrateur(String id);
    
    AdminMunicipalite findByEmail(String email);

}