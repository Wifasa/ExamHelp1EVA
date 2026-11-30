package org.iesteis.serviciosSocialesUrgencias.service;

import org.iesteis.serviciosSocialesUrgencias.model.ServicioSocialUrgencia;
import org.iesteis.serviciosSocialesUrgencias.repository.ServicioSocialUrgenciaRepository;

import java.util.List;
import java.util.Objects;

public final class ServicioSocialUrgenciaImportService {
    private final ServicioSocialUrgenciaRepository repository;

    /** Crea el servicio con el repositorio indicado. */
    public ServicioSocialUrgenciaImportService(ServicioSocialUrgenciaRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    /** Guarda el conjunto de citas urgentes. */
    public void guardarUrgencias(List<ServicioSocialUrgencia> urgencias) {
        repository.replaceAll(urgencias);
    }
}
