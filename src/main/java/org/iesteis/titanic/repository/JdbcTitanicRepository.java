package org.iesteis.titanic.repository;

import org.iesteis.titanic.model.TitanicPassenger;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Persiste pasajeros en una tabla independiente de los accidentes. */
public final class JdbcTitanicRepository implements TitanicRepository {
    private static final String INSERT_SQL = """
            INSERT INTO titanic_passenger
                (passenger_id, passenger_class, passenger_name, sex, age, embarked, survived)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private final DataSource dataSource;

    /** Crea el repositorio y prepara la tabla exclusiva de Titanic. */
    public JdbcTitanicRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
        initializeSchema();
    }

    /** Reemplaza transaccionalmente todos los pasajeros almacenados. */
    @Override
    public void replaceAll(List<TitanicPassenger> pasajeros) {
        Objects.requireNonNull(pasajeros, "pasajeros");
        try (Connection connection = dataSource.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement();
                 PreparedStatement insert = connection.prepareStatement(INSERT_SQL)) {
                statement.executeUpdate("DELETE FROM titanic_passenger");
                for (TitanicPassenger pasajero : pasajeros) {
                    insert.setInt(1, pasajero.getPassengerId());
                    insert.setInt(2, pasajero.getPassengerClass());
                    insert.setString(3, pasajero.getName());
                    insert.setString(4, pasajero.getSex());
                    if (pasajero.getAge() == null) {
                        insert.setNull(5, java.sql.Types.DOUBLE);
                    } else {
                        insert.setDouble(5, pasajero.getAge());
                    }
                    insert.setString(6, pasajero.getEmbarked());
                    insert.setBoolean(7, pasajero.isSurvived());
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
            throw new IllegalStateException("No se pudieron guardar los pasajeros del Titanic", e);
        }
    }

    /** Recupera pasajeros con los valores nulos originales de edad y puerto. */
    @Override
    public List<TitanicPassenger> findAll() {
        String query = """
                SELECT passenger_id, passenger_class, passenger_name, sex, age, embarked, survived
                FROM titanic_passenger
                ORDER BY passenger_id
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            List<TitanicPassenger> pasajeros = new ArrayList<>();
            while (results.next()) {
                double edad = results.getDouble("age");
                Double edadNullable = results.wasNull() ? null : edad;
                pasajeros.add(new TitanicPassenger(
                        results.getInt("passenger_id"),
                        results.getInt("passenger_class"),
                        results.getString("passenger_name"),
                        results.getString("sex"),
                        edadNullable,
                        results.getString("embarked"),
                        results.getBoolean("survived")
                ));
            }
            return pasajeros;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron recuperar los pasajeros del Titanic", e);
        }
    }

    /** Crea la tabla Titanic si todavía no existe. */
    private void initializeSchema() {
        String createTable = """
                CREATE TABLE IF NOT EXISTS titanic_passenger (
                    passenger_id INTEGER PRIMARY KEY,
                    passenger_class INTEGER NOT NULL,
                    passenger_name VARCHAR(512),
                    sex VARCHAR(16),
                    age DOUBLE,
                    embarked VARCHAR(8),
                    survived BOOLEAN NOT NULL
                )
                """;
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createTable);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo inicializar la tabla de Titanic", e);
        }
    }
}
