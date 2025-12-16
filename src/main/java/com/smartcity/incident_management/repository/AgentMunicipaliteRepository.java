package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.AgentMunicipalite;
import com.smartcity.incident_management.enums.StatutIncident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgentMunicipaliteRepository extends JpaRepository<AgentMunicipalite, String> {
    
    Optional<AgentMunicipalite> findByEmailIgnoreCase(String email);
    
    List<AgentMunicipalite> findByMunicipaliteId(String municipaliteId);
    
    List<AgentMunicipalite> findByMunicipaliteIdAndDepartementId(String municipaliteId, String departementId);
    
    boolean existsByMatricule(String matricule);
    
    boolean existsByMatriculeAndIdNot(String matricule, String id);
    
    long countByMunicipaliteId(String municipaliteId);

    
    // Nombre d'agents par département
    @Query("SELECT d.nom, COUNT(a) FROM AgentMunicipalite a " +
           "JOIN a.departement d " +
           "WHERE a.municipalite.id = :municipaliteId " +
           "GROUP BY d.id, d.nom " +
           "ORDER BY COUNT(a) DESC")
    List<Object[]> countAgentsByDepartement(@Param("municipaliteId") String municipaliteId);
    
    // Top agents par incidents résolus
    @Query("SELECT a.prenom || ' ' || a.nom, COUNT(i) " +
           "FROM AgentMunicipalite a " +
           "LEFT JOIN a.incidentsAssignes i ON i.incident.statut = 'RESOLU' " + // CORRECTION : i.incident.statut
           "WHERE a.municipalite.id = :municipaliteId " +
           "GROUP BY a.id, a.prenom, a.nom " +
           "ORDER BY COUNT(i) DESC")
    List<Object[]> findTopAgentsByIncidentsResolus(@Param("municipaliteId") String municipaliteId, 
                                                   @Param("limit") int limit);
    
    // Nombre d'incidents assignés
    @Query("SELECT COUNT(i) FROM AgentMunicipalite a " +
           "JOIN a.incidentsAssignes i " +
           "WHERE a.municipalite.id = :municipaliteId")
    long countIncidentsAssignesByMunicipalite(@Param("municipaliteId") String municipaliteId);
    
    // Nombre d'incidents résolus
    @Query("SELECT COUNT(i) FROM AgentMunicipalite a " +
           "JOIN a.incidentsAssignes i " +
           "WHERE a.municipalite.id = :municipaliteId AND i.incident.statut = 'RESOLU'") // CORRECTION : i.incident.statut
    long countIncidentsResolusByMunicipalite(@Param("municipaliteId") String municipaliteId);
    
    // Vérifier si un agent a des incidents en cours (version optimisée)
    @Query("SELECT COUNT(ai) > 0 FROM AssignationIncident ai " +
           "JOIN ai.incident i " +
           "WHERE ai.agentAssigne.id = :agentId " +
           "AND i.statut IN ('SIGNALE', 'PRIS_EN_CHARGE', 'EN_RESOLUTION')") // CORRECTION : Utiliser les valeurs String
    boolean hasIncidentsEnCours(@Param("agentId") String agentId);
    
    // Compter les incidents résolus d'un agent
    @Query("SELECT COUNT(ai) FROM AssignationIncident ai " +
           "JOIN ai.incident i " +
           "WHERE ai.agentAssigne.id = :agentId " +
           "AND i.statut = 'RESOLU'") // CORRECTION : Utiliser la valeur String
    long countIncidentsResolusByAgent(@Param("agentId") String agentId);
    
    // Trouver les incidents en cours d'un agent
    @Query("SELECT i FROM AssignationIncident ai " +
           "JOIN ai.incident i " +
           "WHERE ai.agentAssigne.id = :agentId " +
           "AND i.statut IN ('SIGNALE', 'PRIS_EN_CHARGE', 'EN_RESOLUTION')")
    List<Object[]> findIncidentsEnCoursByAgent(@Param("agentId") String agentId);
}