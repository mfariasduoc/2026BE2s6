package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.service.DetalleVentaService;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({DetalleVentaController.class, SecurityConfig.class})
public class DetalleVentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DetalleVentaService detalleVentaService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaListarDetalleVentas() throws Exception {
        DetalleVenta dv = new DetalleVenta();
        dv.setId(1L);
        dv.setCantidad(2);
        dv.setPrecio(1500.0);

        when(detalleVentaService.findAll()).thenReturn(List.of(dv));

        mockMvc.perform(get("/api/detalle-ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].precio").value(1500.0));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaObtenerDetalleVentaPorId() throws Exception {
        DetalleVenta dv = new DetalleVenta();
        dv.setId(1L);
        dv.setCantidad(5);

        when(detalleVentaService.findById(1L)).thenReturn(dv);

        mockMvc.perform(get("/api/detalle-ventas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(5));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlObtenerDetalleInexistente() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/detalle-ventas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaGuardarDetalleVenta() throws Exception {
        DetalleVenta dv = new DetalleVenta();
        dv.setId(1L);
        dv.setCantidad(3);

        when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(dv);

        String jsonInput = "{\"cantidad\":3,\"precio\":2000.0}";

        mockMvc.perform(post("/api/detalle-ventas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(3));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaActualizarDetalleVenta() throws Exception {
        DetalleVenta dv = new DetalleVenta();
        dv.setId(1L);
        dv.setCantidad(10);

        when(detalleVentaService.findById(1L)).thenReturn(dv);
        when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(dv);

        String jsonInput = "{\"cantidad\":10,\"precio\":1000.0}";

        mockMvc.perform(put("/api/detalle-ventas/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(10));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlActualizarDetalleInexistente() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        String jsonInput = "{\"cantidad\":10}";

        mockMvc.perform(put("/api/detalle-ventas/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaEliminarDetalleVenta() throws Exception {
        DetalleVenta dv = new DetalleVenta();
        dv.setId(1L);

        when(detalleVentaService.findById(1L)).thenReturn(dv);

        mockMvc.perform(delete("/api/detalle-ventas/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlEliminarDetalleInexistente() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/detalle-ventas/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}