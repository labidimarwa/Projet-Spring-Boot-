package com.smartcity.incident_management.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "assignations_incident")
@IdClass(AssignationIncidentId.class)
public class AssignationIncident {
    
    @Id
    @Column(name = "agent_id")
    private String agentId;
    
    @Id
    @Column(name = "incident_id")
    private String incidentId;
    
    @Column(nullable = false)
    private LocalDateTime dateAssignation = LocalDateTime.now();
    
    private String commentaireAssignation;
    
    @ManyToOne
    @JoinColumn(name = "agent_id", insertable = false, updatable = false)
    private AgentMunicipalite agentAssigne;
    
    @ManyToOne
    @JoinColumn(name = "incident_id", insertable = false, updatable = false)
    private Incident incident;
    
    // Constructeurs
    public AssignationIncident(AgentMunicipalite agentAssigne, Incident incident) {
        this.agentId = agentAssigne.getId();
        this.incidentId = incident.getId();
        this.agentAssigne = agentAssigne;
        this.incident = incident;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssignationIncident that = (AssignationIncident) o;
        return Objects.equals(agentId, that.agentId) &&
               Objects.equals(incidentId, that.incidentId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(agentId, incidentId);
    }
}