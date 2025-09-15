package com.smartlogtrack.entrepot.service.impl;

import com.smartlogtrack.entrepot.dto.request.ParcelReceptionRequest;
import com.smartlogtrack.entrepot.dto.response.ParcelResponse;
import com.smartlogtrack.entrepot.dto.response.SlotAvailableResponse;
import com.smartlogtrack.entrepot.exception.ResourceNotFoundException;
import com.smartlogtrack.entrepot.model.Parcel;
import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.model.ParcelStatus;
import com.smartlogtrack.entrepot.model.Slot;
import com.smartlogtrack.entrepot.repository.ParcelRepository;
import com.smartlogtrack.entrepot.repository.SlotRepository;
import com.smartlogtrack.entrepot.service.ParcelReceptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ParcelReceptionServiceImpl implements ParcelReceptionService {

    private final SlotRepository slotRepository;
    private final ParcelRepository parcelRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SlotAvailableResponse> getAvailableSlots() {
        log.info("Récupération de tous les slots disponibles");
        
        List<Slot> availableSlots = slotRepository.findAllAvailableSlots();
        
        return availableSlots.stream()
                .map(this::mapSlotToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SlotAvailableResponse> getAvailableSlotsBySize(PackageSize size) {
        log.info("Récupération des slots disponibles pour la taille: {}", size);
        
        List<Slot> availableSlots = slotRepository.findAvailableSlotsBySize(size);
        
        return availableSlots.stream()
                .map(this::mapSlotToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ParcelResponse receiveParcel(ParcelReceptionRequest request) {
        log.info("Réception d'un nouveau colis - Référence: {}, Taille: {}", 
                request.getReference(), request.getSize());
        
        // Créer le nouveau colis SANS slot (réception uniquement)
        Parcel parcel = new Parcel();
        parcel.setReference(request.getReference());
        parcel.setSize(request.getSize());
        parcel.setDestinataire(request.getDestinataire());
        parcel.setExpediteur(request.getExpediteur());
        parcel.setCommentaire(request.getCommentaire());
        parcel.setReceivedAt(LocalDateTime.now());
        parcel.setStatus(ParcelStatus.UNPLACED);
        // PAS de slot assigné - sera fait dans le placement physique
        
        // Sauvegarder le colis
        Parcel savedParcel = parcelRepository.save(parcel);
        
        log.info("Colis réceptionné avec succès - ID: {}, Référence: {}", 
                savedParcel.getId(), savedParcel.getReference());
        
        // Créer manuellement la réponse sans ParcelMapper
        ParcelResponse response = new ParcelResponse();
        response.setId(savedParcel.getId());
        response.setReference(savedParcel.getReference());
        response.setSize(savedParcel.getSize());
        response.setStatus(savedParcel.getStatus());
        response.setDestinataire(savedParcel.getDestinataire());
        response.setExpediteur(savedParcel.getExpediteur());
        response.setCommentaire(savedParcel.getCommentaire());
        response.setReceivedAt(savedParcel.getReceivedAt());
        return response;
    }
    
    /**
     * Trouve le meilleur slot disponible pour une taille donnée
     * Priorité: slot de taille exacte > slot plus grand > premier disponible
     */
    private Optional<Slot> findBestAvailableSlot(PackageSize packageSize) {
        // 1. Chercher d'abord un slot de taille exacte
        List<Slot> exactSizeSlots = slotRepository.findAvailableSlotsBySize(packageSize);
        if (!exactSizeSlots.isEmpty()) {
            return Optional.of(exactSizeSlots.get(0));
        }
        
        // 2. Chercher un slot plus grand compatible
        List<Slot> allAvailableSlots = slotRepository.findAllAvailableSlots();
        return allAvailableSlots.stream()
                .filter(slot -> isPackageSizeCompatible(packageSize, slot.getSupportedSize()))
                .min((slot1, slot2) -> {
                    // Préférer le slot le plus petit qui peut contenir le colis
                    int order1 = getPackageSizeOrder(slot1.getSupportedSize());
                    int order2 = getPackageSizeOrder(slot2.getSupportedSize());
                    return Integer.compare(order1, order2);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSlotAvailable(Long slotId) {
        return slotRepository.findAvailableSlotById(slotId).isPresent();
    }

    private SlotAvailableResponse mapSlotToResponse(Slot slot) {
        return new SlotAvailableResponse(
                slot.getId(),
                slot.getPositionCode(),
                slot.getSupportedSize(),
                slot.getRow().getFloor().getHall().getName(),
                slot.getRow().getFloor().getLevel(),
                slot.getRow().getCode(),
                slot.getRow().getFloor().getHall().getWarehouse().getName()
        );
    }

    /**
     * Vérifie si la taille du colis est compatible avec le slot
     * Un colis plus petit peut aller dans un slot plus grand
     */
    private boolean isPackageSizeCompatible(PackageSize packageSize, PackageSize slotSize) {
        int packageOrder = getPackageSizeOrder(packageSize);
        int slotOrder = getPackageSizeOrder(slotSize);
        return packageOrder <= slotOrder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParcelResponse> getUnplacedParcels() {
        log.info("Récupération des colis non placés");
        
        List<Parcel> unplacedParcels = parcelRepository.findUnplacedParcels();
        
        return unplacedParcels.stream()
                .map(this::mapParcelToResponse)
                .collect(Collectors.toList());
    }

    private ParcelResponse mapParcelToResponse(Parcel parcel) {
        ParcelResponse response = new ParcelResponse();
        response.setId(parcel.getId());
        response.setReference(parcel.getReference());
        response.setSize(parcel.getSize());
        response.setStatus(parcel.getStatus());
        response.setDestinataire(parcel.getDestinataire());
        response.setExpediteur(parcel.getExpediteur());
        response.setCommentaire(parcel.getCommentaire());
        response.setReceivedAt(parcel.getReceivedAt());
        if (parcel.getSlot() != null) {
            response.setSlotPosition(parcel.getSlot().getPositionCode());
        }
        return response;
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
}
