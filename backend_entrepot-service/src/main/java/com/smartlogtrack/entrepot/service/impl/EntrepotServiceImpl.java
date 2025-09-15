package com.smartlogtrack.entrepot.service.impl;

import com.smartlogtrack.entrepot.dto.WarehouseDTO;
import com.smartlogtrack.entrepot.dto.kafka.EtatColisEvent;
import com.smartlogtrack.entrepot.dto.request.EntreeColisRequestDTO;
import com.smartlogtrack.entrepot.dto.request.ReceptionColisRequestDTO;
import com.smartlogtrack.entrepot.dto.response.SlotResponse;
import com.smartlogtrack.entrepot.dto.response.WarehouseAvailabilityResponse;
import com.smartlogtrack.entrepot.dto.response.WarehouseRecommendationResponse;
import com.smartlogtrack.entrepot.model.*;
import com.smartlogtrack.entrepot.repository.ParcelRepository;
import com.smartlogtrack.entrepot.repository.SlotRepository;
import com.smartlogtrack.entrepot.repository.WarehouseRepository;
import com.smartlogtrack.entrepot.exception.ResourceNotFoundException;
import com.smartlogtrack.entrepot.service.EntrepotService;
import com.smartlogtrack.entrepot.service.kafka.EtatColisPublisher;
// import com.smartlogtrack.entrepot.service.kafka.EtatColisPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EntrepotServiceImpl implements EntrepotService {
    private final ParcelRepository parcelRepository;
    private final SlotRepository slotRepository;
    private final WarehouseRepository warehouseRepository;
    // private final EtatColisPublisher etatColisPublisher;

    @Override
    @Transactional
    public void recevoirColis(ReceptionColisRequestDTO request) {
        Parcel colis = new Parcel();
        colis.setReference(request.getColisId()); // Utilise colisId comme référence
        colis.setExpediteur(request.getExpediteur());
        colis.setDestinataire(request.getDestinataire());
        colis.setCommentaire(request.getCommentaire());
        // La taille sera définie lors de la réception via l'interface
        // Pas de statut nécessaire - le colis est reçu par défaut
        colis.setReceivedAt(LocalDateTime.now());

        Parcel savedColis = parcelRepository.save(colis);
        
        // Notification de réception - Publication d'événement Kafka pour colis-service (désactivé temporairement)
        System.out.println("Colis réceptionné: " + savedColis.getReference() + " (ID: " + savedColis.getId() + ")");
    }

    @Override
    public List<SlotResponse> getAvailableSlots(PackageSize size) {
        return slotRepository.findAvailableSlotsBySize(size).stream()
                .map(this::mapToSlotResponse)
                .collect(Collectors.toList());
    }

    private SlotResponse mapToSlotResponse(Slot slot) {
        return SlotResponse.builder()
                .id(slot.getId())
                .positionCode(slot.getPositionCode())
                .rowCode(slot.getRow() != null ? slot.getRow().getCode() : "N/A")
                .floorLevel(slot.getRow() != null ? slot.getRow().getFloor().getLevel() : 0)
                .hallName(slot.getRow() != null ? slot.getRow().getFloor().getHall().getName() : "N/A")
                .supportedSize(slot.getSupportedSize())
                .build();
    }

    @Override
    @Transactional
    public void enregistrerEntreeColis(EntreeColisRequestDTO request) {
        // 1. Trouver le colis existant (doit être UNPLACED)
        Parcel colis = parcelRepository.findById(request.getColisId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Colis non trouvé avec l'ID: " + request.getColisId()));
        
        // 2. Vérifier que le colis n'est pas déjà placé
        if (colis.getStatus() == ParcelStatus.PLACED || colis.getSlot() != null) {
            throw new IllegalStateException(
                    "Colis déjà placé dans le slot: " + 
                    (colis.getSlot() != null ? colis.getSlot().getPositionCode() : "inconnu"));
        }

        // 3. Si aucune position spécifiée, trouver automatiquement le meilleur slot
        Slot slot;
        if (request.getHallName() != null && request.getRowCode() != null && request.getPositionCode() != null) {
            // Position spécifiée manuellement
            slot = slotRepository.findByPositionDetails(
                    request.getHallName(),
                    request.getFloorLevel(),
                    request.getRowCode(),
                    request.getPositionCode())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Slot non trouvé pour " +
                                    "hall " + request.getHallName() +
                                    ", étage " + request.getFloorLevel() +
                                    ", rangée " + request.getRowCode() +
                                    ", position " + request.getPositionCode()));
        } else {
            // Placement automatique basé sur la taille du colis
            List<Slot> availableSlots = slotRepository.findAvailableSlotsBySize(colis.getSize());
            if (availableSlots.isEmpty()) {
                throw new IllegalStateException(
                        "Aucun slot disponible pour la taille: " + colis.getSize());
            }
            slot = availableSlots.get(0); // Premier slot disponible de la bonne taille
        }

        // 4. Vérifier que le slot est libre
        if (slot.getParcel() != null) {
            throw new IllegalStateException(
                    "Le slot " + slot.getPositionCode() + " est déjà occupé par le colis: " + 
                    slot.getParcel().getReference());
        }

        // 5. Vérifier la compatibilité de taille
        if (!isPackageSizeCompatible(colis.getSize(), slot.getSupportedSize())) {
            throw new IllegalStateException(
                    "Taille du colis (" + colis.getSize() + ") incompatible avec le slot (" + 
                    slot.getSupportedSize() + ")");
        }

        // 6. Assigner le slot au colis et mettre à jour le statut
        colis.setSlot(slot);
        colis.setStatus(ParcelStatus.PLACED);
        if (request.getCommentaire() != null && !request.getCommentaire().trim().isEmpty()) {
            colis.setCommentaire(colis.getCommentaire() + " | Placement: " + request.getCommentaire());
        }

        // 7. Sauvegarder le colis
        Parcel savedColis = parcelRepository.save(colis);

        System.out.println("Colis placé avec succès: " + savedColis.getReference() +
                " dans le slot " + buildEmplacementString(slot));
    }

    private boolean isPackageSizeCompatible(PackageSize packageSize, PackageSize slotSize) {
        int packageOrder = getPackageSizeOrder(packageSize);
        int slotOrder = getPackageSizeOrder(slotSize);
        return packageOrder <= slotOrder;
    }

    private int getPackageSizeOrder(PackageSize size) {
        switch (size) {
            case SMALL: return 1;
            case MEDIUM: return 2;
            case LARGE: return 3;
            case EXTRA_LARGE: return 4;
            default: return 0;
        }
    }

    private String buildEmplacementString(Slot slot) {
        return String.format("%s-Étage%d-%s-%s",
                slot.getRow().getFloor().getHall().getName(),
                slot.getRow().getFloor().getLevel(),
                slot.getRow().getCode(),
                slot.getPositionCode());
    }
    @Override
    public Map<String, Object> getTauxRemplissage() {
        // Calculer le taux de remplissage global de l'entrepôt unique
        long totalSlots = slotRepository.countTotalSlots();
        long slotsOccupes = slotRepository.countSlotsOccupes();
        
        double tauxRemplissage = totalSlots > 0 ? (double) slotsOccupes / totalSlots : 0.0;
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("capaciteTotale", totalSlots);
        result.put("capaciteUtilisee", slotsOccupes);
        result.put("capaciteLibre", totalSlots - slotsOccupes);
        result.put("tauxRemplissage", Math.round(tauxRemplissage * 100.0) / 100.0);
        
        // Déterminer le statut
        String statut = tauxRemplissage >= 0.9 ? "CRITIQUE" : 
                       tauxRemplissage >= 0.8 ? "ATTENTION" : 
                       tauxRemplissage >= 0.6 ? "NORMAL" : "DISPONIBLE";
        result.put("statut", statut);
        
        return result;
    }

    @Override
    public Map<String, Object> getTauxRemplissageDetaille() {
        Map<String, Object> result = new LinkedHashMap<>();
        
        // Calcul global pour l'entrepôt unique
        long totalSlotsGlobal = slotRepository.countTotalSlots();
        long slotsOccupesGlobal = slotRepository.countSlotsOccupes();
        double tauxGlobal = totalSlotsGlobal > 0 ? (double) slotsOccupesGlobal / totalSlotsGlobal : 0.0;
        
        Map<String, Object> resumeGlobal = new HashMap<>();
        resumeGlobal.put("taux", Math.round(tauxGlobal * 100.0) / 100.0);
        resumeGlobal.put("capaciteTotale", totalSlotsGlobal);
        resumeGlobal.put("capaciteUtilisee", slotsOccupesGlobal);
        resumeGlobal.put("capaciteLibre", totalSlotsGlobal - slotsOccupesGlobal);
        
        // Déterminer le statut
        String statut = tauxGlobal >= 0.9 ? "CRITIQUE" : 
                       tauxGlobal >= 0.8 ? "ATTENTION" : 
                       tauxGlobal >= 0.6 ? "NORMAL" : "DISPONIBLE";
        resumeGlobal.put("statut", statut);
        
        result.put("resumeGlobal", resumeGlobal);
        
        // Calcul par taille pour l'entrepôt unique
        Map<String, Object> parTaille = new LinkedHashMap<>();
        for (PackageSize size : PackageSize.values()) {
            long totalSlots = slotRepository.countSlotsBySize(size);
            long slotsOccupes = slotRepository.countOccupiedSlotsBySize(size);
            
            Map<String, Object> sizeStats = new HashMap<>();
            sizeStats.put("total", totalSlots);
            sizeStats.put("occupes", slotsOccupes);
            sizeStats.put("libres", totalSlots - slotsOccupes);
            sizeStats.put("taux", totalSlots > 0 ? Math.round((double) slotsOccupes / totalSlots * 100.0) / 100.0 : 0.0);
            
            parTaille.put(size.toString(), sizeStats);
        }
        result.put("parTaille", parTaille);
        
        return result;
    }

    @Override
    public Map<String, Object> getEfficaciteUtilisation() {
        Map<String, Object> result = new HashMap<>();
        
        // Implémentation simplifiée
        int totalOccupe = 0; // À remplacer par la vraie logique
        int gaspillage = 0;   // À remplacer par la vraie logique
        
        result.put("slotsOptimaux", totalOccupe - gaspillage);
        result.put("slotsGaspilles", gaspillage);
        result.put("totalOccupes", totalOccupe);
        
        String recommandation;
        if (gaspillage == 0) {
            recommandation = "Utilisation optimale - Aucune action requise";
        } else if (gaspillage <= 3) {
            recommandation = "Optimisation mineure possible - " + gaspillage + " colis à réorganiser";
        } else {
            recommandation = "Réorganisation recommandée - " + gaspillage + " colis mal placés";
        }
        result.put("recommandation", recommandation);
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseDTO getStatistiquesEntrepot() {
        // Récupérer l'entrepôt unique (ID 1)
        Warehouse entrepot = warehouseRepository.findById(1L)
            .orElseThrow(() -> new ResourceNotFoundException("Aucun entrepôt trouvé avec l'ID : 1"));
        
        // Calculer les statistiques
        long totalHalls = entrepot.getHalls().size();
        
        long totalFloors = entrepot.getHalls().stream()
            .mapToLong(hall -> hall.getFloors().size())
            .sum();
            
        long totalSlots = entrepot.getHalls().stream()
            .flatMap(hall -> hall.getFloors().stream())
            .flatMap(floor -> floor.getRows().stream())
            .mapToLong(row -> row.getSlots().size())
            .sum();
        
        // Créer et retourner le DTO
        WarehouseDTO dto = new WarehouseDTO();
        dto.setId(entrepot.getId());
        dto.setName(entrepot.getName());
        dto.setLocation(entrepot.getLocation());
        dto.setStatus(entrepot.getStatus().name());
        dto.setTotalHalls(totalHalls);
        dto.setTotalFloors(totalFloors);
        dto.setTotalSlots(totalSlots);
        
        return dto;
    }
    
    @Override
    public Map<String, Object> getAlertesPourOperateur() {
        // Zones critiques (>90%) pour l'entrepôt unique
        List<String> zonesCritiques = slotRepository.findCriticalHalls(0.9);
        
        // Zones en attention (80-90%)
        List<String> zonesAttention = slotRepository.findCriticalHalls(0.8);
        zonesAttention.removeAll(zonesCritiques); // Enlever celles déjà critiques
        
        // Zones disponibles (<50%)
        List<String> zonesLibres = slotRepository.findAvailableHalls(0.5);
        
        Map<String, Object> alertes = new HashMap<>();
        alertes.put("critique", zonesCritiques);
        alertes.put("attention", zonesAttention);
        alertes.put("disponible", zonesLibres);
        
        // Générer action recommandée
        String action;
        if (!zonesCritiques.isEmpty()) {
            if (!zonesLibres.isEmpty()) {
                action = "URGENT: Rediriger nouveaux colis vers " + String.join(", ", zonesLibres);
            } else {
                action = "CRITIQUE: Aucune zone libre - Organiser expéditions prioritaires";
            }
        } else if (!zonesAttention.isEmpty()) {
            action = "Surveiller zones " + String.join(", ", zonesAttention) + " - Prévoir réorganisation";
        } else {
            action = "Situation normale - Continuer opérations courantes";
        }
        alertes.put("action", action);
        
        return alertes;
    }

    @Override
    public Map<String, Object> analyserStructureEntrepot(Long id) {
        // Pour l'instant, on utilise la même implémentation que la méthode sans paramètre
        return analyserStructureEntrepot();
    }

    @Override
    public Map<String, Object> analyserStructureEntrepot() {
        // Pour un entrepôt unique, on récupère le premier entrepôt disponible
        List<Warehouse> warehouses = warehouseRepository.findAll();
        if (warehouses.isEmpty()) {
            throw new ResourceNotFoundException("Aucun entrepôt configuré dans le système");
        }
        
        Warehouse warehouse = warehouses.get(0); // Premier entrepôt = entrepôt unique

        Map<String, Object> analysis = new LinkedHashMap<>();

        List<Map<String, Object>> hallsStats = warehouse.getHalls().stream()
                .map(hall -> {
                    Map<String, Object> hallStats = new LinkedHashMap<>();
                    hallStats.put("hallName", hall.getName());
                    hallStats.put("totalFloors", hall.getFloors().size());

                    List<Map<String, Object>> floorsStats = hall.getFloors().stream()
                            .map(floor -> {
                                Map<String, Object> floorStats = new LinkedHashMap<>();
                                floorStats.put("level", floor.getLevel());
                                floorStats.put("totalRows", floor.getRows().size());

                                List<Map<String, Object>> rowsStats = floor.getRows().stream()
                                        .map(row -> {
                                            Map<String, Object> rowStats = new LinkedHashMap<>();
                                            rowStats.put("rowCode", row.getCode());
                                            rowStats.put("totalSlots", row.getSlots().size());
                                            rowStats.put("occupiedSlots",
                                                    row.getSlots().stream()
                                                            .filter(slot -> slot.getParcel() != null)
                                                            .count());
                                            return rowStats;
                                        })
                                        .collect(Collectors.toList());

                                floorStats.put("rows", rowsStats);
                                return floorStats;
                            })
                            .collect(Collectors.toList());

                    hallStats.put("floors", floorsStats);
                    return hallStats;
                })
                .collect(Collectors.toList());

        analysis.put("entrepotName", warehouse.getName());
        analysis.put("totalHalls", hallsStats.size());
        analysis.put("halls", hallsStats);

        return analysis;
    }

}