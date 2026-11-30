package org.iesteis.accidentesMadrid.model;

import java.time.LocalDate;
import java.util.Optional;

public class Accidente {
    private String numExpediente;
    private LocalDate fecha;
    private String tipoAccidente;
    private String sexo;
    private String positivaAlcohol;
    private Optional<String> positivaDroga;

    /** Crea un accidente con los datos del registro correspondiente. */
    public Accidente(String numExpediente, LocalDate fecha, String tipoAccidente, String sexo,
                     String positivaAlcohol, String positivaDroga) {
        this.numExpediente = numExpediente;
        this.fecha = fecha;
        this.tipoAccidente = tipoAccidente;
        this.sexo = sexo;
        this.positivaAlcohol = positivaAlcohol;
        this.positivaDroga = Optional.ofNullable(positivaDroga).filter(value -> !value.isBlank());
    }

    /** Devuelve la fecha del accidente. */
    public LocalDate getFecha() {
        return fecha;
    }

    /** Actualiza la fecha del accidente. */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /** Devuelve el tipo de accidente. */
    public String getTipo_accidente() {
        return tipoAccidente;
    }

    /** Actualiza el tipo de accidente. */
    public void setTipo_accidente(String tipoAccidente) {
        this.tipoAccidente = tipoAccidente;
    }

    /** Devuelve el sexo registrado. */
    public String getSexo() {
        return sexo;
    }

    /** Actualiza el sexo registrado. */
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    /** Devuelve el resultado de la prueba de alcohol. */
    public String getPositiva_alcohol() {
        return positivaAlcohol;
    }

    /** Actualiza el resultado de la prueba de alcohol. */
    public void setPositiva_alcohol(String positivaAlcohol) {
        this.positivaAlcohol = positivaAlcohol;
    }

    /** Devuelve, si existe, el resultado de la prueba de drogas. */
    public Optional<String> getPositiva_droga() {
        return positivaDroga;
    }

    /** Actualiza el resultado opcional de la prueba de drogas. */
    public void setPositiva_droga(Optional<String> positivaDroga) {
        this.positivaDroga = positivaDroga;
    }

    /** Devuelve el número de expediente. */
    public String getNum_expediente() {
        return numExpediente;
    }

    /** Actualiza el número de expediente. */
    public void setNum_expediente(String numExpediente) {
        this.numExpediente = numExpediente;
    }
}
