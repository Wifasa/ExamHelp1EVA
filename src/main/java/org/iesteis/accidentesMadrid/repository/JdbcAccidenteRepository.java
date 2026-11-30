package org.iesteis.accidentesMadrid.repository;

import org.iesteis.accidentesMadrid.model.Accidente;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class JdbcAccidenteRepository implements AccidenteRepository {
    private static final String INSERT_SQL = """
            INSERT INTO accidente (num_expediente, fecha, tipo_accidente, sexo, positiva_alcohol, positiva_droga)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private final DataSource dataSource;

    /** Crea el repositorio y prepara el esquema de almacenamiento. */
    public JdbcAccidenteRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
        initializeSchema();
    }

    /** Sustituye transaccionalmente todos los registros almacenados. */
    @Override
    public void replaceAll(List<Accidente> accidentes) {
        Objects.requireNonNull(accidentes, "accidentes");
        try (Connection connection = dataSource.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement();
                 PreparedStatement insert = connection.prepareStatement(INSERT_SQL)) {
                statement.executeUpdate("DELETE FROM accidente");
                for (Accidente accidente : accidentes) {
                    insert.setString(1, accidente.getNum_expediente());
                    insert.setObject(2, accidente.getFecha());
                    insert.setString(3, accidente.getTipo_accidente());
                    insert.setString(4, accidente.getSexo());
                    insert.setString(5, accidente.getPositiva_alcohol());
                    insert.setString(6, accidente.getPositiva_droga().orElse(null));
                    insert.addBatch();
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
            throw new IllegalStateException("No se pudieron guardar los accidentes", e);
        }
    }

    /** Recupera los registros ordenados por número de expediente. */
    @Override
    public List<Accidente> findAll() {
        String query = """
                SELECT num_expediente, fecha, tipo_accidente, sexo, positiva_alcohol, positiva_droga
                FROM accidente
                ORDER BY num_expediente
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            List<Accidente> accidentes = new ArrayList<>();
            while (results.next()) {
                accidentes.add(new Accidente(
                        results.getString("num_expediente"),
                        results.getDate("fecha").toLocalDate(),
                        results.getString("tipo_accidente"),
                        results.getString("sexo"),
                        results.getString("positiva_alcohol"),
                        results.getString("positiva_droga")
                ));
            }
            return accidentes;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron recuperar los accidentes", e);
        }
    }

    /** Crea la tabla de accidentes si todavía no existe. */
    private void initializeSchema() {
        String createTable = """
                CREATE TABLE IF NOT EXISTS accidente (
                    num_expediente VARCHAR(64) PRIMARY KEY,
                    fecha DATE NOT NULL,
                    tipo_accidente VARCHAR(1000),
                    sexo VARCHAR(1000),
                    positiva_alcohol VARCHAR(1000),
                    positiva_droga VARCHAR(1000)
                )
                """;
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createTable);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo inicializar la tabla de accidentes", e);
        }
    }
}
