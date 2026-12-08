*** Proyecto Programacion cliente Servidor - Empresa: YyHarrington — Avance final ***

Proyecto de escritorio Java 17 y Swing. El inicio se ejecuta desde la clase "formularios.FrmLogin"

## Abrir en NetBeans

1. Extraiga  "ProyectoFinal_Grupo1.zip" en una carpeta
2. En NetBeans, seleccione **File → Open Project**
3. Elija la carpeta extraída "Proyecto" (la que contiene directamente "pom.xml")
4. Si NetBeans pregunta si confía en el proyecto, abralo y espere a que termine la descarga o resolución de dependencias Maven

## Módulos incluidos

- Acceso con contraseñas SHA-256 y salt, bitácora de intentos y bloqueo de usuarios desactivados
- Ventana principal con rol visible. El registro público asigna el rol "USUARIO"; las opciones de usuarios y bitácora solo se agregan a la interfaz para "ADMINISTRADOR"
- Administración de usuarios: búsqueda, edición de datos y rol, activación y desactivación. Las contraseñas, hashes y salts no se muestran
- CRUD de clientes y servicios, con búsqueda, validación, confirmación al eliminar y actualización de las tablas
- Registro de pedido y detalle con "setAutoCommit(false)", "commit()" y "rollback()"
- Pestaña administrativa para consultar los pedidos por cliente y marcar pedidos como completados
- Exportación CSV de clientes, servicios y pedidos, con encabezados y selector de archivo
- Consultas, cambios, transacción y exportación ejecutados con "SwingWorker"

## Base de datos y script SQL

El script SQL se entrega por separado. Este crea la base de datos "dbpcs", sus tablas, restricciones y datos de prueba. Para preparar la base de datos:

1. Inicie MySQL y abra el archivo SQL entregado por separado en MySQL Workbench.
2. Ejecute el script completo. Este crea la base "dbpcs" y carga usuarios, clientes, servicios y pedidos de prueba
3. Edite "db.properties" para que los datos de conexión coincidan con su instalación de MySQL. Sustituya "CAMBIAR_LOCALMENTE" por la contraseña de su usuario MySQL; no incluya su contraseña real en la entrega.
4. Inicie la aplicación desde NetBeans o con Maven

- El modelo incluye las tablas "usuario", "bitacora_acceso", "cliente", "servicio", "pedido" y "detalle_pedido". El script define claves primarias y foráneas, correos únicos, nombres de servicio únicos, restricciones para roles, estados de pedido, precios, cantidades y totales, y reglas para actualizar o eliminar registros relacionados

- Los datos de prueba incluyen usuarios con rol "ADMINISTRADOR" y "USUARIO", diez clientes, diez servicios y tres pedidos con sus detalles. Los correos y contraseñas de prueba están indicados en los comentarios del script

## Conexión

La conexión usa la base "dbpcs" en MySQL local. El archivo "db.properties" contiene la URL, el usuario y la contraseña de conexión; actualice estos valores según su instalación. La dependencia "mysql-connector-j" ya está declarada en Maven. Ejecute el script SQL antes de iniciar la aplicación
