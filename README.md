# Sistema de Gestión de Inventario y Trazabilidad FEFO

API REST desarrollada con **Java 21**, **Spring Boot 3.3.6** y **Maven** para la gestión de lotes de inventario con despacho bajo la política **FEFO** (*First Expired, First Out* — primero en vencer, primero en salir) y registro de trazabilidad de movimientos por lote.

---

## Stack Tecnológico

* **Lenguaje:** Java 21
* **Framework:** Spring Boot 3.3.6 (`spring-boot-starter-web`, `spring-boot-starter-validation`)
* **Gestor de dependencias y compilación:** Maven
* **Almacenamiento:** En memoria (`ConcurrentHashMap` y `CopyOnWriteArrayList`)

---

## Estructura del Proyecto

El código fuente sigue una arquitectura modular bajo el paquete base `com.inventario`:

```text
src/main/java/com/inventario/
├── InventarioFefoApplication.java   # Clase principal (@SpringBootApplication)
├── config/
│   └── AppConfig.java               # Configuración de beans (Clock del sistema)
├── model/
│   ├── LotItem.java                 # Entidad de lote y reglas de descuento/vencimiento
│   ├── LotStatus.java               # Enum de estados (DISPONIBLE, AGOTADO, VENCIDO, BLOQUEADO)
│   ├── MovementRecord.java          # Record inmutable de movimientos de trazabilidad
│   └── MovementType.java            # Enum de tipos de movimiento (INGRESO, DESPACHO_FEFO, AJUSTE)
├── dto/
│   └── LotDtos.java                 # DTOs (records) de entrada y salida de la API
├── store/
│   └── InMemoryLotStore.java        # Almacén en memoria, algoritmo FEFO y trazabilidad
└── controller/
    └── LotController.java           # Controlador REST y manejo de errores HTTP
```

---

## Requisitos Previos

JDK 21 instalado y configurado (java -version).
Apache Maven instalado (mvn -version).

### Compilación y Ejecución

Desde la raíz del proyecto (~/gestion-inventario/inventario-fefo):
mvn test-compile
mvn spring-boot:run

Endpoints en LotController.java

## Ejemplo de Uso y Respuesta (curl)
Bash

### 1. Registrar lotes con distintas fechas de vencimiento
```
curl -X POST http://localhost:8080/lotes \
  -H "Content-Type: application/json" \
  -d '{"codigoLote":"L-2027-02","producto":"Harina","cantidad":50,"fechaVencimiento":"2027-02-15"}'

curl -X POST http://localhost:8080/lotes \
  -H "Content-Type: application/json" \
  -d '{"codigoLote":"L-2027-01","producto":"Harina","cantidad":30,"fechaVencimiento":"2027-01-10"}'
```

### 2. Despachar 40 unidades bajo FEFO
```
curl -X POST http://localhost:8080/lotes/despacho-fefo \
  -H "Content-Type: application/json" \
  -d '{"producto":"Harina","cantidadSolicitada":40}'
```

### 3. Consultar trazabilidad del lote L-2027-01
```
curl http://localhost:8080/lotes/trazabilidad/L-2027-01
```

## 1. Criterios de Selección (Mantenibilidad, Ecosistema, Productividad y Seguridad de Tipos)

   Java 21 + Spring Boot + Maven: se priorizó la seguridad de tipos en tiempo de compilación, la mantenibilidad mediante una arquitectura por capas y paquetes (config, model, dto, store, controller), un ecosistema robusto para APIs REST y validaciones (jakarta.validation, manejo de excepciones HTTP), y productividad apoyada en la inyección de dependencias de Spring, estructuras concurrentes de la librería estándar (ConcurrentHashMap, CopyOnWriteArrayList) y compilación reproducible con Maven.

## 2. Sistemas de Tipos (Dinámico y Fuerte vs. Estático vs. Débil)

La diferencia central está en cuándo se comprueban los tipos (en compilación o en ejecución) y en qué tan estricto es el lenguaje al combinar o convertir tipos distintos:

    Tipado dinámico y fuerte (Python):

        Dinámico: las variables no llevan un tipo fijo declarado de antemano; su tipo se asocia al valor en tiempo de ejecución y puede cambiar al reasignar.

        Fuerte: el lenguaje no realiza coerciones implícitas arbitrarias entre tipos incompatibles (por ejemplo, intentar sumar "5" + 2 lanza un TypeError en vez de adivinar una conversión).

    Tipado estático (Java, C, Go):

        Los tipos de variables, parámetros y retornos se verifican en tiempo de compilación antes de ejecutar el programa, lo que permite atrapar errores de tipo temprano y dar mayor claridad de contrato en APIs y modelos de dominio (como LocalDate, int, enum o record en Java).

    Tipado débil (JavaScript):

        Permite coerciones implícitas mucho más amplias entre tipos distintos según el operador o contexto (por ejemplo, "5" + 2 produce "52" por concatenación de texto, mientras "5" - 2 convierte a número y produce 3), lo que facilita ciertas expresiones rápidas pero exige más cuidado para evitar conversiones silenciosas inesperadas.

## 3. Paradigmas Aplicados

En el sistema de inventario y trazabilidad FEFO ya conviven los tres paradigmas:

    Imperativo / estructurado: se refleja en el control explícito del flujo con condicionales, validaciones paso a paso y bucles con acumuladores (como el recorrido secuencial de lotes en el despacho FEFO para ir descontando unidades hasta cubrir la cantidad solicitada).

    Orientado a objetos: se expresa en el encapsulamiento de estado y comportamiento dentro de la entidad de lote (LotItem, con sus atributos y métodos de negocio como descontar stock o evaluar vencimiento) y en la organización modular por responsabilidades (model, dto, store, controller, config).

    Funcional: está presente en el uso de flujos declarativos (Stream, filter, sorted, map, toList), comparadores (Comparator.comparing) y expresiones lambda para filtrar lotes vigentes, ordenarlos por fecha de vencimiento y consultar la trazabilidad, además de estructuras inmutables (record) para DTOs y registros de movimiento.