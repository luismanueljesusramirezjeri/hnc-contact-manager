# AI Work Log

Bitácora de actividades realizadas con asistencia de inteligencia artificial durante el desarrollo de HNC Contact Manager.

## 1. Herramienta de IA

- **Herramienta:** Codex.
- **Modo de trabajo:** asistencia para análisis, planificación, desarrollo y revisión de código.
- **Uso:** análisis de requerimientos, propuestas técnicas, generación y revisión de código, apoyo en pruebas y documentación.
- **Responsabilidad del desarrollador:** analizar las propuestas, comprender los cambios, verificar los resultados y aprobar las implementaciones.

La inteligencia artificial actúa como asistente. Las decisiones técnicas y la aprobación de los cambios corresponden al desarrollador.

## 2. Contexto del proyecto

HNC Contact Manager es una aplicación web para gestionar los contactos de una pequeña empresa, incluyendo clientes y proveedores.

El proyecto se desarrolla utilizando una arquitectura monolítica organizada por capas.

### Stack tecnológico

| Tecnología | Uso | Estado |
|---|---|---|
| Java 21 | Lenguaje de programación | Incorporado |
| Spring Boot 4.2.0 | Framework principal | Incorporado |
| Maven | Gestión de dependencias | Incorporado |
| Spring MVC | Aplicación web y solicitudes HTTP | Dependencia incorporada |
| Spring Data JPA | Persistencia | Incorporado |
| Hibernate | ORM | Incorporado mediante JPA |
| MariaDB 10.4.32 | Base de datos relacional | Configurada |
| MariaDB Connector/J | Conexión con MariaDB | Incorporado |
| Jakarta Validation | Validaciones de datos | Incorporado |
| Spring Security Crypto | Hash de contraseñas con BCrypt | Incorporado |
| WebP ImageIO | Procesamiento de imágenes WebP | Incorporado |
| JUnit 6 | Pruebas unitarias | Incorporado |
| Mockito | Simulación de dependencias | Incorporado |

### Tecnologías y funcionalidades pendientes

- Spring Security completo para autenticación y autorización web.
- Thymeleaf para las vistas.
- Verificación de la conexión e integración real con MariaDB.
- Gestión de sesiones persistentes.
- Interfaz web para la administración de contactos.

## 3. Registro de actividades

### Actividad 01: Preparación del proyecto

**Objetivo:** preparar la estructura inicial y el entorno de desarrollo.

**Actividades realizadas:**

- Generación del proyecto mediante Spring Initializr.
- Configuración de Java 21.
- Configuración de Maven Wrapper.
- Verificación de compilación mediante Maven.
- Creación del repositorio público en GitHub.
- Configuración del archivo `.gitignore`.
- Integración del proyecto local con el README existente en GitHub.
- Publicación del proyecto base.

**Verificación:**

- Compilación inicial exitosa.
- Repositorio local conectado con GitHub.
- Historial de commits conservado.

**Estado:** completado.

### Actividad 02: Definición de lineamientos para el agente IA

**Objetivo:** establecer instrucciones para orientar el desarrollo asistido por inteligencia artificial.

**Actividades realizadas:**

- Definición de la arquitectura monolítica.
- Organización de paquetes y responsabilidades.
- Establecimiento de criterios de desarrollo.
- Definición de lineamientos de seguridad.
- Establecimiento de reglas para Git.
- Definición del proceso de revisión y verificación de cambios.
- Documentación de las reglas de negocio acordadas.

**Archivo:** `AGENTS.md`.

**Estado:** creado y actualizado.

### Actividad 03: Implementación de la estructura de dominio y persistencia

**Objetivo:** establecer los componentes principales para gestionar usuarios y contactos.

**Actividades realizadas:**

- Creación de las entidades `User`, `Contact`, `ContactPhone` y `ContactEmail`.
- Definición de los roles `ADMIN` y `USER`.
- Creación de DTO para creación y actualización de contactos.
- Creación de DTO para registro e inicio de sesión de usuarios.
- Implementación de repositorios mediante Spring Data JPA.
- Definición de relaciones entre contactos, teléfonos, correos y usuarios.
- Incorporación de restricciones y validaciones en los modelos y DTO.

**Estado:** implementado parcialmente. La verificación de integración real con MariaDB y las pruebas de integración están pendientes.

### Actividad 04: Implementación de servicios de negocio

**Objetivo:** desarrollar la lógica principal para la gestión de usuarios y contactos.

**Actividades realizadas:**

- Implementación de `ContactService`.
- Implementación de operaciones para listar, buscar, crear, actualizar y eliminar contactos.
- Incorporación de búsqueda y verificación por DNI.
- Implementación de gestión de teléfonos y correos asociados.
- Incorporación de validaciones de fotografías.
- Validación de formatos de imagen, tamaño y dimensiones.
- Implementación de almacenamiento de fotografías mediante rutas y nombres únicos.
- Incorporación de controles de autorización para la eliminación de contactos.
- Implementación de `UserService`.
- Incorporación de validación de credenciales.
- Implementación de hashing de contraseñas mediante BCrypt.
- Restricción del registro de usuarios al rol `ADMIN`.
- Asignación del rol `USER` a los usuarios registrados.

**Estado:** implementado parcialmente. Falta integrar los servicios con controladores y autenticación web.

### Actividad 05: Definición de reglas de negocio

**Objetivo:** establecer las reglas de acceso y administración de los contactos.

**Decisiones acordadas:**

- La agenda es compartida entre los usuarios activos.
- Todos los usuarios activos pueden consultar los contactos.
- Todos los usuarios activos pueden crear contactos.
- Todos los usuarios activos pueden actualizar contactos.
- Solo los usuarios con rol `ADMIN` pueden eliminar contactos.
- El campo `createdBy` permite identificar al usuario que registró un contacto y cumple una función de auditoría.
- La creación de un contacto no otorga propiedad exclusiva sobre este.

**Estado:** definido e incorporado en la lógica de servicios. La aplicación integral de estas reglas en las rutas y controladores está pendiente.

### Actividad 06: Pruebas unitarias de ContactService

**Objetivo:** verificar el comportamiento de la lógica de negocio de contactos.

**Actividades realizadas:**

- Creación de `ContactServiceTest`.
- Configuración de pruebas con JUnit 6 y Mockito.
- Simulación de dependencias mediante mocks.
- Pruebas de listado y búsqueda de contactos.
- Pruebas de creación y actualización.
- Pruebas de validación de DNI, teléfonos y correos.
- Pruebas de procesamiento y validación de fotografías.
- Pruebas de eliminación y autorización según el rol del usuario.

**Resultado:**

- 33 pruebas unitarias ejecutadas.
- Todas las pruebas finalizaron correctamente.
- Ejecución verificada desde IntelliJ IDEA.

**Estado:** completado para `ContactService`.

### Actividad 07: Implementación y pruebas del servicio de usuarios

**Objetivo:** implementar y verificar la lógica de registro e inicio de sesión de usuarios.

**Actividades realizadas:**

- Implementación de `UserService`.
- Incorporación de validaciones para registro de usuarios.
- Validación de credenciales durante el inicio de sesión.
- Uso de `PasswordEncoder` con BCrypt.
- Validación de restricciones de longitud de contraseña.
- Restricción del registro a usuarios con rol `ADMIN`.
- Creación de `UserServiceTest`.
- Pruebas de los escenarios de registro y autenticación.

**Resultado:**

- 10 pruebas de `UserServiceTest` ejecutadas.
- Todas las pruebas finalizaron correctamente.

**Estado:** completado a nivel de servicio. La integración con Spring Security y la gestión de sesiones están pendientes.

## 4. Registro de propuestas y decisiones de IA

Durante el desarrollo se utiliza la IA para analizar la implementación existente, proponer soluciones y revisar los cambios.

Las decisiones técnicas relevantes deben registrarse indicando:

- Problema o necesidad identificada.
- Propuesta generada por la IA.
- Decisión del desarrollador: aceptada, modificada o descartada.
- Justificación de la decisión.
- Resultado de la implementación y verificación.

### Decisión: agenda empresarial compartida

**Necesidad:** definir cómo los usuarios interactúan con los contactos registrados.

**Decisión:** se estableció una agenda compartida donde los usuarios activos pueden consultar, crear y actualizar contactos. La eliminación queda reservada al rol `ADMIN`.

**Justificación:** los contactos pertenecen a la organización y no exclusivamente al usuario que los registra.

**Resultado:** reglas incorporadas en los lineamientos del proyecto y contempladas en la lógica de servicios.

## 5. Pruebas y verificaciones

| Verificación | Resultado |
|---|---|
| Compilación inicial con Maven | Exitosa |
| Resolución del árbol de dependencias | Exitosa |
| Pruebas unitarias de ContactService | 33 exitosas |
| Pruebas de UserService | 10 exitosas |
| Prueba de contexto de la aplicación | 1 exitosa |
| Total de pruebas ejecutadas | 44 exitosas |
| Revisión de formato de cambios con `git diff --check` | Sin errores reportados |
| Pruebas de integración con MariaDB | Pendientes |
| Pruebas de controladores | Pendientes |
| Pruebas de autenticación y sesiones | Pendientes |
| Verificación integral de la aplicación | Pendiente |

No se registrarán pruebas como exitosas si no han sido ejecutadas y verificadas.

## 6. Correcciones y aprendizajes

Durante el desarrollo se establecieron los siguientes criterios:

- Mantener las reglas de negocio en la capa de servicios.
- Separar entidades persistentes y DTO.
- Utilizar validaciones del lado del servidor.
- Aplicar BCrypt para el almacenamiento seguro de contraseñas.
- Validar las fotografías antes de almacenarlas.
- Utilizar pruebas unitarias para verificar la lógica de negocio.
- Mantener una agenda compartida con permisos diferenciados según el rol.
- Evitar documentar funcionalidades como terminadas antes de verificarlas.
- Revisar los cambios antes de realizar commits.

Esta sección se actualizará conforme se identifiquen nuevos problemas, correcciones y aprendizajes.

## 7. Pendientes

- Verificar la conexión e integración real con MariaDB.
- Definir y probar la estrategia de inicialización del primer usuario `ADMIN`.
- Completar la autenticación y autorización con Spring Security.
- Implementar la persistencia y administración de sesiones.
- Desarrollar los controladores de usuarios y contactos.
- Implementar las vistas con Thymeleaf.
- Desarrollar la interfaz web de gestión de contactos.
- Verificar las reglas de acceso desde las solicitudes HTTP.
- Implementar pruebas de integración.
- Verificar el almacenamiento y recuperación de fotografías.
- Completar la documentación de instalación y ejecución.
- Ejecutar las pruebas generales del proyecto.

---

**Nota:** Este documento se actualizará progresivamente durante el desarrollo. Solo se registrarán actividades, decisiones y resultados que hayan sido realizados o comprobados.
