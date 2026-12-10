# HNC Contact Manager

Aplicación web para la gestión centralizada de contactos de una pequeña empresa, que permite administrar información de clientes y proveedores desde una única plataforma.

Este proyecto se desarrolla como parte del ejercicio técnico para la posición **Practicante Profesional de Desarrollo de Software con IA**.

## Estado del proyecto

**Funcionalidades principales implementadas y verificadas.**

La aplicación cuenta con autenticación, autorización por roles, gestión de contactos y usuarios, validaciones de datos, administración de fotografías y persistencia mediante MariaDB.

Se realizaron pruebas automatizadas y verificaciones manuales de los principales flujos de la aplicación.

## Tecnologías

### Backend y persistencia

- Java 21.
- Spring Boot 4.2.0.
- Maven.
- Spring MVC (Spring Web).
- Spring Data JPA.
- Hibernate.
- MariaDB.
- MariaDB Connector/J.
- Jakarta Validation.
- Spring Security.
- Spring Session JDBC.
- Spring Security Crypto (BCrypt).

### Frontend

- Thymeleaf.
- HTML5.
- CSS3.
- JavaScript.

### Gestión de imágenes

- WebP ImageIO.

## Pruebas y calidad (QA)

Se utilizaron **JUnit 6** y **Mockito** para implementar y ejecutar 81 pruebas automatizadas, distribuidas de la siguiente manera:

- `ContactServiceTest`: 37 pruebas.
- `UserServiceTest`: 15 pruebas.
- `ContactManagerApplicationTests`: 20 pruebas.
- `ContactNameValidationTest`: 4 pruebas.
- `AdminUserInitializerTest`: 3 pruebas.
- `EnabledAccountSessionFilterTest`: 2 pruebas.

Las pruebas verifican operaciones de servicio, reglas de validación, inicialización segura del administrador, renderizado MVC, validación dinámica y formato uniforme de fechas.

También se realizaron verificaciones manuales de autenticación, permisos por roles, gestión de contactos, administración de usuarios y persistencia de fotografías después de reiniciar la aplicación.

**Última ejecución de pruebas:**

- Pruebas ejecutadas: 81.
- Fallidas: 0.
- Errores: 0.
- Omitidas: 0.
- Resultado: `BUILD SUCCESS`.

## Funcionalidades implementadas

### Gestión de contactos

- Registro, consulta, búsqueda, actualización y eliminación de contactos según los permisos del usuario.
- Búsqueda de contactos por DNI.
- Administración de múltiples teléfonos y correos electrónicos por contacto.
- Registro de fotografías de contactos.
- Validación de imágenes, formatos permitidos, tamaño y dimensiones.
- Validaciones server-side para los campos del formulario.
- Mensajes de validación frontend actualizados en tiempo real.
- Registro de información de auditoría mediante el usuario que creó el contacto.
- Presentación de fechas en formato `dd/MM/yyyy HH:mm`.

### Autenticación y seguridad

- Inicio y cierre de sesión mediante Spring Security.
- Contraseñas protegidas mediante BCrypt.
- Persistencia de sesiones mediante Spring Session JDBC.
- Configuración de duración de sesión de hasta 30 días.
- Protección de rutas y operaciones según los roles.
- Protección CSRF habilitada.
- Invalidación de sesiones cuando una cuenta es deshabilitada.
- Validación de credenciales y estado de las cuentas.

### Administración de usuarios

- Inicialización opcional del primer administrador mediante variables de entorno.
- Registro de usuarios restringido al rol ADMIN.
- Edición de username de cuentas USER.
- Habilitación y deshabilitación de cuentas USER.
- Restablecimiento de contraseñas de cuentas USER.
- Protección de las cuentas ADMIN frente a modificaciones desde la administración web.

## Reglas de negocio

La aplicación contempla una agenda empresarial compartida. Los contactos registrados pueden ser consultados y gestionados por los usuarios habilitados, de acuerdo con los permisos de cada rol.

### Gestión y permisos de contactos

- **ADMIN:** puede consultar, buscar, registrar, actualizar y eliminar contactos.
- **USER:** puede consultar, buscar, visualizar, registrar y editar contactos compartidos, pero no eliminarlos.
- Todos los usuarios habilitados pueden acceder a la agenda compartida.
- El campo `createdBy` conserva información de auditoría sobre el usuario que registró el contacto.
- La creación de un contacto no otorga propiedad exclusiva sobre él.

Esta decisión permite que la información de clientes y proveedores permanezca centralizada y disponible para los usuarios autorizados, sin depender de quién registró originalmente cada contacto.

### Validaciones de contactos

- **Nombres y apellidos:** son obligatorios y deben tener entre 2 y 50 caracteres. Se permiten letras Unicode, espacios, guiones y apóstrofes. Esta regla evita registros vacíos o nombres con caracteres no permitidos, sin restringir nombres compuestos.
- **DNI:** es obligatorio, debe contener exactamente 8 dígitos y ser único en la agenda. Se utiliza para identificar a cada contacto y evitar registros duplicados.
- **Teléfonos:** cada contacto debe tener al menos un teléfono. Se aceptan números móviles peruanos de 9 dígitos que comiencen con 9, según la regla adoptada para este ejercicio.
- **Correos electrónicos:** cada contacto debe tener al menos un correo electrónico, con formato válido y un máximo de 254 caracteres. No se permiten correos repetidos dentro del mismo contacto; para esta comprobación se ignoran los espacios externos y las diferencias entre mayúsculas y minúsculas.
- **Medios de contacto:** se exige al menos un teléfono y un correo electrónico para asegurar que cada registro disponga de vías de comunicación.
- **Fotografía:** es obligatoria al registrar un contacto. Se aceptan archivos JPG, PNG y WebP, con un tamaño máximo de 2 MB y dimensiones máximas de 4096 × 4096 píxeles. Se valida el contenido real del archivo y no solamente su extensión, para reducir el riesgo de aceptar archivos que no correspondan a imágenes válidas.
- **Actualización del DNI:** el DNI no se modifica desde el formulario de edición, debido a que funciona como identificador del contacto.
- **Actualización de fotografía:** al editar un contacto puede conservarse la fotografía existente sin cargar otra. Si se reemplaza, la fotografía anterior se elimina después de confirmar la transacción.

Estas validaciones buscan mantener la integridad de la información, reducir registros incompletos y evitar datos inconsistentes en la agenda compartida.

## Roles y administración de usuarios

| Operación | ADMIN | USER |
|---|---:|---:|
| Consultar, buscar y ver contactos/fotografías | Sí | Sí |
| Crear y editar contactos compartidos | Sí | Sí |
| Eliminar contactos | Sí | No |
| Listar usuarios y registrar cuentas | Sí | No |
| Editar username de cuentas USER | Sí | No |
| Habilitar/deshabilitar cuentas USER | Sí | No |
| Restablecer contraseñas de cuentas USER | Sí | No |
| Cambiar roles o eliminar cuentas | No | No |

El primer ADMIN se crea únicamente cuando están configuradas las variables `ADMIN_USERNAME` y `ADMIN_PASSWORD`. Si el username ya existe, el inicializador no modifica la cuenta existente.

Las cuentas ADMIN están protegidas frente a edición, deshabilitación y restablecimiento desde la administración web. Los registros ordinarios asignan siempre el rol USER y las contraseñas se almacenan mediante BCrypt.

Las rutas de Spring Security y los servicios verifican los permisos independientemente de los controles visuales de la interfaz. No se eliminan cuentas ni se modifican roles desde las operaciones web.

## Inicio de sesión

Las credenciales incorrectas muestran el mensaje:

«Usuario o contraseña incorrectos.»

De esta manera, no se revela si el username existe.

Si una cuenta está deshabilitada, el acceso se impide y se muestra el mensaje:

«Tu cuenta está inactiva. Comunícate con la administración.»

Además, un filtro verifica el estado de las cuentas en las solicitudes autenticadas e invalida las sesiones cuando detecta que un usuario fue deshabilitado.

## Arquitectura

El proyecto utiliza una **arquitectura monolítica por capas**, basada en Spring Boot, que separa las responsabilidades de la aplicación:

- **Config:** configuración general de la aplicación.
- **Controller:** recepción y gestión de solicitudes HTTP.
- **DTO:** transferencia y validación de datos.
- **Models:** entidades y modelos de dominio.
- **Repository:** acceso y persistencia de datos.
- **Service:** lógica de negocio y reglas de aplicación.
- **Security:** autenticación, autorización y gestión de sesiones.

La capa de presentación utiliza Thymeleaf y forma parte de la misma aplicación monolítica.

## Estructura del proyecto

```text
contact-manager/
├── src/
│   ├── main/
│   │   ├── java/pe/hnc/contact_manager/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── models/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── docs/
│   └── AI-WORKLOG.md
├── uploads/
├── .env.example
├── .gitignore
├── AGENTS.md
├── pom.xml
└── README.md
```

Las fotografías cargadas se almacenan en el directorio configurado mediante `CONTACT_PHOTOS_DIR`. Este directorio se excluye del repositorio.

## Requisitos previos

- JDK 21.
- MariaDB 10.6 o superior (versión recomendada).
- IntelliJ IDEA u otro IDE compatible.
- Maven Wrapper incluido en el proyecto.

## Ejecución del proyecto

### 1. Clonar el repositorio

```bash
git clone https://github.com/luismanueljesusramirezjeri/hnc-contact-manager.git
cd hnc-contact-manager
```

### 2. Crear la base de datos

Iniciar MariaDB y ejecutar:

```sql
CREATE DATABASE hnc_contact_manager;
```

La configuración de conexión se encuentra en `src/main/resources/application.properties`.

### 3. Configurar las variables de entorno

El proyecto incluye `.env.example` como referencia de las variables necesarias.

**Importante:** Spring Boot no carga automáticamente los archivos `.env`. Las variables deben configurarse en el entorno de ejecución o en la configuración de ejecución del IDE.

Variables disponibles:

| Variable | Descripción | Valor predeterminado |
|---|---|---|
| `DB_URL` | URL de conexión a MariaDB | `jdbc:mariadb://localhost:3306/hnc_contact_manager` |
| `DB_USERNAME` | Usuario de la base de datos | `root` |
| `DB_PASSWORD` | Contraseña de MariaDB | Vacío |
| `CONTACT_PHOTOS_DIR` | Directorio de fotografías | `uploads/contact-photos` |
| `ADMIN_USERNAME` | Username del administrador inicial | Sin configurar |
| `ADMIN_PASSWORD` | Contraseña del administrador inicial | Sin configurar |

Ejemplo de configuración en PowerShell:

```powershell
$env:DB_URL="jdbc:mariadb://localhost:3306/hnc_contact_manager"
$env:DB_USERNAME="root"
$env:DB_PASSWORD=""
$env:CONTACT_PHOTOS_DIR="uploads/contact-photos"

$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="CambiarPorUnaClaveSegura"
```

Las credenciales del ejemplo son ilustrativas. Se deben utilizar credenciales propias y seguras, sin incorporarlas al repositorio.

### 4. Crear el administrador inicial

Configurar `ADMIN_USERNAME` y `ADMIN_PASSWORD` antes de iniciar la aplicación.

El inicializador crea el primer administrador únicamente si ambas variables están configuradas y el username todavía no existe.

Si las variables no están configuradas, no se crea automáticamente ninguna cuenta.

### 5. Ejecutar las pruebas

En Git Bash o Linux:

```bash
./mvnw test
```

En Windows:

```powershell
.\mvnw.cmd test
```

### 6. Ejecutar la aplicación

En Git Bash o Linux:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación estará disponible en:

```text
http://localhost:8081
```

El puerto configurado es 8081 para evitar conflictos con otros servicios que utilizan el puerto 8080.

### 7. Crear un usuario de prueba

Una vez iniciada la aplicación:

1. Iniciar sesión con la cuenta ADMIN configurada.
2. Acceder al módulo de administración de usuarios.
3. Registrar una nueva cuenta.
4. Iniciar sesión con la cuenta creada, que tendrá el rol USER.
5. Verificar los permisos de consulta, registro y edición de contactos compartidos.

La cuenta ADMIN puede utilizarse para verificar las operaciones de administración y eliminación de contactos.

## Seguridad

El proyecto contempla mecanismos para proteger:

- Contraseñas almacenadas mediante BCrypt.
- Credenciales de conexión a la base de datos mediante configuración externa.
- Sesiones y accesos a la aplicación.
- Rutas y operaciones según los roles.
- Archivos de fotografías cargados por los usuarios.
- Información personal almacenada en la base de datos.
- Formularios y operaciones mediante protección CSRF.

Los secretos y credenciales reales no deben almacenarse en el repositorio.

El archivo `.env.example` contiene únicamente valores de referencia, sin credenciales reales. El archivo `.env` y los datos de fotografías cargadas están excluidos mediante `.gitignore`.

## Desarrollo asistido por IA

Se utilizó **Codex** como agente de apoyo durante el desarrollo.

La inteligencia artificial se empleó como herramienta de asistencia para:

- Análisis y planificación técnica.
- Generación y revisión de código.
- Identificación de posibles errores.
- Elaboración de pruebas automatizadas.
- Revisión de seguridad y buenas prácticas.
- Apoyo en la documentación.

Las propuestas generadas por IA fueron revisadas y verificadas antes de incorporarse al proyecto. Las decisiones técnicas y los cambios relevantes se documentaron durante el desarrollo.

Los archivos de documentación relacionados son:

- `AGENTS.md`: instrucciones y lineamientos para el agente.
- `docs/AI-WORKLOG.md`: registro del trabajo asistido por IA, decisiones y verificaciones.

## Mejoras futuras

- Implementar paginación y filtros avanzados para la agenda.
- Incorporar recuperación de contraseñas.
- Ampliar la auditoría de modificaciones y eliminaciones.
- Incorporar migraciones de base de datos mediante Flyway.
- Preparar una configuración específica para producción.
- Verificar el comportamiento de las sesiones en un entorno de despliegue.

## Autor

Desarrollado como ejercicio técnico para HNC.