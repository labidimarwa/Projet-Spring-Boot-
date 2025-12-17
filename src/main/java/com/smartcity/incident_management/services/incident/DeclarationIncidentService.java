package com.smartcity.incident_management.services.incident;



import com.smartcity.incident_management.dto.DeclarationIncidentDTO;
import com.smartcity.incident_management.dto.DeclarationIncidentResponseDTO;
import com.smartcity.incident_management.dto.GeocodeResponseDTO;
import java.util.List;

public interface DeclarationIncidentService {
 
 DeclarationIncidentResponseDTO declarerIncident(String citoyenId, DeclarationIncidentDTO declarationDTO);
 
 List<DeclarationIncidentResponseDTO> getDeclarationsByCitoyen(String citoyenId);
 
 DeclarationIncidentResponseDTO getDeclarationById(String citoyenId, String incidentId);
 
 long countDeclarationsByCitoyen(String citoyenId);
 
 List<GeocodeResponseDTO> searchLocation(String query);
 
 GeocodeResponseDTO reverseGeocode(Double latitude, Double longitude);
 
 List<GeocodeResponseDTO> geocodeAddress(String address);
}