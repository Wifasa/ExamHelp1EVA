package org.iesteis.accidentesMadrid.repository;

import org.iesteis.accidentesMadrid.model.Accidente;

import java.util.List;

public interface AccidenteRepository {
    /** Reemplaza todos los accidentes almacenados por la lista indicada. */
    void replaceAll(List<Accidente> accidentes);

    /** Recupera todos los accidentes almacenados. */
    List<Accidente> findAll();
}
