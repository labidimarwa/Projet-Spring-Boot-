package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.Departement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DepartementRepository extends JpaRepository<Departement, String> {
    Optional<Departement> findByNom(String nom);
    boolean existsByNom(String nom);
    long countByNom(String nom);
}