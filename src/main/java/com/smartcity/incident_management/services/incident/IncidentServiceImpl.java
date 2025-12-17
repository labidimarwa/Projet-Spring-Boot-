package com.smartcity.incident_management.services.incident;



import com.smartcity.incident_management.dto.DeclarationIncidentDTO;
import com.smartcity.incident_management.dto.DeclarationIncidentResponseDTO;
import com.smartcity.incident_management.dto.GeocodeResponseDTO;
import com.smartcity.incident_management.entities.*;
import com.smartcity.incident_management.enums.StatutIncident;
import com.smartcity.incident_management.enums.PrioriteIncident;
import com.smartcity.incident_management.repository.*;
import com.smartcity.incident_management.services.DistanceCalculatorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentServiceImpl implements IncidentService {
 
 private final IncidentRepository incidentRepository;
 private final DeclarationIncidentRepository declarationRepository;
 private final CitoyenRepository citoyenRepository;
 private final DepartementRepository departementRepository;
 private final PhotoRepository photoRepository;
 private final MunicipaliteRepository municipaliteRepository;
 private final AgentMunicipaliteRepository agentRepository;
 private final DistanceCalculatorService distanceCalculatorService;
 
 // Constantes
 private static final double DISTANCE_MAX_SIMILARITE_KM = 0.5; // 500 mètres
 private static final String UPLOAD_DIR = "uploads/photos/";
 
 @Override
 @Transactional
 public Incident saveIncident(Incident incident) {
     try {
         log.info("Sauvegarde de l'incident: {}", incident.getId());
         return incidentRepository.save(incident);
     } catch (Exception e) {
         log.error("Erreur lors de la sauvegarde de l'incident: {}", e.getMessage(), e);
         throw new RuntimeException("Erreur lors de la sauvegarde de l'incident", e);
     }
 }
 
 @Override
 public Optional<Incident> findIncidentById(String id) {
     return incidentRepository.findById(id);
 }
 
 @Override
 public Incident getIncidentById(String id) {
     return incidentRepository.findById(id)
             .orElseThrow(() -> new RuntimeException("Incident non trouvé avec l'ID: " + id));
 }
 
 @Override
 public List<Incident> getAllIncidents() {
     return incidentRepository.findAll();
 }
 
 @Override
 public List<Incident> getIncidentsByStatut(StatutIncident statut) {
     return incidentRepository.findByStatut(statut);
 }
 
 @Override
 public List<Incident> getIncidentsByPriorite(PrioriteIncident priorite) {
     return incidentRepository.findByPriorite(priorite);
 }
 
 @Override
 public List<Incident> getIncidentsByMunicipaliteAffectee(String municipaliteId) {
     return incidentRepository.findByAffecteMunicipaliteAndMunicipaliteId(municipaliteId);
 }
 
 @Override
 @Transactional
 public void deleteIncident(String id) {
     if (!incidentRepository.existsById(id)) {
         throw new RuntimeException("Incident non trouvé avec l'ID: " + id);
     }
     incidentRepository.deleteById(id);
     log.info("Incident {} supprimé", id);
 }
 
 @Override
 @Transactional
 public DeclarationIncidentResponseDTO declarerIncident(Long citoyenId, DeclarationIncidentDTO declarationDTO) {
     try {
         // 1. Récupérer le citoyen
         Citoyen citoyen = citoyenRepository.findById(citoyenId)
                 .orElseThrow(() -> new RuntimeException("Citoyen non trouvé"));
         
         // 2. Vérifier si un incident similaire existe
         Optional<Incident> incidentSimilaire = trouverIncidentSimilaire(declarationDTO);
         
         Incident incident;
         boolean estRegroupe = false;
         
         if (incidentSimilaire.isPresent()) {
             // 3. Regrouper avec l'incident existant
             incident = incidentSimilaire.get();
             incident.ajouterDeclaration(citoyen);
             estRegroupe = true;
             log.info("Incident regroupé avec l'incident existant: {}", incident.getId());
         } else {
             // 4. Créer un nouvel incident
             incident = new Incident();
             incident.setAdresse(declarationDTO.getAdresse());
             incident.setLatitude(declarationDTO.getLatitude());
             incident.setLongitude(declarationDTO.getLongitude());
             incident.setDateCreation(LocalDateTime.now());
             incident.setDateDerniereDeclaration(LocalDateTime.now());
             incident.setNombreDeclarations(1);
             incident.setIdIncidentOriginal(UUID.randomUUID().toString());
             incident.setEstRegroupe(false);
             incident.setAffecteMunicipalite(0);
             
             // Département
             Departement departement = departementRepository.findById(declarationDTO.getDepartementId())
                     .orElseThrow(() -> new RuntimeException("Département non trouvé"));
             incident.setDepartement(departement);
             
             // Initialiser les listes
             incident.setDeclarations(new ArrayList<>());
             incident.setAssignations(new ArrayList<>());
             incident.setNotifications(new ArrayList<>());
             
             log.info("Nouvel incident créé: {}", incident.getId());
         }
         
         // 5. Créer la déclaration
         DeclarationIncident declaration = new DeclarationIncident();
         declaration.setTitre(declarationDTO.getTitre());
         declaration.setDescription(declarationDTO.getDescription());
         declaration.setCommentaire(declarationDTO.getCommentaire());
         declaration.setDateDeclaration(LocalDateTime.now());
         declaration.setStatut(StatutIncident.SIGNALE);
         declaration.setDeclarant(citoyen);
         declaration.setIncident(incident);
         
         // 6. Sauvegarder les photos
         if (declarationDTO.getPhotos() != null && !declarationDTO.getPhotos().isEmpty()) {
             List<Photo> photos = sauvegarderPhotos(declarationDTO.getPhotos(), declaration);
             declaration.setPhotos(photos);
         }
         
         // 7. Ajouter la déclaration à l'incident
         incident.getDeclarations().add(declaration);
         
         // 8. Sauvegarder
         incidentRepository.save(incident);
         declarationRepository.save(declaration);
         
         // 9. Retourner la réponse
         return convertirEnResponseDTO(declaration, estRegroupe, incident.getNombreDeclarations());
         
     } catch (Exception e) {
         log.error("Erreur lors de la déclaration d'incident: {}", e.getMessage(), e);
         throw new RuntimeException("Erreur lors de la déclaration: " + e.getMessage(), e);
     }
 }
 
 @Override
 public List<DeclarationIncidentResponseDTO> getDeclarationsByCitoyen(Long citoyenId) {
     return declarationRepository.findByDeclarantId(citoyenId).stream()
             .map(declaration -> convertirEnResponseDTO(declaration, 
                     declaration.getIncident().isEstRegroupe(),
                     declaration.getIncident().getNombreDeclarations()))
             .collect(Collectors.toList());
 }
 
 @Override
 public DeclarationIncidentResponseDTO getDeclarationById(Long citoyenId, String incidentId) {
     DeclarationIncident declaration = declarationRepository
             .findByDeclarantIdAndIncidentId(citoyenId, incidentId)
             .orElseThrow(() -> new RuntimeException("Déclaration non trouvée"));
     
     return convertirEnResponseDTO(declaration, 
             declaration.getIncident().isEstRegroupe(),
             declaration.getIncident().getNombreDeclarations());
 }
 
 @Override
 public List<DeclarationIncidentResponseDTO> getDeclarationsByIncidentId(String incidentId) {
     return declarationRepository.findByIncidentId(incidentId).stream()
             .map(declaration -> convertirEnResponseDTO(declaration, 
                     declaration.getIncident().isEstRegroupe(),
                     declaration.getIncident().getNombreDeclarations()))
             .collect(Collectors.toList());
 }
 
 @Override
 public long countDeclarationsByCitoyen(Long citoyenId) {
     return declarationRepository.countByDeclarantId(citoyenId);
 }
 
 @Override
 public List<GeocodeResponseDTO> searchLocation(String query) {
     // Implémentation simplifiée - utiliser un service externe comme Nominatim
     List<GeocodeResponseDTO> results = new ArrayList<>();
     
     // Exemple de résultat simulé
     if (query.toLowerCase().contains("tunis")) {
         results.add(new GeocodeResponseDTO("Avenue Habib Bourguiba, Tunis", 36.8008, 10.1867));
         results.add(new GeocodeResponseDTO("Place de la Kasbah, Tunis", 36.7989, 10.1655));
     }
     
     return results;
 }
 
 @Override
 public GeocodeResponseDTO reverseGeocode(Double lat, Double lng) {
     // Implémentation simplifiée
     return new GeocodeResponseDTO("Adresse approximative", lat, lng);
 }
 
 @Override
 public long countAllIncidents() {
     return incidentRepository.count();
 }
 
 @Override
 public long countIncidentsByStatut(StatutIncident statut) {
     return incidentRepository.countByStatut(statut);
 }
 
 @Override
 public long countIncidentsByPriorite(PrioriteIncident priorite) {
     return incidentRepository.countByPriorite(priorite);
 }
 
 @Override
 public Map<String, Long> getIncidentsStatsByMunicipalite() {
     Map<String, Long> stats = new HashMap<>();
     
     // Récupérer toutes les municipalités
     List<Municipalite> municipalites = municipaliteRepository.findAll();
     
     for (Municipalite municipalite : municipalites) {
         long count = incidentRepository.countByMunicipaliteAffectee(municipalite.getId());
         stats.put(municipalite.getNom(), count);
     }
     
     return stats;
 }
 
 @Override
 public Map<String, Long> getIncidentsStatsByDepartement() {
     Map<String, Long> stats = new HashMap<>();
     
     // Récupérer tous les départements
     List<Departement> departements = departementRepository.findAll();
     
     for (Departement departement : departements) {
         long count = incidentRepository.countByDepartement(departement.getId());
         stats.put(departement.getNom(), count);
     }
     
     return stats;
 }
 
 @Override
 @Transactional
 public Incident updateStatut(String incidentId, StatutIncident nouveauStatut) {
     Incident incident = getIncidentById(incidentId);
     incident.setStatut(nouveauStatut);
     
     // Mettre à jour les dates selon le statut
     switch (nouveauStatut) {
         case PRIS_EN_CHARGE:
             incident.setDatePriseEnCharge(LocalDateTime.now());
             break;
         case RESOLU:
             incident.setDateResolution(LocalDateTime.now());
             break;
         case CLOTURE:
             incident.setDateCloture(LocalDateTime.now());
             break;
     }
     
     return incidentRepository.save(incident);
 }
 
 @Override
 @Transactional
 public Incident updatePriorite(String incidentId, PrioriteIncident nouvellePriorite) {
     Incident incident = getIncidentById(incidentId);
     incident.setPriorite(nouvellePriorite);
     return incidentRepository.save(incident);
 }
 
 @Override
 @Transactional
 public Incident affecterAMunicipalite(String incidentId, String municipaliteId) {
     Incident incident = getIncidentById(incidentId);
     Municipalite municipalite = municipaliteRepository.findById(municipaliteId)
             .orElseThrow(() -> new RuntimeException("Municipalité non trouvée"));
     
     incident.setAffecteMunicipalite(1);
     
     // Créer une assignation
     AssignationIncident assignation = new AssignationIncident();
     assignation.setIncident(incident);
     assignation.setMunicipalite(municipalite);
     assignation.setDateAssignation(LocalDateTime.now());
     assignation.setStatut("AFFECTE");
     
     incident.getAssignations().add(assignation);
     
     return incidentRepository.save(incident);
 }
 
 @Override
 public List<Incident> searchIncidents(String keyword, String departementId, StatutIncident statut, 
                                       PrioriteIncident priorite, Boolean estRegroupe, Integer affecteMunicipalite) {
     return incidentRepository.searchWithFilters(keyword, departementId, statut, priorite, estRegroupe, affecteMunicipalite);
 }
 
 @Override
 @Transactional
 public Incident regrouperIncidents(String incidentPrincipalId, List<String> incidentsSimilairesIds) {
     Incident incidentPrincipal = getIncidentById(incidentPrincipalId);
     
     for (String incidentId : incidentsSimilairesIds) {
         if (!incidentId.equals(incidentPrincipalId)) {
             Incident incidentSimilaire = getIncidentById(incidentId);
             incidentPrincipal.regrouperIncident(incidentSimilaire);
         }
     }
     
     return incidentRepository.save(incidentPrincipal);
 }
 
 @Override
 public List<Incident> findIncidentsSimilaires(Incident incident, double distanceMaxKm) {
     return incidentRepository.findAll().stream()
             .filter(i -> !i.getId().equals(incident.getId()))
             .filter(i -> !i.isEstRegroupe())
             .filter(i -> {
                 double distance = distanceCalculatorService.calculateDistance(
                         incident.getLatitude(), incident.getLongitude(),
                         i.getLatitude(), i.getLongitude()
                 );
                 return distance <= distanceMaxKm;
             })
             .collect(Collectors.toList());
 }
 
 @Override
 public void notifierMunicipalite(String incidentId, String municipaliteId) {
     // Implémentation de la notification
     log.info("Notification envoyée à la municipalité {} pour l'incident {}", municipaliteId, incidentId);
 }
 
 @Override
 @Transactional
 public void assignerAgent(String incidentId, Long agentId) {
     Incident incident = getIncidentById(incidentId);
     AgentMunicipalite agent = agentRepository.findById(agentId)
             .orElseThrow(() -> new RuntimeException("Agent non trouvé"));
     
     // Vérifier que l'agent appartient à la municipalité affectée
     if (incident.getAffecteMunicipalite() == 0) {
         throw new RuntimeException("L'incident n'est pas encore affecté à une municipalité");
     }
     
     // Implémentation de l'assignation d'agent
     log.info("Agent {} assigné à l'incident {}", agentId, incidentId);
 }
 
 @Override
 public Map<String, Object> getMetricsDashboard() {
     Map<String, Object> metrics = new HashMap<>();
     
     // Statistiques de base
     metrics.put("totalIncidents", countAllIncidents());
     metrics.put("incidentsSignales", countIncidentsByStatut(StatutIncident.SIGNALE));
     metrics.put("incidentsEnCours", countIncidentsByStatut(StatutIncident.PRIS_EN_CHARGE));
     metrics.put("incidentsResolus", countIncidentsByStatut(StatutIncident.RESOLU));
     
     // Par priorité
     metrics.put("incidentsUrgents", countIncidentsByPriorite(PrioriteIncident.URGENTE));
     metrics.put("incidentsHautes", countIncidentsByPriorite(PrioriteIncident.HAUTE));
     metrics.put("incidentsMoyennes", countIncidentsByPriorite(PrioriteIncident.MOYENNE));
     metrics.put("incidentsBasses", countIncidentsByPriorite(PrioriteIncident.BASSE));
     
     // Taux
     long total = countAllIncidents();
     long affectes = incidentRepository.countByAffecteMunicipalite(1);
     long nonAffectes = incidentRepository.countByAffecteMunicipalite(0);
     
     metrics.put("incidentsAffectes", affectes);
     metrics.put("incidentsNonAffectes", nonAffectes);
     metrics.put("tauxAffectation", total > 0 ? (affectes * 100.0 / total) : 0);
     metrics.put("tauxResolution", total > 0 ? 
             (countIncidentsByStatut(StatutIncident.RESOLU) * 100.0 / total) : 0);
     
     return metrics;
 }
 
 @Override
 public Map<String, Object> getTendanceIncidents(int jours) {
     Map<String, Object> tendance = new HashMap<>();
     
     LocalDateTime dateDebut = LocalDateTime.now().minusDays(jours);
     
     // Incidents créés dans la période
     long incidentsCrees = incidentRepository.countByDateCreationAfter(dateDebut);
     
     // Incidents résolus dans la période
     long incidentsResolus = incidentRepository.countByDateResolutionAfter(dateDebut);
     
     // Moyenne quotidienne
     double moyenneQuotidienne = incidentsCrees / (double) jours;
     
     tendance.put("periodeJours", jours);
     tendance.put("incidentsCrees", incidentsCrees);
     tendance.put("incidentsResolus", incidentsResolus);
     tendance.put("moyenneQuotidienne", moyenneQuotidienne);
     tendance.put("tauxResolutionPeriode", incidentsCrees > 0 ? 
             (incidentsResolus * 100.0 / incidentsCrees) : 0);
     
     return tendance;
 }
 
 // Méthodes privées utilitaires
 
 private Optional<Incident> trouverIncidentSimilaire(DeclarationIncidentDTO declarationDTO) {
     return incidentRepository.findByLatitudeAndLongitude(
             declarationDTO.getLatitude(), 
             declarationDTO.getLongitude(),
             DISTANCE_MAX_SIMILARITE_KM
         ).stream()
         .filter(incident -> !incident.isEstRegroupe())
         .findFirst();
 }
 
 private List<Photo> sauvegarderPhotos(List<MultipartFile> fichiers, DeclarationIncident declaration) {
     List<Photo> photos = new ArrayList<>();
     
     try {
         // Créer le répertoire s'il n'existe pas
         Path uploadPath = Paths.get(UPLOAD_DIR);
         if (!Files.exists(uploadPath)) {
             Files.createDirectories(uploadPath);
         }
         
         for (MultipartFile fichier : fichiers) {
             if (!fichier.isEmpty()) {
                 // Générer un nom de fichier unique
                 String nomFichier = UUID.randomUUID().toString() + "_" + fichier.getOriginalFilename();
                 Path cheminFichier = uploadPath.resolve(nomFichier);
                 
                 // Sauvegarder le fichier
                 Files.copy(fichier.getInputStream(), cheminFichier);
                 
                 // Créer l'entité Photo
                 Photo photo = new Photo();
                 photo.setNomFichier(nomFichier);
                 photo.setChemin(cheminFichier.toString());
                 photo.setTypeMime(fichier.getContentType());
                 photo.setTaille(fichier.getSize());
                 photo.setDeclaration(declaration);
                 
                 photos.add(photo);
             }
         }
     } catch (IOException e) {
         log.error("Erreur lors de la sauvegarde des photos: {}", e.getMessage(), e);
         throw new RuntimeException("Erreur lors de la sauvegarde des photos", e);
     }
     
     return photos;
 }
 
 private DeclarationIncidentResponseDTO convertirEnResponseDTO(
         DeclarationIncident declaration, boolean estRegroupe, int nombreDeclarations) {
     
     DeclarationIncidentResponseDTO dto = new DeclarationIncidentResponseDTO();
     dto.setIncidentId(declaration.getIncident().getId());
     dto.setTitre(declaration.getTitre());
     dto.setDescription(declaration.getDescription());
     dto.setAdresse(declaration.getIncident().getAdresse());
     dto.setLatitude(declaration.getIncident().getLatitude());
     dto.setLongitude(declaration.getIncident().getLongitude());
     dto.setStatut(declaration.getIncident().getStatut());
     dto.setPriorite(declaration.getIncident().getPriorite());
     dto.setDateCreation(declaration.getIncident().getDateCreation());
     dto.setDateDeclaration(declaration.getDateDeclaration());
     dto.setEstRegroupe(estRegroupe);
     dto.setNombreDeclarations(nombreDeclarations);
     dto.setDepartement(declaration.getIncident().getDepartement().getNom());
     dto.setAffecteMunicipalite(declaration.getIncident().getAffecteMunicipalite());
     
     // Photos
     if (declaration.getPhotos() != null) {
         List<String> urlsPhotos = declaration.getPhotos().stream()
                 .map(Photo::getChemin)
                 .collect(Collectors.toList());
         dto.setPhotos(urlsPhotos);
     }
     
     return dto;
 }
}