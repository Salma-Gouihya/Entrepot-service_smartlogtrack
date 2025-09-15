package com.smartlogtrack.entrepot.service.impl;

import com.smartlogtrack.entrepot.dto.kafka.EtatColisEvent;
import com.smartlogtrack.entrepot.dto.request.EntreeColisRequestDTO;
import com.smartlogtrack.entrepot.dto.request.ReceptionColisRequestDTO;
import com.smartlogtrack.entrepot.dto.response.SlotResponse;
import com.smartlogtrack.entrepot.model.*;
import com.smartlogtrack.entrepot.repository.ParcelRepository;
import com.smartlogtrack.entrepot.repository.SlotRepository;
import com.smartlogtrack.entrepot.repository.WarehouseRepository;
import com.smartlogtrack.entrepot.service.EntrepotService;
import com.smartlogtrack.entrepot.service.kafka.EtatColisPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final EtatColisPublisher etatColisPublisher;

    @Override
    @Transactional
    public void recevoirColis(Long entrepotId, ReceptionColisRequestDTO request) {
        Parcel colis = new Parcel();
        colis.setReference(request.getReference());
        colis.setSize(request.getSize());
        parcelRepository.save(colis);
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
    public void enregistrerEntreeColis(Long entrepotId, EntreeColisRequestDTO request) {
        // 1. Trouver l'emplacement complet
        Slot slot = slotRepository.findByPositionDetails(
                entrepotId,
                request.getHallName(),
                request.getFloorLevel(),
                request.getRowCode(),
                request.getPositionCode()
        ).orElseThrow(() -> new IllegalArgumentException("Emplacement non trouvé"));

        // 2. Vérifier le colis
        Parcel colis = parcelRepository.findById(request.getColisId())
                .orElseThrow(() -> new IllegalArgumentException("Colis non trouvé"));

        // 3. Vérifier la compatibilité
        if (colis.getSize().ordinal() > slot.getSupportedSize().ordinal()) {
            throw new IllegalArgumentException("Taille du colis incompatible avec l'emplacement");
        }

        // 4. Enregistrer
        slot.setParcel(colis);
        slotRepository.save(slot);

        // 5. Publier l'événement
        EtatColisEvent event = new EtatColisEvent();
        event.setColisId(colis.getId().toString());
        event.setNouveauStatus("STOCKE");
        event.setSource("entrepot-service");
        event.setEmplacement(buildEmplacementString(slot));
        etatColisPublisher.publierEtatColis(event);
    }

    private String buildEmplacementString(Slot slot) {
        return String.format("%s-Étage%d-%s-%s",
                slot.getRow().getFloor().getHall().getName(),
                slot.getRow().getFloor().getLevel(),
                slot.getRow().getCode(),
                slot.getPositionCode());
    }
    @Override
    public Map<String, Object> analyserStructureEntrepot(Long entrepotId) {
        Warehouse warehouse = warehouseRepository.findById(entrepotId)
                .orElseThrow(() -> new ResourceNotFoundException("Entrepôt non trouvé"));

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