package com.smartlogtrack.entrepot.controller;

import com.smartlogtrack.entrepot.dto.ParcelDTO;
import com.smartlogtrack.entrepot.dto.SlotDTO;
import com.smartlogtrack.entrepot.model.Parcel;
import com.smartlogtrack.entrepot.repository.ParcelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parcels")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ParcelController {
    private final ParcelRepository parcelRepository;

    @GetMapping
    public List<ParcelDTO> getAllParcels() {
        List<Parcel> parcels = parcelRepository.findAll();
        return parcels.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    private ParcelDTO convertToDto(Parcel parcel) {
        ParcelDTO parcelDTO = new ParcelDTO();
        parcelDTO.setId(parcel.getId());
        parcelDTO.setReference(parcel.getReference());
        parcelDTO.setExpediteur(parcel.getExpediteur());
        parcelDTO.setDestinataire(parcel.getDestinataire());
        parcelDTO.setCommentaire(parcel.getCommentaire());
        parcelDTO.setSize(parcel.getSize().name());
        parcelDTO.setStatus(parcel.getStatus().name());
        parcelDTO.setReceivedAt(parcel.getReceivedAt());

        if (parcel.getSlot() != null) {
            SlotDTO slotDTO = new SlotDTO();
            slotDTO.setId(parcel.getSlot().getId());
            slotDTO.setPositionCode(parcel.getSlot().getPositionCode());
            slotDTO.setSupportedSize(parcel.getSlot().getSupportedSize().name());
            parcelDTO.setSlot(slotDTO);
        }

        return parcelDTO;
    }

    @GetMapping("/management")
    public List<Parcel> getAllParcelsManagement() {
        return parcelRepository.findAll();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParcel(@PathVariable Long id) {
        return parcelRepository.findById(id)
            .map(parcel -> {
                // Libérer la référence du slot si le colis en a un
                if (parcel.getSlot() != null) {
                    parcel.getSlot().setParcel(null);
                }
                parcelRepository.delete(parcel);
                return ResponseEntity.noContent().<Void>build();
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/management/{id}")
    public Parcel getParcel(@PathVariable Long id) {
        return parcelRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Colis non trouvé"));
    }

    @GetMapping("/unplaced")
    public List<Parcel> getUnplacedParcels() {
        return parcelRepository.findUnplacedParcels();
    }

    @GetMapping("/available-slots")
    public List<String> getAvailableSlots() {
        return List.of("A1", "A2", "B1", "B2", "C1", "C2");
    }

    @GetMapping("/package-sizes")
    public List<String> getPackageSizes() {
        return List.of("SMALL", "MEDIUM", "LARGE");
    }
}
