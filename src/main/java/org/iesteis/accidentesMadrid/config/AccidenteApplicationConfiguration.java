package org.iesteis.accidentesMadrid.config;

import org.iesteis.accidentesMadrid.repository.AccidenteRepository;
import org.iesteis.accidentesMadrid.repository.JdbcAccidenteRepository;
import org.iesteis.accidentesMadrid.service.AccidenteImportService;
import org.iesteis.serviciosSocialesUrgencias.repository.JdbcServicioSocialUrgenciaRepository;
import org.iesteis.serviciosSocialesUrgencias.repository.ServicioSocialUrgenciaRepository;
import org.iesteis.serviciosSocialesUrgencias.service.ServicioSocialUrgenciaImportService;
import com.mysql.cj.jdbc.MysqlDataSource;
import io.github.cdimascio.dotenv.Dotenv;

import javax.sql.DataSource;

public final class AccidenteApplicationConfiguration {
    private static final String DB_URL_ENV = "ACCIDENTES_DB_URL";
    private static final String DB_USER_ENV = "ACCIDENTES_DB_USER";
    private static final String DB_PASSWORD_ENV = "ACCIDENTES_DB_PASSWORD";
    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    /** Impide instanciar la clase de configuración. */
    private AccidenteApplicationConfiguration() {
    }

    /**
     * Crea el servicio de importación con MySQL usando el archivo .env o variables del sistema.
     */
    public static AccidenteImportService accidenteImportService() {
        AccidenteRepository repository = new JdbcAccidenteRepository(mysqlDataSource());
        return new AccidenteImportService(repository);
    }

    /** Crea el servicio de urgencias sociales usando la conexión MySQL compartida. */
    public static ServicioSocialUrgenciaImportService servicioSocialUrgenciaImportService() {
        ServicioSocialUrgenciaRepository repository =
                new JdbcServicioSocialUrgenciaRepository(mysqlDataSource());
        return new ServicioSocialUrgenciaImportService(repository);
    }

    /** Crea la conexión MySQL compartida desde la configuración existente. */
    public static DataSource mysqlDataSource() {
        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setURL(requiredEnvironmentVariable(DB_URL_ENV));
        dataSource.setUser(requiredEnvironmentVariable(DB_USER_ENV));
        dataSource.setPassword(requiredEnvironmentVariable(DB_PASSWORD_ENV));
        return dataSource;
    }

    /** Obtiene una configuración obligatoria desde el entorno o el archivo .env. */
    private static String requiredEnvironmentVariable(String name) {
        String value = DOTENV.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Debe configurarse " + name + " en el archivo .env o en el entorno");
        }
        return value;
    }
}
