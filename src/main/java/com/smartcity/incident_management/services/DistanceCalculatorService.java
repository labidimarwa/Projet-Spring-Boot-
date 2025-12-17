// DistanceCalculatorService.java
package com.smartcity.incident_management.services;

import com.smartcity.incident_management.entities.Incident;
import com.smartcity.incident_management.entities.Municipalite;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DistanceCalculatorService {
    
    // Constante pour le rayon de la Terre en km
    private static final double EARTH_RADIUS_KM = 6371.0;
    
    /**
     * Calcule la distance entre deux points géographiques (formule de Haversine)
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }
    
    /**
     * Trouve les municipalités les plus proches d'un incident
     */
    public List<MunicipaliteRecommandationDTO> findClosestMunicipalities(
            Incident incident, 
            List<Municipalite> municipalites, 
            int limit) {
        
        List<MunicipaliteRecommandationDTO> recommendations = new ArrayList<>();
        
        for (Municipalite municipalite : municipalites) {
            double distance = calculateDistance(
                incident.getLatitude(),
                incident.getLongitude(),
                municipalite.getLatitude(),
                municipalite.getLongitude()
            );
            
            MunicipaliteRecommandationDTO dto = new MunicipaliteRecommandationDTO();
            dto.setMunicipalite(municipalite);
            dto.setDistance(distance);
            dto.setScore(calculateScore(distance, municipalite));
            
            recommendations.add(dto);
        }
        
        // Trier par score (le plus haut en premier) et limiter
        return recommendations.stream()
                .sorted(Comparator.comparingDouble(MunicipaliteRecommandationDTO::getScore).reversed())
                .limit(limit)
                .toList();
    }
    
    /**
     * Calcule un score basé sur la distance et d'autres facteurs
     */
    private double calculateScore(double distance, Municipalite municipalite) {
        // Facteur de distance (plus c'est proche, meilleur est le score)
        double distanceScore = Math.max(0, 100 - (distance * 10));
        
        // Facteur de capacité (basé sur le nombre d'agents)
        double capacityScore = calculateCapacityScore(municipalite);
        
        // Poids: 70% distance, 30% capacité
        return (distanceScore * 0.7) + (capacityScore * 0.3);
    }
    
    /**
     * Calcule un score basé sur la capacité de la municipalité
     */
    private double calculateCapacityScore(Municipalite municipalite) {
        int agentCount = municipalite.getAgents() != null ? municipalite.getAgents().size() : 0;
        
        if (agentCount >= 20) return 100;
        if (agentCount >= 10) return 80;
        if (agentCount >= 5) return 60;
        if (agentCount >= 2) return 40;
        return 20;
    }
    
    /**
     * DTO pour les recommandations
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MunicipaliteRecommandationDTO {
        private Municipalite municipalite;
        private double distance; // en km
        private double score; // score de recommandation (0-100)
    }
}