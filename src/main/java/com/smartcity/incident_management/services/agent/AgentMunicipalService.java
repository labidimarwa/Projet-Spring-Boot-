package com.smartcity.incident_management.services.agent;

import com.smartcity.incident_management.dto.AgentMunicipalDTO;
import com.smartcity.incident_management.dto.AgentMunicipalResponseDTO;
import com.smartcity.incident_management.dto.AgentMunicipalUpdateDTO;
import java.util.List;
import java.util.Map;

public interface AgentMunicipalService {
    
    // Création avec municipalité de l'admin connecté
    AgentMunicipalResponseDTO createAgent(AgentMunicipalDTO agentDTO, String municipaliteId);
    
    AgentMunicipalResponseDTO updateAgent(String id, AgentMunicipalUpdateDTO agentDTO);
    
    void deleteAgent(String id);
    
    AgentMunicipalResponseDTO getAgentById(String id);
    
    AgentMunicipalResponseDTO getAgentByEmail(String email);
    
    // Récupérer tous les agents de la municipalité de l'admin
    List<AgentMunicipalResponseDTO> getAgentsByMunicipalite(String municipaliteId);
    
    // Récupérer les agents par département dans la municipalité
    List<AgentMunicipalResponseDTO> getAgentsByDepartement(String municipaliteId, String departementId);
    
    // Activer/désactiver un agent
    AgentMunicipalResponseDTO activateAgent(String id);
    
    AgentMunicipalResponseDTO deactivateAgent(String id);
    
    // Réinitialiser le mot de passe
    AgentMunicipalResponseDTO resetPassword(String id, String newPassword);
    
    // Vérifications
    boolean existsByEmail(String email);
    
    boolean existsByMatricule(String matricule);
    
    boolean existsByEmailAndIdNot(String email, String id);
    
    boolean existsByMatriculeAndIdNot(String matricule, String id);
    
    // Statistiques
    long countAgentsByMunicipalite(String municipaliteId);
    
    Map<String, Object> getDashboardStats(String municipaliteId);
    
    // Vérifier si l'agent peut être supprimé
    boolean canDeleteAgent(String id);
}