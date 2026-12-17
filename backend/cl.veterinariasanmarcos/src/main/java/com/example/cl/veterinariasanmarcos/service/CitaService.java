package com.example.cl.veterinariasanmarcos.service;

import com.example.cl.veterinariasanmarcos.model.Cita;
import com.example.cl.veterinariasanmarcos.model.Usuario;
import com.example.cl.veterinariasanmarcos.repository.CitaRepository;
import com.example.cl.veterinariasanmarcos.repository.UsuarioRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

@Service
public class CitaService {

    public record PaginaAgenda(
            List<Cita> citas,
            int pagina,
            int tamanio,
            boolean haySiguiente,
            boolean hayAnterior
    ) {}

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final ZoneId ZONA_CLINICA = ZoneId.of("America/Santiago");
    private static final Set<LocalTime> HORARIOS_DISPONIBLES = Set.of(
            LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0), LocalTime.of(10, 30),
            LocalTime.of(11, 0), LocalTime.of(11, 30), LocalTime.of(12, 0), LocalTime.of(12, 30),
            LocalTime.of(14, 0), LocalTime.of(14, 30), LocalTime.of(15, 0), LocalTime.of(15, 30),
            LocalTime.of(16, 0), LocalTime.of(16, 30), LocalTime.of(17, 0), LocalTime.of(17, 30),
            LocalTime.of(18, 0), LocalTime.of(18, 30)
    );

    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;

    public CitaService(CitaRepository citaRepository, UsuarioRepository usuarioRepository) {
        this.citaRepository = citaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Cita> listarPorUsuario(String correo) {
        return citaRepository.findByUsuarioCorreoIgnoreCase(correo);
    }

    public PaginaAgenda buscarAgenda(
            String correo,
            String mascota,
            String fecha,
            String servicio,
            int pagina,
            int tamanio
    ) {
        if (pagina < 0 || tamanio < 1 || tamanio > 50) {
                throw new IllegalArgumentException("La página no puede ser negativa y el tamaño debe estar entre 1 y 50.");
        }

        String fechaFiltro = normalizarFechaFiltro(fecha);
        Pageable pageable = PageRequest.of(
                pagina,
                tamanio,
                Sort.by(Sort.Direction.DESC, "id")
        );
        String correoFiltro = normalizarFiltro(correo);
        String mascotaFiltro = normalizarFiltro(mascota);
        String servicioFiltro = normalizarFiltro(servicio);
        boolean sinFiltros = correoFiltro == null
                && mascotaFiltro == null
                && fechaFiltro == null
                && servicioFiltro == null;

        Slice<Cita> resultado = sinFiltros
                ? citaRepository.listarAgenda(pageable)
                : citaRepository.buscarAgenda(
                        correoFiltro == null ? "" : correoFiltro,
                        mascotaFiltro == null ? "" : mascotaFiltro,
                        fechaFiltro == null ? "" : fechaFiltro,
                        servicioFiltro == null ? "" : servicioFiltro,
                        pageable
                );

        return new PaginaAgenda(
                resultado.getContent(),
                resultado.getNumber(),
                resultado.getSize(),
                resultado.hasNext(),
                resultado.hasPrevious()
        );
    }

    public Cita crearCita(String correoUsuario, Cita datos) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        validarYCanonizar(datos);
        if (citaRepository.existsByFechaAndHora(datos.getFecha(), datos.getHora())) {
            throw new RuntimeException("Ese horario ya se encuentra reservado. Elige otro.");
        }

        datos.setUsuario(usuario);
        datos.setEstado("Pendiente");
        datos.setPagado(false);
        return citaRepository.save(datos);
    }

    public List<String> obtenerHorasOcupadas(String fecha) {
        return citaRepository.findByFecha(fecha).stream()
                .map(Cita::getHora)
                .distinct()
                .toList();
    }

    public Cita actualizarCita(Long id, String correoUsuario, boolean esAdmin, Cita datos) {
        Cita existente = citaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada."));

        if (!esAdmin && !existente.getUsuario().getCorreo().equalsIgnoreCase(correoUsuario)) {
            throw new RuntimeException("No tienes permiso para editar esta cita.");
        }

        if (existente.isPagado()) {
            throw new RuntimeException("No se puede modificar una cita que ya fue pagada.");
        }

        if (!esAdmin) {
            LocalDateTime fechaHoraCita = LocalDate.parse(existente.getFecha(), FORMATO_FECHA)
                    .atTime(LocalTime.parse(existente.getHora(), FORMATO_HORA));
            long horasRestantes = ChronoUnit.HOURS.between(
                    LocalDateTime.now(ZONA_CLINICA), fechaHoraCita);

            if (horasRestantes < 2) {
                throw new RuntimeException("Solo puedes editar una cita con al menos 2 horas de anticipación.");
            }
        }

        validarYCanonizar(datos);
        if (citaRepository.existsByFechaAndHoraAndIdNot(datos.getFecha(), datos.getHora(), id)) {
            throw new RuntimeException("Ese horario ya se encuentra reservado. Elige otro.");
        }

        existente.setMascota(datos.getMascota());
        existente.setTipoMascota(datos.getTipoMascota());
        existente.setCategoria(datos.getCategoria());
        existente.setServicio(datos.getServicio());
        existente.setFecha(datos.getFecha());
        existente.setHora(datos.getHora());
        existente.setMotivo(datos.getMotivo());

        return citaRepository.save(existente);
    }

    public void eliminarCita(Long id, String correoUsuario, boolean esAdmin) {
        Cita existente = citaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada."));

        if (!esAdmin && !existente.getUsuario().getCorreo().equalsIgnoreCase(correoUsuario)) {
            throw new RuntimeException("No tienes permiso para eliminar esta cita.");
        }

        citaRepository.delete(existente);
    }

    private void validarYCanonizar(Cita cita) {
        if (cita == null) {
            throw new IllegalArgumentException("Los datos de la cita son obligatorios.");
        }

        cita.setMascota(textoObligatorio(cita.getMascota(), "El nombre de la mascota es obligatorio."));
        cita.setTipoMascota(textoObligatorio(cita.getTipoMascota(), "Selecciona un tipo de mascota."));
        cita.setCategoria(textoObligatorio(cita.getCategoria(), "Selecciona una categoría."));
        cita.setServicio(textoObligatorio(cita.getServicio(), "Selecciona un servicio."));
        cita.setFecha(textoObligatorio(cita.getFecha(), "Selecciona una fecha."));
        cita.setHora(textoObligatorio(cita.getHora(), "Selecciona un horario."));

        CatalogoServicios.Servicio servicio = CatalogoServicios
                .buscar(cita.getCategoria(), cita.getServicio(), cita.getTipoMascota())
                .orElseThrow(() -> new IllegalArgumentException(
                        "El servicio no corresponde a la categoría y tipo de mascota seleccionados."));
        cita.setCategoria(servicio.categoria());
        cita.setServicio(servicio.nombre());

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(cita.getFecha(), FORMATO_FECHA);
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException("La fecha debe tener el formato dd/MM/yyyy.");
        }

        if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("La agenda en línea no permite reservar los domingos.");
        }

        LocalTime hora;
        try {
            hora = LocalTime.parse(cita.getHora(), FORMATO_HORA);
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException("La hora debe tener el formato HH:mm.");
        }

        if (!HORARIOS_DISPONIBLES.contains(hora)) {
            throw new IllegalArgumentException("Selecciona uno de los horarios disponibles de la clínica.");
        }

        if (!fecha.atTime(hora).isAfter(LocalDateTime.now(ZONA_CLINICA))) {
            throw new IllegalArgumentException("La fecha y hora de la cita deben ser futuras.");
        }

        String motivo = cita.getMotivo() == null ? "" : cita.getMotivo().trim();
        if (!servicio.motivoOpcional() && motivo.isEmpty()) {
            throw new IllegalArgumentException("Indica el motivo de la atención.");
        }
        cita.setMotivo(motivo);
    }

    private String textoObligatorio(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }

    private String normalizarFiltro(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private String normalizarFechaFiltro(String fecha) {
        String filtro = normalizarFiltro(fecha);
        if (filtro == null) return null;

        try {
            return LocalDate.parse(filtro, FORMATO_FECHA).format(FORMATO_FECHA);
        } catch (DateTimeParseException error) {
            try {
                return LocalDate.parse(filtro).format(FORMATO_FECHA);
            } catch (DateTimeParseException formatoInvalido) {
                throw new IllegalArgumentException("La fecha del filtro debe tener el formato dd/MM/yyyy.");
            }
        }
    }
}