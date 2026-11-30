package org.iesteis.serviciosSocialesUrgencias.repository;

import org.h2.jdbcx.JdbcDataSource;
import org.iesteis.serviciosSocialesUrgencias.model.ServicioSocialUrgencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JdbcServicioSocialUrgenciaRepositoryTest {
    private JdbcServicioSocialUrgenciaRepository repository;

    /** Prepara un repositorio conectado a una base H2 aislada en modo MySQL. */
    @BeforeEach
    void setUp() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:urgencias_" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        repository = new JdbcServicioSocialUrgenciaRepository(dataSource);
    }

    /** Verifica que la persistencia conserva campos nulos y códigos textuales. */
    @Test
    void replacesRowsAndPreservesNullableFieldsAndTextCodes() {
        ServicioSocialUrgencia urgencia = new ServicioSocialUrgencia(
                332, 73, "CSS Guindalera", "04", "SALAMANCA", "04", "SALAMANCA",
                null, null, null, null, "", null, null, null,
                "030", "Desprotección social problema de salud", LocalDate.of(2026, 2, 13)
        );

        repository.replaceAll(List.of(urgencia));

        List<ServicioSocialUrgencia> stored = repository.findAll();
        assertEquals(1, stored.size());
        assertEquals(urgencia, stored.get(0));
        assertNull(stored.get(0).codigoBarrio());
        assertEquals("04", stored.get(0).codigoDistrito());
    }

    /** Comprueba que una sustitución vacía elimina los registros anteriores. */
    @Test
    void emptyReplaceClearsPreviouslyStoredRows() {
        repository.replaceAll(List.of(new ServicioSocialUrgencia(
                1, 87, "CSS Entrevías", "13", "PUENTE DE VALLECAS", "13", "PUENTE DE VALLECAS",
                "1301", "ENTREVIAS", "016", "60-64", "Española", "H", "2",
                "Zona / Historia Social", "040", "Desprotección socio-familiar", LocalDate.of(2026, 1, 2)
        )));

        repository.replaceAll(List.of());

        assertEquals(List.of(), repository.findAll());
    }
}
