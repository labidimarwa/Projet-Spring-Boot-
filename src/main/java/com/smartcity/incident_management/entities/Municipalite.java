package com.smartcity.incident_management.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "municipalites")
public class Municipalite {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String nom;
    
    @Column(nullable = false)
    private String adresse;
    
    @Column(nullable = false)
    private Double latitude;
    
    @Column(nullable = false)
    private Double longitude;
    
    @OneToOne(mappedBy = "municipalite", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private DetailMunicipalite detailMunicipalite;
    
    @OneToOne(mappedBy = "municipaliteAdmin", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private AdminMunicipalite adminMunicipalite;
    
    @ManyToOne
    @JoinColumn(name = "governat_id", nullable = false)
    private Gouvernorat gouvernorat;
    
    
    
    @OneToMany(mappedBy = "municipalite", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AgentMunicipalite> agents = new ArrayList<>();
    
    
    @OneToMany(mappedBy = "municipaliteResidence", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Utilisateur> utilisateurs = new ArrayList<>();
    
    
    
}