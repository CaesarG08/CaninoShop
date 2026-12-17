# CaninoShop

Aplicación web para la venta y administración de productos para perros.

**SC-403 Desarrollo de Aplicaciones Web y Patrones**  
Universidad Fidelitas - Tercer cuatrimestre 2026

## Equipo y módulos

| Integrante | Módulo | Rama de trabajo |
|---|---|---|
| César Luis Mejía González | Carrito y pedidos | `feature/carrito` |
| Carlos Eduardo Chavarría Jiménez | Usuarios y seguridad | `feature/usuarios` |
| Génesis Dayana Castillo Lara | Catálogo e inventario | `feature/catalogo` |
| Cristopher Josué Murillo Granados | Gestión y seguimiento | `feature/gestion` |

## Tecnologías y organización

- Java 21 y Spring Boot
- Spring MVC, Spring Security y validación
- Thymeleaf y Bootstrap 5 mediante WebJars
- MySQL y Hibernate/JPA
- Maven
- Capas `controller`, `service`, `repository` y `domain`

## Requisitos

- JDK 21
- Maven instalado
- MySQL 8 en ejecución

## Instalación y ejecución

1. Clona el repositorio o descarga el proyecto.
2. En MySQL Workbench, con una cuenta administradora, ejecuta el script completo `src/main/resources/caninoshop.sql`. El script crea la base `caninoshop`, el usuario de conexión, las tablas y datos iniciales para roles, estados de pedido, categorías y productos. Crea además un usuario de prueba por rol.
3. Revisa `src/main/resources/application.properties`. La URL, el usuario y la contraseña de conexión deben coincidir con la configuración de tu MySQL y con el usuario creado por el script. Si cambias las credenciales, actualízalas en ambos lugares.
4. Desde la carpeta raíz del proyecto, ejecuta:

   ```text
   mvn spring-boot:run
   ```

   También puedes abrirlo como proyecto Maven en NetBeans y ejecutarlo desde allí.
- Java 21 + Spring Boot
- Thymeleaf + Bootstrap 5
- MySQL / Hibernate JPA
- Maven

5. Abre [http://localhost:82](http://localhost:82) e inicia sesión con un usuario de prueba.

## Usuarios de prueba

Los crea `caninoshop.sql`. Si ya tenías la base, vuelve a ejecutar el script completo: no borra datos.

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@caninoshop.test` | `Canino2026!` |
| Encargado | `encargado@caninoshop.test` | `Canino2026!` |
| Cliente | `cliente@caninoshop.test` | `Canino2026!` |

## Correo de activación

Registrar una cuenta nueva desde **Crear cuenta** envía un correo para activarla, así que **sin configurar el correo no se pueden registrar cuentas**. Define estas variables de entorno antes de abrir NetBeans o ejecutar Maven (en Gmail, la contraseña es una [contraseña de aplicación](https://myaccount.google.com/apppasswords)):

```text
CANINOSHOP_MAIL_USERNAME=tu_correo@gmail.com
CANINOSHOP_MAIL_PASSWORD=tu_contraseña_de_aplicación
```

La conexión a la base usa por defecto los datos del script. Solo si cambiaste la clave, define `CANINOSHOP_DB_USERNAME` y `CANINOSHOP_DB_PASSWORD`. Estas claves reales no se suben al repositorio.

## Idiomas

La aplicación está en español, inglés, francés y portugués. Se cambia desde el menú **Idioma** o agregando `?lang=en` (`es`, `fr`, `pt`) a la dirección.

## Imágenes con Firebase Storage (opcional)

Sin configurar nada, la aplicación funciona igual y la imagen de cada producto se indica con una URL. Para subir archivos:

1. En la [consola de Firebase](https://console.firebase.google.com), entra al proyecto y confirma que **Storage** esté activo. Un proyecto nuevo requiere el plan Blaze (con tarjeta).
2. En **Configuración del proyecto > Cuentas de servicio**, genera una nueva clave privada. Se descarga un archivo `.json`.
3. Copia ese archivo en `src/main/resources/firebase/` (crea la carpeta si no existe).
4. En `application.properties` completa estos dos valores:

   ```properties
   firebase.bucket.name=mi-proyecto.firebasestorage.app
   firebase.json.file=el-archivo-descargado.json
   ```

5. Reinicia la aplicación. En el formulario de producto aparece **Subir imagen**.

Si la clave o el bucket no son válidos, el producto se guarda y se muestra un aviso de que la imagen no se subió.

**Importante:** la clave nunca se sube al repositorio (la carpeta está en `.gitignore`). Como queda dentro de `target/`, bórrala y ejecuta `mvn clean` antes de comprimir el proyecto para entregarlo.

## Reporte de ventas en PDF

El administrador puede descargar el reporte de ventas, con el filtro de fechas y el idioma elegidos, desde el botón **Descargar PDF**. Se genera con [OpenPDF](https://github.com/LibrePDF/OpenPDF), una biblioteca investigada por el equipo que no se vio en clase.

## Funciones y acceso por rol

- **Visitante:** consulta el inicio y el catálogo público, busca por nombre o categoría y ve el detalle de un producto.
- **Cliente:** además de consultar el catálogo, agrega productos al carrito, revisa y confirma la compra y consulta sus pedidos.
- **Cliente:** recibe notificaciones cuando cambia el estado de un pedido y puede marcarlas como leídas.
- **Administrador:** administra categorías y productos y consulta pedidos recibidos; puede cambiar el estado de un pedido.
- **Administrador:** consulta reportes de ventas con filtros por período, resumen de pedidos e ingresos, ventas por estado y productos más vendidos.
- **Encargado:** tiene acceso a la gestión de pedidos y a la pantalla de administración de productos. En la configuración actual, las acciones para guardar o desactivar productos están restringidas al administrador.

## Historias de usuario del Avance 2

El equipo seleccionó 10 historias para el alcance comprometido del Avance 2. La tabla también indica funcionalidades implementadas fuera de esa selección. Una historia solo se considera completada cuando su flujo satisface los criterios de aceptación y puede demostrarse con datos persistidos en MySQL.

| HU | Historia | Responsable | Estado |
|---|---|---|---|
| HU01 | Registro de clientes | Carlos | Completa Avance 2|
| HU02 | Inicio de sesión | Carlos | Completa Avance 2 |
| HU03 | Gestión del perfil de usuario | Carlos | No seleccionada para Avance 2 |
| HU04 | Administración de roles de usuario | Carlos | No seleccionada para Avance 2 |
| HU05 | Acceso a funcionalidades según rol | Carlos | Completa Avance 2. Implementada fuera de las 10 seleccionadas |
| HU06 | Consultar catálogo de productos | Génesis | Completa Avance 2 |
| HU07 | Buscar productos por nombre | Génesis | Completa Avance 2. Implementada fuera de las 10 seleccionadas |
| HU08 | Productos destacados o más comprados | Génesis | No seleccionada para Avance 2 |
| HU09 | Administración de categorías | Génesis | Completa Avance 2 |
| HU10 | Actualización de existencias | Génesis | Completa Avance 2 |
| HU11 | Agregar productos al carrito | César | Completa Avance 2  |
| HU12 | Gestionar el carrito de compras | César | Completa. Implementada fuera de las 10 seleccionadas |
| HU13 | Revisión previa del pedido | César | Completa Avance 2 |
| HU14 | Confirmación y registro del pedido | César | Completa Avance 2 |
| HU15 | Historial de pedidos | César | Completa Avance 2. Implementada fuera de las 10 |
| HU16 | Administración de pedidos recibidos | Cristopher | Completa Avance 2 |
| HU17 | Actualizar estado del pedido | Cristopher | Completa Avance 2|
| HU18 | Consulta y seguimiento de pedidos | Cristopher | Completa Avance Final |
| HU19 | Notificaciones de pedidos | Cristopher | Completa Avance Final |
| HU20 | Reportes de ventas | Cristopher | Completa Avance Final |


## Estado del avance

El Avance 2 se organiza alrededor de las diez historias seleccionadas arriba.
- [x] Avance 1 - Historias de usuario y prototipo (Semana 5)
- [x] Avance 2 - Implementacion funcional 50% (Semana 9)
- [ ] Entrega final (Semana 15)
