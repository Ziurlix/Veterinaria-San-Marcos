package com.example.cl.veterinariasanmarcos.repository;

import com.example.cl.veterinariasanmarcos.model.Cita;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    Optional<Cita> findByIdAndUsuarioCorreoIgnoreCase(Long id, String correo);
    Optional<Cita> findByBuyOrderAndUsuarioCorreoIgnoreCase(String buyOrder, String correo);
    List<Cita> findByUsuarioCorreoIgnoreCase(String correo);
    List<Cita> findByFecha(String fecha);
    boolean existsByFechaAndHora(String fecha, String hora);
    boolean existsByFechaAndHoraAndIdNot(String fecha, String hora, Long id);

    @Query("select c from Cita c join fetch c.usuario")
    Slice<Cita> listarAgenda(Pageable pageable);

    @Query("""
            select c from Cita c
            join c.usuario u
            where (:correo = '' or lower(u.correo) = lower(:correo))
              and (:mascota = '' or lower(c.mascota) like lower(concat('%', :mascota, '%')))
              and (:fecha = '' or c.fecha = :fecha)
              and (:servicio = ''
                   or lower(c.categoria) like lower(concat('%', :servicio, '%'))
                   or lower(c.servicio) like lower(concat('%', :servicio, '%')))
            """)
    Slice<Cita> buscarAgenda(
            @Param("correo") String correo,
            @Param("mascota") String mascota,
            @Param("fecha") String fecha,
            @Param("servicio") String servicio,
            Pageable pageable
    );
}