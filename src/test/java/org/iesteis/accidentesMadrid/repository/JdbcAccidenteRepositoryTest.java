package org.iesteis.accidentesMadrid.repository;

import org.h2.jdbcx.JdbcDataSource;
import org.iesteis.accidentesMadrid.model.Accidente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JdbcAccidenteRepositoryTest {
    private JdbcAccidenteRepository repository;

    /** Prepara un repositorio conectado a una base de datos en memoria. */
    @BeforeEach
    void setUp() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:accidentes_" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        repository = new JdbcAccidenteRepository(dataSource);
    }

    /** Comprueba que se reemplazan filas y se conservan los identificadores textuales. */
    @Test
    void replacesRowsAndPreservesStringExpedienteIds() {
        repository.replaceAll(List.of(new Accidente(
                "2026S000002", LocalDate.of(2026, 1, 16), "Otro accidente", "Mujer", "N", null
        )));
        Accidente accidente = new Accidente(
                "2026S000001",
                LocalDate.of(2026, 1, 15),
                "Colisión múltiple",
                "Hombre",
                "N",
                "S"
        );

        repository.replaceAll(List.of(accidente));

        List<Accidente> stored = repository.findAll();
        assertEquals(1, stored.size());
        assertEquals("2026S000001", stored.get(0).getNum_expediente());
        assertEquals(LocalDate.of(2026, 1, 15), stored.get(0).getFecha());
        assertEquals(Optional.of("S"), stored.get(0).getPositiva_droga());
    }

    /** Comprueba que reemplazar con una lista vacía elimina las filas existentes. */
    @Test
    void emptyReplaceClearsPreviouslyStoredRows() {
        repository.replaceAll(List.of(new Accidente(
                "2026S000001", LocalDate.of(2026, 1, 15), "Colisión", "Hombre", "N", null
        )));

        repository.replaceAll(List.of());

        assertEquals(List.of(), repository.findAll());
    }
}
