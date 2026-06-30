package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.service.InventarioService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.minimarket.security.config.SecurityConfig;

@WebMvcTest({InventarioController.class, SecurityConfig.class})
public class InventarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventarioService inventarioService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaListarMovimientosCuandoEsAdmin() throws Exception {
        // Arrange
        Inventario inv = new Inventario();
        inv.setId(1L);
        inv.setCantidad(20);
        inv.setTipoMovimiento("Entrada");
        inv.setFechaMovimiento(new Date());
        
        when(inventarioService.findAll()).thenReturn(List.of(inv));

        // Act y Assert
        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cantidad").value(20))
                .andExpect(jsonPath("$[0].tipoMovimiento").value("Entrada"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaRegistrarMovimientoCuandoEsAdmin() throws Exception {
        // Arrange
        Inventario inv = new Inventario();
        inv.setId(1L);
        inv.setCantidad(50);
        inv.setTipoMovimiento("Entrada");

        when(inventarioService.save(any(Inventario.class))).thenReturn(inv);

        String jsonInput = "{\"cantidad\":50,\"tipoMovimiento\":\"Entrada\"}";

        // Act y Assert
        mockMvc.perform(post("/api/inventario")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(50));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404SiMovimientoNoExiste() throws Exception {
        // Arrange
        when(inventarioService.findById(99L)).thenReturn(null);

        // Act y Assert
        mockMvc.perform(get("/api/inventario/99"))
                .andExpect(status().isNotFound()); // Verifica que lance el ResponseEntity.notFound()
    }

    @Test
    @WithMockUser(username = "cajero", authorities = {"CAJERO"})
    void noDeberiaRegistrarMovimientoSiEsCajero() throws Exception {
        // Arrange
        String jsonInput = "{\"cantidad\":10,\"tipoMovimiento\":\"Salida\"}";

        // Act y Assert
        mockMvc.perform(post("/api/inventario")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isForbidden()); // Espera el 403 por falta de autoridad ADMIN
    }
    //========================================================================

@Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlObtenerMovimientoInexistente() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/inventario/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaActualizarMovimientoCuandoEsAdmin() throws Exception {
        com.minimarket.entity.Inventario i = new com.minimarket.entity.Inventario();
        i.setId(1L);
        i.setTipoMovimiento("ENTRADA");
        i.setCantidad(50);

        when(inventarioService.findById(1L)).thenReturn(i);
        when(inventarioService.save(any(com.minimarket.entity.Inventario.class))).thenReturn(i);

        String jsonInput = "{\"tipoMovimiento\":\"ENTRADA\",\"cantidad\":50}";

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/inventario/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(50));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlActualizarMovimientoInexistente() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(null);

        String jsonInput = "{\"tipoMovimiento\":\"SALIDA\",\"cantidad\":10}";

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/inventario/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaEliminarMovimientoCuandoEsAdmin() throws Exception {
        com.minimarket.entity.Inventario i = new com.minimarket.entity.Inventario();
        i.setId(1L);

        when(inventarioService.findById(1L)).thenReturn(i);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/inventario/1")
                        .with(csrf()))
                .andExpect(status().isNoContent()); // O .isOk() según tu controlador
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlEliminarMovimientoInexistente() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(null);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/inventario/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }



}