package com.smartlogtrack.entrepot.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Parcel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reference;

    @Enumerated(EnumType.STRING)
    private PackageSize size;

    @OneToOne
    @JoinColumn(name = "slot_id")
    private Slot slot;
}
