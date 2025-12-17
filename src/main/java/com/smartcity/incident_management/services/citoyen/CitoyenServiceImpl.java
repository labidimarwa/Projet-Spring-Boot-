package com.smartcity.incident_management.services.citoyen;

import com.smartcity.incident_management.dto.CitoyenInscriptionDTO;
import com.smartcity.incident_management.entities.Citoyen;
import com.smartcity.incident_management.entities.Municipalite;
import com.smartcity.incident_management.repository.CitoyenRepository;
import com.smartcity.incident_management.repository.MunicipaliteRepository;
import com.smartcity.incident_management.services.utilisateur.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CitoyenServiceImpl implements CitoyenService {

    private final UtilisateurService utilisateurService;
    private final MunicipaliteRepository municipaliteRepository;
    private final PasswordEncoder passwordEncoder;
    private final CitoyenRepository citoyenRepository; // Ajoutez cette ligne

    @Override
    public void inscrireCitoyen(CitoyenInscriptionDTO dto) {
        if (utilisateurService.emailExists(dto.getEmail())) {
            throw new RuntimeException("Email déjà utilisé");
        }

        Municipalite municipalite = municipaliteRepository.findById(dto.getMunicipaliteId())
                .orElseThrow(() -> new RuntimeException("Municipalité introuvable"));

        Citoyen citoyen = new Citoyen();
        citoyen.setNom(dto.getNom());
        citoyen.setPrenom(dto.getPrenom());
        citoyen.setEmail(dto.getEmail());
        citoyen.setTelephone(dto.getTelephone());
        citoyen.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse()));
        citoyen.setMunicipaliteResidence(municipalite);

        utilisateurService.save(citoyen);
    }

    @Override
    public Optional<Citoyen> findByEmail(String email) {
        return citoyenRepository.findByEmailIgnoreCase(email);
    }

    @Override
    public Optional<Citoyen> findById(String id) {
        return citoyenRepository.findById(id);
    }
}