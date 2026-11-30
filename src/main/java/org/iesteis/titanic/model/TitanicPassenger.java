package org.iesteis.titanic.model;

/** Representa los datos de un pasajero del Titanic usados por el análisis. */
public final class TitanicPassenger {
    private final int passengerId;
    private final int passengerClass;
    private final String name;
    private final String sex;
    private final Double age;
    private final String embarked;
    private final boolean survived;

    /** Crea un pasajero con los campos relevantes del CSV de Titanic. */
    public TitanicPassenger(int passengerId, int passengerClass, String name, String sex,
                            Double age, String embarked, boolean survived) {
        this.passengerId = passengerId;
        this.passengerClass = passengerClass;
        this.name = name;
        this.sex = sex;
        this.age = age;
        this.embarked = embarked;
        this.survived = survived;
    }

    /** Devuelve el identificador original del pasajero. */
    public int getPassengerId() {
        return passengerId;
    }

    /** Devuelve la clase del pasajero. */
    public int getPassengerClass() {
        return passengerClass;
    }

    /** Devuelve el nombre del pasajero. */
    public String getName() {
        return name;
    }

    /** Devuelve el sexo registrado. */
    public String getSex() {
        return sex;
    }

    /** Devuelve la edad o null si no está informada. */
    public Double getAge() {
        return age;
    }

    /** Devuelve el puerto de embarque o null si no está informado. */
    public String getEmbarked() {
        return embarked;
    }

    /** Indica si el pasajero sobrevivió. */
    public boolean isSurvived() {
        return survived;
    }
}
