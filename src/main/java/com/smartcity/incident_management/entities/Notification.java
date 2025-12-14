package com.smartcity.incident_management.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

import com.smartcity.incident_management.enums.TypeNotification;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(nullable = false, length = 1000)
    private String contenu;
    
    @Column(nullable = false)
    private LocalDateTime dateEnvoi = LocalDateTime.now();
    
    @Column(nullable = false)
    private Boolean estLu = false;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeNotification type;
    
    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur destinataire;
    
    @ManyToOne
    @JoinColumn(name = "incident_id")
    private Incident incident;
}