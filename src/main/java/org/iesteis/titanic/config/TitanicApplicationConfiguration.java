package org.iesteis.titanic.config;

import org.iesteis.accidentesMadrid.config.AccidenteApplicationConfiguration;
import org.iesteis.titanic.repository.JdbcTitanicRepository;
import org.iesteis.titanic.service.TitanicImportService;

/** Configura el servicio Titanic con la conexión MySQL ya definida por la aplicación. */
public final class TitanicApplicationConfiguration {
    /** Impide instanciar la clase de configuración. */
    private TitanicApplicationConfiguration() {
    }

    /** Crea el servicio Titanic con su tabla independiente en MySQL. */
    public static TitanicImportService titanicImportService() {
        return new TitanicImportService(new JdbcTitanicRepository(
                AccidenteApplicationConfiguration.mysqlDataSource()));
    }
}
