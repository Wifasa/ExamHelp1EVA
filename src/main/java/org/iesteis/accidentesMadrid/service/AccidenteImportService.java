package org.iesteis.accidentesMadrid.service;

import org.iesteis.accidentesMadrid.model.Accidente;
import org.iesteis.accidentesMadrid.repository.AccidenteRepository;

import java.util.List;
import java.util.Objects;

public final class AccidenteImportService {
    private final AccidenteRepository accidenteRepository;

    /** Crea el servicio usando el repositorio indicado. */
    public AccidenteImportService(AccidenteRepository accidenteRepository) {
        this.accidenteRepository = Objects.requireNonNull(accidenteRepository, "accidenteRepository");
    }

    /** Guarda la lista completa de accidentes mediante el repositorio. */
    public void guardarAccidentes(List<Accidente> accidentes) {
        accidenteRepository.replaceAll(accidentes);
    }
}
