# HNC Contact Manager

Aplicación web monolítica para la gestión centralizada de contactos de una pequeña empresa. Este proyecto se desarrolla como parte del ejercicio técnico para la posición **Practicante Profesional de Desarrollo de Software con IA**.

## Estado

🚧 En desarrollo. Actualmente incluye el esqueleto de Spring Boot y una página de inicio; las funcionalidades de gestión de contactos y autenticación se incorporarán progresivamente.

## Tecnologías

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring MVC y Thymeleaf
- JUnit 5

## Requisitos previos

- JDK 21

## Ejecución

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación estará disponible en <http://localhost:8080>.

## Pruebas

```bash
./mvnw test
```

## Estructura

```text
src/
├── main/
│   ├── java/pe/hnc/contact_manager/
│   │   ├── controller/
│   │   └── HncContactManagerApplication.java
│   └── resources/templates/
└── test/java/pe/hnc/contact_manager/
```

## Funcionalidades previstas

- Registro e inicio de sesión de usuarios.
- Crear, consultar, editar y eliminar contactos.
- Búsqueda de contactos.
- Administración de múltiples teléfonos y correos electrónicos.
- Registro de fotografías de contactos.
- Validaciones de datos y reglas de negocio.
- Protección de rutas y persistencia de sesiones.

La persistencia con MySQL, la configuración de base de datos y los pasos para crear usuarios de prueba se documentarán al implementar esas funcionalidades.

## Seguridad

Los secretos y credenciales no deben almacenarse en el repositorio. La configuración de seguridad y de archivos cargados se incorporará junto con las funcionalidades correspondientes.

## Desarrollo asistido por IA

Se utilizará Codex como agente de apoyo durante el desarrollo. Las instrucciones del agente, decisiones técnicas, verificaciones y cambios relevantes se documentarán en `AGENTS.md` y `docs/AI-WORKLOG.md`.

Las propuestas generadas por IA serán revisadas y verificadas antes de incorporarse al proyecto.

## Arquitectura

La aplicación utiliza una arquitectura monolítica basada en Spring Boot. La lógica de negocio, el acceso a datos y la presentación con Thymeleaf se integrarán en un único proyecto.

## Autor

Desarrollado como ejercicio técnico para HNC.
