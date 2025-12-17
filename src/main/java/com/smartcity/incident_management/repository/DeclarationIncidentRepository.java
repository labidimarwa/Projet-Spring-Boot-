// DeclarationIncidentRepository.java
package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.DeclarationIncident;
import com.smartcity.incident_management.entities.DeclarationIncidentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeclarationIncidentRepository extends JpaRepository<DeclarationIncident, DeclarationIncidentId> {
    
    @Query("SELECT d FROM DeclarationIncident d WHERE d.citoyenId = :citoyenId")
    List<DeclarationIncident> findByCitoyenId(@Param("citoyenId") String citoyenId);
    
    @Query("SELECT d FROM DeclarationIncident d WHERE d.citoyenId = :citoyenId ORDER BY d.dateDeclaration DESC")
    List<DeclarationIncident> findByCitoyenIdOrderByDateDesc(@Param("citoyenId") String citoyenId);
    
    @Query("SELECT COUNT(d) FROM DeclarationIncident d WHERE d.citoyenId = :citoyenId")
    long countByCitoyenId(@Param("citoyenId") String citoyenId);
}