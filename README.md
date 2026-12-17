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

