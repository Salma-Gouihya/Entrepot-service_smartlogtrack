package com.smartlogtrack.entrepot.config;

import com.smartlogtrack.entrepot.model.*;
import com.smartlogtrack.entrepot.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final WarehouseRepository warehouseRepository;
    private final ParcelRepository parcelRepository;
    
    @Override
    public void run(String... args) throws Exception {
        if (warehouseRepository.count() == 0) {
            initializeTestData();
        }
    }
    
    private void initializeTestData() {
        // Créer un entrepôt principal
        Warehouse warehouse = new Warehouse();
        warehouse.setName("Entrepôt Central");
        warehouse.setStatus(WarehouseStatus.ACTIF);
        warehouse.setDescription("Entrepôt principal pour la logistique");
        warehouse.setLocation("Zone Industrielle Nord");
        warehouse.setMaxCapacity(1000);
        
        // Créer Hall A
        Hall hallA = new Hall();
        hallA.setName("Hall A");
        hallA.setWarehouse(warehouse);
        
        // Créer Étage 1 du Hall A
        Floor floor1 = new Floor();
        floor1.setLevel(1);
        floor1.setHall(hallA);
        
        // Créer Rangée A du Floor 1
        Row rowA = new Row();
        rowA.setCode("A");
        rowA.setFloor(floor1);
        
        // Créer des slots dans la rangée A
        for (int i = 1; i <= 10; i++) {
            Slot slot = new Slot();
            slot.setPositionCode("A" + i);
            slot.setSupportedSize(PackageSize.MEDIUM);
            slot.setRow(rowA);
            rowA.getSlots().add(slot);
        }
        
        // Créer Rangée B du Floor 1
        Row rowB = new Row();
        rowB.setCode("B");
        rowB.setFloor(floor1);
        
        // Créer des slots dans la rangée B
        for (int i = 1; i <= 10; i++) {
            Slot slot = new Slot();
            slot.setPositionCode("B" + i);
            slot.setSupportedSize(i <= 5 ? PackageSize.SMALL : PackageSize.LARGE);
            slot.setRow(rowB);
            rowB.getSlots().add(slot);
        }
        
        // Ajouter les rangées au floor
        floor1.getRows().add(rowA);
        floor1.getRows().add(rowB);
        
        // Créer Étage 2 du Hall A
        Floor floor2 = new Floor();
        floor2.setLevel(2);
        floor2.setHall(hallA);
        
        // Créer Rangée C du Floor 2
        Row rowC = new Row();
        rowC.setCode("C");
        rowC.setFloor(floor2);
        
        // Créer des slots dans la rangée C
        for (int i = 1; i <= 8; i++) {
            Slot slot = new Slot();
            slot.setPositionCode("C" + i);
            slot.setSupportedSize(PackageSize.EXTRA_LARGE);
            slot.setRow(rowC);
            rowC.getSlots().add(slot);
        }
        
        floor2.getRows().add(rowC);
        
        // Ajouter les floors au hall
        hallA.getFloors().add(floor1);
        hallA.getFloors().add(floor2);
        
        // Créer Hall B
        Hall hallB = new Hall();
        hallB.setName("Hall B");
        hallB.setWarehouse(warehouse);
        
        // Créer Étage 1 du Hall B
        Floor floor3 = new Floor();
        floor3.setLevel(1);
        floor3.setHall(hallB);
        
        // Créer Rangée D du Floor 3
        Row rowD = new Row();
        rowD.setCode("D");
        rowD.setFloor(floor3);
        
        // Créer des slots dans la rangée D
        for (int i = 1; i <= 12; i++) {
            Slot slot = new Slot();
            slot.setPositionCode("D" + i);
            slot.setSupportedSize(PackageSize.MEDIUM);
            slot.setRow(rowD);
            rowD.getSlots().add(slot);
        }
        
        floor3.getRows().add(rowD);
        hallB.getFloors().add(floor3);
        
        // Ajouter les halls à l'entrepôt
        warehouse.getHalls().add(hallA);
        warehouse.getHalls().add(hallB);
        
        // Sauvegarder l'entrepôt (cascade sauvegarde tout)
        warehouseRepository.save(warehouse);
        
        // Créer quelques colis de test
        createTestParcels();
    }
    
    private void createTestParcels() {
        // Colis 1
        Parcel parcel1 = new Parcel();
        parcel1.setReference("COL001");
        parcel1.setExpediteur("Expéditeur A");
        parcel1.setDestinataire("Client A");
        parcel1.setCommentaire("Colis fragile");
        parcel1.setSize(PackageSize.MEDIUM);
        parcel1.setStatus(ParcelStatus.UNPLACED);
        
        // Colis 2
        Parcel parcel2 = new Parcel();
        parcel2.setReference("COL002");
        parcel2.setExpediteur("Expéditeur B");
        parcel2.setDestinataire("Client B");
        parcel2.setCommentaire("Livraison urgente");
        parcel2.setSize(PackageSize.SMALL);
        parcel2.setStatus(ParcelStatus.UNPLACED);
        
        // Colis 3
        Parcel parcel3 = new Parcel();
        parcel3.setReference("COL003");
        parcel3.setExpediteur("Expéditeur C");
        parcel3.setDestinataire("Client C");
        parcel3.setCommentaire("Produit électronique");
        parcel3.setSize(PackageSize.LARGE);
        parcel3.setStatus(ParcelStatus.UNPLACED);
        
        // Colis 4
        Parcel parcel4 = new Parcel();
        parcel4.setReference("COL004");
        parcel4.setExpediteur("Expéditeur D");
        parcel4.setDestinataire("Client D");
        parcel4.setCommentaire("Matériel informatique");
        parcel4.setSize(PackageSize.EXTRA_LARGE);
        parcel4.setStatus(ParcelStatus.UNPLACED);
        
        // Colis 5
        Parcel parcel5 = new Parcel();
        parcel5.setReference("COL005");
        parcel5.setExpediteur("Expéditeur E");
        parcel5.setDestinataire("Client E");
        parcel5.setCommentaire("Documents importants");
        parcel5.setSize(PackageSize.SMALL);
        parcel5.setStatus(ParcelStatus.UNPLACED);
        
        // Colis 6
        Parcel parcel6 = new Parcel();
        parcel6.setReference("COL006");
        parcel6.setExpediteur("Expéditeur F");
        parcel6.setDestinataire("Client F");
        parcel6.setCommentaire("Équipement sportif");
        parcel6.setSize(PackageSize.MEDIUM);
        parcel6.setStatus(ParcelStatus.UNPLACED);
        
        parcelRepository.save(parcel1);
        parcelRepository.save(parcel2);
        parcelRepository.save(parcel3);
        parcelRepository.save(parcel4);
        parcelRepository.save(parcel5);
        parcelRepository.save(parcel6);
    }
}
