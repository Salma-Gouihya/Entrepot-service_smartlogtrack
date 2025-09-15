package com.smartlogtrack.entrepot.controller;

import com.smartlogtrack.entrepot.dto.WarehouseDTO;
import com.smartlogtrack.entrepot.dto.request.EntreeColisRequestDTO;
import com.smartlogtrack.entrepot.dto.request.ReceptionColisRequestDTO;
import com.smartlogtrack.entrepot.dto.response.SlotResponse;
import com.smartlogtrack.entrepot.dto.response.WarehouseAvailabilityResponse;
import com.smartlogtrack.entrepot.dto.response.WarehouseRecommendationResponse;
import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.service.EntrepotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/entrepots")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class EntrepotController {
    private final EntrepotService entrepotService;

    @PostMapping("/reception")
    public void recevoirColis(@RequestBody ReceptionColisRequestDTO request) {
        entrepotService.recevoirColis(request);
    }

    @GetMapping("/slots/disponibles")
    public List<SlotResponse> getAvailableSlots(@RequestParam PackageSize size) {
        return entrepotService.getAvailableSlots(size);
    }
    
    @GetMapping("/statistiques")
    public WarehouseDTO getStatistiquesEntrepot() {
        return entrepotService.getStatistiquesEntrepot();
    }

    @PostMapping("/entree")
    public ResponseEntity<Map<String, String>> enregistrerEntreeColis(
            @RequestBody EntreeColisRequestDTO request
    ) {
        try {
            entrepotService.enregistrerEntreeColis(request);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Placement réussi");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/remplissage")
    public ResponseEntity<Map<String, Object>> getTauxRemplissage() {
        Map<String, Object> tauxRemplissage = entrepotService.getTauxRemplissage();
        return ResponseEntity.ok(tauxRemplissage);
    }

    @GetMapping("/remplissage-detaille")
    public ResponseEntity<Map<String, Object>> getTauxRemplissageDetaille() {
        Map<String, Object> tauxDetaille = entrepotService.getTauxRemplissageDetaille();
        return ResponseEntity.ok(tauxDetaille);
    }

    @GetMapping("/efficacite")
    public ResponseEntity<Map<String, Object>> getEfficaciteUtilisation() {
        Map<String, Object> efficacite = entrepotService.getEfficaciteUtilisation();
        return ResponseEntity.ok(efficacite);
    }

    @GetMapping("/alertes")
    public ResponseEntity<Map<String, Object>> getAlertesPourOperateur() {
        Map<String, Object> alertes = entrepotService.getAlertesPourOperateur();
        return ResponseEntity.ok(alertes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getWarehouseDetails(@PathVariable Long id) {
        try {
            // Pour l'instant, retourner des données simulées pour l'entrepôt unique
            Map<String, Object> warehouseData = new HashMap<>();
            warehouseData.put("id", id);
            warehouseData.put("name", "Entrepôt Principal");
            warehouseData.put("status", "ACTIF");
            warehouseData.put("totalHalls", 3);
            warehouseData.put("totalFloors", 9);
            warehouseData.put("totalSlots", 270);
            return ResponseEntity.ok(warehouseData);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/{id}/structure-analytique")
    public ResponseEntity<Map<String, Object>> analyserStructureEntrepot(@PathVariable Long id) {
        Map<String, Object> analysis = entrepotService.analyserStructureEntrepot(id);
        return ResponseEntity.ok(analysis);
    }

    @GetMapping("/structure-analytique")
    public ResponseEntity<Map<String, Object>> analyserStructureEntrepotGlobal() {
        Map<String, Object> analysis = entrepotService.analyserStructureEntrepot();
        return ResponseEntity.ok(analysis);
    }

    @PostMapping("/placer-colis")
    public ResponseEntity<Map<String, String>> placerColis(
            @RequestBody EntreeColisRequestDTO request
    ) {
        try {
            entrepotService.enregistrerEntreeColis(request);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Placement réussi");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

}