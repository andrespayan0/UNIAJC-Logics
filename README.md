# UNIAJC Logistics Core

Proyecto desarrollado para la asignatura de Ingeniería de Software II de la UNIAJC. Consiste en un sistema de procesamiento de pedidos mediante cinco patrones de diseño de comportamiento.

## Tecnologías

- Java 17
- Maven
- JUnit 5

## Patrones de diseño

| Patrón | Función |
|---|---|
| Chain of Responsibility | Validación de stock, fraude y cobertura. |
| State | Gestión de los estados del pedido. |
| Strategy | Cálculo de costos y tiempos de envío. |
| Observer | Notificaciones y registro de eventos. |
| Command | Ejecución y reversión de operaciones administrativas. |

## Funcionalidades

- Validación y procesamiento de pedidos.
- Gestión de estados y transiciones.
- Selección de modalidades de envío.
- Notificaciones y auditoría.
- Aplicación de descuentos.
- Cambio de dirección.
- Historial y reversión de operaciones.

El proyecto aplica los principios SOLID y utiliza polimorfismo para evitar condicionales asociados al estado del pedido o tipo de envío.

## Estructura del proyecto

- `validacion/`: Validadores de pedidos.
- `estado/`: Estados y transiciones.
- `estrategia/`: Modalidades de envío.
- `evento/`: Gestión de eventos.
- `observador/`: Notificaciones y auditoría.
- `comando/`: Operaciones administrativas.
- `demo/`: Demostración del sistema.
- `docs/`: Diagramas UML.

## Cómo ejecutar

Ejecutar las pruebas:

```bash
mvn test
```

Ejecutar la demostración:

```bash
mvn -q compile exec:java
```

## Diagramas UML

- [Diagrama de clases](docs/diagrama-clases.png)
- [Diagrama de secuencia](docs/diagrama-secuencia.png)

## Pruebas

El proyecto cuenta con 48 pruebas realizadas con JUnit 5, que verifican el funcionamiento de los patrones, las reglas de negocio, el manejo de errores y la arquitectura del sistema.

---

**Institución Universitaria Antonio José Camacho**

Ingeniería de Sistemas — Ingeniería de Software II.
