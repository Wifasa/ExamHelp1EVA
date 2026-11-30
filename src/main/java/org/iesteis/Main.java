package org.iesteis;

import org.iesteis.accidentesMadrid.config.AccidenteApplicationConfiguration;
import org.iesteis.accidentesMadrid.controladorAccidentes;
import org.iesteis.accidentesMadrid.model.Accidente;
import org.iesteis.accidentesMadrid.service.AccidenteImportService;
import org.iesteis.serviciosSocialesUrgencias.ServicioSocialUrgenciaResourceReader;
import org.iesteis.serviciosSocialesUrgencias.model.ServicioSocialUrgencia;
import org.iesteis.serviciosSocialesUrgencias.service.ServicioSocialUrgenciaImportService;
import org.iesteis.titanic.config.TitanicApplicationConfiguration;
import org.iesteis.titanic.csv.TitanicCsvReader;
import org.iesteis.titanic.model.SurvivalStatistics;
import org.iesteis.titanic.model.TitanicPassenger;
import org.iesteis.titanic.service.TitanicImportService;

import java.util.List;

public class Main {
    /** Importa el CSV de accidentes y el JSON de urgencias sociales. */
    public static void main(String[] args) {
        if (args.length > 0 && "--titanic".equalsIgnoreCase(args[0])) {
            importarTitanicYMostrarResultados();
            return;
        }

        importarAccidentes();
        importarUrgenciasSociales();
    }

    private static void importarAccidentes() {
        AccidenteImportService importService = AccidenteApplicationConfiguration.accidenteImportService();
        List<Accidente> accidentes =
                controladorAccidentes.gestionarRecurso("/data/accidentesMadrid2026.csv");
        importService.guardarAccidentes(accidentes);
        System.out.println("Accidentes guardados en la base de datos: " + accidentes.size());
    }

    private static void importarUrgenciasSociales() {
        ServicioSocialUrgenciaImportService urgenciaImportService =
                AccidenteApplicationConfiguration.servicioSocialUrgenciaImportService();
        List<ServicioSocialUrgencia> urgencias = ServicioSocialUrgenciaResourceReader
                .leerRecurso("/data/servicios-sociales-urgencias.json");
        urgenciaImportService.guardarUrgencias(urgencias);
        System.out.println("Urgencias sociales guardadas en la base de datos: " + urgencias.size());
    }

    /** Importa Titanic y muestra los resultados de las tres consultas del ejercicio. */
    private static void importarTitanicYMostrarResultados() {
        List<TitanicPassenger> pasajeros = new TitanicCsvReader().leerRecurso();
        TitanicImportService servicio = TitanicApplicationConfiguration.titanicImportService();
        servicio.guardarPasajeros(pasajeros);

        System.out.println("Pasajeros Titanic guardados: " + pasajeros.size());
        System.out.println("Supervivientes totales: " + servicio.totalSupervivientes());
        System.out.println("Supervivientes por clase y sexo: " + servicio.supervivientesPorClaseYSexo());
        System.out.println("Puerto de embarque más común: "
                + servicio.puertoEmbarqueMasComun().orElse("sin datos"));
        System.out.println("Supervivencia por puerto:");
        servicio.supervivenciaPorPuerto().forEach(Main::imprimirTasa);
        System.out.println("Supervivencia por edad:");
        servicio.supervivenciaPorGrupoDeEdad().forEach(Main::imprimirTasa);
    }

    /** Imprime el recuento y la tasa como porcentaje. */
    private static void imprimirTasa(String grupo, SurvivalStatistics estadisticas) {
        System.out.printf("  %s: %d/%d (%.2f%%)%n", grupo, estadisticas.survivors(),
                estadisticas.totalPassengers(), estadisticas.rate() * 100.0);
    }
}
