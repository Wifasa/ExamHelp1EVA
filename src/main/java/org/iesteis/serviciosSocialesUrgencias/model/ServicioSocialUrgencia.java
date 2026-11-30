package org.iesteis.serviciosSocialesUrgencias.model;

import java.time.LocalDate;

/**
 * Registro de una cita urgente de servicios sociales.
 * Los campos de barrio, sección censal, tramo de edad, sexo y tipo de atención pueden ser nulos.
 * La nacionalidad es obligatoria, aunque el origen puede proporcionarla vacía.
 */
public record ServicioSocialUrgencia(
        int secuencia,
        int codigoCentro,
        String centro,
        String codigoDistritoCentro,
        String distritoCentro,
        String codigoDistrito,
        String distrito,
        String codigoBarrio,
        String barrio,
        String seccionCensal,
        String tramoEdad,
        String nacionalidad,
        String sexo,
        String codigoTipoAtencion,
        String tipoAtencion,
        String codigoTipoSupuestoUrgente,
        String tipoSupuestoUrgente,
        LocalDate fechaCita
) {
}
