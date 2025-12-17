package com.smartcity.incident_management.repository;

import com.smartcity.incident_management.entities.Photo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, String> {
    // Méthodes supplémentaires si nécessaire
    // Par exemple :
    // List<Photo> findByDeclarationId(String declarationId);
    // void deleteByDeclarationId(String declarationId);
}