# Alquimia Arcana

**Integrantes:** Camilo Fernández y Max Pfeiffer  
**Asignatura:** Programación Orientada a Objetos (DSY1102)

## Caso de negocio

Alquimia Arcana elabora pociones de vida y maná. Actualmente registra su inventario de forma manual, lo que dificulta el control de existencias y su valorización. Requiere una aplicación de escritorio para registrar, buscar, editar y eliminar pociones en MySQL, con formulario y tabla en una misma pantalla.

- **C1. Elemento principal y tipos:** Poción (clase abstracta), con cantidad entera (0 a 100, según estado), tamaño (10 a 500 ml), calidad (baja, media o alta) y botella reutilizable (sí/no). Vida: puntos de vida restaurados (1 a 1.000, enteros) y recuperación inmediata (sí/no). Maná: puntos de maná restaurados (1 a 1.000, enteros) y potenciación mágica (sí/no).
- **C2. Valor calculado:** Cada tipo calcula el valor total del registro de inventario en pesos chilenos enteros, según su precio base, cantidad, recargo y descuento.
- **C3. Comportamiento común:** Interfaz `ConBotellaReutilizable`, implementada por las pociones de vida y maná. En ambos tipos, `tieneBotellaReutilizable()` devuelve `boolean` (`true` si es reutilizable, `false` si no); `activarBotellaReutilizable()` y `desactivarBotellaReutilizable()` cambian esa condición y devuelven `void`. Se representa mediante un CheckBox y se refleja en el total de la tabla. La clase abstracta `Pocion` reúne los datos y comportamientos propios de las pociones; la interfaz define un contrato independiente para la reutilización de botellas que podría ser implementado por otros elementos sin pertenecer a esa jerarquía. No se requieren clases adicionales.
- **C4. Entidad relacionada:** Productor, con ID único generado por MySQL mediante `AUTO_INCREMENT`, desde 1 y con incremento de uno en uno, y nombre único de 1 a 80 caracteres después de normalizarlo. El nombre se almacena en mayúsculas, sin espacios iniciales ni finales y con un solo espacio entre palabras. No se distingue entre mayúsculas y minúsculas; se conservan las tildes. Si el nombre normalizado existe, se reutiliza su ID; si no, se registra automáticamente. Un productor puede tener varios registros de pociones.
- **C5. Identificador:** ID automático generado por MySQL desde 1, con incremento de uno en uno. El código visible se forma con `POC-` y cuatro dígitos (`POC-0001`, `POC-0002`). Es único, inmodificable y no se ingresa manualmente. El formato se valida en el modelo mediante una expresión regular al generar o reconstruir el código; se rechaza un ID que no permita representarlo con cuatro dígitos o que produzca el código `POC-0000`. Los registros eliminados no se renumeran.
- **C6. Estado:** Disponible (6 a 100 unidades), Stock bajo (1 a 5 unidades) y Agotado (0 unidades, valor $0). El estado se calcula automáticamente según la cantidad y se muestra solo en la tabla. Al registrar se exige una cantidad de 1 a 100 y se asigna el estado correspondiente. Al editar se permite de 0 a 100; al reponer existencias, el usuario ingresa la cantidad real y se verifica R3. No existe selector de estado ni avance obligatorio R1. El mensaje «Poción registrada correctamente.» confirma el registro y no constituye un estado.
- **C7. Validaciones:** Campos obligatorios, rangos, opciones cerradas, coherencia cantidad-estado y código válido y único. Se rechaza una poción con el mismo productor, tipo, calidad, tamaño, botella, puntos restaurados y efecto, sin considerar cantidad ni estado. Al editar se excluye el propio registro. Se informan errores mediante excepciones y mensajes breves en español. La búsqueda en tiempo real se realiza por código o productor.
- **C8. Datos:** Exclusivamente ficticios, sin servicios externos.

**Variantes sorteadas: R3 e I4.**

- **R3:** Máximo 3 registros no agotados por cada tipo de poción (vida y maná por separado). Se valida al registrar y editar, incluyendo cambios de tipo o salida de Agotado; se excluye el propio registro al editar. Se rechaza el exceso con un mensaje explicativo. No aplica el límite por productor R2 ni el avance obligatorio R1.
- **I4:** La vista principal muestra permanentemente la cantidad total de registros y la suma de sus valores calculados en pesos chilenos. Se actualizan después de registrar, editar o eliminar y al cargar la aplicación. Los indicadores consideran todo el inventario, aunque se filtre la tabla. Los registros agotados se cuentan y aportan $0 al valor total.

## Reglas de negocio

| Calidad | Poción de vida | Poción de maná |
|---|---:|---:|
| Baja | $1.000 | $1.500 |
| Media | $2.000 | $3.000 |
| Alta | $3.000 | $4.500 |

**Recargos por unidad:** recuperación inmediata +$500 al precio base de vida; potenciación mágica +$1.000 al de maná. Sin el efecto, el recargo es $0. **Botella reutilizable:** descuento del 20 % sobre el total.

**Fórmula:** (precio base + recargo) × cantidad × 0,8 si reutiliza botella; si no, × 1. Se redondea al peso entero más cercano. Tamaño y puntos restaurados no modifican el valor.

**Ejemplo:** 2 pociones de vida de calidad media, con recuperación inmediata y botella reutilizable: ($2.000 + $500) × 2 × 0,8 = $4.000.

**Precisión pendiente de confirmación docente (C6):** la pauta exige que todo registro comience en el primer estado. Con la clasificación automática por existencias, un registro nuevo de 1 a 5 unidades comienza en Stock bajo. Esta modificación requiere confirmar con el docente que acepta esa excepción.
