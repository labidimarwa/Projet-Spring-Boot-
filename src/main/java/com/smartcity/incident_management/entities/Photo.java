package com.smartcity.incident_management.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "photos")
public class Photo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String nomFichier;
    
    @Column(nullable = false)
    private String cheminFichier;
    
    @Column(nullable = false)
    private String typeMime;
    
    @Column(nullable = false)
    private Long taille;
    
    @Column(nullable = false)
    private LocalDateTime dateUpload = LocalDateTime.now();
    
    // Correction : Utiliser @JoinColumns pour la clé composite
    @ManyToOne
    @JoinColumns({
        @JoinColumn(name = "citoyen_id", referencedColumnName = "citoyen_id"),
        @JoinColumn(name = "incident_id", referencedColumnName = "incident_id")
    })
    private DeclarationIncident declaration;
}