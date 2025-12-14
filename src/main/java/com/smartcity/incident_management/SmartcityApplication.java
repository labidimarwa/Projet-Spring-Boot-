package com.smartcity.incident_management;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.smartcity.incident_management.entities.Gouvernorat;
import com.smartcity.incident_management.repository.GouvernoratRepository;
import com.smartcity.incident_management.services.UtilisateurService;
import java.util.List;
@SpringBootApplication
public class SmartcityApplication implements CommandLineRunner {
	
    private final UtilisateurService utilisateurService;
	
    @Autowired
    public SmartcityApplication(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @Autowired
    private GouvernoratRepository gouvernoratRepository;
    
    
    
    @Override
    public void run(String... args) {
        if (gouvernoratRepository.count() == 0) {
            List<String> noms = List.of(
                "Tunis", "Ariana", "Ben Arous", "Manouba",
                "Nabeul", "Zaghouan", "Bizerte", "Béja", "Jendouba",
                "Kef", "Siliana", "Kairouan", "Kasserine", "Sidi Bouzid",
                "Sousse", "Monastir", "Mahdia", "Sfax",
                "Gabès", "Médenine", "Tataouine", "Gafsa",
                "Tozeur", "Kebili"
            );

            noms.forEach(nom -> {
                Gouvernorat g = new Gouvernorat();
                g.setNom(nom);
                gouvernoratRepository.save(g);
            });

            System.out.println("📌 Gouvernorats insérés avec succès !");
        }
    }
    
    
    
	

	public static void main(String[] args) {
		SpringApplication.run(SmartcityApplication.class, args);
	}
	
	  @PostConstruct
	    public void init() {
	        System.out.println("🚀 Démarrage de l'application - Vérification du compte admin...");
	        utilisateurService.initialiserAdminParDefaut();
	        System.out.println("✅ Initialisation terminée");
	    }

}
