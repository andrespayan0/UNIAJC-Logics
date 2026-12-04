package edu.uniajc.logistics.validacion;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Resultado de un eslabón de la cadena. Es un tipo suma (Aprobado | Rechazado) cuyos métodos son polimórficos:
 * encadenar o resolver el resultado no requiere preguntar de qué tipo es.
 */
public sealed interface ResultadoValidacion {

    /** Aprobado continúa con el siguiente eslabón; Rechazado detiene el flujo y conserva su motivo. */
    ResultadoValidacion entonces(Supplier<ResultadoValidacion> siguiente);

    <T> T resolver(Supplier<T> alAprobar, Function<Rechazado, T> alRechazar);

    boolean esAprobado();

    static ResultadoValidacion aprobar() {
        return new Aprobado();
    }

    static ResultadoValidacion rechazar(String validador, String motivo) {
        return new Rechazado(validador, motivo);
    }

    /** Regla de dominio sobre datos: aprueba si {@code cumple}; de lo contrario rechaza con el motivo dado. */
    static ResultadoValidacion si(boolean cumple, String validador, Supplier<String> motivo) {
        return cumple ? aprobar() : rechazar(validador, motivo.get());
    }

    record Aprobado() implements ResultadoValidacion {
        @Override
        public ResultadoValidacion entonces(Supplier<ResultadoValidacion> siguiente) {
            return siguiente.get();
        }

        @Override
        public <T> T resolver(Supplier<T> alAprobar, Function<Rechazado, T> alRechazar) {
            return alAprobar.get();
        }

        @Override
        public boolean esAprobado() {
            return true;
        }
    }

    record Rechazado(String validador, String motivo) implements ResultadoValidacion {
        @Override
        public ResultadoValidacion entonces(Supplier<ResultadoValidacion> siguiente) {
            return this;
        }

        @Override
        public <T> T resolver(Supplier<T> alAprobar, Function<Rechazado, T> alRechazar) {
            return alRechazar.apply(this);
        }

        @Override
        public boolean esAprobado() {
            return false;
        }

        public String descripcion() {
            return "[%s] %s".formatted(validador, motivo);
        }
    }
}
