// IncidentRepository.java
package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, String> {
    
    @Query("SELECT i FROM Incident i WHERE i.departement.id = :departementId")
    List<Incident> findByDepartementId(@Param("departementId") String departementId);
    
    @Query("SELECT i FROM Incident i WHERE i.departement.id = :departementId AND i.estRegroupe = false")
    List<Incident> findIncidentsNonRegroupesByDepartement(@Param("departementId") String departementId);
    
    @Query("SELECT i FROM Incident i WHERE i.departement.id = :departementId AND i.estRegroupe = false AND " +
           "ABS(i.latitude - :latitude) < 0.01 AND ABS(i.longitude - :longitude) < 0.01")
    List<Incident> findIncidentsProches(@Param("departementId") String departementId, 
                                        @Param("latitude") Double latitude, 
                                        @Param("longitude") Double longitude);
    
    @Query("SELECT i FROM Incident i WHERE i.departement.id = :departementId AND i.estRegroupe = false AND " +
           "FUNCTION('ST_Distance_Sphere', FUNCTION('POINT', i.longitude, i.latitude), " +
           "FUNCTION('POINT', :longitude, :latitude)) < :distance")
    List<Incident> findIncidentsDansRayon(@Param("departementId") String departementId, 
                                          @Param("latitude") Double latitude, 
                                          @Param("longitude") Double longitude,
                                          @Param("distance") Double distance);
    
    @Query("SELECT COUNT(i) FROM Incident i WHERE i.departement.id = :departementId")
    long countByDepartementId(@Param("departementId") String departementId);
    
    @Query("SELECT i FROM Incident i WHERE i.dateCreation >= :dateDebut")
    List<Incident> findRecentIncidents(@Param("dateDebut") LocalDateTime dateDebut);
}