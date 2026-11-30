package org.iesteis.serviciosSocialesUrgencias.repository;

import org.iesteis.serviciosSocialesUrgencias.model.ServicioSocialUrgencia;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class JdbcServicioSocialUrgenciaRepository implements ServicioSocialUrgenciaRepository {
    private static final String INSERT_SQL = """
            INSERT INTO servicio_social_urgencia (
                secuencia, codigo_centro, centro, codigo_distrito_centro, distrito_centro,
                codigo_distrito, distrito, codigo_barrio, barrio, seccion_censal,
                tramo_edad, nacionalidad, sexo, codigo_tipo_atencion, tipo_atencion,
                codigo_tipo_supuesto_urgente, tipo_supuesto_urgente, fecha_cita
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final DataSource dataSource;

    /** Crea el repositorio y prepara su tabla. */
    public JdbcServicioSocialUrgenciaRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
        initializeSchema();
    }

    /** Sustituye todos los registros de forma transaccional. */
    @Override
    public void replaceAll(List<ServicioSocialUrgencia> urgencias) {
        Objects.requireNonNull(urgencias, "urgencias");
        try (Connection connection = dataSource.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement();
                 PreparedStatement insert = connection.prepareStatement(INSERT_SQL)) {
                statement.executeUpdate("DELETE FROM servicio_social_urgencia");
                for (ServicioSocialUrgencia urgencia : urgencias) {
                    insertar(insert, urgencia);
                }
                insert.executeBatch();
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron guardar las urgencias sociales", e);
        }
    }

    /** Recupera todos los registros ordenados por su secuencia de origen. */
    @Override
    public List<ServicioSocialUrgencia> findAll() {
        String query = """
                SELECT secuencia, codigo_centro, centro, codigo_distrito_centro, distrito_centro,
                       codigo_distrito, distrito, codigo_barrio, barrio, seccion_censal,
                       tramo_edad, nacionalidad, sexo, codigo_tipo_atencion, tipo_atencion,
                       codigo_tipo_supuesto_urgente, tipo_supuesto_urgente, fecha_cita
                FROM servicio_social_urgencia
                ORDER BY secuencia
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            List<ServicioSocialUrgencia> urgencias = new ArrayList<>();
            while (results.next()) {
                urgencias.add(new ServicioSocialUrgencia(
                        results.getInt("secuencia"),
                        results.getInt("codigo_centro"),
                        results.getString("centro"),
                        results.getString("codigo_distrito_centro"),
                        results.getString("distrito_centro"),
                        results.getString("codigo_distrito"),
                        results.getString("distrito"),
                        results.getString("codigo_barrio"),
                        results.getString("barrio"),
                        results.getString("seccion_censal"),
                        results.getString("tramo_edad"),
                        results.getString("nacionalidad"),
                        results.getString("sexo"),
                        results.getString("codigo_tipo_atencion"),
                        results.getString("tipo_atencion"),
                        results.getString("codigo_tipo_supuesto_urgente"),
                        results.getString("tipo_supuesto_urgente"),
                        results.getDate("fecha_cita").toLocalDate()
                ));
            }
            return urgencias;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron recuperar las urgencias sociales", e);
        }
    }

    /** Añade un registro a un lote JDBC en el orden de columnas esperado. */
    private static void insertar(PreparedStatement insert, ServicioSocialUrgencia urgencia)
            throws SQLException {
        insert.setInt(1, urgencia.secuencia());
        insert.setInt(2, urgencia.codigoCentro());
        insert.setString(3, urgencia.centro());
        insert.setString(4, urgencia.codigoDistritoCentro());
        insert.setString(5, urgencia.distritoCentro());
        insert.setString(6, urgencia.codigoDistrito());
        insert.setString(7, urgencia.distrito());
        insert.setString(8, urgencia.codigoBarrio());
        insert.setString(9, urgencia.barrio());
        insert.setString(10, urgencia.seccionCensal());
        insert.setString(11, urgencia.tramoEdad());
        insert.setString(12, urgencia.nacionalidad());
        insert.setString(13, urgencia.sexo());
        insert.setString(14, urgencia.codigoTipoAtencion());
        insert.setString(15, urgencia.tipoAtencion());
        insert.setString(16, urgencia.codigoTipoSupuestoUrgente());
        insert.setString(17, urgencia.tipoSupuestoUrgente());
        insert.setObject(18, urgencia.fechaCita());
        insert.addBatch();
    }

    /** Crea la tabla de urgencias sociales si todavía no existe. */
    private void initializeSchema() {
        String createTable = """
                CREATE TABLE IF NOT EXISTS servicio_social_urgencia (
                    secuencia INT PRIMARY KEY,
                    codigo_centro INT NOT NULL,
                    centro VARCHAR(255) NOT NULL,
                    codigo_distrito_centro VARCHAR(16) NOT NULL,
                    distrito_centro VARCHAR(255) NOT NULL,
                    codigo_distrito VARCHAR(16) NOT NULL,
                    distrito VARCHAR(255) NOT NULL,
                    codigo_barrio VARCHAR(16),
                    barrio VARCHAR(255),
                    seccion_censal VARCHAR(16),
                    tramo_edad VARCHAR(64),
                    nacionalidad VARCHAR(255) NOT NULL,
                    sexo VARCHAR(32),
                    codigo_tipo_atencion VARCHAR(32),
                    tipo_atencion VARCHAR(255),
                    codigo_tipo_supuesto_urgente VARCHAR(32) NOT NULL,
                    tipo_supuesto_urgente VARCHAR(1000) NOT NULL,
                    fecha_cita DATE NOT NULL
                )
                """;
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createTable);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo inicializar la tabla de urgencias sociales", e);
        }
    }
}
