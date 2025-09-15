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

    // Requête pour trouver par position (sans entrepotId)
    @Query("SELECT s FROM Slot s WHERE " +
            "s.row.floor.hall.name = :hallName AND " +
            "s.row.floor.level = :floorLevel AND " +
            "s.row.code = :rowCode AND " +
            "s.positionCode = :positionCode")
    Optional<Slot> findByPositionDetails(
            @Param("hallName") String hallName,
            @Param("floorLevel") int floorLevel,
            @Param("rowCode") String rowCode,
            @Param("positionCode") String positionCode);

    @Query("SELECT s FROM Slot s WHERE s.supportedSize = :size AND s.parcel IS NULL ORDER BY s.row.floor.hall.name, s.row.floor.level, s.row.code, s.positionCode")
    List<Slot> findAvailableSlotsBySize(@Param("size") PackageSize size);

    // Récupérer tous les slots disponibles (sans colis assigné) - ordre logique pour un seul entrepôt
    @Query("SELECT s FROM Slot s WHERE s.parcel IS NULL ORDER BY s.row.floor.hall.name, s.row.floor.level, s.row.code, s.positionCode")
    List<Slot> findAllAvailableSlots();

    // Vérifier si un slot existe et est disponible
    @Query("SELECT s FROM Slot s WHERE s.id = :slotId AND s.parcel IS NULL")
    Optional<Slot> findAvailableSlotById(@Param("slotId") Long slotId);

    // Compter les slots occupés (avec colis placés)
    @Query("SELECT COUNT(s) FROM Slot s WHERE s.parcel IS NOT NULL")
    long countSlotsOccupes();

    // Compter tous les slots
    @Query("SELECT COUNT(s) FROM Slot s")
    long countTotalSlots();

    // Compter slots disponibles par taille (entrepôt unique)
    @Query("SELECT COUNT(s) FROM Slot s WHERE s.supportedSize = :size AND s.parcel IS NULL")
    long countAvailableSlotsBySize(@Param("size") PackageSize size);

    // Compter slots occupés par taille (entrepôt unique)
    @Query("SELECT COUNT(s) FROM Slot s JOIN s.parcel p WHERE s.supportedSize = :size")
    long countOccupiedSlotsBySize(@Param("size") PackageSize size);

    // Compter tous les slots par taille (entrepôt unique)
    @Query("SELECT COUNT(s) FROM Slot s WHERE s.supportedSize = :size")
    long countSlotsBySize(@Param("size") PackageSize size);

    // Détecter slots mal utilisés (gaspillage) - entrepôt unique
    @Query("SELECT COUNT(s) FROM Slot s JOIN s.parcel p WHERE " +
           "((s.supportedSize = com.smartlogtrack.entrepot.model.PackageSize.LARGE AND p.size IN (com.smartlogtrack.entrepot.model.PackageSize.SMALL, com.smartlogtrack.entrepot.model.PackageSize.MEDIUM)) OR " +
           "(s.supportedSize = com.smartlogtrack.entrepot.model.PackageSize.MEDIUM AND p.size = com.smartlogtrack.entrepot.model.PackageSize.SMALL) OR " +
           "(s.supportedSize = com.smartlogtrack.entrepot.model.PackageSize.EXTRA_LARGE AND p.size IN (com.smartlogtrack.entrepot.model.PackageSize.SMALL, com.smartlogtrack.entrepot.model.PackageSize.MEDIUM, com.smartlogtrack.entrepot.model.PackageSize.LARGE)))")
    long countMismatchedSlots();

    // Halls critiques (taux > seuil) - entrepôt unique
    @Query("SELECT h.name FROM Hall h JOIN h.floors f JOIN f.rows r JOIN r.slots s " +
           "GROUP BY h.name " +
           "HAVING (CAST(COUNT(CASE WHEN s.parcel IS NOT NULL THEN 1 END) AS double) / COUNT(s)) > :threshold")
    List<String> findCriticalHalls(@Param("threshold") double threshold);

    // Halls disponibles (taux < seuil) - entrepôt unique
    @Query("SELECT h.name FROM Hall h JOIN h.floors f JOIN f.rows r JOIN r.slots s " +
           "GROUP BY h.name " +
           "HAVING (CAST(COUNT(CASE WHEN s.parcel IS NOT NULL THEN 1 END) AS double) / COUNT(s)) < :threshold")
    List<String> findAvailableHalls(@Param("threshold") double threshold);
}