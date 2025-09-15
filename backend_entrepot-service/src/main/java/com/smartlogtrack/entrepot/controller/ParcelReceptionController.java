package com.smartlogtrack.entrepot.controller;

import com.smartlogtrack.entrepot.dto.request.ParcelReceptionRequest;
import com.smartlogtrack.entrepot.dto.response.ParcelResponse;
import com.smartlogtrack.entrepot.dto.response.SlotAvailableResponse;
import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.service.ParcelReceptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/receptions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:3001", "http://127.0.0.1:3001"}, allowCredentials = "false")
public class ParcelReceptionController {

    private final ParcelReceptionService parcelReceptionService;

    /**
     * Récupère tous les slots disponibles pour le menu de sélection
     */
    @GetMapping("/available-slots")
    public ResponseEntity<?> getAvailableSlots() {
        try {
            log.info("Demande de récupération des slots disponibles");
            List<SlotAvailableResponse> availableSlots = parcelReceptionService.getAvailableSlots();
            return ResponseEntity.ok(availableSlots);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des slots disponibles", e);
            e.printStackTrace(); // affiche la stacktrace dans la console
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Récupère les slots disponibles filtrés par taille
     */
    @GetMapping("/available-slots/by-size")
    public ResponseEntity<List<SlotAvailableResponse>> getAvailableSlotsBySize(
            @RequestParam PackageSize size) {
        log.info("Demande de récupération des slots disponibles pour la taille: {}", size);
        List<SlotAvailableResponse> availableSlots = parcelReceptionService.getAvailableSlotsBySize(size);
        return ResponseEntity.ok(availableSlots);
    }

    /**
     * Vérifie si un slot est disponible
     */
    @GetMapping("/slots/{slotId}/availability")
    public ResponseEntity<Boolean> checkSlotAvailability(@PathVariable Long slotId) {
        log.info("Vérification de la disponibilité du slot: {}", slotId);
        boolean isAvailable = parcelReceptionService.isSlotAvailable(slotId);
        return ResponseEntity.ok(isAvailable);
    }

    /**
     * Réceptionne un nouveau colis
     */
    @PostMapping("/receive")
    public ResponseEntity<ParcelResponse> receiveParcel(@Valid @RequestBody ParcelReceptionRequest request) {
        log.info("Demande de réception d'un colis avec référence: {}", request.getReference());
        
        try {
            ParcelResponse response = parcelReceptionService.receiveParcel(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.warn("Erreur de validation lors de la réception du colis: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Erreur lors de la réception du colis: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Réceptionne un nouveau colis (alias pour /receive)
     */
    @PostMapping("/reception")
    public ResponseEntity<ParcelResponse> receptionParcel(@Valid @RequestBody ParcelReceptionRequest request) {
        return receiveParcel(request);
    }

    /**
     * Récupère les tailles de colis disponibles
     */
    @GetMapping("/package-sizes")
    public ResponseEntity<PackageSize[]> getPackageSizes() {
        return ResponseEntity.ok(PackageSize.values());
    }

    /**
     * Récupère tous les colis non encore placés (pour le placement physique)
     */
    @GetMapping("/unplaced")
    public ResponseEntity<List<ParcelResponse>> getUnplacedParcels() {
        try {
            log.info("Demande de récupération des colis non placés");
            List<ParcelResponse> unplacedParcels = parcelReceptionService.getUnplacedParcels();
            return ResponseEntity.ok(unplacedParcels);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des colis non placés", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
