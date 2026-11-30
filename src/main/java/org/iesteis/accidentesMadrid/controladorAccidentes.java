package org.iesteis.accidentesMadrid;

import org.iesteis.accidentesMadrid.model.Accidente;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class controladorAccidentes {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Punto de entrada vacío del controlador. */
    public static void main(String[] args) {

    }

    /**
     * Lee y convierte los accidentes de un archivo CSV.
     * @param path ruta del archivo CSV
     * @return accidentes contenidos en el archivo
     */
    public static List<Accidente> gestionarRutas(String path) {
        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(path), StandardCharsets.UTF_8)) {
            return leerAccidentes(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el CSV: " + path, e);
        }
    }

    /**
     * Lee y convierte los accidentes de un recurso CSV.
     * @param nombreRecurso nombre o ruta del recurso
     * @return accidentes contenidos en el recurso
     */
    public static List<Accidente> gestionarRecurso(String nombreRecurso) {
        InputStream recurso = controladorAccidentes.class.getResourceAsStream(nombreRecurso);
        if (recurso == null) {
            throw new IllegalArgumentException("No se encontró el recurso CSV: " + nombreRecurso);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(recurso, StandardCharsets.UTF_8))) {
            return leerAccidentes(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el recurso CSV: " + nombreRecurso, e);
        }
    }

    /** Convierte las filas CSV leídas en objetos accidente. */
    private static List<Accidente> leerAccidentes(BufferedReader reader) throws IOException {
        String cabecera = reader.readLine();
        if (cabecera == null) {
            throw new IllegalArgumentException("El CSV está vacío y no contiene cabecera");
        }

        List<String> columnas = parsearRegistro(cabecera);
        if (!columnas.isEmpty() && columnas.get(0).startsWith("\uFEFF")) {
            columnas.set(0, columnas.get(0).substring(1));
        }
        int indiceNumExpediente = buscarIndiceColumna(columnas, "num_expediente");
        int indiceFecha = buscarIndiceColumna(columnas, "fecha");
        int indiceTipoAccidente = buscarIndiceColumna(columnas, "tipo_accidente");
        int indiceSexo = buscarIndiceColumna(columnas, "sexo");
        int indicePositivaAlcohol = buscarIndiceColumna(columnas, "positiva_alcohol");
        int indicePositivaDroga = buscarIndiceColumna(columnas, "positiva_droga");

        var accidentes = new ArrayList<Accidente>();
        String linea;
        int numeroLinea = 1;
        while ((linea = reader.readLine()) != null) {
            numeroLinea++;
            if (linea.isBlank()) {
                continue;
            }
            try {
                List<String> camposRegistro = parsearRegistro(linea);
                if (camposRegistro.size() != columnas.size()) {
                    throw new IllegalArgumentException("Se esperaban " + columnas.size()
                            + " campos y se encontraron " + camposRegistro.size());
                }
                accidentes.add(new Accidente(
                        camposRegistro.get(indiceNumExpediente),
                        LocalDate.parse(camposRegistro.get(indiceFecha), FORMATO_FECHA),
                        camposRegistro.get(indiceTipoAccidente),
                        camposRegistro.get(indiceSexo),
                        camposRegistro.get(indicePositivaAlcohol),
                        camposRegistro.get(indicePositivaDroga)
                ));
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("Registro CSV no válido en la línea " + numeroLinea, e);
            }
        }
        return accidentes;
    }

    /** Busca una columna obligatoria y devuelve su posición. */
    private static int buscarIndiceColumna(List<String> columnas, String nombreColumna) {
        int indice = columnas.indexOf(nombreColumna);
        if (indice < 0) {
            throw new IllegalArgumentException("Falta la columna requerida en el CSV: " + nombreColumna);
        }
        return indice;
    }

    /** Separa los campos de un registro CSV respetando las comillas. */
    private static List<String> parsearRegistro(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char caracter = linea.charAt(i);
            if (caracter == '"') {
                if (entreComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (caracter == ';' && !entreComillas) {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(caracter);
            }
        }
        if (entreComillas) {
            throw new IllegalArgumentException("Campo CSV con comillas sin cerrar");
        }
        campos.add(campo.toString());
        return campos;
    }
}
