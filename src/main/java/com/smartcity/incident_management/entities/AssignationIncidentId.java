package com.smartcity.incident_management.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AssignationIncidentId implements Serializable {
    private String agentId;
    private String incidentId;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssignationIncidentId that = (AssignationIncidentId) o;
        return Objects.equals(agentId, that.agentId) &&
               Objects.equals(incidentId, that.incidentId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(agentId, incidentId);
    }
}