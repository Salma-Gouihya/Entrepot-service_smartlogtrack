package com.smartlogtrack.entrepot.mapper;

import com.smartlogtrack.entrepot.dto.request.*;
import com.smartlogtrack.entrepot.dto.response.ParcelResponse;
import com.smartlogtrack.entrepot.model.Parcel;
import com.smartlogtrack.entrepot.model.PackageSize;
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
        parcel.setReference(dto.getColisId()); // Utilise colisId comme référence
        parcel.setExpediteur(dto.getExpediteur());
        parcel.setDestinataire(dto.getDestinataire());
        parcel.setCommentaire(dto.getCommentaire());
        parcel.setSize(PackageSize.MEDIUM); // Taille par défaut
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
        response.setExpediteur(parcel.getExpediteur());
        response.setDestinataire(parcel.getDestinataire());
        response.setCommentaire(parcel.getCommentaire());
        // Pas de getStatus() → On ne l'ajoute pas à la réponse
        if (parcel.getSlot() != null) {
            response.setSlotPosition(parcel.getSlot().getPositionCode());
        }
        return response;
    }
}