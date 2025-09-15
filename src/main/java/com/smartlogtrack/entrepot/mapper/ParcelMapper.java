package com.smartlogtrack.entrepot.mapper;

import com.smartlogtrack.entrepot.dto.request.*;
import com.smartlogtrack.entrepot.dto.response.ParcelResponse;
import com.smartlogtrack.entrepot.model.Parcel;
import org.springframework.stereotype.Component;

@Component
public class ParcelMapper {

    public Parcel toEntity(ParcelRequest request) {
        if (request == null) return null;

        Parcel parcel = new Parcel();
        parcel.setReference(request.getReference());
        parcel.setSize(request.getSize()); // Supposant que request.getSize() retourne PackageSize
        return parcel;
    }

    public Parcel toEntity(ReceptionColisRequestDTO dto) {
        if (dto == null) return null;

        Parcel parcel = new Parcel();
        parcel.setReference(dto.getReference());
        parcel.setSize(dto.getSize());
        // Pas de setStatus() → On ignore le statut
        return parcel;
    }

    public void updateFromEntreeRequest(EntreeColisRequestDTO dto, Parcel parcel) {
        if (dto == null || parcel == null) return;

        // Pas de mise à jour de statut
        // Seulement l'assignation du slot se fera via le service
    }

    public ParcelResponse toResponse(Parcel parcel) {
        if (parcel == null) return null;

        ParcelResponse response = new ParcelResponse();
        response.setId(parcel.getId());
        response.setReference(parcel.getReference());
        response.setSize(parcel.getSize());
        // Pas de getStatus() → On ne l'ajoute pas à la réponse
        if (parcel.getSlot() != null) {
            response.setSlotPosition(parcel.getSlot().getPositionCode());
        }
        return response;
    }
}