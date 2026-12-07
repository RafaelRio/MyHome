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

## Uso en futuras pantallas

Reutilizar estos tokens y los componentes existentes cuando encajen. Añadir componentes Compose compartidos cuando exista un uso real, dentro de `:app`. Adelantar en F001 la base de color propia, tipografía y formas antes de completar Inicio. Conectar persistencia y selección del usuario en el orden previsto por el PLAN. Si una nueva pantalla necesita un token o variante, documentar su justificación. Cuando cambie producto o comportamiento, seguir las aprobaciones SDMD antes de implementarlo.
