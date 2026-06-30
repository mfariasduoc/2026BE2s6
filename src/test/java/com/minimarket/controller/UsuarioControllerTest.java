package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.service.UsuarioService;
import com.minimarket.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.minimarket.security.config.SecurityConfig;

@WebMvcTest({UsuarioController.class, SecurityConfig.class})
public class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaListarUsuariosCuandoEsAdmin() throws Exception {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("adminUser");

        when(usuarioService.findAll()).thenReturn(List.of(u));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("adminUser"));
    }

    @Test
    @WithMockUser(username = "cajero", authorities = {"CAJERO"})
    void noDeberiaListarUsuariosSiEsCajero() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isForbidden()); // 403 por falta de privilegios ADMIN
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404SiUsuarioNoExiste() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound());
    }
    //======================================================
@Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaGuardarUsuarioCuandoEsAdmin() throws Exception {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("nuevoUsuario");

        when(usuarioService.save(any(Usuario.class))).thenReturn(u);

        String jsonInput = "{\"username\":\"nuevoUsuario\",\"password\":\"pass123\"}";

        mockMvc.perform(post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("nuevoUsuario"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaActualizarUsuarioCuandoEsAdmin() throws Exception {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("usuarioModificado");

        when(usuarioService.findById(1L)).thenReturn(java.util.Optional.of(u));
        when(usuarioService.save(any(Usuario.class))).thenReturn(u);

        String jsonInput = "{\"username\":\"usuarioModificado\",\"password\":\"newPass\"}";

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/usuarios/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("usuarioModificado"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlActualizarUsuarioInexistente() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(java.util.Optional.empty());

        String jsonInput = "{\"username\":\"noExiste\",\"password\":\"pass\"}";

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/usuarios/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaEliminarUsuarioCuandoEsAdmin() throws Exception {
        Usuario u = new Usuario();
        u.setId(1L);

        when(usuarioService.findById(1L)).thenReturn(java.util.Optional.of(u));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/usuarios/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void deberiaDevolver404AlEliminarUsuarioInexistente() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/usuarios/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }





}