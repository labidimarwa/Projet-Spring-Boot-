// DeclarationIncidentRepository.java
package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.DeclarationIncident;
import com.smartcity.incident_management.entities.DeclarationIncidentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeclarationIncidentRepository extends JpaRepository<DeclarationIncident, DeclarationIncidentId> {
    
    @Query("SELECT d FROM DeclarationIncident d WHERE d.citoyenId = :citoyenId")
    List<DeclarationIncident> findByCitoyenId(@Param("citoyenId") String citoyenId);
    
    @Query("SELECT d FROM DeclarationIncident d WHERE d.citoyenId = :citoyenId ORDER BY d.dateDeclaration DESC")
    List<DeclarationIncident> findByCitoyenIdOrderByDateDesc(@Param("citoyenId") String citoyenId);
    
    @Query("SELECT COUNT(d) FROM DeclarationIncident d WHERE d.citoyenId = :citoyenId")
    long countByCitoyenId(@Param("citoyenId") String citoyenId);
    
    
    
    // Trouver les déclarations d'un citoyen
    List<DeclarationIncident> findByDeclarantId(Long citoyenId);
    
    // Trouver une déclaration spécifique d'un citoyen
    @Query("SELECT d FROM DeclarationIncident d WHERE d.declarant.id = :citoyenId AND d.incident.id = :incidentId")
    Optional<DeclarationIncident> findByDeclarantIdAndIncidentId(
        @Param("citoyenId") Long citoyenId,
        @Param("incidentId") String incidentId
    );
    
    // Trouver les déclarations d'un incident
    List<DeclarationIncident> findByIncidentId(String incidentId);
    
    // Compter les déclarations d'un citoyen
    long countByDeclarantId(Long citoyenId);
    
    // Dernières déclarations
    List<DeclarationIncident> findTop10ByOrderByDateDeclarationDesc();
    
    // Déclarations avec photos
    @Query("SELECT d FROM DeclarationIncident d WHERE SIZE(d.photos) > 0 ORDER BY d.dateDeclaration DESC")
    List<DeclarationIncident> findDeclarationsAvecPhotos();
    
}