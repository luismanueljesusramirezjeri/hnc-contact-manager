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
| Spring MVC | Aplicación web y solicitudes HTTP | Incorporado |
| Spring Data JPA | Persistencia | Incorporado |
| Hibernate | ORM | Incorporado mediante JPA |
| MariaDB 10.4.32 | Base de datos relacional | Configurada |
| MariaDB Connector/J | Conexión con MariaDB | Incorporado |
| Jakarta Validation | Validaciones de datos | Incorporado |
| Spring Security | Autenticación y autorización web | Incorporado |
| Spring Session JDBC | Persistencia de sesiones | Incorporado |
| Thymeleaf | Vistas del servidor | Incorporado |
| Spring Security Crypto | Hash de contraseñas con BCrypt | Incorporado |
| WebP ImageIO | Procesamiento de imágenes WebP | Incorporado |
| JUnit | Pruebas automatizadas | Incorporado |
| Mockito | Simulación de dependencias | Incorporado |

### Verificaciones pendientes

- Verificación del comportamiento de Spring Session JDBC en un entorno de despliegue.
- Revisión de la configuración específica de producción.
- Verificación de compatibilidad con versiones de MariaDB superiores a la utilizada durante las pruebas.

Los principales flujos funcionales fueron verificados en el entorno de desarrollo.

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

**Estado:** implementado e integrado con la aplicación y MariaDB.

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

**Estado:** implementado y verificado mediante pruebas automatizadas y flujos manuales.

### Actividad 05: Definición de reglas de negocio

**Objetivo:** establecer las reglas de acceso y administración de los contactos.

**Decisiones acordadas:**

- La agenda es compartida entre los usuarios activos.
- Todos los usuarios activos pueden consultar los contactos.
- La política inicial limitaba las operaciones de modificación a `ADMIN`.
- Posteriormente, la matriz de permisos fue ajustada para permitir que `USER` también pueda crear y actualizar contactos compartidos.
- La eliminación de contactos permanece restringida a `ADMIN`.
- El campo `createdBy` permite identificar al usuario que registró un contacto y cumple una función de auditoría.
- La creación de un contacto no otorga propiedad exclusiva sobre este.

**Estado:** reglas definidas e incorporadas en los servicios, las rutas y los controladores.

### Actividad 06: Pruebas unitarias de ContactService

**Objetivo:** verificar el comportamiento de la lógica de negocio de contactos.

**Actividades realizadas:**

- Creación de `ContactServiceTest`.
- Configuración de pruebas con JUnit y Mockito.
- Simulación de dependencias mediante mocks.
- Pruebas de listado y búsqueda de contactos.
- Pruebas de creación y actualización.
- Pruebas de validación de DNI, teléfonos y correos.
- Pruebas de procesamiento y validación de fotografías.
- Pruebas de eliminación y autorización según el rol del usuario.

**Resultado histórico:**

- 34 pruebas unitarias ejecutadas.
- Todas las pruebas finalizaron correctamente.
- Ejecución verificada desde IntelliJ IDEA.

**Estado:** completado para la etapa registrada. La suite fue ampliada posteriormente hasta alcanzar 37 pruebas de `ContactServiceTest`.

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

**Resultado histórico:**

- 11 pruebas de `UserServiceTest` ejecutadas.
- Todas las pruebas finalizaron correctamente.

**Estado:** integrado con Spring Security y controladores web. La persistencia de sesiones se encuentra implementada; su verificación específica en un entorno de despliegue permanece pendiente.

### Actividad 08: Revisión integral de validaciones y presentación

**Objetivo:** uniformar las validaciones server-side y los mensajes presentados, conservar datos válidos al fallar formularios y aplicar formato común a fechas.

**Actividades realizadas:**

- Validación de nombres y apellidos de 2 a 50 caracteres, con letras Unicode y separadores admitidos.
- Validación de DNI, teléfonos y correos en creación y actualización, incluyendo longitud máxima y duplicados dentro de un contacto.
- Alineación de nombres de usuario a 3–30 caracteres y restricciones de contraseña con límite BCrypt de 72 bytes UTF-8.
- Presentación de mensajes de validación en los campos correspondientes y omisión del valor de contraseña al volver a mostrar formularios.
- Validación complementaria en navegador para campos, correos duplicados y fotografías; el servidor conserva la validación autoritativa.
- Aplicación del formato `dd/MM/yyyy HH:mm` en las vistas que muestran fechas.
- Pruebas de límites y datos inválidos, renderizado de errores y formato de fechas.

**Verificación:** `.\mvnw.cmd clean test`; 60 pruebas ejecutadas, sin fallos ni errores.

**Estado:** completado y verificado.

### Actividad 09: Validación dinámica de formularios

**Objetivo:** actualizar errores de validación del navegador conforme el usuario modifica los campos, sin dejar mensajes obsoletos tras corregirlos.

**Actividades realizadas:**

- Creación de un validador JavaScript compartido para contacto, registro e inicio de sesión.
- Validación en eventos `input`, `change` y `focusout`, con mensajes en español y sin errores iniciales hasta interacción, excepto errores del servidor.
- Revalidación dinámica para campos añadidos o quitados, cantidad mínima y correos duplicados.
- Conservación de la validación de fotografías en el cliente y de todas las reglas de autoridad en el servidor.
- Pruebas MVC para verificar la carga del validador común y su integración en los formularios.

**Verificación:** `.\mvnw.cmd clean test`; 62 pruebas ejecutadas, sin fallos ni errores. `node --check` confirmó la sintaxis del JavaScript.

**Estado:** implementado y verificado. La interacción manual de los formularios fue comprobada durante la validación funcional.

### Actividad 10: Autorización por roles y administración de usuarios

**Objetivo:** aplicar la matriz ADMIN/USER en rutas y servicios y permitir la administración segura de cuentas USER.

**Decisiones implementadas:**

- USER puede consultar, buscar, crear y editar contactos compartidos; ADMIN además puede eliminarlos y administrar usuarios.
- La administración de usuarios y las mutaciones de cuenta se limitan a ADMIN. El servicio modifica únicamente cuentas con rol USER; las cuentas ADMIN quedan protegidas.
- El alta mantiene el rol USER y BCrypt. La edición de username, el restablecimiento de contraseña y el cambio de estado no reciben ni aceptan campos de rol.
- Un filtro consulta el estado de la cuenta en solicitudes autenticadas e invalida sesiones de usuarios deshabilitados.
- No se añadió eliminación de usuarios ni se modificó la persistencia JDBC de sesiones.
- El listado de usuarios utiliza DTO sin contraseña; se añadió búsqueda compartida por nombre, apellido o DNI.

**Pruebas:** permisos HTTP para ADMIN/USER, operaciones de servicios, protección de cuentas ADMIN, unicidad de username, BCrypt, auto-deshabilitación y revocación de sesión.

**Estado:** implementado y verificado mediante pruebas automatizadas y pruebas manuales de permisos.

### Actividad 11: Ajuste de permisos USER y errores de inicio de sesión

**Objetivo:** permitir a USER crear y editar contactos compartidos sin conceder eliminación ni acceso a la administración de usuarios, y diferenciar credenciales incorrectas de cuentas inactivas.

**Cambios:**

- Rutas de formulario, creación y edición y servicios de contacto permiten estas operaciones a cuentas habilitadas.
- La eliminación sigue limitada a ADMIN en Spring Security y `ContactService`.
- Las vistas muestran a USER los accesos de creación y edición, pero no eliminación ni administración de usuarios.

**Autenticación:**

- Fallos de credenciales redirigen a `/login?error` con un mensaje genérico.
- `DisabledException` redirige a `/login?disabled` con el mensaje específico solicitado.
- Se conserva Spring Security, CSRF, BCrypt, Spring Session JDBC y el filtro de revocación de sesiones existentes.

**Verificación:** `.\mvnw.cmd clean test` ejecutó 81 pruebas, todas exitosas. La revisión de cambios mediante `git diff --check` no reportó errores de formato.

**Estado:** completado. Los flujos principales de autenticación, autorización, administración de usuarios y gestión de contactos fueron verificados manualmente.

## 4. Registro de propuestas y decisiones de IA

Durante el desarrollo se utilizó la IA para analizar la implementación existente, proponer soluciones y revisar los cambios.

Las decisiones técnicas relevantes deben registrarse indicando:

- Problema o necesidad identificada.
- Propuesta generada por la IA.
- Decisión del desarrollador: aceptada, modificada o descartada.
- Justificación de la decisión.
- Resultado de la implementación y verificación.

### Decisión: agenda empresarial compartida

**Necesidad:** definir cómo los usuarios interactúan con los contactos registrados.

**Decisión vigente:** la agenda es compartida. USER y ADMIN pueden consultar, crear y editar contactos; solo ADMIN puede eliminarlos y administrar cuentas.

**Justificación:** los contactos pertenecen a la organización y no exclusivamente al usuario que los registra.

**Resultado:** reglas incorporadas en lineamientos, rutas, vistas y lógica de servicios. Esta política vigente sustituye la decisión inicial registrada en la Actividad 05.

## 5. Pruebas y verificaciones

| Verificación | Resultado |
|---|---|
| Compilación inicial con Maven | Exitosa |
| Resolución del árbol de dependencias | Exitosa |
| Pruebas de ContactService | 37 exitosas |
| Pruebas de UserService | 15 exitosas |
| ContactManagerApplicationTests | 20 exitosas |
| ContactNameValidationTest | 4 exitosas |
| AdminUserInitializerTest | 3 exitosas |
| EnabledAccountSessionFilterTest | 2 exitosas |
| Total de pruebas automatizadas | 81 exitosas |
| Revisión de formato de cambios con `git diff --check` | Sin errores reportados |
| Conexión y ejecución de la aplicación con MariaDB | Verificada en entorno de desarrollo |
| Flujos de autenticación y autorización | Verificados manualmente |
| Gestión de contactos y usuarios | Verificada manualmente |
| Persistencia y recuperación de fotografías después de reiniciar la aplicación | Verificada manualmente |
| Revocación de sesión de cuenta deshabilitada | Cubierta mediante pruebas automatizadas |
| Revisión de Spring Session JDBC en un entorno de despliegue | Pendiente |

Los resultados de pruebas de cada actividad se conservan como historial. El total de 81 pruebas corresponde a la última ejecución registrada.

No se registrarán pruebas como exitosas si no han sido ejecutadas y verificadas.

## 6. Correcciones y aprendizajes

Durante el desarrollo se establecieron los siguientes criterios:

- Mantener las reglas de negocio en la capa de servicios.
- Separar entidades persistentes y DTO.
- Utilizar validaciones del lado del servidor.
- Aplicar BCrypt para el almacenamiento seguro de contraseñas.
- Validar las fotografías antes de almacenarlas.
- Utilizar pruebas automatizadas para verificar la lógica de negocio.
- Mantener una agenda compartida con permisos diferenciados según el rol.
- Evitar documentar funcionalidades como terminadas antes de verificarlas.
- Revisar los cambios antes de realizar commits.
- Mantener la autorización en las rutas y los servicios, sin depender únicamente de los controles visuales.
- Conservar las decisiones aprobadas y evitar cambios de arquitectura innecesarios.

Esta sección se actualizará conforme se identifiquen nuevos problemas, correcciones y aprendizajes.

## 7. Pendientes

- Verificar el comportamiento de las sesiones persistentes en un entorno de despliegue.
- Revisar la configuración de producción.
- Verificar compatibilidad con versiones de MariaDB superiores a la utilizada durante las pruebas.
- Evaluar posibles mejoras futuras, como paginación, recuperación de contraseñas y auditoría ampliada.

---

**Nota:** Este documento registra las actividades, decisiones y resultados realizados o comprobados durante el desarrollo de HNC Contact Manager. Las verificaciones pendientes se mantienen diferenciadas de las funcionalidades implementadas.