# Alquimia Arcana

Camilo Fernández y Max Pfeiffer — DSY1102

Sistema de inventario de pociones de vida y maná. Java 21, Maven, JavaFX y MySQL.

## Instalación

1. Descomprimir el ZIP y abrir la carpeta AlquimiaArcana en IntelliJ IDEA como proyecto Maven.
2. Configurar el JDK 21 y cargar las dependencias del pom.xml.
3. Iniciar MySQL (y Apache si se utiliza phpMyAdmin en XAMPP).
4. Importar `scripts/alquimia_arcana_mysql.sql` en phpMyAdmin o MySQL Workbench.
5. Ejecutar `Launcher.java` o `mvn clean javafx:run` desde la carpeta del proyecto.

La conexión está en `conexion/ConexionBD.java`: localhost:3306, usuario root y contraseña vacía. Ajustar estos datos si corresponde.

La base de datos se llama `alquimia_arcana_eft`. El script `scripts/alquimia_arcana_mysql.sql` elimina la base si existe y la vuelve a crear con todas sus tablas y los tipos de poción iniciales.

## Uso

- Completar el formulario superior y pulsar Registrar. El estado inicial depende de la cantidad.
- Escribir el nombre del productor: se almacena en mayúsculas, con espacios exteriores eliminados y espacios internos consecutivos reducidos a uno. Se conserva la acentuación. Si existe el nombre normalizado, se reutiliza su ID; si no, se crea automáticamente. MySQL genera ambos ID.
- El código de poción se obtiene del ID (POC-0001 hasta POC-9999). No se escribe ni modifica. Los ID pueden presentar saltos tras eliminar registros o fallar una inserción.
- Buscar por código o nombre del productor: la tabla se filtra al escribir. Borrar la búsqueda para volver a ver todos los registros.
- Seleccionar una fila, modificar sus campos y pulsar Editar. El código se conserva.
- El estado no se almacena en MySQL: se calcula en Java a partir de la cantidad y aparece solo en la tabla: de 6 a 100 unidades, Disponible; de 1 a 5, Stock bajo; y 0, Agotado. Al registrar se exige cantidad de 1 a 100; al editar se permite de 0 a 100. Para reactivar una poción agotada, ingresar la cantidad real y guardar si hay cupo R3. No hay selector de estado. El registro exitoso muestra «Poción registrada correctamente.».
- Seleccionar una fila y pulsar Eliminar. Confirmar la operación. Para limpiar la selección y el formulario, presionar Esc con la tabla enfocada.
- R3: máximo 3 registros no agotados de cada tipo. No hay límite por productor.
- I4: los dos indicadores inferiores muestran todos los registros y el valor total del inventario, aunque la tabla se filtre.
- No se permiten pociones duplicadas, considerando productor, tipo, calidad, tamaño, botella, puntos y efecto. La cantidad y el estado no distinguen productos. La validación considera todos los registros, aunque la tabla esté filtrada.

## Valorización en pesos chilenos

| Calidad | Vida | Maná |
|---|---:|---:|
| Baja | 1000 | 1500 |
| Media | 2000 | 3000 |
| Alta | 3000 | 4500 |

Recuperación inmediata: +500 por unidad de vida. Potenciación mágica: +1000 por unidad de maná. El subtotal se multiplica por 0,8 cuando la botella es reutilizable. La tabla muestra el precio por poción y, en la columna Total, el valor del stock de ese registro (precio por poción por cantidad). Ambos son enteros y se calculan en Java, sin almacenar valores redundantes en MySQL. Agotado implica total cero, aunque se mantiene visible su precio por poción.

## Organización

Una vista FXML con formulario y tabla, un controlador, clases del modelo, interfaz, DAO JDBC y conexión. Las tablas de MySQL separan el catálogo de tipos, productor, poción y los detalles de los dos tipos. Se conservan VBox, GridPane y HBox de los ejemplos del semestre.

## Pruebas manuales

1. Registrar vida media, cantidad 2, recuperación inmediata y botella reutilizable: $4.000, estado Stock bajo.
2. Registrar la misma poción con otra cantidad: debe rechazar el duplicado.
3. Seleccionar la fila y editar a cantidad 3 (estado Stock bajo automático): $6.000, mismo código.
4. Editar la cantidad a 0: estado Agotado y total $0.
5. Intentar registrar cantidad 0, editar cantidad 101, tamaño 9 o puntos 1001: debe rechazarlo.
6. Registrar maná alta, cantidad 1, potenciación mágica sin descuento: $5.500.
7. Buscar por código y por productor. Borrar el filtro y comprobar que aparecen todas las filas.
8. Cerrar y abrir el programa; comprobar persistencia. Eliminar una fila previa confirmación.
9. Registrar tres pociones de vida distintas (por tamaño o calidad, por ejemplo) e intentar una cuarta: debe rechazarse. Hacer lo mismo con maná. Los registros de un tipo no consumen capacidad del otro.
10. Editar la cantidad de una de las tres pociones de vida a 0: debe liberar un cupo y tener total $0. Registrar una nueva poción de vida y luego intentar reactivar la agotada con cantidad 1: debe rechazarse hasta liberar un cupo. Editar una poción sin cambiar su tipo ni pasar de Agotado a Stock bajo o Disponible no consume otro cupo.
11. Registrar pociones distintas con productor `Merlín Arcano`, `MERLÍN ARCANO` y `  merlín   arcano  `: todas deben asociarse al mismo ID de productor y verse como `MERLÍN ARCANO`.
12. Comprobar que I4 cambia al registrar, editar y eliminar, que un agotado sigue contando pero aporta $0, y que al buscar los indicadores mantienen sus totales generales.
13. Seleccionar una poción agotada y dejar la cantidad vacía: debe rechazarse. Con 0 continúa Agotado. Escribir una cantidad de 1 a 100 y guardar si queda cupo R3.

14. Comprobar los límites: cantidad 5 muestra Stock bajo, 6 muestra Disponible; editar de 6 a 5 y luego a 0 actualiza el estado y los indicadores.

## Repositorio GitHub

Subir el contenido de la carpeta del proyecto, incluido `Ficha_Propuesta.md`, `README.md`, el script SQL, `pom.xml` y `src`. No subir `target` ni la configuración local de IntelliJ. Invitar al docente como colaborador y enviarle la URL del repositorio. Los documentos se incluyen en Markdown.

## Evaluación

La ficha `Ficha_Propuesta.md` incorpora las precisiones y las variantes asignadas R3 e I4. El cambio de estados posterior a la aprobación requiere confirmar con el docente la excepción a C6: un registro de 1 a 5 unidades comienza en Stock bajo, no en el primer estado Disponible. El formulario y la tabla se mantienen en una pantalla, como describe la ficha aprobada. RF1 de la pauta original solicita una vista secundaria; la aprobación de la ficha no contiene una exención expresa de ese requisito.

`src/test/java/cl/duoc/alquimia/PruebaConsola.java` contiene comprobaciones independientes del modelo, códigos, duplicados y R3; no realiza pruebas de integración con MySQL.
