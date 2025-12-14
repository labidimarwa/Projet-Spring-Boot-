package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.Gouvernorat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GouvernoratRepository extends JpaRepository<Gouvernorat, String> {
    
    Optional<Gouvernorat> findByNom(String nom);
    
    @Query("SELECT g FROM Gouvernorat g ORDER BY g.nom")
    List<Gouvernorat> findAllOrderByNom();
    
    boolean existsByNom(String nom);
    
    @Query("SELECT g FROM Gouvernorat g LEFT JOIN FETCH g.municipalites WHERE g.id = :id")
    Optional<Gouvernorat> findByIdWithMunicipalites(String id);
}