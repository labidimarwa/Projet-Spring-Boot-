package com.smartcity.incident_management.repository;


import com.smartcity.incident_management.entities.Citoyen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CitoyenRepository extends JpaRepository<Citoyen, String> {
    
	   Optional<Citoyen> findByEmail(String email);
	    Optional<Citoyen> findByTelephone(String telephone);
	    
	    // Si vous voulez rechercher par nom et prénom séparément :
	    Optional<Citoyen> findByNomContainingIgnoreCase(String nom);
	    Optional<Citoyen> findByPrenomContainingIgnoreCase(String prenom);
	    Optional<Citoyen> findByEmailIgnoreCase(String email);
   
}

