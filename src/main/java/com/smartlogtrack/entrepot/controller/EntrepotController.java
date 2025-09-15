package com.smartlogtrack.entrepot.controller;

import com.smartlogtrack.entrepot.dto.request.EntreeColisRequestDTO;
import com.smartlogtrack.entrepot.dto.request.ReceptionColisRequestDTO;
import com.smartlogtrack.entrepot.dto.response.SlotResponse;
import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.service.EntrepotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/entrepots")
@RequiredArgsConstructor
public class EntrepotController {
    private final EntrepotService entrepotService;

    @PostMapping("/{entrepotId}/reception")
    public void recevoirColis(@PathVariable("entrepotId") Long entrepotId, @Valid @RequestBody ReceptionColisRequestDTO request) {
        entrepotService.recevoirColis(entrepotId, request);
    }

    @GetMapping("/slots/disponibles")
    public List<SlotResponse> getAvailableSlots(@RequestParam PackageSize size) {
        return entrepotService.getAvailableSlots(size);
    }

    @PostMapping("/{entrepotId}/entree")
    public ResponseEntity<Void> enregistrerEntreeColis(
            @PathVariable("entrepotId") Long entrepotId,
            @Valid @RequestBody EntreeColisRequestDTO request
    ) {
        entrepotService.enregistrerEntreeColis(entrepotId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{entrepotId}/structure-analytique")
    public ResponseEntity<Map<String, Object>> analyserStructureEntrepot(
            @PathVariable("entrepotId") Long entrepotId) {

        Map<String, Object> analysis = entrepotService.analyserStructureEntrepot(entrepotId);
        return ResponseEntity.ok(analysis);
    }
}