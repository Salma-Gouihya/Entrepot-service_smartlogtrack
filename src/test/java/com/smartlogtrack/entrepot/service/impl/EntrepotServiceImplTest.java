package com.smartlogtrack.entrepot.service.impl;

import com.smartlogtrack.entrepot.dto.request.EntreeColisRequestDTO;
import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.model.Parcel;
import com.smartlogtrack.entrepot.model.Slot;
import com.smartlogtrack.entrepot.model.Warehouse;
import com.smartlogtrack.entrepot.repository.ParcelRepository;
import com.smartlogtrack.entrepot.repository.SlotRepository;
import com.smartlogtrack.entrepot.repository.WarehouseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EntrepotServiceImplTest {

    // Mocks des dépendances
    @Mock
    private ParcelRepository parcelRepository;

    @Mock
    private SlotRepository slotRepository;

    @Mock
    private WarehouseRepository warehouseRepository;

    @InjectMocks
    private EntrepotServiceImpl entrepotService; // Le service à tester avec les mocks injectés

    @Test
    void testEnregistrerEntreeColis_Success() {
        // Given
        EntreeColisRequestDTO request = new EntreeColisRequestDTO();
        request.setColisId(1L);
        request.setSlotId(3L);

        Warehouse entrepot = new Warehouse();
        Parcel colis = new Parcel();
        colis.setId(1L);
        colis.setSize(PackageSize.MEDIUM);

        Slot slot = new Slot();
        slot.setId(3L);
        slot.setSupportedSize(PackageSize.LARGE);

        // Configuration des mocks
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(entrepot));
        when(parcelRepository.findById(1L)).thenReturn(Optional.of(colis));
        when(slotRepository.findById(3L)).thenReturn(Optional.of(slot));

        // When
        entrepotService.enregistrerEntreeColis(1L, request);

        // Then
        verify(slotRepository).save(slot); // Vérifie que save() a été appelé
        assertThat(slot.getParcel()).isEqualTo(colis); // Vérifie la liaison colis-slot
    }
}