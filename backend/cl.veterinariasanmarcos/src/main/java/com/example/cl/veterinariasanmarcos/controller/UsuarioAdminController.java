package com.example.cl.veterinariasanmarcos.controller;

import com.example.cl.veterinariasanmarcos.model.Rol;
import com.example.cl.veterinariasanmarcos.service.UsuarioAdminService;
import com.example.cl.veterinariasanmarcos.service.UsuarioAdminService.UsuarioResumen;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Administración de usuarios", description = "Consulta de usuarios y asignación de roles.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioAdminController {

    public record CambiarRolRequest(Rol rol) {}

    private final UsuarioAdminService usuarioAdminService;

    public UsuarioAdminController(UsuarioAdminService usuarioAdminService) {
        this.usuarioAdminService = usuarioAdminService;
    }

    @GetMapping
    @Operation(summary = "Buscar usuarios", description = "Devuelve una página de usuarios o busca por correo exacto; nunca incluye contraseñas.")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios.")
    @ApiResponse(responseCode = "403", description = "Solo un administrador puede consultar usuarios.")
    public ResponseEntity<?> listarUsuarios(
            @RequestParam(defaultValue = "") String correo,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanio
    ) {
        try {
            return ResponseEntity.ok(usuarioAdminService.listarUsuarios(correo, pagina, tamanio));
        } catch (IllegalArgumentException error) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", error.getMessage()));
        }
    }

    @PatchMapping("/{id}/rol")
    @Operation(summary = "Cambiar rol", description = "Asigna CLIENTE, VENDEDOR o ADMINISTRADOR a otro usuario.")
    @ApiResponse(responseCode = "200", description = "Rol actualizado.")
    @ApiResponse(responseCode = "400", description = "El rol no es válido o se intenta quitar el último administrador.")
    @ApiResponse(responseCode = "403", description = "Solo un administrador puede cambiar roles.")
    @ApiResponse(responseCode = "404", description = "No se encontró el usuario.")
    public ResponseEntity<?> cambiarRol(
            @PathVariable Long id,
            @RequestBody CambiarRolRequest request,
            Authentication authentication
    ) {
        try {
            Rol rol = request == null ? null : request.rol();
            return ResponseEntity.ok(usuarioAdminService.cambiarRol(
                    id, authentication.getName(), rol));
        } catch (IllegalArgumentException | IllegalStateException error) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", error.getMessage()));
        } catch (AccessDeniedException error) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensaje", error.getMessage()));
        } catch (NoSuchElementException error) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", error.getMessage()));
        }
    }
}
