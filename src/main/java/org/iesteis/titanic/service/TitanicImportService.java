package org.iesteis.titanic.service;

import org.iesteis.titanic.model.SurvivalStatistics;
import org.iesteis.titanic.model.TitanicPassenger;
import org.iesteis.titanic.repository.TitanicRepository;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/** Importa pasajeros y calcula las consultas del ejercicio sobre los datos persistidos. */
public final class TitanicImportService {
    private static final String CHILDREN = "niños menores de 12";
    private static final String ADULTS = "adultos (12 o más)";
    private final TitanicRepository repository;

    /** Crea el servicio con el repositorio indicado. */
    public TitanicImportService(TitanicRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    /** Guarda la lista completa de pasajeros mediante el repositorio. */
    public void guardarPasajeros(List<TitanicPassenger> pasajeros) {
        repository.replaceAll(pasajeros);
    }

    /** Devuelve el número total de pasajeros supervivientes. */
    public long totalSupervivientes() {
        long total = 0;
        for (TitanicPassenger pasajero : repository.findAll()) {
            if (pasajero.isSurvived()) {
                total++;
            }
        }
        return total;
    }

    /** Agrupa los pasajeros supervivientes por clase y sexo. */
    public Map<Integer, Map<String, Long>> supervivientesPorClaseYSexo() {
        Map<Integer, Map<String, Long>> resultado = new TreeMap<>();
        for (TitanicPassenger pasajero : repository.findAll()) {
            if (!pasajero.isSurvived()) {
                continue;
            }

            int clase = pasajero.getPassengerClass();
            Map<String, Long> totalesPorSexo = resultado.get(clase);
            if (totalesPorSexo == null) {
                totalesPorSexo = new TreeMap<>();
                resultado.put(clase, totalesPorSexo);
            }

            String sexo = pasajero.getSex();
            Long total = totalesPorSexo.get(sexo);
            totalesPorSexo.put(sexo, total == null ? 1L : total + 1);
        }
        return resultado;
    }

    /** Devuelve el puerto con más pasajeros embarcados, ignorando los datos vacíos. */
    public Optional<String> puertoEmbarqueMasComun() {
        Map<String, Long> totales = new TreeMap<>();
        for (TitanicPassenger pasajero : repository.findAll()) {
            String puerto = pasajero.getEmbarked();
            if (puerto != null && !puerto.isBlank()) {
                Long total = totales.get(puerto);
                totales.put(puerto, total == null ? 1L : total + 1);
            }
        }

        String puertoMasComun = null;
        long mayorTotal = 0;
        for (Map.Entry<String, Long> entrada : totales.entrySet()) {
            if (entrada.getValue() > mayorTotal) {
                puertoMasComun = entrada.getKey();
                mayorTotal = entrada.getValue();
            }
        }
        return Optional.ofNullable(puertoMasComun);
    }

    /** Calcula el total y la tasa de supervivencia de cada puerto conocido. */
    public Map<String, SurvivalStatistics> supervivenciaPorPuerto() {
        Map<String, Long> totales = new TreeMap<>();
        Map<String, Long> supervivientes = new TreeMap<>();
        for (TitanicPassenger pasajero : repository.findAll()) {
            String puerto = pasajero.getEmbarked();
            if (puerto != null && !puerto.isBlank()) {
                Long total = totales.get(puerto);
                totales.put(puerto, total == null ? 1L : total + 1);
                if (pasajero.isSurvived()) {
                    Long supervivientesEnPuerto = supervivientes.get(puerto);
                    supervivientes.put(puerto,
                            supervivientesEnPuerto == null ? 1L : supervivientesEnPuerto + 1);
                }
            }
        }

        Map<String, SurvivalStatistics> resultado = new TreeMap<>();
        for (Map.Entry<String, Long> entrada : totales.entrySet()) {
            String puerto = entrada.getKey();
            Long totalSupervivientes = supervivientes.get(puerto);
            resultado.put(puerto, new SurvivalStatistics(
                    entrada.getValue(), totalSupervivientes == null ? 0 : totalSupervivientes));
        }
        return resultado;
    }

    /** Compara las tasas de supervivencia de menores de 12 años y adultos con edad conocida. */
    public Map<String, SurvivalStatistics> supervivenciaPorGrupoDeEdad() {
        Map<String, Long> totales = new TreeMap<>();
        Map<String, Long> supervivientes = new TreeMap<>();
        for (TitanicPassenger pasajero : repository.findAll()) {
            Double edad = pasajero.getAge();
            if (edad != null) {
                String grupo = edad < 12.0 ? CHILDREN : ADULTS;
                Long total = totales.get(grupo);
                totales.put(grupo, total == null ? 1L : total + 1);
                if (pasajero.isSurvived()) {
                    Long supervivientesEnGrupo = supervivientes.get(grupo);
                    supervivientes.put(grupo,
                            supervivientesEnGrupo == null ? 1L : supervivientesEnGrupo + 1);
                }
            }
        }

        Map<String, SurvivalStatistics> resultado = new TreeMap<>();
        for (Map.Entry<String, Long> entrada : totales.entrySet()) {
            String grupo = entrada.getKey();
            Long totalSupervivientes = supervivientes.get(grupo);
            resultado.put(grupo, new SurvivalStatistics(
                    entrada.getValue(), totalSupervivientes == null ? 0 : totalSupervivientes));
        }
        return resultado;
    }
}
