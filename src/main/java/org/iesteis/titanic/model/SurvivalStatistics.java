package org.iesteis.titanic.model;

/** Resume el total de pasajeros y supervivientes de una agrupación. */
public record SurvivalStatistics(long totalPassengers, long survivors) {
    /** Calcula la proporción de supervivientes, o cero si no hay pasajeros. */
    public double rate() {
        return totalPassengers == 0 ? 0.0 : (double) survivors / totalPassengers;
    }
}
