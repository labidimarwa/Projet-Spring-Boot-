package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.Municipalite;
import com.smartcity.incident_management.entities.Gouvernorat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MunicipaliteRepository extends JpaRepository<Municipalite, String> {
    
    // Trouver une municipalité par nom (insensible à la casse)
    Optional<Municipalite> findByNomIgnoreCase(String nom);
    
    // Trouver une municipalité par email
    Optional<Municipalite> findByDetailMunicipalite_Email(String email);
    
    // Trouver une municipalité par téléphone
    Optional<Municipalite> findByDetailMunicipalite_Telephone(String telephone);
    
    // Trouver toutes les municipalités d'un gouvernorat
    List<Municipalite> findByGouvernorat_Id(String gouvernoratId);
    
    // Trouver toutes les municipalités d'un gouvernorat avec le nom du gouvernorat
    List<Municipalite> findByGouvernorat_Nom(String gouvernoratNom);
    
    // Recherche de municipalités par nom (LIKE)
    @Query("SELECT m FROM Municipalite m WHERE LOWER(m.nom) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Municipalite> searchByNom(@Param("keyword") String keyword);
    
    // Compter le nombre d'utilisateurs par municipalité
    @Query("SELECT m.id, COUNT(u) FROM Municipalite m LEFT JOIN m.utilisateurs u WHERE m.id = :municipaliteId GROUP BY m.id")
    Object[] countUtilisateursByMunicipaliteId(@Param("municipaliteId") String municipaliteId);
    
    // Trouver les municipalités avec leurs gouvernorats (eager loading)
    @Query("SELECT m FROM Municipalite m LEFT JOIN FETCH m.gouvernorat ORDER BY m.nom")
    List<Municipalite> findAllWithGouvernorat();
    
    // Trouver les municipalités avec coordonnées géographiques
    @Query("SELECT m FROM Municipalite m WHERE m.latitude IS NOT NULL AND m.longitude IS NOT NULL")
    List<Municipalite> findAllWithCoordinates();
    
    // Trouver les municipalités proches d'un point (rayon de 10km)
    @Query(value = """
        SELECT m.* FROM municipalites m 
        WHERE ST_Distance_Sphere(
            point(m.longitude, m.latitude), 
            point(:longitude, :latitude)
        ) <= :radius
        """, nativeQuery = true)
    List<Municipalite> findNearby(
        @Param("latitude") Double latitude,
        @Param("longitude") Double longitude,
        @Param("radius") Double radius);
    
    // Vérifier si le nom existe (pour la création)
    boolean existsByNom(String nom);
    
    // Vérifier si le nom existe pour une autre municipalité (pour l'update)
    boolean existsByNomAndIdNot(String nom, String id);
    
    // Trouver par ID avec tous les détails (pour l'affichage)
    @Query("SELECT m FROM Municipalite m " +
           "LEFT JOIN FETCH m.gouvernorat " +
           "LEFT JOIN FETCH m.detailMunicipalite " +
           "LEFT JOIN FETCH m.adminMunicipalite " +
           "WHERE m.id = :id")
    Optional<Municipalite> findByIdWithDetails(@Param("id") String id);
    
    
 
    
    
    
    @Query("SELECT COUNT(m) FROM Municipalite m WHERE m.adminMunicipalite IS NOT NULL")
    long countMunicipalitesWithAdmin();

    @Query("SELECT m FROM Municipalite m LEFT JOIN FETCH m.adminMunicipalite WHERE m.adminMunicipalite IS NULL ORDER BY m.nom")
    List<Municipalite> findMunicipalitesWithoutAdmin();
    
    
    
    
 // Dans MunicipaliteRepository
    List<Municipalite> findByAdminMunicipaliteIsNull();
    List<Municipalite> findByAdminMunicipaliteIsNotNull();
    long countByAdminMunicipaliteIsNotNull();
}