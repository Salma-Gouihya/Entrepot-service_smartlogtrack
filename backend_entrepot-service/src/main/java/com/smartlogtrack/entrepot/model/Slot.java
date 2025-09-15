package com.smartlogtrack.entrepot.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Slot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String positionCode; // Ex: "A3", "B2"

    @Enumerated(EnumType.STRING)
    private PackageSize supportedSize;

    @ManyToOne
    @JoinColumn(name = "row_id")
    private Row row;

    @OneToOne(mappedBy = "slot")
    private Parcel parcel;
}
