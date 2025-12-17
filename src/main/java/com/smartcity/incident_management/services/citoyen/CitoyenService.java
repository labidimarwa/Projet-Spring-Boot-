package com.smartcity.incident_management.services.citoyen;

import com.smartcity.incident_management.dto.CitoyenInscriptionDTO;
import com.smartcity.incident_management.entities.Citoyen;
import java.util.Optional;

public interface CitoyenService {
    void inscrireCitoyen(CitoyenInscriptionDTO dto);
    
    Optional<Citoyen> findByEmail(String email);
    
    Optional<Citoyen> findById(String id);
}