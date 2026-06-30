package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.service.CategoriaService;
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

@WebMvcTest({CategoriaController.class, SecurityConfig.class})
public class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaListarCategorias() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Bebestibles");

        when(categoriaService.findAll()).thenReturn(List.of(cat));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Bebestibles"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaObtenerCategoriaPorId() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Abarrotes");

        when(categoriaService.findById(1L)).thenReturn(cat);

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Abarrotes"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlObtenerCategoriaInexistente() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/categorias/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaGuardarCategoria() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Lacteos");

        when(categoriaService.save(any(Categoria.class))).thenReturn(cat);

        String jsonInput = "{\"nombre\":\"Lacteos\"}";

        mockMvc.perform(post("/api/categorias")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Lacteos"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaActualizarCategoria() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Congelados");

        when(categoriaService.findById(1L)).thenReturn(cat);
        when(categoriaService.save(any(Categoria.class))).thenReturn(cat);

        String jsonInput = "{\"nombre\":\"Congelados\"}";

        mockMvc.perform(put("/api/categorias/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Congelados"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlActualizarCategoriaInexistente() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(null);

        String jsonInput = "{\"nombre\":\"Inexistente\"}";

        mockMvc.perform(put("/api/categorias/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaEliminarCategoria() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);

        when(categoriaService.findById(1L)).thenReturn(cat);

        mockMvc.perform(delete("/api/categorias/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlEliminarCategoriaInexistente() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/categorias/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}