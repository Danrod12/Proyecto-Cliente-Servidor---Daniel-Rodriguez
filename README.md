# YyHarrington — Avance 2

Proyecto de escritorio Java 17 y Swing, organizado con los paquetes que ya usaba el primer avance. El inicio se ejecuta desde `formularios.FrmLogin`.

## Abrir en NetBeans

1. Extraiga `Avance2_Proyecto.zip` en una carpeta.
2. En NetBeans, seleccione **File → Open Project**.
3. Elija la carpeta extraída `Proyecto` (la que contiene directamente `pom.xml`), no el archivo ZIP ni la carpeta contenedora de nivel superior.
4. Si NetBeans pregunta si confía en el proyecto, ábralo y espere a que termine la descarga o resolución de dependencias Maven.

## Módulos incluidos

- Acceso con contraseñas SHA-256 y salt, bitácora de intentos y bloqueo de usuarios desactivados.
- Ventana principal con rol visible. El registro público asigna el rol `USUARIO`; las opciones de usuarios y bitácora solo se agregan a la interfaz para `ADMINISTRADOR`.
- Administración de usuarios: búsqueda, edición de datos y rol, activación y desactivación. Las contraseñas, hashes y salts no se muestran.
- CRUD de clientes y servicios, con búsqueda, validación, confirmación al eliminar y actualización de las tablas.
- Registro de pedido y detalle con `setAutoCommit(false)`, `commit()` y `rollback()`.
- Exportación CSV con encabezados y selector de archivo.
- Consultas, cambios, transacción y exportación ejecutados con `SwingWorker`.

## Tablas que requiere el código

Este paquete no trae un script SQL porque la base de datos queda a cargo del grupo. Ajuste los nombres en los DAO si el modelo SQL final usa otros nombres.

- `usuario`: campos existentes `nombre`, `telefono`, `puesto`, `correo`, `clave`, `salt`; se agregan `rol` (`ADMINISTRADOR` o `USUARIO`) y `activo` (booleano). `correo` debe ser `UNIQUE`.
- `bitacora_acceso`: `id_bitacora` (PK), `correo`, `resultado` y `fecha_hora`.
- `cliente`: `id_cliente` (PK), `nombre`, `telefono` y `correo` (`UNIQUE`).
- `servicio`: `id_servicio` (PK), `nombre` (`UNIQUE`), `descripcion` y `precio`.
- `pedido`: `id_pedido` (PK), `id_cliente` (FK a `cliente`), `fecha` y `total`.
- `detalle_pedido`: PK propia, `id_pedido` (FK a `pedido`), `id_servicio` (FK a `servicio`), `cantidad` y `precio_unitario`.

Los tipos y restricciones NOT NULL deben corresponder con las validaciones de cada formulario. Las relaciones entre pedido, cliente, detalle y servicio permiten que MySQL rechace eliminaciones de registros que aún estén relacionados.

## Conexión

Configure `clases.Conexion` con los datos locales de MySQL, incluya `mysql-connector-j` (ya declarado en Maven) y cree las tablas anteriores antes de iniciar la aplicación.
