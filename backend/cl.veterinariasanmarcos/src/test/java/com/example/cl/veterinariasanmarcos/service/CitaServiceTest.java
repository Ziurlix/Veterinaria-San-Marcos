package com.example.cl.veterinariasanmarcos.service;

import com.example.cl.veterinariasanmarcos.model.Cita;
import com.example.cl.veterinariasanmarcos.model.Usuario;
import com.example.cl.veterinariasanmarcos.repository.CitaRepository;
import com.example.cl.veterinariasanmarcos.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaService citaService;

    @Test
    void clienteNoPuedeEditarCitaConMenosDeDosHorasDeAnticipacion() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("cliente@ejemplo.cl");

        LocalDateTime citaCercana = LocalDateTime.now().plusHours(1);
        Cita existente = new Cita();
        existente.setId(1L);
        existente.setUsuario(usuario);
        existente.setFecha(citaCercana.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        existente.setHora(citaCercana.format(DateTimeFormatter.ofPattern("HH:mm")));
        when(citaRepository.findById(1L)).thenReturn(Optional.of(existente));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.actualizarCita(1L, usuario.getCorreo(), false, new Cita()));

        assertEquals(
                "Solo puedes editar una cita con al menos 2 horas de anticipación.",
                error.getMessage());
        verify(citaRepository, never()).save(existente);
    }

    @Test
    void clienteListaSoloSusCitas() {
        List<Cita> citas = List.of(cita(1L, "cliente@ejemplo.cl", "10/12/2030", "10:00"));
        when(citaRepository.findByUsuarioCorreoIgnoreCase("cliente@ejemplo.cl")).thenReturn(citas);

        List<Cita> resultado = citaService.listarPorUsuario("cliente@ejemplo.cl");

        assertSame(citas, resultado);
        verify(citaRepository).findByUsuarioCorreoIgnoreCase("cliente@ejemplo.cl");
        verify(citaRepository, never()).findAll();
    }

    @Test
    void buscarAgendaNormalizaFiltrosYDevuelveMetadatosPaginados() {
        List<Cita> citas = List.of(cita(30L, "ana@example.cl", "25/11/2026", "11:00"));
        when(citaRepository.buscarAgenda(
                eq("ana@example.cl"),
                eq("Luna"),
                eq("25/11/2026"),
                eq("vacunación"),
                any(Pageable.class)
        )).thenReturn(new SliceImpl<>(citas, PageRequest.of(1, 20), true));

        CitaService.PaginaAgenda resultado = citaService.buscarAgenda(
                " ana@example.cl ",
                " Luna ",
                "25/11/2026",
                " vacunación ",
                1,
                20
        );

        assertEquals(citas, resultado.citas());
        assertEquals(1, resultado.pagina());
        assertEquals(20, resultado.tamanio());
        assertTrue(resultado.haySiguiente());
        assertTrue(resultado.hayAnterior());

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(citaRepository).buscarAgenda(
                eq("ana@example.cl"), eq("Luna"), eq("25/11/2026"), eq("vacunación"), pageable.capture());
        assertEquals(1, pageable.getValue().getPageNumber());
        assertEquals(20, pageable.getValue().getPageSize());
        assertEquals(Sort.Direction.DESC, pageable.getValue().getSort().getOrderFor("id").getDirection());
    }

    @Test
    void buscarAgendaOmiteFiltrosVacios() {
        when(citaRepository.listarAgenda(any(Pageable.class)))
                .thenReturn(new SliceImpl<>(List.of()));

        CitaService.PaginaAgenda resultado =
                citaService.buscarAgenda(" ", null, "", "  ", 0, 20);

        assertTrue(resultado.citas().isEmpty());
        verify(citaRepository).listarAgenda(any(Pageable.class));
        verify(citaRepository, never()).buscarAgenda(
                any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    void buscarAgendaAceptaUnSoloFiltroYDejaLosDemasVacios() {
        when(citaRepository.buscarAgenda(
                eq("ana@example.cl"), eq(""), eq(""), eq(""), any(Pageable.class)
        )).thenReturn(new SliceImpl<>(
                List.of(cita(4L, "ana@example.cl", "25/11/2026", "11:00"))));

        CitaService.PaginaAgenda resultado =
                citaService.buscarAgenda("ana@example.cl", "", null, null, 0, 20);

        assertEquals(1, resultado.citas().size());
        verify(citaRepository).buscarAgenda(
                eq("ana@example.cl"), eq(""), eq(""), eq(""), any(Pageable.class));
    }

    @Test
    void buscarAgendaRechazaFechaInvalidaYParametrosDePaginacion() {
        assertThrows(IllegalArgumentException.class,
                () -> citaService.buscarAgenda("", "", "31/02/2026", "", 0, 20));
        assertThrows(IllegalArgumentException.class,
                () -> citaService.buscarAgenda("", "", "", "", -1, 20));
        assertThrows(IllegalArgumentException.class,
                () -> citaService.buscarAgenda("", "", "", "", 0, 51));

        verify(citaRepository, never()).buscarAgenda(
                any(), any(), any(), any(), any(Pageable.class));
        verify(citaRepository, never()).listarAgenda(any(Pageable.class));
    }

    @Test
    void crearCitaAsociaAlUsuarioYLaDejaPendienteSinPagar() {
        Usuario usuario = usuario("cliente@ejemplo.cl");
        Cita datos = cita(null, null, "10/12/2030", "10:00");
        when(usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));
        when(citaRepository.existsByFechaAndHora("10/12/2030", "10:00")).thenReturn(false);
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cita creada = citaService.crearCita(usuario.getCorreo(), datos);

        assertSame(usuario, creada.getUsuario());
        assertEquals("Pendiente", creada.getEstado());
        assertFalse(creada.isPagado());
        verify(citaRepository).save(datos);
    }

    @Test
    void crearCitaFallaSiElUsuarioNoExiste() {
        when(usuarioRepository.findByCorreoIgnoreCase("noexiste@ejemplo.cl")).thenReturn(Optional.empty());

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.crearCita("noexiste@ejemplo.cl", cita(null, null, "10/12/2030", "10:00")));

        assertEquals("Usuario no encontrado.", error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void crearCitaRechazaUnaFechaPasada() {
        Usuario usuario = usuario("cliente@ejemplo.cl");
        when(usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.crearCita(
                        usuario.getCorreo(), cita(null, null, "10/12/2020", "10:00")));

        assertEquals("La fecha y hora de la cita deben ser futuras.", error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void crearCitaRechazaUnFormatoDeFechaInvalido() {
        Usuario usuario = usuario("cliente@ejemplo.cl");
        when(usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.crearCita(
                        usuario.getCorreo(), cita(null, null, "31/02/2030", "10:00")));

        assertEquals("La fecha debe tener el formato dd/MM/yyyy.", error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void crearCitaRechazaLosDomingos() {
        Usuario usuario = usuario("cliente@ejemplo.cl");
        when(usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.crearCita(
                        usuario.getCorreo(), cita(null, null, "13/12/2026", "10:00")));

        assertEquals("La agenda en línea no permite reservar los domingos.", error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void crearCitaRechazaUnServicioQueNoPerteneceALaMascota() {
        Usuario usuario = usuario("cliente@ejemplo.cl");
        Cita datos = cita(null, null, "10/12/2030", "10:00");
        datos.setTipoMascota("Gato");
        datos.setCategoria("Vacunación");
        datos.setServicio("Vacuna antirrábica canina ($12.000)");
        when(usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.crearCita(usuario.getCorreo(), datos));

        assertEquals(
                "El servicio no corresponde a la categoría y tipo de mascota seleccionados.",
                error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void crearCitaRechazaUnaHoraQueNoEstaEnLaAgenda() {
        Usuario usuario = usuario("cliente@ejemplo.cl");
        when(usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.crearCita(
                        usuario.getCorreo(), cita(null, null, "10/12/2030", "13:00")));

        assertEquals("Selecciona uno de los horarios disponibles de la clínica.", error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void crearCitaNoPermiteModificarElPrecioDefinidoEnElCatalogo() {
        Usuario usuario = usuario("cliente@ejemplo.cl");
        Cita datos = cita(null, null, "10/12/2030", "10:00");
        datos.setServicio("Consulta general ($1)");
        when(usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.crearCita(usuario.getCorreo(), datos));

        assertEquals(
                "El servicio no corresponde a la categoría y tipo de mascota seleccionados.",
                error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void crearCitaRechazaUnHorarioYaReservado() {
        Usuario usuario = usuario("cliente@ejemplo.cl");
        Cita existente = cita(1L, "otro@ejemplo.cl", "10/12/2030", "10:00");
        when(usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));
        when(citaRepository.existsByFechaAndHora("10/12/2030", "10:00")).thenReturn(true);

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.crearCita(
                        usuario.getCorreo(), cita(null, null, "10/12/2030", "10:00")));

        assertEquals("Ese horario ya se encuentra reservado. Elige otro.", error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void horasOcupadasSoloIncluyeLaFechaSolicitadaYNoDuplicaHoras() {
        when(citaRepository.findByFecha("10/12/2030")).thenReturn(List.of(
                cita(1L, "uno@ejemplo.cl", "10/12/2030", "10:00"),
                cita(2L, "dos@ejemplo.cl", "10/12/2030", "10:00"),
                cita(3L, "tres@ejemplo.cl", "10/12/2030", "11:00")));

        List<String> horas = citaService.obtenerHorasOcupadas("10/12/2030");

        assertEquals(List.of("10:00", "11:00"), horas);
    }

    @Test
    void clienteNoPuedeEditarCitaDeOtroUsuario() {
        Cita existente = cita(1L, "dueno@ejemplo.cl", "10/12/2030", "10:00");
        when(citaRepository.findById(1L)).thenReturn(Optional.of(existente));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.actualizarCita(
                        1L, "otro@ejemplo.cl", false, cita(null, null, "11/12/2030", "11:00")));

        assertEquals("No tienes permiso para editar esta cita.", error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void actualizarCitaRechazaUnHorarioOcupadoPorOtraCita() {
        Cita existente = cita(1L, "cliente@ejemplo.cl", "10/12/2030", "10:00");
        when(citaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(citaRepository.existsByFechaAndHoraAndIdNot("11/12/2030", "11:00", 1L)).thenReturn(true);

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.actualizarCita(
                        1L, "admin@ejemplo.cl", true, cita(null, null, "11/12/2030", "11:00")));

        assertEquals("Ese horario ya se encuentra reservado. Elige otro.", error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void administradorPuedeActualizarDatosDeUnaCita() {
        Cita existente = cita(1L, "cliente@ejemplo.cl", "10/12/2030", "10:00");
        Cita datos = cita(null, null, "11/12/2030", "11:00");
        datos.setMascota("Luna");
        datos.setCategoria("Vacunación");
        datos.setServicio("Vacuna antirrábica canina ($12.000)");
        when(citaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(citaRepository.existsByFechaAndHoraAndIdNot("11/12/2030", "11:00", 1L)).thenReturn(false);
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cita actualizada = citaService.actualizarCita(1L, "admin@ejemplo.cl", true, datos);

        assertEquals("Luna", actualizada.getMascota());
        assertEquals("Vacuna antirrábica canina ($12.000)", actualizada.getServicio());
        assertEquals("11/12/2030", actualizada.getFecha());
        assertEquals("11:00", actualizada.getHora());
        assertEquals("cliente@ejemplo.cl", actualizada.getUsuario().getCorreo());
        verify(citaRepository).save(existente);
    }

    @Test
    void actualizarCitaRechazaUnServicioNoValido() {
        Cita existente = cita(1L, "cliente@ejemplo.cl", "10/12/2030", "10:00");
        Cita datos = cita(null, null, "11/12/2030", "11:00");
        datos.setServicio("Consulta general ($1)");
        when(citaRepository.findById(1L)).thenReturn(Optional.of(existente));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> citaService.actualizarCita(1L, "admin@ejemplo.cl", true, datos));

        assertEquals(
                "El servicio no corresponde a la categoría y tipo de mascota seleccionados.",
                error.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void clientePuedeEliminarSuPropiaCita() {
        Cita existente = cita(1L, "cliente@ejemplo.cl", "10/12/2030", "10:00");
        when(citaRepository.findById(1L)).thenReturn(Optional.of(existente));

        citaService.eliminarCita(1L, "CLIENTE@ejemplo.cl", false);

        verify(citaRepository).delete(existente);
    }

    private static Usuario usuario(String correo) {
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        return usuario;
    }

    private static Cita cita(Long id, String correoUsuario, String fecha, String hora) {
        Cita cita = new Cita();
        cita.setId(id);
        cita.setUsuario(correoUsuario == null ? null : usuario(correoUsuario));
        cita.setMascota("Firulais");
        cita.setTipoMascota("Perro");
        cita.setCategoria("Consulta General");
        cita.setServicio("Consulta general ($15.000)");
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setMotivo("Control");
        return cita;
    }
}
