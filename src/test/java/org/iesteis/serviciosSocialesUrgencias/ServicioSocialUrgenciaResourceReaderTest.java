package org.iesteis.serviciosSocialesUrgencias;

import org.iesteis.serviciosSocialesUrgencias.model.ServicioSocialUrgencia;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ServicioSocialUrgenciaResourceReaderTest {
    /** Verifica el tamaño del conjunto, la conversión de datos y el tratamiento de nulos. */
    @Test
    void readsAllRecordsAndMapsOptionalFieldsAndDates() {
        List<ServicioSocialUrgencia> urgencias =
                ServicioSocialUrgenciaResourceReader.leerRecurso("/data/servicios-sociales-urgencias.json");

        assertEquals(2171, urgencias.size());
        assertEquals(1, urgencias.get(0).secuencia());
        assertEquals(87, urgencias.get(0).codigoCentro());
        assertEquals("CSS Entrevías", urgencias.get(0).centro());
        assertEquals("016", urgencias.get(0).seccionCensal());
        assertEquals(LocalDate.of(2026, 1, 2), urgencias.get(0).fechaCita());

        ServicioSocialUrgencia registroConNulos = urgencias.get(331);
        assertEquals(332, registroConNulos.secuencia());
        assertNull(registroConNulos.codigoBarrio());
        assertNull(registroConNulos.seccionCensal());
        assertNull(registroConNulos.sexo());
        assertNull(registroConNulos.tipoAtencion());
        assertEquals("", registroConNulos.nacionalidad());
    }
}
