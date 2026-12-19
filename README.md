# Viajes AJT

Aplicación web para una agencia de viajes: catálogo de paquetes turísticos, reservas con pasajeros, pagos con comprobante validados por un administrador, libro de reclamaciones, panel de indicadores y reportes en Excel y PDF.

Producto final del curso *Desarrollo de Aplicaciones* (Escuela de Ingeniería de Sistemas, Universidad Señor de Sipán, 2026-II). Grupo 6.

## Funcionalidades

**Cliente**
- Registro e inicio de sesión (contraseñas cifradas con BCrypt).
- Catálogo con filtros por texto, destino, ámbito, fecha y precio.
- Carrito y reserva con varios paquetes y registro de pasajeros. Los menores de 2 años pagan 0 % en viajes nacionales y 70 % en internacionales.
- Pago por Yape, Plin o transferencia, adjuntando el comprobante (JPG, PNG o PDF, máximo 5 MB).
- Historial de viajes, libro de reclamaciones y notificaciones por correo.

**Administrador**
- Mantenimiento de ciudades, transportes, hospedajes y paquetes (con su itinerario).
- Validación o rechazo de pagos; al validar se descuentan los cupos con bloqueo pesimista.
- Respuesta a reclamaciones, gestión de usuarios y restablecimiento de contraseñas.
- Panel de indicadores y 5 reportes exportables a Excel y PDF.

**Reglas de negocio**
- Una reserva sin pago válido expira a las 48 horas (tarea programada).
- Importes en soles (S/), códigos `AJT-XXXXXX` para reservas y `REC-XXXXXX` para reclamaciones.
- Los parámetros de negocio están en `application.properties` (`viajesajt.*`), no en el código.

## Tecnologías

Spring Boot 4.2.0 · Java 17 · Spring MVC · Thymeleaf · JSP + JSTL + Servlets · Spring Data JPA (Hibernate) · JDBC con `PreparedStatement` · SQL Server 2022 Express · Bootstrap 5 · Apache POI · OpenHTMLtoPDF · Maven.

## Requisitos

- JDK 17 o superior.
- Maven 3.9 o superior.
- SQL Server 2022 Express con la instancia `localhost\SQLEXPRESS` y el usuario `sa`.

## Puesta en marcha

1. **Crear la base de datos** (crea `viajes_ajt` con sus 14 tablas). El script empieza con `DROP DATABASE`: ejecútelo solo cuando quiera una base limpia.

   ```powershell
   sqlcmd -S "localhost\SQLEXPRESS" -U sa -P dba -i db\viajes_ajt_sqlexpress.sql
   ```

2. **Cargar los datos de prueba** (se puede repetir sin duplicar datos).

   ```powershell
   sqlcmd -S "localhost\SQLEXPRESS" -U sa -P dba -f 65001 -i db\seed_dev.sql
   ```

3. **Iniciar la aplicación**.

   ```powershell
   mvn spring-boot:run
   ```

4. Abrir <http://localhost:8080/>.

La conexión a la base está en `src/main/resources/application.properties` (usuario y clave de desarrollo; cámbielos fuera de un entorno local). Los comprobantes de pago se guardan en `uploads/comprobantes/`, que no se sube al repositorio.

### Cuentas de prueba (solo desarrollo)

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@viajesajt.pe` | `admin123` |
| Cliente | `cliente@viajesajt.pe` | `cliente123` |

## Estructura del proyecto

```
db/                       Script de la base de datos y datos de prueba
src/main/java/com/example/viajesajt/
  controller/             Controladores Spring MVC (sin lógica de negocio)
  service/                Lógica de negocio y transacciones
  repository/             Repositorios JPA (JPQL)
  entity/                 Entidades JPA y enumeraciones
  dao/, dto/              Acceso JDBC con PreparedStatement
  servlet/                Servlets (/servlet/ciudades, /jsp/paquetes, /jsp/ciudades)
  config/                 Interceptor de sesión y roles, configuración MVC
  component/              Tareas programadas
  util/                   Códigos y formato de importes
src/main/resources/       Plantillas Thymeleaf, estáticos y configuración
src/main/webapp/WEB-INF/  Vistas JSP del módulo clásico
```

Flujo de las capas: `controller → service → repository` (JPA) o `service → dao` (JDBC). Un controlador nunca llama a un repositorio directamente.

## Rutas útiles

| Ruta | Descripción |
|---|---|
| `/` | Portada |
| `/paquetes` | Catálogo |
| `/login`, `/registro` | Acceso |
| `/admin` | Panel de administración (rol ADMINISTRADOR) |
| `/servlet/ciudades` | Listado de ciudades con Servlet y JDBC |
| `/jsp/paquetes`, `/jsp/ciudades` | Listados con JSP, JSTL, Servlet y JDBC |

## Equipo

- Bellodas Estrella, Braulio José André
- Pacharres Barboza, Manuel Enrique
- Rodríguez Ruiz, Julio César
- Zapata Sánchez, Javier Armando

Docente: Mg. Vidaurre Flores, Miguel Ángel.
