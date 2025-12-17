package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.Departement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartementRepository extends JpaRepository<Departement, String> {
    
    Optional<Departement> findByNomIgnoreCase(String nom);
    
    @Query("SELECT d FROM Departement d WHERE LOWER(d.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY d.nom")
    List<Departement> searchByNom(@Param("keyword") String keyword);
    
    List<Departement> findAllByOrderByNom();
    
    @Query("SELECT DISTINCT d FROM Departement d JOIN d.agents a WHERE a IS NOT NULL ORDER BY d.nom")
    List<Departement> findDepartementsWithAgents();
    
    @Query("SELECT COUNT(DISTINCT d) FROM Departement d JOIN d.agents a WHERE a IS NOT NULL")
    long countDepartementsWithAgents();
    
    @Query("SELECT COUNT(a) FROM AgentMunicipalite a")
    long countTotalAgents();
    
    @Query("SELECT COUNT(i) FROM Incident i")
    long countTotalIncidents();


    
    @Query("SELECT d.nom, COUNT(a) as agentCount FROM Departement d LEFT JOIN d.agents a " +
           "GROUP BY d.id, d.nom ORDER BY agentCount DESC LIMIT :limit")
    List<Object[]> findTopDepartementsByAgents(@Param("limit") int limit);
    
    // REMPLACER la méthode problématique par des méthodes séparées
    @Query("SELECT d FROM Departement d LEFT JOIN FETCH d.agents WHERE d.id = :id")
    Optional<Departement> findByIdWithAgents(@Param("id") String id);
    
    @Query("SELECT d FROM Departement d LEFT JOIN FETCH d.incidents WHERE d.id = :id")
    Optional<Departement> findByIdWithIncidents(@Param("id") String id);
    
    boolean existsByNom(String nom);
    
    @Query("SELECT COUNT(d) > 0 FROM Departement d WHERE d.nom = :nom AND d.id != :id")
    boolean existsByNomAndIdNot(@Param("nom") String nom, @Param("id") String id);
    
    @Query("SELECT COUNT(a) FROM AgentMunicipalite a WHERE a.departement.id = :departementId")
    long countAgentsByDepartementId(@Param("departementId") String departementId);
    
    @Query("SELECT COUNT(i) FROM Incident i WHERE i.departement.id = :departementId")
    long countIncidentsByDepartementId(@Param("departementId") String departementId);
    
    List<Departement> findAll();
}