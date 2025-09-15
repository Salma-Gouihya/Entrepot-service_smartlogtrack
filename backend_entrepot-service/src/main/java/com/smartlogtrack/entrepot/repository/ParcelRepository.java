package com.smartlogtrack.entrepot.repository;

import com.smartlogtrack.entrepot.model.Parcel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    
    /**
     * Trouver tous les colis non encore placés physiquement
     */
    @Query("SELECT p FROM Parcel p WHERE p.status = com.smartlogtrack.entrepot.model.ParcelStatus.UNPLACED")
    List<Parcel> findUnplacedParcels();
}