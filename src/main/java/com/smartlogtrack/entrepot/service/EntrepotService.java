package com.smartlogtrack.entrepot.service;

import com.smartlogtrack.entrepot.dto.request.EntreeColisRequestDTO;
import com.smartlogtrack.entrepot.dto.request.ReceptionColisRequestDTO;
import com.smartlogtrack.entrepot.dto.response.SlotResponse;
import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.model.Warehouse;
import org.apache.kafka.common.errors.ResourceNotFoundException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface EntrepotService {
    void recevoirColis(Long entrepotId, ReceptionColisRequestDTO receptionRequest);
    List<SlotResponse> getAvailableSlots(PackageSize size);
    void enregistrerEntreeColis(Long entrepotId, EntreeColisRequestDTO request);
    Map<String, Object> analyserStructureEntrepot(Long entrepotId); // Déclaration seulement
}