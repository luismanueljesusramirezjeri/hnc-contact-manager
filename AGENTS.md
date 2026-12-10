# AGENTS.md

## 1. Contexto del proyecto

HNC Contact Manager es una aplicación web para gestionar los contactos de una pequeña empresa, incluyendo clientes y proveedores.

El proyecto forma parte de un ejercicio técnico para la posición Practicante Profesional de Desarrollo de Software con IA.

El objetivo es construir una aplicación funcional, segura, mantenible y correctamente documentada.

## 2. Stack tecnológico

### Tecnologías actuales

- Java 21.
- Spring Boot 4.2.0.
- Maven.
- Spring MVC.
- Spring Data JPA.
- MariaDB 10.4.32.
- MariaDB Connector/J.
- Jakarta Validation.
- Spring Security para autenticación, autorización y protección CSRF.
- Spring Security Crypto para el manejo de contraseñas.
- Thymeleaf, HTML, CSS y JavaScript para la interfaz.
- JUnit 6 y Mockito para pruebas.

No asumir que todas las dependencias están instaladas o configuradas. Revisar primero el `pom.xml` y verificar las versiones reales mediante Maven.

La base de datos utilizada actualmente es MariaDB, no MySQL. No cambiar el motor de base de datos sin autorización.

## 3. Arquitectura

El proyecto debe mantener una arquitectura monolítica.

La presentación, lógica de negocio y acceso a datos estarán dentro de una única aplicación Spring Boot.

Paquete base:

`pe.hnc.contact_manager`

### Estructura objetivo

La siguiente estructura representa la organización prevista del proyecto. No asumir que todos los paquetes y directorios ya existen. Incorporarlos progresivamente cuando sean necesarios.

```text
pe.hnc.contact_manager/
├── config/
├── security/
├── controller/
├── service/
├── repository/
├── models/
├── dto/
├── exception/
└── ContactManagerApplication.java
```

Recursos:

```text
src/main/resources/
├── templates/
│   ├── auth/
│   ├── contacts/
│   └── fragments/
├── static/
│   ├── css/
│   ├── js/
│   └── images/
└── application.properties
```

Mantener esta estructura sencilla. Crear nuevos paquetes únicamente cuando exista una necesidad real.

## 4. Responsabilidades de las capas

- **Controller:** recibe solicitudes HTTP y coordina las respuestas de la aplicación.
- **Service:** contiene las reglas de negocio y operaciones principales.
- **Repository:** administra el acceso a la base de datos mediante Spring Data JPA.
- **Models:** representa las entidades persistentes.
- **DTO:** transporta y valida los datos recibidos o enviados.
- **Security:** configura autenticación, autorización y protección de rutas.
- **Config:** contiene configuraciones necesarias.
- **Exception:** gestiona excepciones personalizadas cuando estén justificadas.

Mantener las responsabilidades separadas y evitar que los controladores implementen reglas de negocio.

## 5. Criterios de desarrollo

- Priorizar código claro, sencillo y mantenible.
- Evitar sobrearquitectura y abstracciones innecesarias.
- Utilizar Java Records para DTO cuando corresponda.
- Utilizar Jakarta Validation para validaciones de entrada.
- Mantener las reglas de negocio en la capa Service.
- Utilizar restricciones de base de datos para garantizar la integridad de los datos.
- No duplicar lógica entre controladores y servicios.
- Evitar código repetido.
- No incorporar dependencias sin justificar su necesidad.
- No implementar funcionalidades que no formen parte del alcance sin autorización.
- Mantener compatibilidad con Java 21 y las versiones configuradas en el proyecto.

No incorporar MapStruct, ORM adicionales ni frameworks frontend independientes sin una justificación y aprobación previa.

## 6. Seguridad

- Nunca almacenar contraseñas en texto plano.
- Utilizar mecanismos seguros de hashing de contraseñas.
- Utilizar BCrypt mediante un `PasswordEncoder` centralizado.
- Proteger las rutas que requieran autenticación.
- Implementar controles de autorización según los roles definidos.
- Mantener la autorización en las rutas y servicios; ocultar acciones en las vistas no reemplaza los controles del servidor.
- ADMIN puede consultar, buscar, crear, editar y eliminar contactos.
- USER puede consultar, buscar, crear y editar contactos compartidos; solo ADMIN puede eliminar contactos.
- Solo ADMIN puede consultar y administrar usuarios.
- Los formularios de administración no deben aceptar roles del cliente; el alta normal asigna `USER`.
- Las cuentas ADMIN, incluida la cuenta inicial, no se pueden editar, deshabilitar ni restablecer desde la administración de usuarios.
- Comprobar el estado habilitado de la cuenta en solicitudes autenticadas para revocar sesiones existentes de cuentas deshabilitadas.
- En el inicio de sesión, las credenciales inválidas muestran un mensaje genérico y las cuentas deshabilitadas muestran «Tu cuenta está inactiva. Comunícate con la administración.» sin permitir autenticación.
- Mantener CSRF habilitado en las operaciones POST.
- Validar y controlar los archivos cargados.
- Evitar exponer información personal innecesariamente.
- No almacenar claves, contraseñas ni secretos reales en el repositorio.
- Utilizar configuraciones externas para los datos sensibles.
- Aplicar protección contra accesos no autorizados a los recursos.
- Validar los datos tanto en el servidor como en las restricciones correspondientes de la base de datos.
- No confiar en los datos enviados por el cliente para determinar la identidad o los permisos del usuario.

## 7. Reglas de negocio

Las reglas de negocio deben estar documentadas y aplicarse en el servidor.

### 7.1. Gestión de contactos

La aplicación utiliza una agenda empresarial compartida.

- Todos los usuarios activos pueden consultar los contactos registrados.
- Los usuarios activos con rol `ADMIN` pueden crear, actualizar y eliminar contactos.
- Los usuarios activos con rol `USER` pueden crear y actualizar contactos compartidos, pero no eliminarlos.
- El campo `createdBy` identifica al usuario que registró el contacto y tiene finalidad exclusivamente de auditoría.
- Ningún contacto es propiedad exclusiva de la cuenta que lo creó.
- La visibilidad de los contactos no debe restringirse por el usuario que los creó.

### 7.2. Validaciones de contactos

- Los nombres y apellidos son obligatorios.
- El DNI debe tener exactamente 8 dígitos.
- El DNI debe ser único entre los contactos.
- Los teléfonos deben tener 9 dígitos y comenzar con 9.
- Cada contacto debe tener al menos un teléfono.
- Cada contacto debe tener al menos un correo electrónico.
- Los correos deben cumplir el formato correspondiente.
- No se permiten correos duplicados dentro de un mismo contacto.
- Los correos pueden repetirse entre diferentes contactos.
- La fotografía es obligatoria al registrar un contacto.
- Se permiten fotografías JPG, PNG y WebP.
- El tamaño máximo de la fotografía es 2 MB.
- Las dimensiones máximas permitidas son 4096 × 4096 píxeles.
- Las fotografías deben validarse antes de almacenarse.

No asumir nuevas reglas de negocio que todavía no hayan sido definidas. Presentar una propuesta y solicitar confirmación antes de implementarlas.

### 7.3. Gestión de usuarios

- El nombre de usuario debe tener entre 3 y 30 caracteres y usar únicamente letras, números, punto, guion o guion bajo.
- Las contraseñas deben tener como mínimo 8 caracteres.
- Las contraseñas no deben superar los 72 bytes UTF-8 admitidos por BCrypt.
- Las contraseñas deben almacenarse mediante hashing seguro.
- El registro de usuarios está restringido a usuarios con rol `ADMIN`.
- Los nuevos usuarios registrados mediante este proceso reciben el rol `USER`.
- Los usuarios deshabilitados no deben poder autenticarse.
- Los usuarios deshabilitados no deben poder continuar utilizando una sesión autenticada previamente.
- ADMIN puede crear cuentas USER, cambiar el username de cuentas USER, restablecer sus contraseñas y cambiar su estado.
- No se permite eliminar cuentas ni cambiar roles desde las operaciones web.

## 8. Uso del agente IA

Codex debe trabajar como asistente de desarrollo bajo la supervisión del desarrollador.

### Antes de realizar cambios

1. Revisar los archivos relacionados.
2. Comprender la implementación existente.
3. Identificar el objetivo de la tarea.
4. Proponer una solución acorde con la arquitectura.

### Durante el desarrollo

- Trabajar en tareas pequeñas y delimitadas.
- No modificar archivos ajenos al objetivo.
- No reemplazar implementaciones funcionales sin justificación.
- Explicar las decisiones técnicas importantes.
- No inventar resultados de pruebas.
- No asumir decisiones técnicas que no hayan sido aprobadas.
- Respetar las instrucciones y reglas definidas en este archivo.
- Consultar antes de modificar reglas de negocio o arquitectura.
- No implementar funcionalidades adicionales sin autorización.

### Después de implementar

1. Ejecutar las pruebas correspondientes.
2. Verificar la compilación.
3. Revisar los cambios realizados.
4. Informar los archivos modificados.
5. Explicar cómo comprobar el funcionamiento.
6. Comunicar cualquier limitación o problema detectado.

## 9. Git y control de versiones

- Utilizar la rama principal `main`.
- Crear commits pequeños, descriptivos y relacionados con unidades de trabajo completas.
- No reescribir ni eliminar el historial existente.
- No realizar commits automáticamente.
- No ejecutar `git push` sin autorización.
- No modificar la configuración del repositorio sin justificación.
- Revisar los archivos modificados y preparados antes de realizar un commit.
- Evitar incluir archivos ajenos a la tarea correspondiente.
- Utilizar mensajes de commit claros y preferentemente en inglés, siguiendo el estilo convencional del proyecto.

## 10. Documentación

Mantener actualizado el `README.md` conforme se implementen y verifiquen las funcionalidades.

Registrar las decisiones técnicas, propuestas de IA, correcciones y verificaciones relevantes en:

`docs/AI-WORKLOG.md`

No documentar como implementada una funcionalidad que todavía no haya sido desarrollada y probada.

La documentación debe diferenciar claramente entre:

- Funcionalidades implementadas.
- Funcionalidades pendientes.
- Decisiones técnicas aprobadas.
- Propuestas realizadas por la IA.
- Pruebas y verificaciones ejecutadas.

No incluir credenciales reales, contraseñas ni información sensible en la documentación.

## 11. Forma de trabajo

El desarrollador revisará y aprobará las decisiones técnicas y los cambios propuestos por Codex.

El desarrollo se realizará progresivamente, revisando cada etapa antes de continuar.

Si existe una ambigüedad importante, consultar antes de implementar.

No adelantarse a tareas que todavía no hayan sido autorizadas.

La prioridad es cumplir correctamente los requisitos del ejercicio HNC, mantener la seguridad y entregar un proyecto que pueda ejecutarse, verificarse y sustentarse técnicamente.