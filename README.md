# HNC Contact Manager

Aplicación web para la gestión centralizada de contactos de una pequeña empresa, permitiendo administrar información de clientes y proveedores desde una única plataforma.

Este proyecto se desarrolla como parte del ejercicio técnico para la posición **Practicante Profesional de Desarrollo de Software con IA**.

## Estado del proyecto

🚧 En desarrollo.

Actualmente se cuenta con la estructura inicial del backend, modelos de datos, DTOs, repositorios y servicios para la gestión de contactos y usuarios.

## Tecnologías

### Tecnologías incorporadas

- Java 21.
- Spring Boot 4.2.0.
- Maven.
- Spring MVC (Spring Web).
- Spring Data JPA.
- Hibernate.
- MariaDB 10.4.32.
- MariaDB Connector/J.
- Jakarta Validation.
- Spring Security Crypto (BCrypt).
- WebP ImageIO.

### Tecnologías previstas

- Spring Security: autenticación, autorización y gestión de sesiones.
- Thymeleaf: presentación de la aplicación.
- HTML, CSS y JavaScript: interfaz de usuario.

## Pruebas y calidad (QA)

- JUnit 6.
- Mockito.

Se han implementado y ejecutado satisfactoriamente **44 pruebas**, distribuidas de la siguiente manera:

- `ContactServiceTest`: 33 pruebas.
- `UserServiceTest`: 10 pruebas.
- `ContactManagerApplicationTests`: 1 prueba.

Las pruebas verifican operaciones, validaciones, reglas de negocio y el contexto de la aplicación.

Las pruebas de integración y los flujos completos de la aplicación se incorporarán progresivamente.

## Funcionalidades

### Implementadas parcialmente

- Modelado de usuarios y contactos.
- Administración de múltiples teléfonos y correos electrónicos.
- DTOs con validaciones de datos.
- Repositorios para usuarios y contactos.
- Servicios para operaciones CRUD de contactos.
- Búsqueda de contactos por DNI.
- Servicio de usuarios con registro restringido a administradores.
- Validación de credenciales y manejo de contraseñas mediante BCrypt.
- Gestión de fotografías de contactos.
- Validación de imágenes y restricciones de tamaño y dimensiones.
- Control de permisos para eliminar contactos.

### Pendientes de implementación

- Interfaz web para la gestión de contactos.
- Integración del registro e inicio de sesión con la capa web.
- Autenticación y autorización mediante Spring Security.
- Implementación de sesiones persistentes.
- Protección de rutas y operaciones según los roles.
- Pruebas de integración y flujos completos.
- Configuración de un usuario administrador inicial.
- Archivo `.env.example` y documentación de configuración.
- Documentación del usuario de prueba y del flujo de inicio de sesión.

## Reglas de negocio

La aplicación contempla una agenda empresarial compartida.

- Los usuarios activos pueden consultar los contactos.
- Los usuarios activos pueden registrar nuevos contactos.
- Los usuarios activos pueden actualizar contactos existentes.
- Únicamente los usuarios con rol `ADMIN` pueden eliminar contactos.
- El campo `createdBy` conserva información de auditoría sobre el usuario que registró el contacto.
- La creación de un contacto no otorga propiedad exclusiva sobre él.

## Arquitectura

El proyecto utiliza una arquitectura monolítica basada en Spring Boot, organizada en capas para separar las responsabilidades:

- **DTO:** transferencia y validación de datos.
- **Models:** entidades y modelos de dominio.
- **Repository:** acceso y persistencia de datos.
- **Service:** lógica de negocio y reglas de aplicación.

La capa web, seguridad y presentación se incorporarán progresivamente dentro del mismo proyecto.

## Estructura actual del proyecto

```text
src/
├── main/
│   ├── java/pe/hnc/contact_manager/
│   │   ├── dto/
│   │   ├── models/
│   │   ├── repository/
│   │   └── service/
│   └── resources/
│       └── application.properties
└── test/
    └── java/pe/hnc/contact_manager/
        ├── service/
        └── ContactManagerApplicationTests.java
```

## Requisitos previos

- JDK 21.
- MariaDB 10.4.32.
- IntelliJ IDEA u otro IDE compatible.
- Maven Wrapper incluido en el proyecto.

## Ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/luismanueljesusramirezjeri/hnc-contact-manager.git
cd hnc-contact-manager
```

### 2. Configurar la base de datos

Crear la base de datos en MariaDB:

```sql
CREATE DATABASE hnc_contact_manager;
```

La configuración de conexión se encuentra en `src/main/resources/application.properties`.

La aplicación admite las siguientes variables de entorno:

| Variable | Valor predeterminado |
|---|---|
| `DB_URL` | `jdbc:mariadb://localhost:3306/hnc_contact_manager` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | Vacío |

Verificar que la instancia de MariaDB esté activa y que la base de datos y las credenciales sean correctas.

### 3. Ejecutar las pruebas

En Git Bash o Linux:

```bash
./mvnw test
```

En Windows:

```powershell
.\mvnw.cmd test
```

### 4. Ejecutar la aplicación

En Git Bash o Linux:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La configuración del usuario de prueba y los pasos para iniciar sesión se documentarán cuando se implemente la autenticación.

## Seguridad

El proyecto contempla mecanismos de seguridad para proteger:

- Contraseñas almacenadas mediante BCrypt.
- Credenciales de conexión a la base de datos mediante configuración externa.
- Sesiones y accesos a la aplicación.
- Rutas y operaciones según los roles.
- Archivos de fotografías cargados por los usuarios.
- Información personal almacenada en la base de datos.

Los secretos y credenciales reales no deben almacenarse en el repositorio.

Se incorporará un archivo `.env.example` o una configuración de ejemplo sin datos sensibles para documentar las variables necesarias.

## Desarrollo asistido por IA

Se utilizará **Codex** como agente de apoyo durante el desarrollo.

La inteligencia artificial se emplea como herramienta de asistencia para:

- Análisis y planificación técnica.
- Generación y revisión de código.
- Identificación de posibles errores.
- Elaboración de pruebas.
- Revisión de seguridad y buenas prácticas.
- Apoyo en la documentación.

Las propuestas generadas por IA serán revisadas, comprendidas y verificadas por el desarrollador antes de incorporarse al proyecto.

Las instrucciones del agente, decisiones técnicas, verificaciones y cambios relevantes se documentarán en:

- `AGENTS.md`
- `docs/AI-WORKLOG.md`

## Mejoras futuras

Las posibles mejoras se definirán después de completar y validar los requisitos principales del ejercicio técnico.

## Autor

Desarrollado como ejercicio técnico para HNC.
