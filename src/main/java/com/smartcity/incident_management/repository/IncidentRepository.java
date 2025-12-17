// IncidentRepository.java
package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.Incident;
import com.smartcity.incident_management.enums.PrioriteIncident;
import com.smartcity.incident_management.enums.StatutIncident;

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
    
    
    
    
    
    
    // Trouver les incidents non affectés
    List<Incident> findByAffecteMunicipalite(int affecteMunicipalite);
    
    // Compter les incidents affectés/non affectés
    long countByAffecteMunicipalite(int affecteMunicipalite);
    
    // Trouver les incidents par municipalité
    @Query("SELECT i FROM Incident i JOIN i.assignations a WHERE a.municipalite.id = :municipaliteId")
    List<Incident> findByAffecteMunicipaliteAndMunicipaliteId(@Param("municipaliteId") String municipaliteId);
    
    // Incidents avec pagination et filtres
    @Query("SELECT i FROM Incident i WHERE " +
           "(:statut IS NULL OR i.statut = :statut) AND " +
           "(:priorite IS NULL OR i.priorite = :priorite) AND " +
           "(:affecte IS NULL OR i.affecteMunicipalite = :affecte)")
    List<Incident> findWithFilters(
        @Param("statut") String statut,
        @Param("priorite") String priorite,
        @Param("affecte") Integer affecte);
    
    


    
    // Recherche par dates
    List<Incident> findByDateCreationBetween(LocalDateTime debut, LocalDateTime fin);
    List<Incident> findByDateCreationAfter(LocalDateTime date);
    long countByDateCreationAfter(LocalDateTime date);
    long countByDateResolutionAfter(LocalDateTime date);
    
    // Recherche par département
    @Query("SELECT i FROM Incident i WHERE i.departement.id = :departementId")
    List<Incident> findByDepartementId(@Param("departementId") Long departementId);
    
    @Query("SELECT COUNT(i) FROM Incident i WHERE i.departement.id = :departementId")
    long countByDepartement(@Param("departementId") Long departementId);
    
    // Recherche par municipalité affectée
    @Query("SELECT i FROM Incident i JOIN i.assignations a WHERE a.municipalite.id = :municipaliteId")
    List<Incident> findByMunicipaliteAffectee(@Param("municipaliteId") String municipaliteId);
    
    @Query("SELECT COUNT(i) FROM Incident i JOIN i.assignations a WHERE a.municipalite.id = :municipaliteId")
    long countByMunicipaliteAffectee(@Param("municipaliteId") String municipaliteId);
    
    // Recherche par localisation (pour le regroupement)
    @Query(value = """
        SELECT * FROM incidents i 
        WHERE ST_Distance_Sphere(
            point(i.longitude, i.latitude), 
            point(:longitude, :latitude)
        ) <= :distance * 1000
        AND i.est_regroupe = false
        """, nativeQuery = true)
    List<Incident> findByLatitudeAndLongitude(
        @Param("latitude") Double latitude,
        @Param("longitude") Double longitude,
        @Param("distance") Double distanceKm
    );
    
    // Recherche avec filtres multiples
    @Query("""
        SELECT i FROM Incident i 
        WHERE (:keyword IS NULL OR i.id LIKE %:keyword% OR i.adresse LIKE %:keyword%) 
        AND (:departementId IS NULL OR i.departement.id = :departementId) 
        AND (:statut IS NULL OR i.statut = :statut) 
        AND (:priorite IS NULL OR i.priorite = :priorite) 
        AND (:estRegroupe IS NULL OR i.estRegroupe = :estRegroupe) 
        AND (:affecteMunicipalite IS NULL OR i.affecteMunicipalite = :affecteMunicipalite)
        ORDER BY i.dateCreation DESC
        """)
    List<Incident> searchWithFilters(
        @Param("keyword") String keyword,
        @Param("departementId") Long departementId,
        @Param("statut") StatutIncident statut,
        @Param("priorite") PrioriteIncident priorite,
        @Param("estRegroupe") Boolean estRegroupe,
        @Param("affecteMunicipalite") Integer affecteMunicipalite
    );
    
    // Trouver les incidents non affectés avec pagination
    @Query("SELECT i FROM Incident i WHERE i.affecteMunicipalite = 0 ORDER BY i.dateCreation DESC")
    List<Incident> findNonAffectes();
    
    // Trouver les incidents urgents non affectés
    @Query("""
        SELECT i FROM Incident i 
        WHERE i.affecteMunicipalite = 0 
        AND i.priorite = 'URGENTE'
        ORDER BY i.dateCreation DESC
        """)
    List<Incident> findUrgentsNonAffectes();
    
    // Statistiques par jour
    @Query(value = """
        SELECT DATE(date_creation) as jour, COUNT(*) as nombre 
        FROM incidents 
        WHERE date_creation >= :dateDebut 
        GROUP BY DATE(date_creation) 
        ORDER BY jour
        """, nativeQuery = true)
    List<Object[]> getStatsParJour(@Param("dateDebut") LocalDateTime dateDebut);
    
    // Top départements avec le plus d'incidents
    @Query("""
        SELECT d.nom, COUNT(i) as nombre 
        FROM Incident i JOIN i.departement d 
        GROUP BY d.id, d.nom 
        ORDER BY nombre DESC
        """)
    List<Object[]> getTopDepartements();
    
    
    
    
    
}
