package org.iesteis.titanic.repository;

import org.iesteis.titanic.model.TitanicPassenger;

import java.util.List;

/** Define el almacenamiento de pasajeros del Titanic. */
public interface TitanicRepository {
    /** Sustituye todos los pasajeros almacenados por la lista indicada. */
    void replaceAll(List<TitanicPassenger> pasajeros);

    /** Recupera los pasajeros ordenados por su identificador. */
    List<TitanicPassenger> findAll();
}
