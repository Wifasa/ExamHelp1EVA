package org.iesteis.titanic.repository;

import org.h2.jdbcx.JdbcDataSource;
import org.iesteis.titanic.model.SurvivalStatistics;
import org.iesteis.titanic.model.TitanicPassenger;
import org.iesteis.titanic.service.TitanicImportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JdbcTitanicRepositoryTest {
    private JdbcDataSource dataSource;
    private JdbcTitanicRepository repository;
    private TitanicImportService service;

    /** Prepara el repositorio y el servicio en una base H2 aislada. */
    @BeforeEach
    void setUp() {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:titanic_" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        repository = new JdbcTitanicRepository(dataSource);
        service = new TitanicImportService(repository);
    }

    /** Verifica los agregados de supervivencia por clase, sexo, puerto y edad. */
    @Test
    void calculatesAssignmentQueriesFromImportedPassengers() {
        service.guardarPasajeros(pasajerosDePrueba());

        assertEquals(3, service.totalSupervivientes());
        assertEquals(Map.of(
                1, Map.of("female", 1L),
                2, Map.of("female", 1L),
                3, Map.of("male", 1L)
        ), service.supervivientesPorClaseYSexo());
        assertEquals("Q", service.puertoEmbarqueMasComun().orElseThrow());
        assertEquals(Map.of(
                "C", new SurvivalStatistics(2, 2),
                "Q", new SurvivalStatistics(3, 1),
                "S", new SurvivalStatistics(1, 0)
        ), service.supervivenciaPorPuerto());
        assertEquals(Map.of(
                "adultos (12 o más)", new SurvivalStatistics(3, 1),
                "niños menores de 12", new SurvivalStatistics(2, 1)
        ), service.supervivenciaPorGrupoDeEdad());
        assertEquals(1.0 / 3.0, service.supervivenciaPorPuerto().get("Q").rate(), 0.00001);
        assertEquals(0.5, service.supervivenciaPorGrupoDeEdad().get("niños menores de 12").rate(), 0.00001);
    }

    /** En caso de empate, conserva el puerto que aparece primero al ordenar por nombre. */
    @Test
    void choosesFirstPortAlphabeticallyWhenCountsAreEqual() {
        service.guardarPasajeros(List.of(
                new TitanicPassenger(1, 1, "Passenger 1", "female", 20.0, "Q", true),
                new TitanicPassenger(2, 1, "Passenger 2", "male", 20.0, "C", false)
        ));

        assertEquals("C", service.puertoEmbarqueMasComun().orElseThrow());
    }

    /** Comprueba la lectura posterior a la importación y que la tabla de accidentes no se modifica. */
    @Test
    void roundTripsPassengersWithoutTouchingAccidentData() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE accidente (num_expediente VARCHAR(64) PRIMARY KEY)");
            statement.execute("INSERT INTO accidente VALUES ('2026S000001')");
        }
        service.guardarPasajeros(pasajerosDePrueba());

        List<TitanicPassenger> stored = repository.findAll();
        assertEquals(7, stored.size());
        assertEquals("Doe, Julia", stored.get(0).getName());
        assertNull(stored.get(2).getAge());
        assertNull(stored.get(6).getEmbarked());
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery("SELECT COUNT(*) FROM accidente")) {
            results.next();
            assertEquals(1, results.getInt(1));
        }
    }

    /** Construye el conjunto pequeño utilizado para probar las consultas del ejercicio. */
    private List<TitanicPassenger> pasajerosDePrueba() {
        return List.of(
                new TitanicPassenger(1, 1, "Doe, Julia", "female", 11.0, "C", true),
                new TitanicPassenger(2, 1, "Smith", "male", 12.0, "S", false),
                new TitanicPassenger(3, 2, "Jones", "female", null, "C", true),
                new TitanicPassenger(4, 3, "Brown", "male", 40.0, "Q", true),
                new TitanicPassenger(5, 3, "Green", "female", 50.0, "Q", false),
                new TitanicPassenger(6, 2, "Black", "male", 5.0, "Q", false),
                new TitanicPassenger(7, 2, "White", "female", null, null, false)
        );
    }
}
