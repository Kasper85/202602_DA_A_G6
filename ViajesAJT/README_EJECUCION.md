# Viajes AJT — Guía de Ejecución y Sustentación

Aplicación web transaccional de reservas y ventas turísticas desarrollada con **Spring Boot 4.2.0**, **Thymeleaf**, **Spring Data JPA (Hibernate)**, **JDBC (`PreparedStatement`)** y **SQL Server Express 2022**.

---

## 1. Requisitos del entorno
- **JDK:** 17 o superior (probado con JDK 23, `java.version=17` en `pom.xml`)
- **Maven:** 3.9+ (o Maven integrado de NetBeans 25)
- **Base de datos:** SQL Server Express 2022 (`localhost\SQLEXPRESS`)

---

## 2. Preparación de la base de datos
1. Ejecutar el esquema oficial en SSMS o `sqlcmd` (crea la BD `viajes_ajt` y sus 14 tablas):
   ```powershell
   sqlcmd -S "localhost\SQLEXPRESS" -U sa -P dba -i viajes_ajt_sqlexpress.sql
   ```
2. Cargar los datos semilla de desarrollo (idempotente):
   ```powershell
   sqlcmd -S "localhost\SQLEXPRESS" -U sa -P dba -f 65001 -i ViajesAJT\db\seed_dev.sql
   ```

---

## 3. Cómo ejecutar la aplicación
- **Desde NetBeans:** Abrir el proyecto `ViajesAJT/` y presionar **Run**.
- **Desde consola (PowerShell):**
  ```powershell
  & "C:\Program Files\NetBeans-25\netbeans\java\maven\bin\mvn.cmd" -f ViajesAJT\pom.xml spring-boot:run
  ```
- Abrir en el navegador: **http://localhost:8080/**

---

## 4. Cuentas de prueba (desarrollo)
| Rol | Correo | Contraseña |
|---|---|---|
| ADMINISTRADOR | `admin@viajesajt.pe` | `admin123` |
| CLIENTE | `cliente@viajesajt.pe` | `cliente123` |

---

## 5. Checklist de sustentación (Matriz "Core del Profesor")
| Concepto | Sesión | Dónde demostrarlo |
|---|---|---|
| **C1 · POO (Herencia + Polimorfismo)** | 1 | `entity/Prestador.java` (`@MappedSuperclass` abstracto), `Transporte.java`, `Hospedaje.java` (`obtenerResumenPrestador()`), visible en `/admin/transportes`, `/admin/hospedajes` y `/paquetes/{id}` |
| **C2 · JDBC + Capas (`PreparedStatement`)** | 4, 6 | `dao/Conexion.java` (`DataSource`), `dao/ReclamacionDAO.java`, `dao/DashboardDAO.java`, `dao/CiudadDAO.java`, `dto/ReclamacionDTO.java`, `dto/DashboardKpiDTO.java` |
| **C3 · Servlets** | 7 | `servlet/CiudadServlet.java` (`@WebServlet("/servlet/ciudades")`) + `@ServletComponentScan` en `ViajesAjtApplication.java` |
| **C4 · HTML / Formularios** | 2, 3 | `templates/pagos_nuevo.html` (`radio`, `file`), `templates/reclamaciones.html` (`radio`, `select`), `templates/ciudades.html` (`th:object`/`th:field`, tablas) |
| **C5 · JSP** | 10 | Reemplazado por Thymeleaf (sesión 13) |
| **C6 · JPA + JPQL + Transacciones** | 11 | 14 `@Entity` en `entity/`, `@NamedQuery` en `Ciudad.java`, `@Query` JPQL en `repository/`, `@Transactional` + `@Lock(PESSIMISTIC_WRITE)` en `PaqueteRepository`, `ReservaService`, `PagoService` |
| **C7 · Spring Boot** | 13 | Capas `controller → service → repository/dao`, `@Slf4j`, `messages.properties` (`#{...}`), `application.properties` (`viajesajt.*`), `AuthInterceptor` |
| **C8 · Maven** | 13 | `ViajesAJT/pom.xml` (solo `spring-boot-starter-validation` y `spring-security-crypto` añadidos) |
