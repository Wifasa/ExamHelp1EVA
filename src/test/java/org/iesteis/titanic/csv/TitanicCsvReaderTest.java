package org.iesteis.titanic.csv;

import org.iesteis.titanic.model.TitanicPassenger;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TitanicCsvReaderTest {
    /** Comprueba que se interpretan comas, comillas escapadas, saltos de línea y campos vacíos. */
    @Test
    void parsesQuotedFieldsAndEmptyValues() throws Exception {
        String csv = """
                passenger_id,pclass,name,sex,age,sibsp,parch,ticket,fare,cabin,embarked,boat,body,home.dest,survived
                1,1,"Doe, ""Jr""
                Passenger",female,,0,0,T1,10,,C,,,,"1"
                """;

        List<TitanicPassenger> pasajeros = new TitanicCsvReader().leer(new StringReader(csv));

        assertEquals(1, pasajeros.size());
        assertEquals("Doe, \"Jr\"\nPassenger", pasajeros.get(0).getName());
        assertNull(pasajeros.get(0).getAge());
        assertEquals("C", pasajeros.get(0).getEmbarked());
        assertEquals(true, pasajeros.get(0).isSurvived());
    }

    /** Comprueba que el CSV incluido se puede cargar mediante la ruta de classpath prevista. */
    @Test
    void readsBundledTitanicDataset() {
        List<TitanicPassenger> pasajeros = new TitanicCsvReader().leerRecurso();

        assertFalse(pasajeros.isEmpty());
        assertEquals(1216, pasajeros.get(0).getPassengerId());
    }
}
