package com.example.cl.veterinariasanmarcos.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogoServiciosTest {

    @Test
    void devuelveElPrecioDefinidoEnElCatalogo() {
        CatalogoServicios.Servicio servicio = CatalogoServicios
                .buscar("Consulta General", "Consulta general ($15.000)", "Perro")
                .orElseThrow();

        assertEquals(15000, servicio.precio());
    }

    @Test
    void noEncuentraUnServicioParaUnaEspecieNoCompatible() {
        assertTrue(CatalogoServicios
                .buscar("Vacunación", "Vacuna antirrábica canina ($12.000)", "Gato")
                .isEmpty());
    }
}
