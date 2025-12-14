package com.smartcity.incident_management.services.utilisateur;

import com.smartcity.incident_management.entities.Utilisateur;

public interface UtilisateurService {
    boolean emailExists(String email);
    Utilisateur save(Utilisateur utilisateur);
}
