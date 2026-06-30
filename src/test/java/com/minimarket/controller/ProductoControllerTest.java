package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;
import com.minimarket.security.service.CustomUserDetailsService; 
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.Optional;

import com.minimarket.security.config.SecurityConfig;

@WebMvcTest({ProductoController.class, SecurityConfig.class})
public class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaListarProductosCuandoEstaAutenticado() throws Exception {
        // Arrange
        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Fideos Lucchetti 400g");
        p.setPrecio(1200.0);
        when(productoService.findAll()).thenReturn(List.of(p));

        // Act y Assert
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Fideos Lucchetti 400g"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaGuardarProductoCuandoEsAdmin() throws Exception {
        // Arrange
        Producto p = new Producto();
        p.setId(2L);
        p.setNombre("Aceite Belmont 1L");
        p.setPrecio(2500.0);
        when(productoService.save(any(Producto.class))).thenReturn(p);

        String jsonInput = "{\"nombre\":\"Aceite Belmont 1L\",\"precio\":2500.0,\"stock\":10}";

        // Act y Assert
        mockMvc.perform(post("/api/productos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Aceite Belmont 1L"));
    }

    @Test
    @WithMockUser(username = "cajero", authorities = {"CAJERO"})
    void noDeberiaGuardarProductoSiEsCajero() throws Exception {
        // Arrange
        String jsonInput = "{\"nombre\":\"Bebida CCU 1.5L\",\"precio\":1500.0,\"stock\":5}";

        // Act y Assert
        mockMvc.perform(post("/api/productos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isForbidden()); // Esperamos el 403 real
    }
    
//================================================

@Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaObtenerProductoPorId() throws Exception {
        Categoria c = new Categoria();
        c.setId(1L);

        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Leche");
        p.setPrecio(1200.0);
        p.setStock(10);
        p.setCategoria(c);

        when(productoService.findById(1L)).thenReturn(p);

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Leche"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaActualizarProductoCuandoEsAdmin() throws Exception {
        Categoria c = new Categoria();
        c.setId(1L);

        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Pan Modificado");
        p.setPrecio(1000.0);
        p.setStock(5);
        p.setCategoria(c);

        when(productoService.findById(1L)).thenReturn(p);
        when(productoService.save(any(Producto.class))).thenReturn(p);

        String jsonInput = "{\"nombre\":\"Pan Modificado\",\"precio\":1000.0,\"stock\":5}";

        mockMvc.perform(put("/api/productos/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Pan Modificado"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaEliminarProductoCuandoEsAdmin() throws Exception {
        Categoria c = new Categoria();
        c.setId(1L);

        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Bebida");
        p.setCategoria(c);

        when(productoService.findById(1L)).thenReturn(p);

        mockMvc.perform(delete("/api/productos/1")
                        .with(csrf()))
                .andExpect(status().isNoContent()); 
    }
    
//===========================================
@Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlObtenerProductoInexistente() throws Exception {
        when(productoService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlActualizarProductoInexistente() throws Exception {
        when(productoService.findById(99L)).thenReturn(null);

        String jsonInput = "{\"nombre\":\"Inexistente\",\"precio\":1000.0,\"stock\":5}";

        mockMvc.perform(put("/api/productos/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlEliminarProductoInexistente() throws Exception {
        when(productoService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/productos/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }


}