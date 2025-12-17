package com.smartcity.incident_management.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "declarations_incident")
@IdClass(DeclarationIncidentId.class)
public class DeclarationIncident {
    
    @Id
    @Column(name = "citoyen_id")
    private String citoyenId;
    
    @Id
    @Column(name = "incident_id")
    private String incidentId;
    
    @Column(nullable = false)
    private LocalDateTime dateDeclaration = LocalDateTime.now();
    
    @Column(length = 500)
    private String commentaire; // Commentaire optionnel du citoyen
    
    
    @Column(nullable = false)
    private String titre;
    
    @Column(nullable = false, length = 2000)
    private String description;
    
    
    
    
    
    
    
    
    
    @ManyToOne
    @JoinColumn(name = "citoyen_id", insertable = false, updatable = false)
    private Citoyen declarant;
    
    @ManyToOne
    @JoinColumn(name = "incident_id", insertable = false, updatable = false)
    private Incident incident;
    
    // AJOUTER CETTE RELATION
    @OneToMany(mappedBy = "declaration", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Photo> photos = new ArrayList<>();
    
    // Constructeurs
    public DeclarationIncident(Citoyen declarant, Incident incident) {
        this.citoyenId = declarant.getId();
        this.incidentId = incident.getId();
        this.declarant = declarant;
        this.incident = incident;
    }
    
    // Méthode pour ajouter une photo
    public void ajouterPhoto(Photo photo) {
        photo.setDeclaration(this);
        this.photos.add(photo);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeclarationIncident that = (DeclarationIncident) o;
        return Objects.equals(citoyenId, that.citoyenId) &&
               Objects.equals(incidentId, that.incidentId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(citoyenId, incidentId);
    }
}