package com.smartlogtrack.entrepot.service;

import com.smartlogtrack.entrepot.dto.request.ParcelReceptionRequest;
import com.smartlogtrack.entrepot.dto.response.ParcelResponse;
import com.smartlogtrack.entrepot.dto.response.SlotAvailableResponse;
import com.smartlogtrack.entrepot.model.PackageSize;

import java.util.List;

public interface ParcelReceptionService {
    
    /**
     * Récupère tous les slots disponibles pour affichage dans le menu de sélection
     */
    List<SlotAvailableResponse> getAvailableSlots();
    
    /**
     * Récupère les slots disponibles filtrés par taille de colis
     */
    List<SlotAvailableResponse> getAvailableSlotsBySize(PackageSize size);
    
    /**
     * Réceptionne un nouveau colis avec validation du slot
     */
    ParcelResponse receiveParcel(ParcelReceptionRequest request);
    
    /**
     * Vérifie si un slot existe et est disponible
     */
    boolean isSlotAvailable(Long slotId);
    
    /**
     * Récupère tous les colis non encore placés (status = RECEIVED et slot = null)
     */
    List<ParcelResponse> getUnplacedParcels();
}
