package com.example;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PlazosAdministrativosTest {

    // 1. Test Parametrizado utilizando el archivo CSV para los caminos válidos y prórrogas
    @ParameterizedTest(name = "[{index}] Notificación: {0}, Tipo: {1}, Tamaño: {2} -> Esperado: {3}")
    @CsvFileSource(resources = "/datos_plazos.csv", numLinesToSkip = 1)
    void testCalcularFinPlazoExito(String fechaNotifStr, String tipoPlazo, int tamanoPlazo, String fechaEsperadaStr) {
        // Parsear las fechas del formato ISO (AAAA-MM-DD)
        LocalDate fechaNotificacion = LocalDate.parse(fechaNotifStr);
        LocalDate fechaEsperada = LocalDate.parse(fechaEsperadaStr);

        // Ejecución del método bajo prueba
        LocalDate resultado = PlazosAdministrativos.calcularFinPlazo(fechaNotificacion, tipoPlazo, tamanoPlazo);

        // Verificación
        assertEquals(fechaEsperada, resultado, 
            String.format("Error calculando plazo para %s con %d %s", fechaNotifStr, tamanoPlazo, tipoPlazo));
    }

    // 2. Test Parametrizado para Valores Límite Inválidos (Excepciones por rango erróneo)
    @ParameterizedTest(name = "[{index}] Tipo: {0}, Tamaño inválido: {1}")
    @CsvSource({
        "días hábiles, 1",    // Límite inferior - 1
        "días hábiles, 91",   // Límite superior + 1
        "días naturales, 1",  // Límite inferior - 1
        "días naturales, 91", // Límite superior + 1
        "meses, 1",           // Límite inferior - 1
        "meses, 19"           // Límite superior + 1
    })
    void testCalcularFinPlazoLimitesInvalidos(String tipoPlazo, int tamanoPlazoInvalido) {
        LocalDate fechaBase = LocalDate.of(2026, 6, 15);

        // Verificación de que lanza la excepción adecuada ante parámetros fuera de rango
        assertThrows(IllegalArgumentException.class, () -> {
            PlazosAdministrativos.calcularFinPlazo(fechaBase, tipoPlazo, tamanoPlazoInvalido);
        }, "Se esperaba IllegalArgumentException por tamaño fuera de rango");
    }

    // 3. Test para Tipo de Plazo Desconocido (Asegura cubrir la rama 'default' del switch)
    @Test
    void testCalcularFinPlazoTipoInvalido() {
        LocalDate fechaBase = LocalDate.of(2026, 6, 15);
        
        assertThrows(IllegalArgumentException.class, () -> {
            PlazosAdministrativos.calcularFinPlazo(fechaBase, "años", 2);
        }, "Se esperaba IllegalArgumentException por tipo de plazo no reconocido");
    }
}