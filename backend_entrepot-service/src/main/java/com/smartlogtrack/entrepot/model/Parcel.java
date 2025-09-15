package com.smartlogtrack.entrepot.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "parcel")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Parcel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reference;
    
    private String expediteur;
    
    private String destinataire;
    
    private String commentaire;

    @Enumerated(EnumType.STRING)
    private PackageSize size;

    @Enumerated(EnumType.STRING)
    private ParcelStatus status = ParcelStatus.UNPLACED;

    @OneToOne
    @JoinColumn(name = "slot_id")
    private Slot slot;

    private LocalDateTime receivedAt;
}
