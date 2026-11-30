package org.iesteis.titanic.csv;

import org.iesteis.titanic.model.TitanicPassenger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lee pasajeros de un CSV estándar con cabeceras y campos entrecomillados. */
public final class TitanicCsvReader {
    public static final String DEFAULT_RESOURCE = "/data/titanic.csv";
    private static final List<String> REQUIRED_COLUMNS = List.of(
            "passenger_id", "pclass", "name", "sex", "age", "embarked", "survived"
    );

    /** Lee el CSV Titanic incluido en el classpath. */
    public List<TitanicPassenger> leerRecurso() {
        return leerRecurso(DEFAULT_RESOURCE);
    }

    /** Lee un CSV Titanic desde el recurso indicado. */
    public List<TitanicPassenger> leerRecurso(String nombreRecurso) {
        InputStream recurso = TitanicCsvReader.class.getResourceAsStream(nombreRecurso);
        if (recurso == null) {
            throw new IllegalArgumentException("No se encontró el CSV de Titanic: " + nombreRecurso
                    + ". Coloca el archivo en src/main/resources/data/titanic.csv.");
        }
        try (Reader reader = new InputStreamReader(recurso, StandardCharsets.UTF_8)) {
            return leer(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el CSV de Titanic: " + nombreRecurso, e);
        }
    }

    /** Convierte las filas CSV en pasajeros, localizando los campos mediante sus cabeceras. */
    public List<TitanicPassenger> leer(Reader reader) throws IOException {
        List<List<String>> registros = leerRegistros(reader);
        if (registros.isEmpty()) {
            throw new IllegalArgumentException("El CSV de Titanic está vacío y no contiene cabecera");
        }
        List<String> cabeceras = new ArrayList<>(registros.get(0));
        if (!cabeceras.isEmpty() && cabeceras.get(0).startsWith("\uFEFF")) {
            cabeceras.set(0, cabeceras.get(0).substring(1));
        }
        Map<String, Integer> indices = new HashMap<>();
        for (String columna : REQUIRED_COLUMNS) {
            int indice = cabeceras.indexOf(columna);
            if (indice < 0) {
                throw new IllegalArgumentException("Falta la columna requerida en el CSV de Titanic: " + columna);
            }
            indices.put(columna, indice);
        }

        List<TitanicPassenger> pasajeros = new ArrayList<>();
        for (int i = 1; i < registros.size(); i++) {
            List<String> campos = registros.get(i);
            if (campos.size() != cabeceras.size()) {
                throw new IllegalArgumentException("Registro CSV de Titanic no válido en la fila " + (i + 1)
                        + ": se esperaban " + cabeceras.size() + " campos y se encontraron " + campos.size());
            }
            try {
                String edad = campo(campos, indices, "age").trim();
                String embarque = campo(campos, indices, "embarked").trim();
                int sobrevivio = Integer.parseInt(campo(campos, indices, "survived").trim());
                if (sobrevivio != 0 && sobrevivio != 1) {
                    throw new IllegalArgumentException("El valor de survived debe ser 0 o 1");
                }
                pasajeros.add(new TitanicPassenger(
                        Integer.parseInt(campo(campos, indices, "passenger_id").trim()),
                        Integer.parseInt(campo(campos, indices, "pclass").trim()),
                        campo(campos, indices, "name"),
                        campo(campos, indices, "sex").trim(),
                        edad.isEmpty() ? null : Double.valueOf(edad),
                        embarque.isEmpty() ? null : embarque,
                        sobrevivio == 1
                ));
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("Registro CSV de Titanic no válido en la fila " + (i + 1), e);
            }
        }
        return pasajeros;
    }

    /** Separa registros CSV respetando comas, comillas escapadas y saltos de línea entrecomillados. */
    private List<List<String>> leerRegistros(Reader reader) throws IOException {
        PushbackReader input = new PushbackReader(new BufferedReader(reader), 1);
        List<List<String>> registros = new ArrayList<>();
        List<String> registro = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreComillas = false;
        boolean despuesDeComilla = false;
        int valor;
        while ((valor = input.read()) != -1) {
            char caracter = (char) valor;
            if (entreComillas) {
                if (caracter == '"') {
                    int siguiente = input.read();
                    if (siguiente == '"') {
                        campo.append('"');
                    } else {
                        entreComillas = false;
                        despuesDeComilla = true;
                        if (siguiente != -1) {
                            input.unread(siguiente);
                        }
                    }
                } else {
                    campo.append(caracter);
                }
            } else if (despuesDeComilla) {
                if (caracter == ',') {
                    agregarCampo(registro, campo);
                    despuesDeComilla = false;
                } else if (caracter == '\n' || caracter == '\r') {
                    agregarRegistro(registros, registro, campo);
                    despuesDeComilla = false;
                    if (caracter == '\r') {
                        consumirSaltoLinea(input);
                    }
                } else {
                    throw new IllegalArgumentException("Hay caracteres inesperados después de una comilla CSV");
                }
            } else if (caracter == '"') {
                if (campo.length() != 0) {
                    throw new IllegalArgumentException("Comilla inesperada en un campo CSV");
                }
                entreComillas = true;
            } else if (caracter == ',') {
                agregarCampo(registro, campo);
            } else if (caracter == '\n' || caracter == '\r') {
                agregarRegistro(registros, registro, campo);
                if (caracter == '\r') {
                    consumirSaltoLinea(input);
                }
            } else {
                campo.append(caracter);
            }
        }
        if (entreComillas) {
            throw new IllegalArgumentException("Campo CSV de Titanic con comillas sin cerrar");
        }
        if (!registro.isEmpty() || campo.length() > 0 || despuesDeComilla) {
            agregarRegistro(registros, registro, campo);
        }
        return registros;
    }

    /** Añade el campo actual y vacía el búfer para el siguiente. */
    private void agregarCampo(List<String> registro, StringBuilder campo) {
        registro.add(campo.toString());
        campo.setLength(0);
    }

    /** Finaliza y almacena un registro CSV, ignorando las líneas completamente vacías. */
    private void agregarRegistro(List<List<String>> registros, List<String> registro, StringBuilder campo) {
        agregarCampo(registro, campo);
        if (registro.size() != 1 || !registro.get(0).isEmpty()) {
            registros.add(new ArrayList<>(registro));
        }
        registro.clear();
    }

    /** Consume el salto LF opcional que sigue a un CR. */
    private void consumirSaltoLinea(PushbackReader input) throws IOException {
        int siguiente = input.read();
        if (siguiente != -1 && siguiente != '\n') {
            input.unread(siguiente);
        }
    }

    /** Recupera un campo mediante la cabecera ya validada. */
    private String campo(List<String> campos, Map<String, Integer> indices, String nombre) {
        return campos.get(indices.get(nombre));
    }
}
