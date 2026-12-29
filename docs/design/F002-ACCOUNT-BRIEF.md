# Brief para Stitch — Cuenta en Ajustes (F002)

**Estado:** diseño aprobado por el usuario el 24/12/2026. La aprobación funcional está registrada en la [SPEC](../features/F002-google-authentication/SPEC.md).

## Composición

Partir de la pantalla Ajustes aprobada en [DESIGN.md](DESIGN.md#ajustes-de-apariencia--f001-t062) y de las referencias claro y oscuro en `references/F001/`. Insertar **Cuenta** entre el encabezado existente de Ajustes y **Apariencia**. Mantener el control Volver, la descripción, los grupos de Apariencia y el desplazamiento de toda la pantalla. Los estados de Cuenta pertenecen a esa sección y dejan accesible el resto de Ajustes. El selector de Google es una superficie del proveedor; las composiciones muestran el estado de Ajustes al abrirlo y al regresar.

| Variante | Contenido que debe verse | Criterios |
| --- | --- | --- |
| Sin sesión | Acción explícita de inicio con Google y Apariencia disponible. Tras cancelar el selector se regresa a esta vista sin añadir un aviso de error. | CA-01, CA-02, CA-08 |
| Inicio o restauración en curso | Propuesta visual: progreso dentro de Cuenta durante la espera, con Volver y Apariencia accesibles. | CA-01, CA-07 |
| Sesión iniciada | Nombre, correo, foto y acción Cerrar sesión. El cambio de cuenta parte de un nuevo inicio tras cerrar sesión. | CA-03, CA-05, CA-06 |
| Perfil incompleto o foto no disponible | Omitir los datos ausentes. Para la foto ausente o que no carga, mostrar iniciales del nombre, inicial del correo o icono de cuenta según disponibilidad. | CA-05 |
| Sesión restaurada sin conexión | Mostrar la última identidad conocida correspondiente a la sesión persistida. Aplicar las mismas alternativas de avatar. | CA-07 |
| Inicio sin conexión | Mensaje específico y reintento. | CA-08 |
| Error de autenticación | Mensaje comprensible y reintento. | CA-08 |
| Proveedor incompatible | Aviso explicativo sin acción de reintento en el propio aviso. | CA-08 |

## Tokens y componentes de referencia

- Encabezado de sección `title-lg/onSurface`, alineado con Apariencia y su margen local de 4 dp. Propuesta de tarjeta con radio 24 dp, padding 16 dp, separación interna 12 dp, `surfaceContainerLow` y borde `outlineVariant` al 40 %. Mantener márgenes de contenido de 16 dp, separación principal de 24 dp y espacio inferior de 32 dp.
- Identidad con `title-md/onSurface` y texto secundario `body-md/onSurfaceVariant`. Usar formas e iconos redondeados del sistema. Foto, iniciales e icono ocupan el mismo espacio de avatar. Los textos visibles en español se preparan para traducción.
- Usar las tarjetas de estado y reintento de Ajustes como punto de partida. En espera, tomar como referencia el progreso existente de 20 dp y su texto contextual. Para incompatibilidad, usar un aviso informativo con texto y un icono decorativo. En la acción de entrada, validar la marca oficial de Google antes de fijar su tratamiento visual. [Directrices de marca de Google](https://developers.google.com/identity/branding-guidelines)
- Mostrar las superficies base en claro y oscuro. Aplicar los roles del tema efectivo tanto con paleta propia como dinámica. Mantener el tratamiento oficial de la marca de Google independiente del tintado de los iconos de MyHome.
- Mantener acciones de al menos 48 × 48 dp, texto multilínea, foco perceptible, encabezado semántico y avisos comprensibles sin depender del color. La foto o su alternativa son decorativas cuando la identidad ya está visible en texto. Revisar orden de lectura, insets aplicados una vez y desplazamiento hasta Apariencia a 240 dp con escala de fuente 2.

## Entrega para revisión

Diseñar primero las variantes sin sesión y con sesión en claro y oscuro. Derivar de ellas los estados de espera, identidad incompleta y ayuda contextual mediante componentes compartidos en Stitch y Figma. Usar cuentas ficticias en las referencias. Exportar las composiciones aprobadas a Figma y guardar las referencias en `docs/design/references/F002/`. Tras la revisión visual se incorporarán a DESIGN.md los tokens y componentes aprobados.

## Aprobación visual

El usuario confirmó la exportación y aprobó 20 composiciones, diez estados en claro y oscuro. La referencia y el alcance de la inspección están registrados en [DESIGN.md](DESIGN.md#cuenta-en-ajustes--f002).
