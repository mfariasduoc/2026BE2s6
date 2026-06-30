package com.minimarket.controller;

import com.minimarket.entity.Venta;
import com.minimarket.service.VentaService;
import com.minimarket.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.minimarket.security.config.SecurityConfig;

@WebMvcTest({VentaController.class, SecurityConfig.class})
public class VentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VentaService ventaService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "cajero", authorities = {"CAJERO"})
    void deberiaListarVentasCuandoEsCajero() throws Exception {
        // Arrange
        Venta v = new Venta();
        v.setId(1L);
        v.setFecha(new Date());

        when(ventaService.findAll()).thenReturn(List.of(v));

        // Act y Assert
        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(username = "cajero", authorities = {"CAJERO"})
    void deberiaGuardarVentaCuandoEsCajero() throws Exception {
        // Arrange
        Venta v = new Venta();
        v.setId(1L);
        v.setFecha(new Date());

        when(ventaService.save(any(Venta.class))).thenReturn(v);

        // json simplificado
        String jsonInput = "{}";

        // Act y Assert
        mockMvc.perform(post("/api/ventas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(username = "cajero", authorities = {"CAJERO"})
    void deberiaDevolver404SiVentaNoExiste() throws Exception {
        // Arrange
        when(ventaService.findById(99L)).thenReturn(null);

        // Act y Assert
        mockMvc.perform(get("/api/ventas/99"))
                .andExpect(status().isNotFound());
    }
}