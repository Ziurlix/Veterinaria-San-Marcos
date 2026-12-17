package com.example.cl.veterinariasanmarcos.service;

import com.example.cl.veterinariasanmarcos.model.Rol;
import com.example.cl.veterinariasanmarcos.model.Usuario;
import com.example.cl.veterinariasanmarcos.repository.UsuarioRepository;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioAdminServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioAdminService usuarioAdminService;

    @Test
    void listaUsuariosEnPaginasOrdenadasPorCorreo() {
        Usuario cliente = usuario(2L, "cliente@ejemplo.cl", Rol.CLIENTE);
        Pageable pageable = PageRequest.of(0, 20, Sort.by("correo").ascending());
        when(usuarioRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(cliente), pageable, 1));

        UsuarioAdminService.PaginaUsuarios resultado =
                usuarioAdminService.listarUsuarios("", 0, 20);

        assertEquals(1, resultado.total());
        assertEquals("cliente@ejemplo.cl", resultado.usuarios().get(0).correo());
        verify(usuarioRepository).findAll(any(Pageable.class));
    }

    @Test
    void buscaUsuariosPorCorreoSinCargarElListadoCompleto() {
        Usuario cliente = usuario(2L, "cliente@ejemplo.cl", Rol.CLIENTE);
        Pageable pageable = PageRequest.of(0, 20, Sort.by("correo").ascending());
        when(usuarioRepository.findAllByCorreoIgnoreCase(eq("cliente@ejemplo.cl"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(cliente), pageable, 1));

        UsuarioAdminService.PaginaUsuarios resultado =
                usuarioAdminService.listarUsuarios(" cliente@ejemplo.cl ", 0, 20);

        assertEquals(1, resultado.total());
        assertEquals("cliente@ejemplo.cl", resultado.usuarios().get(0).correo());
        verify(usuarioRepository).findAllByCorreoIgnoreCase(
                eq("cliente@ejemplo.cl"), any(Pageable.class));
    }

    @Test
    void administradorPuedeAsignarRolVendedorAOtroUsuario() {
        Usuario trabajador = usuario(2L, "trabajador@ejemplo.cl", Rol.CLIENTE);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(trabajador));
        when(usuarioRepository.save(trabajador)).thenReturn(trabajador);

        UsuarioAdminService.UsuarioResumen actualizado = usuarioAdminService.cambiarRol(
                2L, "admin@ejemplo.cl", Rol.VENDEDOR);

        assertEquals(Rol.VENDEDOR, actualizado.rol());
        verify(usuarioRepository).save(trabajador);
    }

    @Test
    void administradorNoPuedeCambiarSuPropioRol() {
        Usuario administrador = usuario(1L, "admin@ejemplo.cl", Rol.ADMINISTRADOR);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(administrador));

        assertThrows(
                AccessDeniedException.class,
                () -> usuarioAdminService.cambiarRol(
                        1L, "admin@ejemplo.cl", Rol.CLIENTE));

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void noPermiteQuitarElRolAlUltimoAdministrador() {
        Usuario administrador = usuario(1L, "otro-admin@ejemplo.cl", Rol.ADMINISTRADOR);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(administrador));
        when(usuarioRepository.countByRol(Rol.ADMINISTRADOR)).thenReturn(1L);

        assertThrows(
                IllegalStateException.class,
                () -> usuarioAdminService.cambiarRol(
                        1L, "admin@ejemplo.cl", Rol.VENDEDOR));

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    private static Usuario usuario(Long id, String correo, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombre("Usuario de prueba");
        usuario.setCorreo(correo);
        usuario.setTelefono("912345678");
        usuario.setRol(rol);
        usuario.setPassword("hash");
        return usuario;
    }
}
