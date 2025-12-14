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
public class DeclarationIncidentId implements Serializable {
    private String citoyenId;
    private String incidentId;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeclarationIncidentId that = (DeclarationIncidentId) o;
        return Objects.equals(citoyenId, that.citoyenId) &&
               Objects.equals(incidentId, that.incidentId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(citoyenId, incidentId);
    }
}