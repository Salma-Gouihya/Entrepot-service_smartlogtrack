package com.smartlogtrack.entrepot.repository;

import com.smartlogtrack.entrepot.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class SlotRepositoryTest {
    @Autowired
    private SlotRepository slotRepository;

    @Test
    public void testFindAvailableSlotsBySize() {
        Slot slot = new Slot();
        slot.setSupportedSize(PackageSize.MEDIUM);
        slotRepository.save(slot);
        assertFalse(slotRepository.findAvailableSlotsBySize(PackageSize.SMALL).isEmpty());
    }
}