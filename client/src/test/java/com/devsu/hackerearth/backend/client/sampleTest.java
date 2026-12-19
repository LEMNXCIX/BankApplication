package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.transaction.Transactional;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
public class sampleTest {

	private ClientService clientService = mock(ClientService.class);
	private ClientController clientController = new ClientController(clientService);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createClientTest() {
        // Arrange
        ClientDto newClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        ClientDto createdClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        when(clientService.create(newClient)).thenReturn(createdClient);

        // Act
        ResponseEntity<ClientDto> response = clientController.create(newClient);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdClient, response.getBody());
    }

    @Test void crearClienteDniDuplicadoTest()
    {
        ClientDto duplicado = new ClientDto(null, "123", "test", "abc123", null, 0, "Adress", "987654321", false);

        when(clientService.create(duplicado))
            .thenThrow(new IllegalArgumentException("Ya existe un cliente con el DNI: 123"));

        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> {
                ResponseEntity<ClientDto> response = clientController.create(duplicado);
                assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            }
        );

        assertEquals("Ya existe un cliente con el DNI: 123", ex.getMessage());
    }

    @Test
    void createAndGetClient_integrationTest() throws Exception {
        ClientDto newClient = new ClientDto(
            null,
            "1234567890",
            "Homero",
            "MRX",
            "Male",
            30,
            "Avenida Siempre viva",
            "0987654321",
            true
        );

        String responseJson = mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newClient)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.dni").value("1234567890"))
            .andExpect(jsonPath("$.name").value("Homero"))
            .andReturn()
            .getResponse()
            .getContentAsString();

        ClientDto created = objectMapper.readValue(responseJson, ClientDto.class);

        mockMvc.perform(get("/api/clients/{id}", created.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.dni").value("1234567890"));
    }
}
