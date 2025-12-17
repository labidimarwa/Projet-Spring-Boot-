package com.smartcity.incident_management.services.incident;

import com.smartcity.incident_management.dto.DeclarationIncidentDTO;
import com.smartcity.incident_management.dto.DeclarationIncidentResponseDTO;
import com.smartcity.incident_management.dto.GeocodeResponseDTO;
import com.smartcity.incident_management.entities.Incident;
import com.smartcity.incident_management.entities.Citoyen;
import com.smartcity.incident_management.enums.StatutIncident;
import com.smartcity.incident_management.enums.PrioriteIncident;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface IncidentService {
 
 // Gestion des incidents
 Incident saveIncident(Incident incident);
 Optional<Incident> findIncidentById(String id);
 Incident getIncidentById(String id);
 List<Incident> getAllIncidents();
 List<Incident> getIncidentsByStatut(StatutIncident statut);
 List<Incident> getIncidentsByPriorite(PrioriteIncident priorite);
 List<Incident> getIncidentsByMunicipaliteAffectee(String municipaliteId);
 void deleteIncident(String id);
 
 // Déclarations d'incidents
 DeclarationIncidentResponseDTO declarerIncident(Long citoyenId, DeclarationIncidentDTO declarationDTO);
 List<DeclarationIncidentResponseDTO> getDeclarationsByCitoyen(Long citoyenId);
 DeclarationIncidentResponseDTO getDeclarationById(Long citoyenId, String incidentId);
 List<DeclarationIncidentResponseDTO> getDeclarationsByIncidentId(String incidentId);
 long countDeclarationsByCitoyen(Long citoyenId);
 
 // Recherche et géolocalisation
 List<GeocodeResponseDTO> searchLocation(String query);
 GeocodeResponseDTO reverseGeocode(Double lat, Double lng);
 
 // Statistiques
 long countAllIncidents();
 long countIncidentsByStatut(StatutIncident statut);
 long countIncidentsByPriorite(PrioriteIncident priorite);
 Map<String, Long> getIncidentsStatsByMunicipalite();
 Map<String, Long> getIncidentsStatsByDepartement();
 
 // Mise à jour des statuts
 Incident updateStatut(String incidentId, StatutIncident nouveauStatut);
 Incident updatePriorite(String incidentId, PrioriteIncident nouvellePriorite);
 Incident affecterAMunicipalite(String incidentId, String municipaliteId);
 
 // Recherche avancée
 List<Incident> searchIncidents(String keyword, String departementId, StatutIncident statut, 
                                PrioriteIncident priorite, Boolean estRegroupe, Integer affecteMunicipalite);
 
 // Regroupement d'incidents
 Incident regrouperIncidents(String incidentPrincipalId, List<String> incidentsSimilairesIds);
 List<Incident> findIncidentsSimilaires(Incident incident, double distanceMaxKm);
 
 // Notifications et assignations
 void notifierMunicipalite(String incidentId, String municipaliteId);
 void assignerAgent(String incidentId, Long agentId);
 
 // Métriques et rapports
 Map<String, Object> getMetricsDashboard();
 Map<String, Object> getTendanceIncidents(int jours);
}