# SupermercadoPOS-Java

Sistema de Punto de Venta y Facturación de escritorio desarrollado en **Java 21** y **Java Swing puro**, bajo **arquitectura estricta en tres capas** (`Datos`, `Logica` y `Presentacion`) y persistencia híbrida en **MySQL (XAMPP)**, archivos binarios (`.dat`) y exportación a texto (`.txt`).

- **Autor:** Yorck Legolas Quiroz Villalobos
- **Materia:** Programación II — Ingeniería de Sistemas (UCB, Gestión 2026)

## Arquitectura (47 archivos `.java`)
- `src/Datos` (13 clases): conexión JDBC, transacciones con `rollback`, 9 DAOs, persistencia binaria (`.dat`) y exportación a texto (`.txt`).
- `src/Logica` (21 clases e interfaces): modelo POO (`Persona`, `Comprobante`, `IMetodoPago`, `IDescuento`, `IImprimible`), validaciones estrictas de dominio y fachada única `SistemaPOS`.
- `src/Presentacion` (13 clases): interfaz gráfica en Java Swing puro (`CardLayout`, `SwingWorker`), sin consultas SQL ni lógica de negocio.

## Requisitos y ejecución
1. **JDK 21** y **XAMPP (MySQL en `localhost:3306`)**.
2. Importar el script `sql/supermercado_pos.sql` en MySQL.
3. Vincular `lib/mysql-connector-j-8.4.0.jar` al proyecto y ejecutar `Presentacion.pInicio`.
