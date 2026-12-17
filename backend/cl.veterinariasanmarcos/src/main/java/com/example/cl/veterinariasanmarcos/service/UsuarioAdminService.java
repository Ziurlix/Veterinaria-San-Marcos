package com.example.cl.veterinariasanmarcos.service;

import com.example.cl.veterinariasanmarcos.model.Rol;
import com.example.cl.veterinariasanmarcos.model.Usuario;
import com.example.cl.veterinariasanmarcos.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UsuarioAdminService {

    public record UsuarioResumen(
            Long id,
            String nombre,
            String correo,
            String telefono,
            Rol rol
    ) {
        static UsuarioResumen from(Usuario usuario) {
            return new UsuarioResumen(
                    usuario.getId(),
                    usuario.getNombre(),
                    usuario.getCorreo(),
                    usuario.getTelefono(),
                    usuario.getRol()
            );
        }
    }

    private final UsuarioRepository usuarioRepository;

    public UsuarioAdminService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public record PaginaUsuarios(
            List<UsuarioResumen> usuarios,
            int pagina,
            int tamanio,
            long total,
            int totalPaginas
    ) {}

    public PaginaUsuarios listarUsuarios(String correo, int pagina, int tamanio) {
        if (pagina < 0 || tamanio < 1 || tamanio > 50) {
            throw new IllegalArgumentException("La página debe ser positiva y el tamaño debe estar entre 1 y 50.");
        }

        Pageable pageable = PageRequest.of(pagina, tamanio, Sort.by("correo").ascending());
        Page<Usuario> resultado = correo == null || correo.isBlank()
                ? usuarioRepository.findAll(pageable)
                : usuarioRepository.findAllByCorreoIgnoreCase(correo.trim(), pageable);

        return new PaginaUsuarios(
                resultado.getContent().stream().map(UsuarioResumen::from).toList(),
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages()
        );
    }

    @Transactional
    public UsuarioResumen cambiarRol(Long id, String correoAdministrador, Rol nuevoRol) {
        if (nuevoRol == null) {
            throw new IllegalArgumentException("Debes seleccionar un rol válido.");
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el usuario."));

        if (usuario.getCorreo().equalsIgnoreCase(correoAdministrador)) {
            throw new AccessDeniedException("No puedes cambiar tu propio rol.");
        }

        if (usuario.getRol() == Rol.ADMINISTRADOR
                && nuevoRol != Rol.ADMINISTRADOR
                && usuarioRepository.countByRol(Rol.ADMINISTRADOR) <= 1) {
            throw new IllegalStateException("Debe existir al menos un administrador.");
        }

        usuario.setRol(nuevoRol);
        return UsuarioResumen.from(usuarioRepository.save(usuario));
    }
}
