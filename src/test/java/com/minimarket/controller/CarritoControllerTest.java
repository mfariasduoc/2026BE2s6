package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;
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

@WebMvcTest({CarritoController.class, SecurityConfig.class})
public class CarritoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CarritoService carritoService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaListarCarrito() throws Exception {
        Carrito item = new Carrito();
        item.setId(1L);
        item.setCantidad(3);

        when(carritoService.findAll()).thenReturn(List.of(item));

        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cantidad").value(3));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaObtenerCarritoPorId() throws Exception {
        Carrito item = new Carrito();
        item.setId(1L);
        item.setCantidad(1);

        when(carritoService.findById(1L)).thenReturn(item);

        mockMvc.perform(get("/api/carrito/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(1));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlObtenerCarritoInexistente() throws Exception {
        when(carritoService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/carrito/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaAgregarProductoAlCarrito() throws Exception {
        Carrito item = new Carrito();
        item.setId(1L);
        item.setCantidad(2);

        when(carritoService.save(any(Carrito.class))).thenReturn(item);

        String jsonInput = "{\"cantidad\":2}";

        mockMvc.perform(post("/api/carrito")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(2));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaActualizarCarrito() throws Exception {
        Carrito item = new Carrito();
        item.setId(1L);
        item.setCantidad(5);

        when(carritoService.findById(1L)).thenReturn(item);
        when(carritoService.save(any(Carrito.class))).thenReturn(item);

        String jsonInput = "{\"cantidad\":5}";

        mockMvc.perform(put("/api/carrito/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(5));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlActualizarCarritoInexistente() throws Exception {
        when(carritoService.findById(99L)).thenReturn(null);

        String jsonInput = "{\"cantidad\":5}";

        mockMvc.perform(put("/api/carrito/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaEliminarProductoDelCarrito() throws Exception {
        Carrito item = new Carrito();
        item.setId(1L);

        when(carritoService.findById(1L)).thenReturn(item);

        mockMvc.perform(delete("/api/carrito/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlEliminarCarritoInexistente() throws Exception {
        when(carritoService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/carrito/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}