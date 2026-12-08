# Brief para Stitch — Ajustes de apariencia (F001-T06.2)

**Estado:** siete composiciones aprobadas visualmente y exportadas a Figma según el usuario. La descripción de componentes y variantes para Compose se recoge en [DESIGN.md](DESIGN.md#ajustes-de-apariencia--f001-t062).

Fuentes: [SPEC aprobada](../features/F001-project-foundation/SPEC.md) · [PLAN aprobado](../features/F001-project-foundation/PLAN.md) · [TASKS](../features/F001-project-foundation/TASKS.md) · [Sistema de diseño](DESIGN.md) · [Recursos de texto](../TEXT_RESOURCES.md).

## Alcance

Ajustes es un destino abierto desde Inicio. El control visible para volver y Atrás del sistema regresan a Inicio (RF-04, CA-04). F001 presenta dos preferencias independientes y de selección única dentro de cada grupo. Los nombres siguientes describen el contenido, que se escribe en español y se prepara para traducción.

| Grupo | Opciones | Valor inicial y efecto |
| --- | --- | --- |
| Tema | Automático, Claro, Oscuro | Automático sigue el tema del sistema. Claro y Oscuro fijan la apariencia de la aplicación aunque cambie el sistema. |
| Fuente de color | Colores propios, Colores dinámicos | Colores propios usa la paleta aprobada. Dinámicos usa el esquema claro u oscuro que Android proporciona cuando hay soporte, respetando el modo de tema efectivo. |

Los cambios se guardan en local al elegir una opción y se aplican al confirmarse la escritura. El flujo prescinde de botones Guardar, Aplicar y de confirmación adicional. No se requiere cuenta, red ni permisos para cambiar la apariencia. F001 limita la pantalla a apariencia y recuperación de sus operaciones.

## Estados a representar

| Estado | Qué ve y puede hacer el usuario |
| --- | --- |
| Lectura inicial | Ajustes indica carga. Puede volver a Inicio. Los controles de edición esperan una lectura válida. La aplicación puede usar los valores iniciales durante la lectura, sin presentar esos valores como recuperados. |
| Lectura válida con soporte dinámico | Los dos grupos muestran sus selecciones confirmadas. El usuario puede elegir un valor permitido de cualquiera de los dos. En una instalación limpia, las selecciones iniciales son Automático y Colores propios. |
| Lectura válida sin soporte dinámico | En API 29–30 se aplica la paleta propia. La opción dinámica permanece visible y deshabilitada, con una explicación de que requiere Android 12 o posterior y disponibilidad. Las demás opciones pueden editarse. Si se recuperó una preferencia dinámica en un dispositivo incompatible, distinguir la paleta propia efectiva de la preferencia almacenada y preservar esta última. El diseño no debe aparentar que se aplicó el color dinámico. |
| Guardado en curso | Mostrar que se está guardando. Admitir una escritura cada vez y deshabilitar temporalmente la edición de ambos grupos. Conservar la última selección confirmada como efectiva hasta el éxito. Volver sigue disponible y salir de Ajustes o recrear la actividad no cancela el guardado. |
| Guardado confirmado | Actualizar la selección confirmada y la apariencia de toda la aplicación. Volver a habilitar las opciones permitidas. No se exige un mensaje adicional de éxito. |
| Fallo de lectura | Aviso no bloqueante y acción Reintentar lectura. La apariencia usa los valores iniciales mientras se recupera. No mostrar las preferencias como recuperadas ni permitir editar hasta disponer de una lectura válida. Volver sigue disponible. |
| Fallo de escritura | Mantener el último valor confirmado y la apariencia anterior. Informar del fallo, habilitar nuevamente las opciones permitidas y ofrecer reintentar el cambio fallido. Una elección nueva sustituye al reintento pendiente. El estado no debe sugerir que se guardó el cambio fallido. |

La ausencia de una clave o un valor desconocido se resuelve por campo con su valor inicial. Una lectura así resuelta es distinta de un fallo de lectura del almacenamiento. Un cambio de Tema conserva la Fuente de color y viceversa. En condiciones normales y sin red se pueden guardar y recuperar preferencias. Al rotar o regresar del fondo con el proceso vivo se conserva el destino. Un proceso nuevo parte de Inicio y carga la apariencia guardada.

## Accesibilidad y adaptación

- Título de pantalla y encabezados de grupos claros. Orden de lectura lógico desde Volver y Ajustes hasta los grupos de opciones y sus avisos. Identificar con TalkBack el nombre, la selección y la disponibilidad de cada opción.
- Comunicar selección, carga, guardado, fallo e incompatibilidad mediante texto y semántica. Usar, además, el indicador del control de selección. Evitar depender solo del color.
- El control visible para volver y las acciones de reintento se pueden localizar con lector de pantalla y tienen área táctil de al menos 48 × 48 dp. Las opciones no disponibles comunican su estado y el motivo, sin acción.
- Permitir saltos de línea, crecimiento vertical y desplazamiento. Con texto ampliado y ventana compacta deben seguir accesibles las opciones, la explicación de incompatibilidad y los reintentos. Aplicar los insets de las barras del sistema una vez.
- Usar las parejas semánticas de fondo y contenido. Verificar contraste y legibilidad en claro, oscuro y esquemas dinámicos. Los iconos decorativos que acompañan texto se excluyen de la lectura.
- Usar recursos locales traducibles. Ya existen `common_settings` y `common_back_action`. Los identificadores de los textos nuevos se concretarán al implementar, de acuerdo con TEXT_RESOURCES.md.

## Tokens aprobados para reutilizar

### Colores propios

Roles extraídos de DESIGN.md. Los hexadecimales representan los modos claro y oscuro de la paleta propia. Para la variante dinámica se mantiene esta estructura de roles y Android aporta sus valores. Evitar fijar un HEX para representar la paleta dinámica.

| Rol | Claro | Oscuro |
| --- | --- | --- |
| `primary` | `#3A6945` | `#A9D0AD` |
| `on-primary` | `#E8FFE8` | `#25472D` |
| `primary-container` | `#BBEFC2` | `#375A3F` |
| `on-primary-container` | `#2C5B39` | `#C5EDC9` |
| `secondary` | `#516453` | `#B7CCB7` |
| `on-secondary` | `#E9FFE8` | `#324535` |
| `secondary-container` | `#D3E8D3` | `#2E4030` |
| `on-secondary-container` | `#435646` | `#B0C5B0` |
| `tertiary` | `#596432` | `#F5FFC5` |
| `on-tertiary` | `#F4FFC1` | `#596432` |
| `tertiary-container` | `#EBF7B7` | `#E5F1B2` |
| `on-tertiary-container` | `#545F2D` | `#515B2A` |
| `error` | `#A83836` | `#FA746F` |
| `on-error` | `#FFF7F6` | `#490006` |
| `error-container` | `#FA746F` | `#871F21` |
| `on-error-container` | `#6E0A12` | `#FF9993` |
| `background` | `#FFF8F2` | `#100E0B` |
| `on-background` | `#36322B` | `#ECE4DA` |
| `surface` | `#FFF8F2` | `#100E0B` |
| `surface-dim` | `#E1D9CF` | `#100E0B` |
| `surface-bright` | `#FFF8F2` | `#2F2C25` |
| `surface-container-lowest` | `#FFFFFF` | `#000000` |
| `surface-container-low` | `#FAF2EB` | `#15130F` |
| `surface-container` | `#F4EDE4` | `#1C1914` |
| `surface-container-high` | `#EEE7DE` | `#221F1A` |
| `surface-container-highest` | `#E9E1D7` | `#29251F` |
| `on-surface` | `#36322B` | `#ECE4DA` |
| `surface-variant` | `#E9E1D7` | `#29251F` |
| `on-surface-variant` | `#635E56` | `#B1AAA1` |
| `outline` | `#7F7A71` | `#7A756C` |
| `outline-variant` | `#B8B1A7` | `#4C4740` |
| `inverse-surface` | `#100E0B` | `#FFF8F2` |
| `inverse-on-surface` | `#A19C97` | `#585550` |
| `inverse-primary` | `#C8FED0` | `#43674A` |
| `shadow` | `#000000` | `#000000` |
| `scrim` | `#000000` | `#000000` |

### Tipografía

Roboto. Tamaño, altura de línea y tracking en sp. La variante `display-sm-mobile` pertenece a la referencia visual. Elegir roles de la escala según jerarquía.

| Token | Tamaño | Interlínea | Tracking | Peso |
| --- | ---: | ---: | ---: | ---: |
| `display-sm` | 36 sp | 44 sp | 0 sp | 400 |
| `display-sm-mobile` | 32 sp | 40 sp | 0 sp | 400 |
| `headline-lg` | 32 sp | 40 sp | 0 sp | 500 |
| `headline-md` | 28 sp | 36 sp | 0 sp | 500 |
| `headline-sm` | 24 sp | 32 sp | 0 sp | 500 |
| `title-lg` | 22 sp | 28 sp | 0 sp | 500 |
| `title-md` | 16 sp | 24 sp | 0.15 sp | 500 |
| `title-sm` | 14 sp | 20 sp | 0.1 sp | 500 |
| `body-lg` | 16 sp | 24 sp | 0.5 sp | 400 |
| `body-md` | 14 sp | 20 sp | 0.25 sp | 400 |
| `body-sm` | 12 sp | 16 sp | 0.4 sp | 400 |
| `label-lg` | 14 sp | 20 sp | 0.1 sp | 500 |
| `label-md` | 12 sp | 16 sp | 0.5 sp | 500 |
| `label-sm` | 11 sp | 16 sp | 0.5 sp | 500 |

### Espaciado, formas y tamaños

| Familia | Tokens de referencia, en dp al trasladarlos a Compose |
| --- | --- |
| Espaciados | xs 4, sm 8, md 12, lg 16, xl 20, 2xl 24, 3xl 32 |
| Radio | sm 8, base 12, md 16, lg 20, xl 24, 2xl 28, full en cápsula |
| Área táctil | Al menos 48 × 48 dp para controles interactivos |
| Tamaños de referencia | Sello 40 dp, glifo de sello 22 dp, bloque del hero 56 dp, bloque de área 48 dp, indicador de navegación 64 × 32 dp |
| Agrupación | Margen horizontal 16 dp, separación principal 24 dp, separación entre tarjetas 12 dp |

Los tamaños específicos de Inicio se incluyen como referencia de identidad. Elegir los que correspondan a los componentes reutilizados. Iconografía Material Symbols Rounded en vectores locales, tintados por roles. Para movimiento, los tokens aprobados son 100 ms ease-out para cambios de estado, 250 ms para entrada de superficie con curva (0.2, 0, 0, 1) y 150 ms para salida con curva (0.3, 0, 1, 1), sin retraso.

## Propuesta de composición para revisar en Stitch

Reutilizar la jerarquía de encabezado, superficies, formas y acciones de Inicio. Probar un encabezado con Volver y Ajustes, dos grupos de selección única y un espacio para el estado y la recuperación. Se pueden explorar filas con radio y superficies agrupadas usando roles existentes. La elección de componente, el contenido exacto de avisos y la colocación se revisarán con el diseño. Mantener el comportamiento descrito en la matriz.

Preparar referencias claro y oscuro del estado normal y variantes de carga, guardado, error de lectura, error de escritura y dinámicos no disponibles. Mostrar en la revisión cómo se conserva la jerarquía con texto ampliado y poco ancho. La evaluación en Stitch y Figma comprueba la composición. La accesibilidad, la persistencia, la navegación y el uso de colores dinámicos se validan en Compose sobre Android.

## Trazabilidad

- F001-T06.2 define la presentación de controles y estados. F001-T06.3 a T06.6 cubren guardado, recuperación y sus pruebas. F001-T07 conecta la selección al tema y comprueba la disponibilidad dinámica.
- RF-04 a RF-09. CA-04 navegación, CA-05 y CA-06 tema, CA-07 y CA-08 dinámicos, CA-09 persistencia, CA-10 traducción, CA-11 accesibilidad, CA-12 valores iniciales y CA-13 recuperación. CA-14 cubre ciclo de vida del destino y CA-15 la reapertura sin red.
