package edu.uniajc.logistics;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Verifica sobre el código fuente real la "regla de oro" y la ausencia de dependencias circulares. */
@DisplayName("Reglas de arquitectura (sobre el código fuente)")
class ReglasArquitecturaTest {

    private static final Path RAIZ = Path.of("src/main/java/edu/uniajc/logistics");
    private static final Pattern CONDICIONAL = Pattern.compile("\\b(if|else|switch|case)\\b");
    private static final Pattern PAQUETE = Pattern.compile("^package\\s+([\\w.]+);", Pattern.MULTILINE);
    private static final Pattern IMPORT =
            Pattern.compile("^import\\s+(edu\\.uniajc\\.logistics\\.[\\w.]+)\\.\\w+;", Pattern.MULTILINE);

    private static List<Path> fuentes(Path base) throws IOException {
        try (Stream<Path> archivos = Files.walk(base)) {
            return archivos.filter(p -> p.toString().endsWith(".java")).toList();
        }
    }

    /** Quita comentarios y literales de texto para analizar solo el código ejecutable. */
    private static String codigo(Path archivo) throws IOException {
        return Files.readString(archivo)
                .replaceAll("(?s)/\\*.*?\\*/", "")
                .replaceAll("//.*", "")
                .replaceAll("\"(?:\\\\.|[^\"\\\\])*\"", "\"\"");
    }

    @ParameterizedTest(name = "paquete ''{0}'' sin if / else / switch")
    @ValueSource(strings = {"estado", "estrategia", "comando", "observador", "evento"})
    @DisplayName("Regla de oro: cero condicionales de tipo/estado en los patrones")
    void sinCondicionales(String paquete) throws IOException {
        List<Path> archivos = fuentes(RAIZ.resolve(paquete));
        assertFalse(archivos.isEmpty(), "no se encontraron fuentes en " + paquete);
        for (Path archivo : archivos) {
            Matcher m = CONDICIONAL.matcher(codigo(archivo));
            assertFalse(m.find(), () -> "Condicional prohibido '" + m.group() + "' en " + archivo);
        }
    }

    @Test
    @DisplayName("Pedido (contexto) no despacha por estado ni por tipo de envío")
    void pedidoNoDespachaPorEstadoNiTipo() throws IOException {
        String fuente = codigo(RAIZ.resolve("pedido/Pedido.java"));
        assertFalse(Pattern.compile("\\b(else|switch|case|instanceof)\\b").matcher(fuente).find());
        assertFalse(fuente.contains("EnvioEstandar") || fuente.contains("EnvioExpress")
                || fuente.contains("EnvioInternacional"), "Pedido debe depender solo de la interfaz EstrategiaEnvio");
    }

    @Test
    @DisplayName("No existen dependencias circulares entre paquetes")
    void sinCiclosEntrePaquetes() throws IOException {
        Map<String, Set<String>> grafo = new TreeMap<>();
        for (Path archivo : fuentes(RAIZ)) {
            String fuente = Files.readString(archivo);
            Matcher p = PAQUETE.matcher(fuente);
            assertTrue(p.find());
            String paquete = p.group(1);
            Set<String> destinos = grafo.computeIfAbsent(paquete, k -> new TreeSet<>());
            Matcher i = IMPORT.matcher(fuente);
            while (i.find()) {
                destinos.add(i.group(1));
            }
            destinos.remove(paquete);
        }
        Set<String> visitados = new HashSet<>();
        Set<String> enPila = new HashSet<>();
        boolean hayCiclo = grafo.keySet().stream().anyMatch(n -> hayCiclo(n, grafo, visitados, enPila));
        assertFalse(hayCiclo, "Grafo de dependencias con ciclo: " + grafo);
    }

    private static boolean hayCiclo(String nodo, Map<String, Set<String>> grafo,
                                    Set<String> visitados, Set<String> enPila) {
        if (enPila.contains(nodo)) {
            return true;
        }
        if (!visitados.add(nodo)) {
            return false;
        }
        enPila.add(nodo);
        boolean ciclo = grafo.getOrDefault(nodo, Set.of()).stream()
                .anyMatch(vecino -> hayCiclo(vecino, grafo, visitados, enPila));
        enPila.remove(nodo);
        return ciclo;
    }
}
