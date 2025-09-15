package com.smartlogtrack.entrepot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlogtrack.entrepot.dto.request.EntreeColisRequestDTO;
import com.smartlogtrack.entrepot.dto.request.ReceptionColisRequestDTO;
import com.smartlogtrack.entrepot.dto.response.SlotResponse;
import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.service.EntrepotService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EntrepotControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private AutoCloseable closeable;

    @Mock
    private EntrepotService entrepotService;

    @InjectMocks
    private EntrepotController entrepotController;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(entrepotController).build();
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    // Test 1: Réceptionner un colis - Succès
    @Test
    void recevoirColis_Success() throws Exception {
        ReceptionColisRequestDTO request = new ReceptionColisRequestDTO();
        request.setReference("COLIS-123");
        request.setSize(PackageSize.MEDIUM);

        mockMvc.perform(post("/api/entrepots/1/reception")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(entrepotService).recevoirColis(any(ReceptionColisRequestDTO.class));
    }

    // Test 2: Réceptionner un colis - Requête invalide
    @Test
    void recevoirColis_BadRequest() throws Exception {
        mockMvc.perform(post("/api/entrepots/1/reception")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // Test 3: Slots disponibles - Succès
    @Test
    void getAvailableSlots_Success() throws Exception {
        SlotResponse slotResponse = SlotResponse.builder()
                .positionCode("A3")
                .supportedSize(PackageSize.MEDIUM)
                .build();

        when(entrepotService.getAvailableSlots(PackageSize.MEDIUM))
                .thenReturn(Collections.singletonList(slotResponse));

        mockMvc.perform(get("/api/entrepots/slots/disponibles")
                        .param("size", "MEDIUM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].positionCode").value("A3"))
                .andExpect(jsonPath("$[0].supportedSize").value("MEDIUM"));
    }

    // Test 4: Slots disponibles - Paramètre manquant
    @Test
    void getAvailableSlots_MissingParameter() throws Exception {
        mockMvc.perform(get("/api/entrepots/slots/disponibles"))
                .andExpect(status().isBadRequest());
    }

    // Test 5: Enregistrer entrée physique - Succès
    @Test
    void enregistrerEntreeColis_Success() throws Exception {
        EntreeColisRequestDTO request = new EntreeColisRequestDTO();
        request.setColisId(1L);
        request.setHallName("Hall A");
        request.setFloorLevel(1);
        request.setRowCode("A");
        request.setPositionCode("A1");
        request.setCommentaire("Fragile");

        mockMvc.perform(post("/api/entrepots/1/entree")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(entrepotService).enregistrerEntreeColis(any(EntreeColisRequestDTO.class));
    }

    // Ajoutez ces tests supplémentaires

    @Test
    void enregistrerEntreeColis_MissingColisId() throws Exception {
        EntreeColisRequestDTO request = new EntreeColisRequestDTO();
        request.setHallName("Hall A");

        mockMvc.perform(post("/api/entrepots/1/entree")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAvailableSlots_InvalidSize() throws Exception {
        mockMvc.perform(get("/api/entrepots/slots/disponibles")
                        .param("size", "INVALID_SIZE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void recevoirColis_InvalidSize() throws Exception {
        mockMvc.perform(post("/api/entrepots/1/reception")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reference\":\"COLIS-123\",\"size\":\"INVALID\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void analyserStructureEntrepot_Success() throws Exception {
        // Mock data
        Map<String, Object> mockAnalysis = new HashMap<>();
        mockAnalysis.put("entrepotName", "Entrepôt Principal");
        mockAnalysis.put("totalHalls", 2);

        when(entrepotService.analyserStructureEntrepot())
                .thenReturn(mockAnalysis);

        // Test
        mockMvc.perform(get("/api/entrepots/1/structure-analytique"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entrepotName").value("Entrepôt Principal"))
                .andExpect(jsonPath("$.totalHalls").value(2));
    }
}