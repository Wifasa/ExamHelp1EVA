package org.iesteis.serviciosSocialesUrgencias;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iesteis.serviciosSocialesUrgencias.model.ServicioSocialUrgencia;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

/** Lee el recurso JSON y convierte sus objetos al modelo de citas urgentes. */
public final class ServicioSocialUrgenciaResourceReader {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /** Evita instancias; la lectura se ofrece mediante métodos estáticos. */
    private ServicioSocialUrgenciaResourceReader() {
    }

    /** Lee un recurso JSON del classpath. */
    public static List<ServicioSocialUrgencia> leerRecurso(String nombreRecurso) {
        try (InputStream input = ServicioSocialUrgenciaResourceReader.class
                .getResourceAsStream(nombreRecurso)) {
            if (input == null) {
                throw new IllegalArgumentException("No se encontró el recurso JSON: " + nombreRecurso);
            }
            JsonNode root = OBJECT_MAPPER.readTree(input);
            if (root == null || !root.isArray()) {
                throw new IllegalArgumentException("El recurso JSON debe contener un array: " + nombreRecurso);
            }

            List<ServicioSocialUrgencia> urgencias = new ArrayList<>();
            int numeroRegistro = 0;
            for (JsonNode registro : root) {
                numeroRegistro++;
                try {
                    if (!registro.isObject()) {
                        throw new IllegalArgumentException("Se esperaba un objeto JSON");
                    }
                    urgencias.add(mapearRegistro(registro));
                } catch (RuntimeException e) {
                    throw new IllegalArgumentException(
                            "Registro JSON no válido en la posición " + numeroRegistro, e);
                }
            }
            return urgencias;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el recurso JSON: " + nombreRecurso, e);
        }
    }

    /** Convierte un objeto JSON al modelo, validando sus campos requeridos y opcionales. */
    private static ServicioSocialUrgencia mapearRegistro(JsonNode registro) {
        return new ServicioSocialUrgencia(
                enteroRequerido(registro, "Secuencia"),
                enteroRequerido(registro, "Código Centro"),
                textoRequerido(registro, "Centro"),
                textoRequerido(registro, "Código Distrito Centro"),
                textoRequerido(registro, "Distrito Centro"),
                textoRequerido(registro, "Código Distrito"),
                textoRequerido(registro, "Distrito"),
                textoOpcional(registro, "Código Barrio"),
                textoOpcional(registro, "Barrio"),
                textoOpcional(registro, "Sección Censal"),
                textoOpcional(registro, "Tramo Edad"),
                textoRequerido(registro, "Nacionalidad"),
                textoOpcional(registro, "Sexo"),
                textoOpcional(registro, "Código Tipo Atención"),
                textoOpcional(registro, "Tipo Atención"),
                textoRequerido(registro, "Código Tipo Supuesto Urgente"),
                textoRequerido(registro, "Tipo Supuesto Urgente"),
                LocalDate.parse(textoRequerido(registro, "Fecha Cita"), DATE_FORMAT)
        );
    }

    /** Recupera un campo entero obligatorio y rechaza valores ausentes o fuera de rango. */
    private static int enteroRequerido(JsonNode registro, String campo) {
        JsonNode valor = registro.get(campo);
        if (valor == null || !valor.isIntegralNumber() || !valor.canConvertToInt()) {
            throw new IllegalArgumentException("Falta un número entero válido en el campo " + campo);
        }
        return valor.intValue();
    }

    /** Recupera un campo obligatorio como texto, aceptando valores numéricos y vacíos. */
    private static String textoRequerido(JsonNode registro, String campo) {
        String valor = textoOpcional(registro, campo);
        if (valor == null) {
            throw new IllegalArgumentException("Falta el campo obligatorio " + campo);
        }
        return valor;
    }

    /** Devuelve null para campos ausentes o nulos y convierte texto y números a texto. */
    private static String textoOpcional(JsonNode registro, String campo) {
        JsonNode valor = registro.get(campo);
        if (valor == null || valor.isNull()) {
            return null;
        }
        if (!valor.isTextual() && !valor.isNumber()) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser texto o número");
        }
        return valor.asText();
    }
}
