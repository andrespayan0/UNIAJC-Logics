# UNIAJC Logistics Core

Prototipo del motor de procesamiento de pedidos de **UNIAJC Logistics** (Ingeniería de Software II – Patrones de
Diseño de Comportamiento). Java 17, sin dependencias en producción, JUnit 5 en pruebas.

Cinco patrones GoF colaborando en un único flujo de extremo a extremo:
**Chain of Responsibility → State → Strategy → Observer → Command**, sin un solo `if/else`/`switch` que decida
comportamiento por estado del pedido o tipo de envío.

## Cómo ejecutar

```bash
mvn test                                   # 48 pruebas
mvn -q compile exec:java                   # demo de extremo a extremo (DemoLogistica)
```

Sin Maven (solo JDK 17+ y el jar `junit-platform-console-standalone`):

```bash
javac -d out $(find src/main -name '*.java')
javac -cp out:junit-platform-console-standalone.jar -d out-test $(find src/test -name '*.java')
java -jar junit-platform-console-standalone.jar execute -cp out:out-test --scan-classpath out-test
java -cp out edu.uniajc.logistics.demo.DemoLogistica
```

> Las pruebas `ReglasArquitecturaTest` leen `src/main/java`, por lo que deben ejecutarse desde la raíz del proyecto
> (es lo que hace Maven por defecto).

## Los patrones y cómo colaboran

| Patrón | Problema que resuelve | Piezas principales | Paquete |
|---|---|---|---|
| **Chain of Responsibility** | Pipeline de validación configurable; si un eslabón rechaza, el flujo se detiene y se conserva el motivo exacto | `ValidadorPedido`, `ValidadorBase`, `ValidadorStock`, `ValidadorFraude`, `ValidadorCobertura`, `ResultadoValidacion` (`Aprobado`/`Rechazado`), `CadenaValidacion` | `validacion` |
| **State** | Ciclo de vida con reglas de transición encapsuladas por estado | `EstadoPedido`, `EstadoPedidoBase`, `EstadoAntesDeEnvio`, `EstadoPendiente`, `EstadoPagado`, `EstadoEnPreparacion`, `EstadoEnviado`, `EstadoEntregado`, `EstadoCancelado` | `estado` |
| **Strategy** | Tarifa y tiempo de envío intercambiables en tiempo de ejecución | `EstrategiaEnvio`, `EnvioEstandar`, `EnvioExpress`, `EnvioInternacional` | `estrategia` |
| **Observer** | Desacoplar el motor de los módulos secundarios | `PublicadorEventos`, `ObservadorPedido`, `ClienteNotificador`, `BodegaListener`, `AuditoriaLogger` | `evento`, `observador` |
| **Command** | Operaciones administrativas con historial de auditoría y `undo()` | `PedidoCommand`, `AplicarDescuentoCommand`, `CambiarDireccionCommand`, `HistorialComandos` | `comando` |

**Flujo de colaboración**

1. `ServicioPedidos.recibir(pedido)` ejecuta la **cadena**. Si un eslabón rechaza, llama a `pedido.rechazar(motivo)`:
   el **State** `Pendiente` transiciona a `Cancelado` y el **Observer** notifica la cancelación.
2. Mientras el pedido esté `Pendiente`, el cliente puede cambiar la **Strategy** de envío; `Pedido.total()` se deriva de la
   estrategia vigente, por lo que el recálculo es transparente.
3. Un operador aplica **Commands** (descuento, cambio de dirección) y puede deshacerlos hasta que el pedido sea
   `Enviado`: el propio estado vetó la operación (`verificarModificacionAdministrativa`).
4. Cada transición exitosa publica un `EventoCambioEstado`: `ClienteNotificador` y `AuditoriaLogger` escuchan todo;
   `BodegaListener` se suscribe únicamente a `PAGADO`.

## Cómo se cumple la "regla de oro" (cero condicionales de tipo/estado)

| Necesidad | Cómo se resuelve sin `if/switch` |
|---|---|
| Qué acción admite cada estado | Polimorfismo: `EstadoPedidoBase` prohíbe todo; cada estado sobrescribe solo lo permitido. Entregado y Cancelado no sobrescriben nada y por eso son terminales |
| "Cancelar solo en Pendiente/Pagado/EnPreparacion" | Esos tres heredan de `EstadoAntesDeEnvio`, que implementa `cancelar()`; `EstadoEnviado` hereda el rechazo (`CancelacionNoPermitidaException`) |
| Cambiar envío solo antes del pago | `EstadoPendiente` es el único que sobrescribe `verificarCambioDeEnvio` |
| Tarifa por tipo de envío | Cada `EstrategiaEnvio` implementa su fórmula; la tarifa por zona es un dato del enum `ZonaGeografica` |
| "Seguir con el siguiente eslabón o detenerse" | `ResultadoValidacion.entonces(...)` es polimórfico (`Aprobado` continúa, `Rechazado` devuelve `this`) y `FinDeCadena` es un objeto nulo |
| "Bodega solo reacciona a Pagado" | Suscripción por estado: `Map<NombreEstado, List<Observador>>` |

Los únicos condicionales del proyecto son reglas **sobre datos** (cantidad > stock, monto > umbral, rango del porcentaje).
`ReglasArquitecturaTest` lo verifica sobre el código fuente: los paquetes `estado`, `estrategia`, `comando`, `observador` y
`evento` no contienen `if`, `else`, `switch` ni `case`, y `Pedido` no conoce ninguna estrategia concreta.

## Principios SOLID aplicados

- **OCP**: nueva modalidad de envío = nueva clase (la prueba `principioAbiertoCerrado` define `EnvioPorDron` sin tocar código
  existente); nuevo validador = nueva subclase de `ValidadorBase`; nuevo suscriptor = nueva implementación de `ObservadorPedido`.
- **SRP**: cada estado, estrategia, validador y observador tiene una sola razón de cambio.
- **LSP/ISP**: los estados y las estrategias son intercambiables; los estados solo ven `ContextoPedido` (`id` y `transicionarA`).
- **DIP**: validadores y `Pedido` dependen de abstracciones (`ServicioInventario`, `HistorialClientes`, `CatalogoRutas`,
  `EstrategiaEnvio`, `PublicadorEventos`).
- **Sin dependencias circulares**: `Pedido` entrega a los estados una vista interna (`ContextoPedido`, definida en el paquete
  `estado`), de modo que `pedido → estado` pero no al revés. Verificado por `sinCiclosEntrePaquetes`.

## Diagramas UML

- Diagrama de clases: [`docs/diagrama-clases.png`](docs/diagrama-clases.png) · [`.svg`](docs/diagrama-clases.svg) · fuente [`.mermaid`](docs/diagrama-clases.mermaid)
- Diagrama de secuencia: [`docs/diagrama-secuencia.png`](docs/diagrama-secuencia.png) · [`.svg`](docs/diagrama-secuencia.svg) · fuente [`.mermaid`](docs/diagrama-secuencia.mermaid)

Ambos describen exactamente las clases y llamadas del código (nombres, relaciones y orden de invocación).

## Pruebas (48 ejecuciones)

| Clase | Qué demuestra |
|---|---|
| `EstadoPedidoTest` | Flujo feliz, `Pendiente → EnPreparacion` prohibido, saltos de etapa, cancelar en 3 estados, cancelar `Enviado` lanza excepción controlada, `Entregado` y `Cancelado` terminales |
| `CadenaValidacionTest` | Rechazo por stock/fraude/cobertura con **motivo exacto**, la cadena se detiene (eslabón espía), cadena reordenable, eslabón removible, `ServicioPedidos` cancela y registra el motivo |
| `EstrategiaEnvioTest` | Fórmulas de las tres modalidades, cambio dinámico con recálculo del total, cambio vetado tras el pago, **OCP con estrategia nueva** |
| `ObservadorTest` | Auditoría (marca de tiempo, anterior, nuevo), notificaciones, Bodega solo en `Pagado`, transición fallida no emite eventos, desuscripción |
| `ComandoTest` | Ejecutar/deshacer descuento y dirección, undo en orden inverso, bloqueo tras el envío (ejecutar y deshacer), auditoría de comandos |
| `ReglasArquitecturaTest` | Regla de oro y ausencia de ciclos entre paquetes, sobre el código fuente |

## Rúbrica ↔ evidencia

| Criterio | Dónde verlo |
|---|---|
| Correcta aplicación de los patrones (35 %) | Tabla de patrones; estructura estándar (interfaz + base + concretas) en cada paquete |
| Eliminación de complejidad condicional (20 %) | Sección "regla de oro" + `ReglasArquitecturaTest` + `principioAbiertoCerrado` |
| Modelado UML y documentación (15 %) | `docs/` (generados a partir de las clases reales) + este README |
| Integración y flujo funcional (15 %) | `DemoLogistica` y `ServicioPedidos`; todos los patrones en un caso de uso completo |
| Pruebas y manejo de errores (15 %) | 48 pruebas: transiciones prohibidas, rechazos de la cadena, excepciones de dominio |

## Historial Git

Un commit incremental por patrón: estructura/modelo → Strategy → Observer → State → Pedido (integración) →
Chain of Responsibility → Command → pruebas de arquitectura y demo → documentación (`git log --oneline`).
