package com.smartlogtrack.entrepot.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Slot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String positionCode; // Ex: "A3", "B2"

    @Enumerated(EnumType.STRING)
    private PackageSize supportedSize;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "row_id")
    private Row row;

    @OneToOne
    @JoinColumn(name = "parcel_id")
    private Parcel parcel;
}
