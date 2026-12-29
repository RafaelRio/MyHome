# Sistema de diseño de MyHome

**Identidad visual:** aprobada por el usuario para MyHome.  
**Fuentes:** [Inicio claro](references/F001/home-light.html) y [Inicio oscuro](references/F001/home-dark.html), exportados de Stitch. Ambos comparten la definición de tokens y la estructura de pantalla. El modo determina los roles de color aplicados.

Los HTML son referencias visuales y se conservan en documentación. La aplicación usa exclusivamente Jetpack Compose y Material 3. Implementar los recursos localmente y sin HTML, CSS, Tailwind, WebView ni descargas de fuentes o iconos en ejecución. La SPEC gobierna el comportamiento y los criterios de aceptación.

## Color

Los nombres corresponden a roles de Material 3 en camelCase en Compose. Los valores hexadecimales son la paleta propia. Consumir los roles desde `MaterialTheme.colorScheme` y mantener las parejas de contenedor y contenido. `shadow` y `scrim` son tokens de referencia, de uso localizado si la API o el componente lo necesitan.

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

La referencia no define roles fijos ni valores separados para `surfaceTint`. Usar los valores de Material 3 donde corresponda y revisar cualquier elevación tonal que cambie el color de un contenedor de referencia.

### Apariencia propia y dinámica

- Preferencias independientes. El modo automático sigue al sistema. Claro y oscuro fijan la apariencia. En una instalación limpia, usar automático y colores propios.
- Desde Android 12 (API 31), si se eligen colores dinámicos y están disponibles, resolver el esquema claro u oscuro mediante Material 3 y aplicar ese esquema a toda la jerarquía. Mantener tipografía, formas, espaciado, iconografía y semántica. Los componentes deben consumir roles del esquema activo, incluido el sello del encabezado.
- Sin soporte, usar la paleta propia efectiva, deshabilitar la opción dinámica con una explicación y conservar una eventual preferencia dinámica guardada. En API 29–30 los dinámicos no se aplican.
- Durante la integración inicial, la raíz puede usar el modo automático y colores propios. La conexión con las preferencias persistidas y el control dinámico se valida en las tareas correspondientes.

## Tipografía

Roboto en todos los roles. Usar la familia del sistema y recursos de texto traducibles según la [convención de nomenclatura](../TEXT_RESOURCES.md). Tamaño, altura de línea y tracking pasan a `sp`. Los pesos de los estilos son 400 y 500. La fuente web ofrece también 700, aunque ningún token tipográfico lo asigna. El nombre MyHome aplica además un tracking más estrecho en el encabezado web. Mantener esa excepción local si se reproduce.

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

El token `display-sm-mobile` es una variante de referencia. El título Inicio de ambos HTML usa `headline-lg`.

## Espaciado, formas y adaptación

| Familia | Tokens de referencia, en dp al trasladarlos a Compose |
| --- | --- |
| Espaciados | xs 4, sm 8, md 12, lg 16, xl 20, 2xl 24, 3xl 32 |
| Radio | sm 8, base 12, md 16, lg 20, xl 24, 2xl 28, full en cápsula |
| Área táctil | Al menos 48 × 48 dp para controles interactivos |
| Tamaños de referencia | Sello 40 dp, glifo de sello 22 dp, bloque del hero 56 dp, bloque de área 48 dp, indicador de navegación 64 × 32 dp |
| Agrupación | Margen horizontal 16 dp, separación principal 24 dp, separación entre tarjetas 12 dp |

La referencia web usa un lienzo mínimo de 884 px, un ancho máximo `max-w-3xl` y pasa de una a dos o tres columnas con `sm` y `lg`. En Compose, esos valores orientan la composición. Adaptar columnas al ancho disponible y al tamaño de texto, mantener desplazamiento vertical y permitir saltos de línea. La barra inferior debe adaptarse si sus cuatro etiquetas dejan de caber. Aplicar los insets de las barras del sistema una vez. Los paddings visuales se suman al área segura según corresponda.

Inicio adapta el encabezado a dos líneas de contenido y puede omitir iconos decorativos cuando falta espacio. La versión revisada usa tarjetas en una columna y una barra que cambia a dos filas cuando hay altura suficiente o permite desplazamiento horizontal cuando es necesario. Son adaptaciones del diseño de referencia. Para validar el ancho de la barra, contar también la separación entre elementos y probar las etiquetas completas con letra ampliada. Inicio posee su propio Scaffold. La actividad conserva edge-to-edge y el tema, y el contenedor de la barra aplica sus insets una sola vez.

## Iconografía

Material Symbols Rounded. `settings` para Ajustes, `home` para Inicio, `shopping_bag` para Compras, `restaurant` para Alimentación y `cottage` para Hogar y el hero. Inicio activo y el cottage del hero usan relleno; el resto usa contorno. El sello de encabezado es el vector propio de casa con dos ventanas y trazo horizontal incluido en ambos HTML. Conservar su trazo redondeado y colorearlo con `onPrimary` sobre `primary`. Usar vectores nativos locales tintados por roles. Cuando ya hay una etiqueta visible, el icono decorativo queda fuera de la lectura de TalkBack.

## Componentes reutilizables

| Componente de referencia | Anatomía y roles | Comportamiento nativo |
| --- | --- | --- |
| Encabezado | Sello redondeado, marca en title-lg, botón Ajustes y título Inicio en headline-lg. Fondo surface. | Marcar Inicio como encabezado semántico y dejar que marca y botón se adapten al ancho. |
| `button-with-icon` | Cápsula, alto mínimo 48, padding horizontal 16 y gap 8. surfaceContainerHigh/onSurface, icono primary, texto label-lg y borde outlineVariant al 40 %. Hover web usa surfaceContainerHighest. | Botón accesible con callback, feedback Material y foco perceptible. |
| `card-elevated` | Hero informativo. Radio 28, padding 20, gap 16, textos title-lg y body-md en onPrimary sobre primary. Icono sobre primaryContainer/onPrimaryContainer, radio 24. | Superficie estática. La referencia la denomina elevada y no define sombra visible. |
| `card-disabled` | Radio 24, padding y gap 16. surfaceContainerLow, texto e icono onSurfaceVariant y borde outlineVariant al 40 %. Icono en bloque de 48, radio 20, surfaceContainerHigh. | Título title-md, descripción body-md y estado no disponible. Exponer contenido a TalkBack y omitir acción de pulsación. |
| `chip-status-unavailable` | Cápsula, padding 12 horizontal y 4 vertical. label-md, surfaceContainerHighest/onSurfaceVariant. | Etiqueta de estado «No disponible», sin pulsación. El estado se comunica además en las entradas de navegación cuando corresponda. |
| `navigation-bar-default` | surfaceContainer, borde superior outlineVariant al 40 %. Inicio usa indicador primaryContainer/onPrimaryContainer y etiqueta primary. Entradas futuras en onSurfaceVariant. | Inicio seleccionado. Solo registrar Inicio y Ajustes como destinos de F001. Mostrar las tres entradas futuras sin acción y con estado accesible. Evitar recortes en texto ampliado y reservar inset inferior. |

Movimiento de referencia: respuesta de estado 100 ms con ease-out, entrada de superficie 250 ms con curva (0.2, 0, 0, 1) y salida 150 ms con curva (0.3, 0, 1, 1), sin retraso. Usar el feedback y las transiciones nativas donde encajen. No reproducir hover de escritorio como requisito de interacción táctil.

## Revisión frente a F001

| Alcance | Resultado de revisión estática |
| --- | --- |
| RF-01, CA-01 | La marca MyHome aparece. Compatibilidad y arranque requieren APK en dispositivo. |
| RF-02, CA-02 y CA-15 | Inicio no presenta autenticación. El funcionamiento offline y la persistencia se prueban en la app. Usar recursos locales. |
| RF-03, CA-03 | Inicio y las tres secciones futuras son visibles. Tarjetas con «No disponible» y sin acciones. La barra marca las entradas futuras como no disponibles en semántica. Las descripciones se leen como alcance futuro junto a ese estado. |
| RF-04, CA-04 y CA-14 | Ajustes tiene un punto de entrada visible. Abrir la pantalla, volver y restaurar el destino corresponden a Navigation 3 y sus pruebas. |
| RF-05 y RF-06, CA-05 a CA-08 y CA-12 | Las referencias definen dos paletas propias. Automático, selección manual, opción dinámica y fallback se implementan en la raíz y Ajustes. |
| RF-07, CA-09 y CA-13 | Los HTML no ejercitan lectura, guardado ni errores. Aplicar DataStore y el contrato del PLAN. |
| RF-08, CA-10 | El contenido de Inicio está en español. Trasladar todos los textos visibles y etiquetas al sistema de recursos Android. |
| RF-09, CA-11 | Estado visible, etiquetas y tamaño táctil de referencia. Verificar TalkBack, foco, contraste y texto ampliado en Compose. La barra y el encabezado necesitan especial atención al ancho y escalado. |

Contraste nominal calculado a partir de los colores de los dos exportes. En claro y oscuro, respectivamente: texto principal sobre superficie 12,11:1 y 15,30:1, texto del hero 6,06:1 y 6,10:1, texto de áreas sobre tarjeta 5,81:1 y 8,07:1, y texto de estado sobre cápsula 4,97:1 y 6,63:1. Son medidas de pares sólidos, sin render ni prueba de accesibilidad. Los bordes al 40 % son decorativos y no sustituyen un indicador de foco o estado. Verificar también los colores dinámicos efectivos.

## Ajustes de apariencia — F001-T06.2

**Aprobación visual:** el usuario confirmó que las siete composiciones se revisaron y aprobaron y que se exportaron al proyecto Figma de MyHome. La revisión del agente abarca los HTML locales. No se verificó el archivo de Figma ni una implementación en Compose.

Referencias: [claro](references/F001/settings-light.html) · [oscuro](references/F001/settings-dark.html) · [carga](references/F001/settings-loading.html) · [guardado](references/F001/settings-saving.html) · [fallo de lectura](references/F001/settings-read-error.html) · [fallo de escritura](references/F001/settings-write-error.html) · [dinámicos no disponibles](references/F001/settings-dynamic-unavailable.html). Las siete comparten exactamente la configuración de tokens de Inicio. Consultar el [brief](F001-SETTINGS-BRIEF.md) para el comportamiento y la trazabilidad.

### Composición y componentes compartidos

Usar una sola pantalla en Compose y parametrizar selección, disponibilidad y estado de operación. Claro y oscuro aplican el esquema vigente sobre la misma estructura. Las variantes de carga, guardado, error y compatibilidad componen los mismos grupos, filas o avisos según corresponda. Ajustes reutiliza la navegación de vuelta a Inicio y presenta su propio encabezado.

| Componente | Tokens y anatomía de referencia |
| --- | --- |
| Encabezado | Fondo surface. Botón Volver a Inicio con cápsula visible de 40 dp y área interactiva mínima de 48 × 48 dp. Fondo surfaceContainerLow, contenido onSurface y borde outlineVariant al 40 %. Glifo Material Symbols Rounded `arrow_back_ios_new` de 22 dp en `ic_arrow_back.xml`. Título Ajustes en headline-lg/onSurface y descripción en body-md/onSurfaceVariant. Margen horizontal 16 dp para el texto, 16 dp desde el bloque del botón hasta el título, 4 dp entre título y descripción y 8 dp al final del encabezado. |
| Sección Apariencia | Encabezado title-lg/onSurface, con margen horizontal local de 4 dp. Contenido con margen horizontal 16 dp, superior 16 dp e inferior 32 dp, separación principal 24 dp y separación de grupos 12 dp. |
| Tarjeta de grupo | Reutilizar para Tema de la aplicación y Fuente de color. Radio 24 dp, padding 16 dp, gap interno 12 dp, surfaceContainerLow y borde outlineVariant al 40 %. Título de grupo en title-md/onSurface. Filas separadas 8 dp. |
| Fila de opción única | Radio 16 dp, alto mínimo 48 dp, padding 12 dp y gap 12 dp. Etiqueta title-md, descripción body-md. Glifo Rounded de 22 dp en una caja de 40 dp con radio de 8 dp. Indicador nativo de Material 3 centrado en sus 24 dp de espacio. Permitir que el texto crezca y que la muestra pase a otra línea. |
| Muestra de colores propios | Tres círculos de 12 dp en cápsula, gap 4 dp, padding de 8 dp horizontal y 4 dp vertical. Puntos de la paleta propia en primary, primaryContainer y surfaceContainerHighest. Cápsula clara surfaceContainerLowest al 80 % con borde outlineVariant al 30 %, oscura surfaceContainerLow al 80 % con borde al 40 %. El guardado de referencia usa borde al 40 %. |
| Carga y guardado | Estado junto a Apariencia, con progreso de 20 dp en primary, pista surfaceContainerHighest, separación 8 dp y texto body-md/onSurfaceVariant. En carga, reutilizar la estructura de grupos con esqueletos decorativos, radio 16 dp para las filas y radio 8 dp para bloques. La referencia clara usa surfaceContainerLowest en la fila, contorno outlineVariant al 25 % y bloques en surfaceContainerHigh/Highest. |
| Aviso con reintento | Misma tarjeta para ambos fallos. Radio 24 dp, surfaceContainerLow con borde outlineVariant al 40 %. Lectura usa padding 20 dp y gap 16 dp. Escritura usa padding 16 dp y gap 12 dp. Icono error_outline de 22 dp en bloque de 48 dp con radio 16 dp, errorContainer/onErrorContainer. Título title-md/onSurface y descripción body-md/onSurfaceVariant. Botón cápsula primary/onPrimary, altura mínima 48 dp, padding horizontal 20 dp, gap 8 dp, refresh de 16 dp y label-lg. |
| Compatibilidad | Fila dinámica no disponible en surfaceContainer/onSurfaceVariant, borde outlineVariant al 30 %. Etiqueta No disponible con la cápsula de Inicio. Explicación body-sm/onSurfaceVariant con icono info de 16 dp, separación 8 dp y borde superior outlineVariant al 30 %. |

**Ajuste aprobado durante la implementación.** La cápsula de Volver se centra en un espacio de 48 dp. Su borde visible se alinea horizontal y verticalmente con el sello de 40 dp de Inicio. HomeHeader reserva una primera fila de al menos 48 dp y centra su contenido verticalmente. Ajustes comienza tras el inset superior del sistema y elimina los 24 dp adicionales del HTML. Esta decisión actualiza la referencia de Stitch para Compose.

Iconos de opción Material Symbols Rounded en vectores locales: brightness_auto, light_mode, dark_mode, palette y wallpaper. El indicador, el borde y los textos acompañan al color para comunicar el estado.

**Indicador nativo de Ajustes.** Usar `RadioButton` de Material 3 con `selected`, `enabled` y `onClick = null`. En la versión 1.4.0 el indicador se dibuja en 20 dp, con 2 dp de padding por lado y 24 dp de tamaño total. Esta adaptación del glifo de 22 dp de la referencia conserva el tamaño natural y la animación nativa del indicador. Los cuatro colores de `RadioButtonDefaults.colors` se asignan explícitamente. Usar `primary` para la selección editable y `onSurfaceVariant` para los otros tres estados.

La fila habilitada concentra la interacción y la semántica mediante `selectable` con `Role.RadioButton` y un área mínima de 48 × 48 dp. La fila deshabilitada conserva el rol, el estado de selección y la semántica de deshabilitado, sin publicar acción de pulsación. El contenedor de cada grupo aplica `selectableGroup()`.

### Roles de color por estado de fila

| Estado | Fondo y borde | Contenido |
| --- | --- | --- |
| Seleccionada editable, claro y oscuro | secondaryContainer con borde primary al 40 % | Etiqueta y descripción onSecondaryContainer, caja primaryContainer/onPrimaryContainer, radio primary. |
| No seleccionada editable, claro | **surfaceContainerLowest** (`#FFFFFF`) con borde outlineVariant al 30 % | Etiqueta onSurface. Descripción, radio y glifo en onSurfaceVariant. Caja del glifo en surfaceContainerHigh. |
| No seleccionada editable, oscuro | **surfaceContainer** (`#1C1914`) con borde outlineVariant al 30 % | Los mismos roles de contenido y caja. Conserva la separación tonal de la tarjeta oscura. |
| Seleccionada durante guardado | surfaceContainerHigh con borde outlineVariant y caja surfaceContainerHighest | Etiqueta, descripción y radio seleccionado en onSurfaceVariant. Se mantiene la última selección confirmada. |
| No seleccionada durante guardado | surfaceContainer con borde outlineVariant al 30 % | Caja surfaceContainerHigh. Etiqueta, descripción, radio y glifo en onSurfaceVariant. |

La diferencia entre fondos de filas no seleccionadas sigue el modo claro u oscuro efectivo, también al usar un esquema dinámico. Los roles del contenedor, del texto y de los iconos se leen del esquema activo. **Los tres puntos de la muestra son la excepción.** Siempre se toman de la paleta propia de MyHome correspondiente al modo efectivo: claro `#3A6945`, `#BBEFC2`, `#E9E1D7`; oscuro `#A9D0AD`, `#375A3F`, `#29251F`. La cápsula forma parte de la interfaz y usa los roles del esquema activo.

### Reglas de estado y caso de incompatibilidad

- **Normal.** Grupos independientes de selección única. Tema: Automático, Claro u Oscuro. Fuente: Colores propios o Colores dinámicos. Las filas representan las preferencias confirmadas. La selección inicia guardado sin un botón adicional.
- **Carga.** «Cargando preferencias…» con progreso contextual y esqueletos sin semántica interactiva. Volver disponible. Habilitar la edición tras una lectura válida.
- **Guardado.** «Guardando…» con las cinco opciones temporalmente deshabilitadas y las últimas selecciones confirmadas visibles. Una escritura cada vez. Volver sigue disponible y salir de Ajustes no cancela el guardado. Aplicar la nueva selección tras confirmarla.
- **Fallo de lectura.** Sustituir los grupos editables por el aviso «No se han podido cargar las preferencias» y «Reintentar lectura». La apariencia predeterminada es temporal. Volver está disponible.
- **Fallo de escritura.** Mostrar «No se ha podido guardar el cambio» y «Reintentar cambio», manteniendo visibles los grupos y la apariencia confirmada. Rehabilitar las opciones permitidas. Una selección nueva sustituye al reintento pendiente.
- **Dinámicos no disponibles.** La referencia muestra colores propios efectivos y la fila dinámica deshabilitada, con «No disponible» y la explicación de que se requiere Android 12 o posterior y un dispositivo compatible. Aplicar la misma regla en API 29–30 y cuando falte soporte.
- **Dinámicos guardados en un dispositivo incompatible.** La referencia HTML ejemplifica el resultado efectivo. En Compose, si el valor persistido es Dynamic, acompañar la selección efectiva de Colores propios con una indicación textual y semántica de que Colores dinámicos sigue guardado y no se puede aplicar en ese dispositivo. La fila dinámica permanece deshabilitada. Conservar el valor persistido y distinguirlo de los colores efectivos. Solo una elección explícita del usuario cambia la preferencia. Este requisito se cubre dentro de la misma variante.

### Adaptación y accesibilidad

Usar desplazamiento vertical para alcanzar ambos grupos, explicaciones y reintentos. Aplicar los insets de las barras del sistema una vez y añadir después los márgenes visuales. Permitir etiquetas y descripciones multilínea, estado contextual en una línea adicional, y envolver la cápsula del estado y la muestra de color cuando falte ancho. Preservar el control Volver y las acciones con áreas de al menos 48 × 48 dp.

Exponer encabezados, grupos de selección única, opciones seleccionadas y disponibilidad a TalkBack. Mantener el orden de lectura de la pantalla y anunciar cambios de estado relevantes sin que el progreso o los esqueletos se conviertan en controles. Los iconos decorativos y las muestras quedan fuera de la lectura. Vincular el motivo de incompatibilidad a la opción correspondiente. Comprobar contraste con las paletas propias y con el esquema dinámico efectivo.

Los HTML son evidencia estática de composición. Los scripts de selección y atributos ARIA sirven de referencia. El diseño nativo deriva los roles de selección y disponibilidad del estado confirmado. La revisión detecta que los scripts web actualizan la fila y el radio, pero dejan colores de texto y caja del icono fijos en sus hijos. Compose debe aplicar la tabla completa al cambiar el estado. La accesibilidad, la persistencia, la navegación y las interacciones reales quedan pendientes de validación.

## Uso en futuras pantallas

Reutilizar estos tokens y los componentes existentes cuando encajen. Añadir componentes Compose compartidos cuando exista un uso real, dentro de `:app`. Adelantar en F001 la base de color propia, tipografía y formas antes de completar Inicio. Conectar persistencia y selección del usuario en el orden previsto por el PLAN. Si una nueva pantalla necesita un token o variante, documentar su justificación. Cuando cambie producto o comportamiento, seguir las aprobaciones SDMD antes de implementarlo.

## Cuenta en Ajustes — F002

Diseño aprobado por el usuario el 24/12/2026. Se cotejaron 20 HTML de Stitch con los metadatos de los 20 nodos de F002 y los 12 contextos detallados recuperados de Figma. Los HTML completan el contraste de estilos y geometría de los ocho marcos de conexión, proveedor incompatible, perfil sin foto y perfil mínimo. Se verificaron las 20 correspondencias de estado y tema. La exportación corregida de sesión iniciada en claro coincide con el contexto detallado previamente obtenido del nodo 61:223 en jerarquía, identidad, avatar de 56 px, distintivo, acción de salida y roles cromáticos. La revisión de HTML se basa en estructura, estilos y recursos declarados. La comprobación de renderizado y accesibilidad nativos queda para Compose.

### Jerarquía y medidas

Ajustes conserva Volver, el título y el desplazamiento vertical. Desde F002 se elimina el subtítulo «Personaliza la apariencia de MyHome». Cuenta se sitúa antes de Apariencia. Los marcos miden 412 px de ancho. Las medidas siguientes describen la referencia y orientan Compose. La altura final depende de texto, insets y ancho. La implementación conserva la gestión de insets de F001.

| Elemento | Geometría y tipografía verificadas o adaptación indicada |
| --- | --- |
| Ajustes y secciones | En Figma, margen lateral 16 px, 12 px entre el bloque de Volver y el título, 12 px desde el comienzo de Main hasta Cuenta, 24 px entre secciones y 32 px de margen final cuando el contenido alcanza el final. Título Ajustes en Roboto Medium 32/40, headline-lg. Cuenta y Apariencia con inset local 4, línea 28 y Roboto Medium 22, title-lg. Separación de 12 entre encabezado de Cuenta y tarjeta. El control de Volver ocupa 48 × 48 con glifo 22. Conservar su cápsula visible de 40 dp de F001 como adaptación mientras se verifica la equivalencia del encabezado. |
| Tarjeta de Cuenta | Radio 24, borde de 1 y contenido a 17 px del borde exterior en Figma. Traducir como 16 dp de padding más el borde según el contenedor Compose. Separación interna de 16. Bloque local o de aviso de 48 × 48, radio 20 en la variante sin sesión, glifo 22. Texto principal Roboto Medium 16/24, title-md. Descripción y correo Roboto Regular 14/20, body-md. Separación entre líneas de contenido 4. |
| Perfil | Avatar circular 56, espacio al texto 16, separación nombre–correo 4. El perfil sin foto conserva un avatar de 56. El mínimo contiene icono de 24 dentro del avatar y distintivo de sesión. Distintivo en cápsula, 12 horizontal y 4 vertical, icono check_circle de 14, gap 4 y línea de texto 16. El pie de salida introduce un separador, 12 de padding superior y un botón de 48 de alto, padding horizontal 20 y gap 8, alineado al final. |
| Entrada Google | Cápsula a todo el ancho de la tarjeta y mínimo visual de 48 en el marco, marca de 20 y gap de 12. Los valores del marco sirven para comparar. En la acción real prevalecen los activos, proporciones, separación, etiqueta y contraste de Google. Mantener el logotipo multicolor original en claro, oscuro y con dinámicos. [Directrices de marca de Google](https://developers.google.com/identity/branding-guidelines) |
| Espera | Progreso de 20 junto al título, gap 8, body-md. La restauración usa esqueleto con avatar circular de 56, barras de 128 × 16 y 176 × 12 con radio 8, y cápsulas de 112 × 24 y 144 × 48 en la referencia. Permitir que estos anchos disminuyan con el contenedor. |
| Avisos | Error con bloque de 48, glifo de 22, título y descripción. Reintento alineado al final, 48 de alto, icono de 16 con 8 de separación al texto. Incompatibilidad bajo un separador, con icono de 16, gap 8 y texto en dos líneas en la referencia. |

### Roles cromáticos

Usar los roles del esquema efectivo de Material 3 tanto con colores propios como con dinámicos.

| Elemento | Roles verificados |
| --- | --- |
| Fondo, tarjeta y texto | surface, surfaceContainerLow, onSurface y onSurfaceVariant. Borde de tarjeta y fotografía outlineVariant al 40 %. |
| Sin sesión y perfil mínimo | Bloque o avatar surfaceContainerHigh con account_circle en onSurfaceVariant. El perfil mínimo conserva el distintivo y la salida. |
| Perfil sin foto | Círculo de 56 con primaryContainer/onPrimaryContainer. Iniciales title-lg (22/28, peso 500). Aplicar a la inicial del correo cuando falte el nombre. |
| Distintivo de sesión | secondaryContainer/onSecondaryContainer. Icono check_circle relleno en primary y etiqueta label-md (12/16, peso 500). |
| Salida | Cápsula surfaceContainerHigh/onSurface, glifo logout en onSurfaceVariant y borde outlineVariant al 50 %. Durante el cierre, surfaceContainer/onSurfaceVariant y borde al 30 %. |
| Progreso y esqueleto | Indicador primary, texto onSurfaceVariant y bloques surfaceContainerHigh y surfaceContainerHighest en ambos temas. Divisor outlineVariant al 30 %. |
| Error de conexión y autenticación | Bloque de 48 con radio 16 y error_outline de 22, errorContainer/onErrorContainer. Reintento primary/onPrimary, refresh de 16, padding horizontal 20 y label-lg. |
| Proveedor incompatible | Tarjeta sin acción de Cuenta. Bloque local de 48 con radio 20, divisor outlineVariant al 30 %, padding superior del aviso 12, icono info de 16 con separación 8 y texto body-sm (12/16) en onSurfaceVariant. |

### Componentes y recursos

- Reutilizar encabezado de Ajustes, sección Apariencia, recursos de Volver, tipografía Roboto, formas, iconos Rounded y patrones de progreso y aviso de F001. Evaluar la reutilización del contenedor, del patrón de esqueleto y de la acción de reintento sin acoplar Cuenta a modelos específicos de Apariencia.
- Componer una sección Cuenta con tarjeta, fila de identidad, avatar y distintivo, acción oficial Google, salida y aviso contextual. Un mismo componente de perfil admite foto, iniciales, inicial del correo o icono. Un mismo aviso admite encabezado, explicación y acción opcional.
- Recursos de texto propuestos, sujetos a comprobar reutilización con TEXT_RESOURCES.md. `settings_account_title`, `auth_account_signed_out_title`, `auth_account_local_access_description`, `auth_google_sign_in_action`, `auth_google_sign_out_action`, `auth_account_signed_in_label`, `auth_session_loading_message`, `auth_sign_in_progress_message`, `auth_sign_out_progress_message`, `auth_connection_error_title`, `auth_connection_error_description`, `auth_sign_in_error_title`, `auth_sign_in_error_description`, `auth_provider_unavailable_message` y `auth_retry_action`. Nombre, correo e iniciales provienen del perfil. El subtítulo anterior deja de mostrarse. Revisar sus consumidores antes de eliminar el recurso.
- Recursos gráficos de referencia: activo oficial Google y símbolos Rounded account_circle, check_circle, logout, error_outline, info y refresh. Conexión y autenticación comparten error_outline. Reutilizar vectores locales equivalentes cuando existan. La fotografía procede de la sesión. Las fotos y los perfiles ficticios de Figma son referencias.

### Estados y trazabilidad

Los pares de nodos se indican en orden claro y oscuro. La tabla describe diseños y comportamiento esperado. La validación funcional se realizará en Compose.

| Estado | HTML claro / oscuro | Figma claro / oscuro | Resultado y criterios |
| --- | --- | --- | --- |
| Sin sesión | [Claro](references/F002/settings-without-session-light.html) / [Oscuro](references/F002/settings-without-session-dark.html) | [61:5](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-5) / [61:114](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-114) | Explicación del uso local y acceso explícito. Cancelar devuelve a esta vista sin error. CA-01, CA-02, CA-08. |
| Sesión iniciada | [Claro](references/F002/settings-logged-in-light.html) / [Oscuro](references/F002/settings-logged-in-dark.html) | [61:223](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-223) / [61:334](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-334) | Identidad, distintivo y Cerrar sesión. Ajustes permanece abierto tras autenticar. La sesión restaurada sin red usa la misma composición con la última identidad de esa sesión. CA-02, CA-03, CA-05 a CA-07. |
| Cargando sesión | [Claro](references/F002/settings-loading-session-light.html) / [Oscuro](references/F002/settings-loading-session-dark.html) | [61:750](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-750) / [61:858](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-858) | Progreso y esqueleto sin acciones de Cuenta. Pasa al estado resuelto. CA-01, CA-07. |
| Iniciando sesión | [Claro](references/F002/settings-signing-in-light.html) / [Oscuro](references/F002/settings-signing-in-dark.html) | [61:966](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-966) / [61:1082](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1082) | Progreso y acción de entrada temporalmente indisponible. Pasa a sesión, cancelación o aviso. CA-01, CA-02, CA-08. |
| Cerrando sesión | [Claro](references/F002/settings-signing-out-light.html) / [Oscuro](references/F002/settings-signing-out-dark.html) | [61:1199](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1199) / [61:1317](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1317) | Progreso y salida temporalmente indisponible. Tras confirmar la salida, retirar la identidad anterior. CA-01, CA-03, CA-06. |
| Error de conexión | [Claro](references/F002/settings-connection-error-light.html) / [Oscuro](references/F002/settings-connection-error-dark.html) | [61:1435](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1435) / [61:1542](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1542) | Mensaje específico y reintento. CA-08. |
| Error de autenticación | [Claro](references/F002/settings-authentication-error-light.html) / [Oscuro](references/F002/settings-authentication-error-dark.html) | [61:1649](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1649) / [61:2198](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-2198) | Mensaje comprensible y reintento. CA-08. |
| Proveedor incompatible | [Claro](references/F002/settings-provider-error-light.html) / [Oscuro](references/F002/settings-provider-error-dark.html) | [61:2305](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-2305) / [61:2411](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-2411) | Estado local con explicación y sin reintento en el aviso. CA-01, CA-08. |
| Perfil sin fotografía | [Claro](references/F002/settings-no-photo-profile-light.html) / [Oscuro](references/F002/settings-no-photo-profile-dark.html) | [61:1756](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1756) / [61:1869](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1869) | Iniciales del nombre. Ante fallo de carga u otros campos ausentes, aplicar el mismo algoritmo de alternativas de la SPEC. CA-05. |
| Perfil mínimo | [Claro](references/F002/settings-minimun-profile-light.html) / [Oscuro](references/F002/settings-minimun-profile-dark.html) | [61:1982](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-1982) / [61:2090](https://www.figma.com/design/7xEBK6AZLsd41xoyHsOOxg/Untitled?node-id=61-2090) | Icono de cuenta y distintivo. Omitir los campos ausentes. CA-05. |

CA-04 se verifica con la consola de Firebase y un dispositivo API 29. CA-03 y CA-07 también requieren evidencia de persistencia y restauración.

### Diferencias de referencia

- Stitch y Figma muestran un bloque de Volver de 48. Stitch exporta arrow_back y 24 px de padding superior. Se mantiene la adaptación aprobada de F001 en Compose: cápsula visible de 40 dentro de un área táctil de 48, arrow_back_ios_new e inset superior aplicado una sola vez. Los 12 px entre Volver y el título pertenecen al marco de F002. El valor aprobado para Compose en F001 es 16 dp.
- El botón de Google en Stitch usa superficie blanca en claro y surfaceContainerHigh en oscuro. Durante el inicio usa la marca al 60 % en un botón deshabilitado. La referencia para la acción nativa es la identidad oficial de Google, con independencia de la paleta efectiva de MyHome.
- Los HTML ilustran iniciales con un perfil de ejemplo y un perfil mínimo sin nombre ni correo. CA-05 cubre también un correo sin nombre y una foto cuya carga falla. Estas variantes usan los componentes aprobados.
- La sesión restaurada sin conexión reutiliza la composición con sesión. La red afecta al acceso y a la carga de foto, y no determina por sí sola el estado de sesión. La cancelación vuelve al estado sin sesión sin presentar un aviso.

### Adaptación y accesibilidad

Mantener Volver y Apariencia disponibles durante restauración, entrada, salida y reintento. Permitir apilar progreso, avatar, perfil y acciones cuando falte ancho. Permitir saltos en nombres y correos largos, incluida una dirección sin espacios. Conservar una altura táctil mínima de 48 dp y evitar alturas fijas de tarjetas. Probar 240 dp, escala de fuente 2, claro, oscuro y dinámicos, con scroll y un único consumo de insets.

Marcar Ajustes, Cuenta y Apariencia como encabezados según su jerarquía. Mantener orden de lectura Volver, título, Cuenta y Apariencia. Evitar la doble lectura de iconos, avatar, iniciales y texto equivalente. En perfil mínimo anunciar el estado de sesión. Anunciar cambios de progreso y avisos breves con semántica contextual y evitar que el indicador decorativo o el esqueleto creen focos adicionales. Mantener foco perceptible, estados deshabilitados y una acción semántica por botón. Revisar TalkBack tras cancelar el selector, al aparecer un error y al completar la salida.
