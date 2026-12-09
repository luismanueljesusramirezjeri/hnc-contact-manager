# HNC Contact Manager

Aplicación web para la gestión centralizada de contactos de una pequeña empresa, permitiendo administrar información de clientes y proveedores desde una única plataforma.

Este proyecto se desarrolla como parte del ejercicio técnico para la posición **Practicante Profesional de Desarrollo de Software con IA**.

## Estado del proyecto

🚧 En desarrollo.

## Tecnologías

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring MVC
- Thymeleaf
- Spring Security
- Spring Data JPA
- MySQL
- HTML, CSS y JavaScript

## Pruebas y calidad (QA)

- JUnit 5
- Mockito

> Las tecnologías y dependencias se incorporarán progresivamente durante el desarrollo.

## Funcionalidades previstas

- Registro e inicio de sesión de usuarios.
- Gestión de contactos: crear, consultar, editar y eliminar.
- Búsqueda de contactos.
- Administración de múltiples teléfonos y correos electrónicos.
- Registro de fotografías de contactos.
- Validaciones de datos y reglas de negocio.
- Protección de rutas y persistencia de sesiones.

## Arquitectura

El proyecto utiliza una arquitectura monolítica basada en Spring Boot.

La aplicación integra la lógica de negocio, acceso a datos y presentación mediante Thymeleaf en un único proyecto.

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/
│   │   └── pe/hnc/contact_manager/
│   │       ├── config/
│   │       ├── security/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── entity/
│   │       ├── dto/
│   │       └── exception/
│   └── resources/
│       ├── templates/
│       ├── static/
│       └── application.yml
└── test/
```

## Requisitos previos

- JDK 21.
- MySQL.
- IntelliJ IDEA u otro IDE compatible.

## Ejecución

Clonar el repositorio:

```bash
git clone https://github.com/TU-USUARIO/hnc-contact-manager.git
cd hnc-contact-manager
```

Ejecutar la aplicación mediante Maven Wrapper:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La configuración de la base de datos y los pasos para crear el usuario de prueba se documentarán cuando se implemente esa funcionalidad.

## Seguridad

Se implementarán mecanismos para proteger las credenciales, sesiones, rutas de acceso y archivos cargados.

Los secretos y credenciales no deben almacenarse en el repositorio. Se proporcionará un archivo `.env.example` o una configuración de ejemplo sin datos sensibles.

## Desarrollo asistido por IA

Se utilizará Codex como agente de apoyo durante el desarrollo.

Las instrucciones del agente, decisiones técnicas, verificaciones y cambios relevantes se documentarán en:

- `AGENTS.md`
- `docs/AI-WORKLOG.md`

Las propuestas generadas por IA serán revisadas y verificadas antes de incorporarse al proyecto.

## Mejoras futuras

Las posibles mejoras se definirán después de completar y validar los requisitos principales.

## Autor

Desarrollado como ejercicio técnico para HNC.
