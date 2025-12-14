package com.smartcity.incident_management.services.utilisateur;

import com.smartcity.incident_management.entities.Utilisateur;
import com.smartcity.incident_management.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public boolean emailExists(String email) {
        return utilisateurRepository.existsByEmail(email);
    }

    @Override
    public Utilisateur save(Utilisateur utilisateur) {
        return utilisateurRepository.save(utilisateur);
    }
}
