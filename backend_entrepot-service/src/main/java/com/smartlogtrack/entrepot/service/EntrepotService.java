package com.smartlogtrack.entrepot.service;

import com.smartlogtrack.entrepot.dto.request.EntreeColisRequestDTO;
import com.smartlogtrack.entrepot.dto.request.ReceptionColisRequestDTO;
import com.smartlogtrack.entrepot.dto.response.SlotResponse;
import com.smartlogtrack.entrepot.dto.response.WarehouseAvailabilityResponse;
import com.smartlogtrack.entrepot.dto.response.WarehouseRecommendationResponse;
import com.smartlogtrack.entrepot.model.*;
import com.smartlogtrack.entrepot.dto.WarehouseDTO;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface EntrepotService {
    void recevoirColis(ReceptionColisRequestDTO receptionRequest);
    List<SlotResponse> getAvailableSlots(PackageSize size);
    void enregistrerEntreeColis(EntreeColisRequestDTO request);
    Map<String, Object> analyserStructureEntrepot(Long id);
    
    // Méthode sans paramètre pour la rétrocompatibilité
    Map<String, Object> analyserStructureEntrepot();
    Map<String, Object> getTauxRemplissage();
    
    // Nouvelles méthodes pour l'opérateur - entrepôt unique
    Map<String, Object> getTauxRemplissageDetaille();
    Map<String, Object> getAlertesPourOperateur();
    Map<String, Object> getEfficaciteUtilisation();
    
    /**
     * Récupère les statistiques de l'entrepôt (nombre de halls, étages, slots, etc.)
     * @return Un objet WarehouseDTO contenant les statistiques
     */
    WarehouseDTO getStatistiquesEntrepot();
}