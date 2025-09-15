package com.smartlogtrack.entrepot.repository;

import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.model.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {

    // Requête existante pour trouver par position
    @Query("SELECT s FROM Slot s WHERE " +
            "s.row.floor.hall.warehouse.id = :entrepotId AND " +
            "s.row.floor.hall.name = :hallName AND " +
            "s.row.floor.level = :floorLevel AND " +
            "s.row.code = :rowCode AND " +
            "s.positionCode = :positionCode")
    Optional<Slot> findByPositionDetails(
            @Param("entrepotId") Long entrepotId,
            @Param("hallName") String hallName,
            @Param("floorLevel") int floorLevel,
            @Param("rowCode") String rowCode,
            @Param("positionCode") String positionCode);


    @Query("SELECT s FROM Slot s WHERE s.supportedSize = :size AND s.parcel IS NULL")
    List<Slot> findAvailableSlotsBySize(@Param("size") PackageSize size);
}