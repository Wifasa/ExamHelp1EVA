package org.iesteis.serviciosSocialesUrgencias.repository;

import org.iesteis.serviciosSocialesUrgencias.model.ServicioSocialUrgencia;

import java.util.List;

public interface ServicioSocialUrgenciaRepository {
    /** Reemplaza todos los registros por la lista indicada. */
    void replaceAll(List<ServicioSocialUrgencia> urgencias);

    /** Recupera los registros ordenados por secuencia. */
    List<ServicioSocialUrgencia> findAll();
}
