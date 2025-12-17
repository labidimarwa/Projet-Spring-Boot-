package com.smartcity.incident_management.services.incident;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcity.incident_management.dto.DeclarationIncidentDTO;
import com.smartcity.incident_management.dto.DeclarationIncidentResponseDTO;
import com.smartcity.incident_management.dto.GeocodeResponseDTO;
import com.smartcity.incident_management.entities.*;
import com.smartcity.incident_management.enums.PrioriteIncident;
import com.smartcity.incident_management.enums.StatutIncident;
import com.smartcity.incident_management.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeclarationIncidentServiceImpl implements DeclarationIncidentService {
 
    private final DeclarationIncidentRepository declarationRepository;
    private final IncidentRepository incidentRepository;
    private final CitoyenRepository citoyenRepository;
    private final PhotoRepository photoRepository;
    private final DepartementRepository departementRepository;
    private final ObjectMapper objectMapper;
    
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;
    
    @Value("${app.geocode.url:https://nominatim.openstreetmap.org}")
    private String geocodeUrl;
    
    @Override
    @Transactional
    public DeclarationIncidentResponseDTO declarerIncident(String citoyenId, DeclarationIncidentDTO declarationDTO) {
        log.info("Déclaration d'incident par le citoyen: {}", citoyenId);
        
        // 1. Vérifier si le citoyen existe
        Citoyen citoyen = citoyenRepository.findById(citoyenId)
            .orElseThrow(() -> new EntityNotFoundException("Citoyen non trouvé"));
        
        // 2. Vérifier si le département existe
        Departement departement = departementRepository.findById(declarationDTO.getDepartementId())
            .orElseThrow(() -> new EntityNotFoundException("Département non trouvé"));
        
        // 3. Rechercher des incidents similaires (même département, coordonnées proches)
        List<Incident> incidentsProches = incidentRepository.findIncidentsProches(
            departement.getId(), 
            declarationDTO.getLatitude(), 
            declarationDTO.getLongitude()
        );
        
        Incident incident;
        boolean nouveauIncident = true;
        
        if (!incidentsProches.isEmpty()) {
            // Trouver l'incident le plus similaire basé sur les déclarations existantes
            incident = trouverIncidentSimilaire(incidentsProches, declarationDTO);
            
            if (incident != null) {
                // Regrouper avec l'incident existant
                log.info("Regroupement avec incident existant: {}", incident.getId());
                nouveauIncident = false;
                
                // Ajouter une nouvelle déclaration à l'incident existant
                // On incrémente simplement le compteur pour l'incident
                incident.setNombreDeclarations(incident.getNombreDeclarations() + 1);
                incident.setDateDerniereDeclaration(LocalDateTime.now());
                incident.ajusterPrioriteSelonDeclarations();
                incidentRepository.save(incident);
            } else {
                incident = creerNouvelIncident(declarationDTO, departement);
            }
        } else {
            incident = creerNouvelIncident(declarationDTO, departement);
        }
        
        // 4. Créer la déclaration
        DeclarationIncident declaration = new DeclarationIncident(citoyen, incident);
        declaration.setTitre(declarationDTO.getTitre());
        declaration.setDescription(declarationDTO.getDescription());
        declaration.setCommentaire(declarationDTO.getCommentaire());
        
        // 5. Gérer les photos
        if (declarationDTO.getPhotos() != null && !declarationDTO.getPhotos().isEmpty()) {
            for (MultipartFile file : declarationDTO.getPhotos()) {
                if (!file.isEmpty() && !file.getOriginalFilename().isEmpty()) {
                    try {
                        String fileName = uploadPhoto(file);
                        Photo photo = new Photo();
                        photo.setNomFichier(file.getOriginalFilename());
                        photo.setCheminFichier(fileName);
                        photo.setTypeMime(file.getContentType());
                        photo.setTaille(file.getSize());
                        photo.setDeclaration(declaration);
                        declaration.ajouterPhoto(photo);
                    } catch (IOException e) {
                        log.error("Erreur lors de l'upload de la photo: {}", e.getMessage());
                    }
                }
            }
        }
        
        // 6. Sauvegarder la déclaration
        declaration = declarationRepository.save(declaration);
        
        // 7. Si c'est un nouvel incident, créer la première déclaration
        if (nouveauIncident) {
            incident.getDeclarations().add(declaration);
            incidentRepository.save(incident);
        }
        
        return convertToResponseDTO(declaration, incident);
    }
    
    private Incident creerNouvelIncident(DeclarationIncidentDTO dto, Departement departement) {
        Incident incident = new Incident();
        incident.setAdresse(dto.getAdresse());
        incident.setLatitude(dto.getLatitude());
        incident.setLongitude(dto.getLongitude());
        incident.setDepartement(departement);
        incident.setStatut(StatutIncident.SIGNALE);
        incident.setPriorite(PrioriteIncident.MOYENNE);
        incident.setDateCreation(LocalDateTime.now());
        incident.setDateDerniereDeclaration(LocalDateTime.now());
        incident.setNombreDeclarations(1);
        incident.setIdIncidentOriginal(UUID.randomUUID().toString());
        incident.setEstRegroupe(false);
        
        return incidentRepository.save(incident);
    }
    
    private Incident trouverIncidentSimilaire(List<Incident> incidents, DeclarationIncidentDTO nouvelleDeclaration) {
        final double DISTANCE_MAX = 0.01; // ~1.1 km à l'équateur
        
        return incidents.stream()
            .filter(i -> !i.getEstRegroupe())
            .min((i1, i2) -> {
                // Calculer la distance à la nouvelle déclaration
                double dist1 = calculerDistance(
                    i1.getLatitude(), i1.getLongitude(),
                    nouvelleDeclaration.getLatitude(), nouvelleDeclaration.getLongitude()
                );
                double dist2 = calculerDistance(
                    i2.getLatitude(), i2.getLongitude(),
                    nouvelleDeclaration.getLatitude(), nouvelleDeclaration.getLongitude()
                );
                
                // Vérifier la similarité basée sur les déclarations existantes
                boolean similar1 = sontSimilaires(i1, nouvelleDeclaration);
                boolean similar2 = sontSimilaires(i2, nouvelleDeclaration);
                
                // Priorité: d'abord la similarité, puis la distance
                if (similar1 && !similar2) return -1;
                if (!similar1 && similar2) return 1;
                return Double.compare(dist1, dist2);
            })
            .filter(i -> {
                double distance = calculerDistance(
                    i.getLatitude(), i.getLongitude(),
                    nouvelleDeclaration.getLatitude(), nouvelleDeclaration.getLongitude()
                );
                return distance < DISTANCE_MAX;
            })
            .orElse(null);
    }
    
    private boolean sontSimilaires(Incident incident, DeclarationIncidentDTO nouvelleDeclaration) {
        // Vérifier la similarité avec les déclarations existantes de cet incident
        if (incident.getDeclarations() == null || incident.getDeclarations().isEmpty()) {
            return false;
        }
        
        // Prendre la première déclaration pour comparaison
        DeclarationIncident premiereDeclaration = incident.getDeclarations().get(0);
        String titreExistant = premiereDeclaration.getTitre();
        String descriptionExistant = premiereDeclaration.getDescription();
        String nouveauTitre = nouvelleDeclaration.getTitre();
        String nouvelleDescription = nouvelleDeclaration.getDescription();
        
        // Vérifier la similarité des titres
        return sontTextesSimilaires(titreExistant, nouveauTitre) ||
               sontTextesSimilaires(descriptionExistant, nouvelleDescription);
    }
    
    private boolean sontTextesSimilaires(String texte1, String texte2) {
        if (texte1 == null || texte2 == null) return false;
        
        String t1 = texte1.toLowerCase().replaceAll("[^a-z0-9éèêàâôûïîç]", " ");
        String t2 = texte2.toLowerCase().replaceAll("[^a-z0-9éèêàâôûïîç]", " ");
        
        // Vérifier les mots-clés communs
        Set<String> mots1 = new HashSet<>(Arrays.asList(t1.split("\\s+")));
        Set<String> mots2 = new HashSet<>(Arrays.asList(t2.split("\\s+")));
        
        mots1.retainAll(mots2);
        
        // Si plus de 30% des mots sont communs, considérer comme similaire
        return !mots1.isEmpty() && mots1.size() >= Math.min(
            t1.split("\\s+").length, t2.split("\\s+").length) * 0.3;
    }
    
    private double calculerDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Rayon de la Terre en km
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
    
    @Override
    public List<DeclarationIncidentResponseDTO> getDeclarationsByCitoyen(String citoyenId) {
        List<DeclarationIncident> declarations = declarationRepository.findByCitoyenIdOrderByDateDesc(citoyenId);
        
        return declarations.stream()
            .map(decl -> convertToResponseDTO(decl, decl.getIncident()))
            .collect(Collectors.toList());
    }
    
    @Override
    public DeclarationIncidentResponseDTO getDeclarationById(String citoyenId, String incidentId) {
        DeclarationIncidentId id = new DeclarationIncidentId(citoyenId, incidentId);
        DeclarationIncident declaration = declarationRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Déclaration non trouvée"));
        
        return convertToResponseDTO(declaration, declaration.getIncident());
    }
    
    @Override
    public long countDeclarationsByCitoyen(String citoyenId) {
        return declarationRepository.countByCitoyenId(citoyenId);
    }
    
    @Override
    public List<GeocodeResponseDTO> searchLocation(String query) {
        try {
            String encodedQuery = java.net.URLEncoder.encode(query, "UTF-8");
            String url = geocodeUrl + "/search?q=" + encodedQuery + "&format=json&limit=10&countrycodes=tn&accept-language=fr";
            
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "SmartCityApp/1.0")
                .header("Accept", "application/json")
                .GET()
                .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() != 200) {
                log.error("Erreur API géocodage: {}", response.statusCode());
                return Collections.emptyList();
            }
            
            JsonNode results = objectMapper.readTree(response.body());
            
            List<GeocodeResponseDTO> locations = new ArrayList<>();
            
            if (results.isArray()) {
                for (JsonNode result : results) {
                    try {
                        GeocodeResponseDTO location = new GeocodeResponseDTO();
                        location.setDisplayName(result.get("display_name").asText());
                        location.setLatitude(Double.parseDouble(result.get("lat").asText()));
                        location.setLongitude(Double.parseDouble(result.get("lon").asText()));
                        location.setAddress(result.get("display_name").asText());
                        location.setType(result.has("type") ? result.get("type").asText() : "");
                        location.setImportance(result.has("importance") ? result.get("importance").asText() : "");
                        
                        if (result.has("boundingbox")) {
                            List<String> bbox = new ArrayList<>();
                            result.get("boundingbox").forEach(node -> bbox.add(node.asText()));
                            location.setBoundingbox(bbox);
                        }
                        
                        locations.add(location);
                    } catch (Exception e) {
                        log.warn("Erreur lors du parsing d'un résultat de géocodage: {}", e.getMessage());
                    }
                }
            }
            
            return locations;
            
        } catch (Exception e) {
            log.error("Erreur lors de la recherche de localisation: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
    
    @Override
    public GeocodeResponseDTO reverseGeocode(Double latitude, Double longitude) {
        try {
            String url = geocodeUrl + "/reverse?lat=" + latitude + "&lon=" + longitude + 
                        "&format=json&zoom=18&accept-language=fr";
            
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "SmartCityApp/1.0")
                .header("Accept", "application/json")
                .GET()
                .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() != 200) {
                log.error("Erreur API géocodage inverse: {}", response.statusCode());
                return new GeocodeResponseDTO("Erreur de géocodage", latitude, longitude, 
                                             "Impossible de récupérer l'adresse", "", "", null);
            }
            
            JsonNode result = objectMapper.readTree(response.body());
            
            GeocodeResponseDTO location = new GeocodeResponseDTO();
            location.setDisplayName(result.get("display_name").asText());
            location.setLatitude(latitude);
            location.setLongitude(longitude);
            location.setAddress(result.get("display_name").asText());
            
            return location;
            
        } catch (Exception e) {
            log.error("Erreur lors du géocodage inverse: {}", e.getMessage());
            return new GeocodeResponseDTO("Localisation inconnue", latitude, longitude, 
                                         "Adresse non disponible", "", "", null);
        }
    }
    
    @Override
    public List<GeocodeResponseDTO> geocodeAddress(String address) {
        return searchLocation(address);
    }
    
    private String uploadPhoto(MultipartFile file) throws IOException {
        // Créer le répertoire s'il n'existe pas
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Nettoyer le nom de fichier
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            originalFilename = "photo.jpg";
        }
        
        // Générer un nom de fichier unique
        String safeFilename = originalFilename.replaceAll("[^a-zA-Z0-9.-]", "_");
        String fileName = UUID.randomUUID().toString() + "_" + safeFilename;
        Path filePath = uploadPath.resolve(fileName);
        
        // Sauvegarder le fichier
        Files.copy(file.getInputStream(), filePath);
        
        return fileName;
    }
    
    private DeclarationIncidentResponseDTO convertToResponseDTO(DeclarationIncident declaration, Incident incident) {
        DeclarationIncidentResponseDTO dto = new DeclarationIncidentResponseDTO();
        dto.setIncidentId(incident.getId());
        dto.setTitre(declaration.getTitre());
        dto.setDescription(declaration.getDescription());
        dto.setAdresse(incident.getAdresse());
        dto.setLatitude(incident.getLatitude());
        dto.setLongitude(incident.getLongitude());
        dto.setCommentaire(declaration.getCommentaire());
        dto.setDateDeclaration(declaration.getDateDeclaration());
        dto.setStatut(incident.getStatut());
        dto.setPriorite(incident.getPriorite());
        dto.setNombreDeclarations(incident.getNombreDeclarations());
        dto.setEstRegroupe(incident.getEstRegroupe());
        
        if (incident.getDepartement() != null) {
            dto.setDepartementNom(incident.getDepartement().getNom());
        }
        
        // Convertir les photos
        if (declaration.getPhotos() != null && !declaration.getPhotos().isEmpty()) {
            List<DeclarationIncidentResponseDTO.PhotoDTO> photoDTOs = declaration.getPhotos().stream()
                .map(photo -> {
                    DeclarationIncidentResponseDTO.PhotoDTO photoDTO = new DeclarationIncidentResponseDTO.PhotoDTO();
                    photoDTO.setId(photo.getId());
                    photoDTO.setNomFichier(photo.getNomFichier());
                    photoDTO.setUrl("/uploads/" + photo.getCheminFichier());
                    photoDTO.setDateUpload(photo.getDateUpload());
                    return photoDTO;
                })
                .collect(Collectors.toList());
            dto.setPhotos(photoDTOs);
        } else {
            dto.setPhotos(Collections.emptyList());
        }
        
        return dto;
    }
}