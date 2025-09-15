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
        request.setHallName("Hall A");
        request.setFloorLevel(1);
        request.setRowCode("A");
        request.setPositionCode("A1");

        Warehouse entrepot = new Warehouse();
        Parcel colis = new Parcel();
        colis.setId(1L);
        colis.setSize(PackageSize.MEDIUM);

        Slot slot = new Slot();
        slot.setId(3L);
        slot.setSupportedSize(PackageSize.LARGE);

        // Configuration des mocks
        when(slotRepository.findByPositionDetails("Hall A", 1, "A", "A1")).thenReturn(Optional.of(slot));

        // When
        entrepotService.enregistrerEntreeColis(request);

        // Then
        verify(parcelRepository).save(colis); // Vérifie que save() a été appelé
    }
}