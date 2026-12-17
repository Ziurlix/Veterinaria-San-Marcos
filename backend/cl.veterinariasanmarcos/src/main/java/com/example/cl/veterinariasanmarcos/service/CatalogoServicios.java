package com.example.cl.veterinariasanmarcos.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class CatalogoServicios {

    public record Servicio(
            String categoria,
            String nombre,
            int precio,
            Set<String> especies,
            boolean motivoOpcional
    ) {}

    private static final List<Servicio> SERVICIOS = List.of(
            servicio("Consulta General", "Consulta general ($15.000)", 15000, false, "Perro", "Gato"),
            servicio("Consulta General", "Consulta urgencia ($25.000)", 25000, false, "Perro", "Gato"),
            servicio("Consulta General", "Control postoperatorio ($10.000)", 10000, false, "Perro", "Gato"),
            servicio("Consulta General", "Consulta ave / conejo ($18.000)", 18000, false, "Ave", "Conejo"),
            servicio("Consulta General", "Segunda opinión médica ($20.000)", 20000, false,
                    "Perro", "Gato", "Ave", "Conejo"),
            servicio("Vacunación", "Vacuna antirrábica canina ($12.000)", 12000, true, "Perro"),
            servicio("Vacunación", "Vacuna séxtuple canina ($18.000)", 18000, true, "Perro"),
            servicio("Vacunación", "Vacuna Bordetella canina ($14.000)", 14000, true, "Perro"),
            servicio("Vacunación", "Vacuna bivalente felina ($15.000)", 15000, true, "Gato"),
            servicio("Vacunación", "Vacuna triple felina ($17.000)", 17000, true, "Gato"),
            servicio("Vacunación", "Vacuna antirrábica felina ($12.000)", 12000, true, "Gato"),
            servicio("Cirugía", "Esterilización hembra canina ($80.000)", 80000, false, "Perro"),
            servicio("Cirugía", "Esterilización macho canino ($60.000)", 60000, false, "Perro"),
            servicio("Cirugía", "Esterilización hembra felina ($65.000)", 65000, false, "Gato"),
            servicio("Cirugía", "Esterilización macho felino ($50.000)", 50000, false, "Gato"),
            servicio("Cirugía", "Extirpación de tumor cutáneo ($120.000)", 120000, false, "Perro", "Gato"),
            servicio("Cirugía", "Cesárea de urgencia ($180.000)", 180000, false, "Perro", "Gato"),
            servicio("Desparasitación", "Desparasitación interna pequeños (<10 kg) ($8.000)",
                    8000, false, "Perro"),
            servicio("Desparasitación", "Desparasitación interna medianos (10-25 kg) ($9.500)",
                    9500, false, "Perro"),
            servicio("Desparasitación", "Desparasitación interna grandes (>25 kg) ($11.000)",
                    11000, false, "Perro"),
            servicio("Desparasitación", "Desparasitación interna felina ($8.000)", 8000, false, "Gato"),
            servicio("Desparasitación", "Antiparasitario externo (pipeta) ($7.500)",
                    7500, false, "Perro", "Gato"),
            servicio("Exámenes clínicos", "Hemograma completo ($22.000)", 22000, false, "Perro", "Gato"),
            servicio("Exámenes clínicos", "Perfil bioquímico completo ($35.000)", 35000, false,
                    "Perro", "Gato"),
            servicio("Exámenes clínicos", "Radiografía (1 proyección) ($28.000)", 28000, false,
                    "Perro", "Gato"),
            servicio("Exámenes clínicos", "Ecografía abdominal ($45.000)", 45000, false, "Perro", "Gato"),
            servicio("Exámenes clínicos", "Test de leishmaniasis ($18.000)", 18000, false, "Perro"),
            servicio("Procedimientos y Cuidados", "Corte de uñas ($5.000)", 5000, true, "Perro", "Gato"),
            servicio("Procedimientos y Cuidados", "Limpieza dental ($55.000)", 55000, false,
                    "Perro", "Gato"),
            servicio("Procedimientos y Cuidados", "Microchip identificación ($15.000)", 15000, true,
                    "Perro", "Gato"),
            servicio("Procedimientos y Cuidados", "Hospitalización (por día) ($30.000)", 30000, false,
                    "Perro", "Gato")
    );

    private CatalogoServicios() {}

    public static Optional<Servicio> buscar(String categoria, String nombre, String especie) {
        return SERVICIOS.stream()
                .filter(servicio -> servicio.categoria().equals(categoria)
                        && servicio.nombre().equals(nombre)
                        && servicio.especies().contains(especie))
                .findFirst();
    }

    private static Servicio servicio(
            String categoria,
            String nombre,
            int precio,
            boolean motivoOpcional,
            String... especies
    ) {
        return new Servicio(categoria, nombre, precio, Set.of(especies), motivoOpcional);
    }
}
