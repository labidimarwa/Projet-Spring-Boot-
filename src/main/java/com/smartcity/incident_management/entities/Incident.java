package com.smartcity.incident_management.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.smartcity.incident_management.enums.PrioriteIncident;
import com.smartcity.incident_management.enums.StatutIncident;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "incidents")
public class Incident {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(nullable = false, length = 2000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutIncident statut = StatutIncident.SIGNALE;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrioriteIncident priorite = PrioriteIncident.MOYENNE;
    
    @Column(nullable = false)
    private String adresse;
    
    @Column(nullable = false)
    private Double latitude;
    
    @Column(nullable = false)
    private Double longitude;
    
    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime dateDerniereDeclaration = LocalDateTime.now();
    
    private LocalDateTime datePriseEnCharge;
    
    private LocalDateTime dateResolution;
    
    private LocalDateTime dateCloture;
    
    @Column(nullable = false)
    private Integer nombreDeclarations = 1;
    
    @Column(nullable = false)
    private String idIncidentOriginal; // Pour regrouper les incidents similaires
    
    @Column(nullable = false)
    private Boolean estRegroupe = false;
    
    @ManyToOne
    @JoinColumn(name = "departement_id", nullable = false)
    private Departement departement;
    
    @OneToMany(mappedBy = "incident", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Photo> photos = new ArrayList<>();
    
    @OneToMany(mappedBy = "incident", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeclarationIncident> declarations = new ArrayList<>();
    
    @OneToMany(mappedBy = "incident", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssignationIncident> assignations = new ArrayList<>();
    
    @OneToMany(mappedBy = "incident", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notification> notifications = new ArrayList<>();
    
    // Méthode pour regrouper un incident similaire
    public void regrouperIncident(Incident incidentSimilaire) {
        if (!this.estRegroupe && !incidentSimilaire.estRegroupe) {
            // Transférer les déclarations
            for (DeclarationIncident declaration : incidentSimilaire.getDeclarations()) {
                declaration.setIncident(this);
                this.declarations.add(declaration);
            }
            
            // Transférer les photos
            this.photos.addAll(incidentSimilaire.getPhotos());
            
            // Mettre à jour le compteur
            this.nombreDeclarations += incidentSimilaire.getNombreDeclarations();
            
            // Marquer l'incident similaire comme regroupé
            incidentSimilaire.setEstRegroupe(true);
            incidentSimilaire.setIdIncidentOriginal(this.id);
            
            // Mettre à jour la date de dernière déclaration
            this.dateDerniereDeclaration = LocalDateTime.now();
            
            // Ajuster la priorité si nécessaire
            ajusterPrioriteSelonDeclarations();
        }
    }
    
    // Méthode pour ajuster la priorité selon le nombre de déclarations
    public void ajusterPrioriteSelonDeclarations() {
        if (this.nombreDeclarations >= 10) {
            this.priorite = PrioriteIncident.URGENTE;
        } else if (this.nombreDeclarations >= 5) {
            this.priorite = PrioriteIncident.HAUTE;
        } else if (this.nombreDeclarations >= 3) {
            this.priorite = PrioriteIncident.MOYENNE;
        } else {
            this.priorite = PrioriteIncident.BASSE;
        }
    }
    
    // Méthode pour ajouter une nouvelle déclaration
    public void ajouterDeclaration(Citoyen citoyen) {
        DeclarationIncident declaration = new DeclarationIncident(citoyen, this);
        this.declarations.add(declaration);
        this.nombreDeclarations++;
        this.dateDerniereDeclaration = LocalDateTime.now();
        ajusterPrioriteSelonDeclarations();
    }
}