package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.AdminMunicipalite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminMunicipaliteRepository extends JpaRepository<AdminMunicipalite, String> {
    
    Optional<AdminMunicipalite> findByEmailIgnoreCase(String email);
    
    Optional<AdminMunicipalite> findByMatricule(String matricule);
    
    Optional<AdminMunicipalite> findByMunicipaliteAdmin_Id(String municipaliteId);
    
    boolean existsByMatricule(String matricule);
    
    boolean existsByMatriculeAndIdNot(String matricule, String id);
    
    @Query("SELECT COUNT(am) FROM AdminMunicipalite am WHERE am.municipaliteAdmin IS NOT NULL")
    long countActiveAdmins();
    
    

}