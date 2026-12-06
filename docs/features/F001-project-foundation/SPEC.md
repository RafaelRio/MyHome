# SPEC: F001 — Project Foundation

**Estado:** Aprobada <!-- Borrador | En revisión | Aprobada -->

**Revisión:** 2 — cierre de requisitos; conformidad con alcance y comportamientos recibida. Aprobación explícita del cliente recibida el 05/12/2026.

<!-- PARA LA PERSONA
Copia esta plantilla como SPEC.md en una carpeta de la funcionalidad.
Pide al agente que la complete contigo usando MOBILE_GUIDELINES.md.
SPEC.md define qué debe cumplirse; PLAN.md desarrolla cómo implementarlo;
TASKS.md organiza los pasos de ejecución.
-->

<!-- PARA EL AGENTE
- Lee las instrucciones del proyecto y MOBILE_GUIDELINES.md. Inspecciona el
  repositorio para comprobar el comportamiento actual. Si falta la guía, pide su ubicación.
- Completa esta spec con la persona: investiga lo comprobable y consulta las
  decisiones pendientes. Haz pocas preguntas por vez y actualiza las respuestas.
- No inventes requisitos ni exclusiones. Distingue propuestas de decisiones
  confirmadas y marca como PENDIENTE lo que aún no esté resuelto.
- Aplica las consideraciones mobile relevantes sin ampliar el alcance automáticamente.
- No incluyas diseño de clases, tablas, componentes, archivos o algoritmos:
  esos detalles pertenecen a PLAN.md. Sí registra restricciones explícitas del pedido.
- Mantén el documento breve y proporcional a la funcionalidad. Conserva los comentarios.
- Un documento completo no está aprobado automáticamente. Solicita aprobación
  antes de marcarlo como Aprobada. No implementes durante esta etapa.
-->

## Qué construimos y para quién

<!-- Qué necesidad resolvemos, quién tiene esa necesidad y qué podrá hacer.
Describe el objetivo en lenguaje de producto. -->

La primera versión ejecutable de MyHome, aplicación Android de gestión doméstica para uso personal y portfolio. Permitirá abrir la aplicación sin cuenta, recorrer su navegación inicial y configurar su apariencia. No será todavía una versión funcional de compras o gestión del hogar.

## Situación actual

<!-- Comportamiento actual relevante, limitación que queremos resolver y
comportamientos existentes que deben conservarse. No describas la arquitectura. -->

Existen documentos de descubrimiento y arquitectura global; en el material entregado no hay proyecto Gradle ni código ejecutable. La arquitectura global está aprobada como punto de partida, sujeta a los PLAN de cada feature. No se han ejecutado pruebas. Si ya existe un repositorio de aplicación ajeno a esta entrega, deberá inspeccionarse antes de planificar.

## Dentro del alcance

<!-- Requisitos concretos, con identificadores estables para vincularlos a
criterios, decisiones del plan y tareas. -->

Los requisitos y comportamientos siguientes han sido confirmados en las entrevistas y en el cierre de requisitos. El cliente ha aprobado formalmente esta revisión.

- **RF-01:** La aplicación se identifica como MyHome y soporta Android 10 (API 29) y versiones superiores dentro de la compatibilidad Android prevista. RG-01, RG-37.
- **RF-02:** El primer acceso permite usar la aplicación en local sin cuenta Google ni Internet. RG-03, RG-39.
- **RF-03:** Mostrar Inicio, Compras, Alimentación y Hogar; identificar las tres secciones futuras como no disponibles, sin datos ni acciones ficticias. RG-41.
- **RF-04:** Permitir acceder a Ajustes desde Inicio y volver a Inicio. RG-41.
- **RF-05:** Permitir seleccionar tema claro, oscuro y automático según el sistema. RG-38.
- **RF-06:** Permitir elegir colores propios o dinámicos donde estén disponibles; si no hay soporte, deshabilitar la opción dinámica, explicar el motivo y aplicar colores propios. RG-38.
- **RF-07:** Conservar las preferencias de apariencia tras navegación, recreación y cierre normal o terminación del proceso.
- **RF-08:** Presentar la interfaz en español y prepararla para futuras traducciones. RG-40.
- **RF-09:** Mantener navegación y ajustes utilizables con diferentes tamaños de pantalla y texto, lector de pantalla y sin depender exclusivamente del color.

## Fuera de alcance

<!-- Exclusiones acordadas, no deducidas por el agente. Si no hay exclusiones
adicionales, indícalo tras revisarlo con la persona. -->

Exclusiones confirmadas: autenticación Google (F002), asociación o migración de datos de invitado, Room para datos de negocio y sincronización Firebase (F003), compras, precios, inventarios, OCR, recetas, nutrición, temporizadores, tareas, widgets y estadísticas. No hay funciones ficticias que aparenten operar. La identidad visual final (logo, tipografía y paleta) puede evolucionar; no es necesaria una marca definitiva para esta base durante F001.

## Flujo de usuario

<!-- Cómo se inicia, qué hace el usuario y qué resultado obtiene.
Incluye pantallas afectadas, navegación y alternativas relevantes. -->

1. Abrir MyHome por primera vez y acceder al inicio sin iniciar sesión.
2. Desde el inicio, acceder a Ajustes. La navegación muestra Inicio, Compras, Alimentación y Hogar; las tres últimas se identifican como no disponibles hasta su implementación.
3. Elegir modo de tema y tipo de colores; aplicar el cambio y regresar al inicio.
4. Reabrir MyHome y comprobar que conserva los ajustes.

## Datos y reglas de negocio

<!-- Información que necesita el usuario, campos obligatorios, validaciones,
límites y reglas como duplicados u orden de presentación. Describe significado
y comportamiento, sin diseñar tablas, DTO, DAO ni almacenamiento. -->

- Tema: claro, oscuro o automático; en automático responde a cambios del tema del sistema. Valor inicial: automático.
- Colores: propios o dinámicos. Los dinámicos dependen del soporte del dispositivo. Valor inicial: colores propios. Sin soporte de dinámicos, opción deshabilitada con explicación y colores propios efectivos. Si se restaura una preferencia dinámica no disponible, conservar la preferencia y aplicar colores propios.
- los cambios se aplican sin confirmación adicional y se conservan localmente; no se sincronizan en F001.
- inicio sin datos simulados ni controles que anuncien acciones no implementadas.
- No se solicita ninguna cuenta ni permisos no necesarios para esta funcionalidad.

## Comportamiento mobile y casos alternativos

<!-- Adapta la tabla usando MOBILE_GUIDELINES.md. Añade escenarios relevantes.
Marca No aplica con su motivo cuando corresponda. No presupongas soporte offline
ni conservación de todo el estado. Expresa resultados, no mecanismos técnicos. -->

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | mostrar inicio o ajustes utilizables cuando se recuperen preferencias, sin interacción duplicada ni bloqueo indefinido. |
| Sin datos | Inicio sin datos de negocio; Compras, Alimentación y Hogar identificadas como no disponibles. |
| Entrada inválida | No hay formularios de texto; solo opciones de tema y colores permitidas. |
| Error o espera excesiva | si no se pueden leer o guardar preferencias, mostrar aviso no bloqueante y permitir reintentar; si falla lectura, usar valores iniciales acordados sin afirmar que se recuperaron datos. |
| Sin conexión o conexión interrumpida | se accede y se cambian ajustes visuales sin red. |
| Cancelar o volver atrás | desde ajustes se vuelve a inicio sin perder preferencias ya aplicadas; las secciones futuras no ofrecen acciones de negocio. |
| Pasar a segundo plano y regresar | conservar ajustes y destino visible mientras el proceso siga vivo. |
| Recrear la pantalla | mantener ajustes y destino actual ante rotación o cambio de configuración. |
| Reabrir después de terminarse el proceso | recuperar preferencias y mostrar inicio. |
| Cambio de tema del sistema | En automático, actualizar la apariencia; en claro/oscuro respetar la selección manual. |
| Colores dinámicos no disponibles | Deshabilitar la opción dinámica, explicar la falta de soporte y usar colores propios. |
| Adaptación y accesibilidad | controles utilizables con texto ampliado y TalkBack, sin recortes que impidan navegar o cambiar ajustes. |
| Privacidad y permisos | sin permisos peligrosos innecesarios, datos sensibles o cuenta obligatoria. |

**Puntos de la guía no aplicables y motivo:** red remota, conflictos y duplicados de negocio, trabajo en segundo plano, cámara, alarmas, formularios de negocio y notificaciones: fuera del alcance de F001. No se excluyen del producto. Rendimiento: interfaz receptiva, sin umbrales cuantitativos acordados.

## Restricciones del pedido

<!-- Condiciones ya impuestas: compatibilidad, límites de alcance, requisitos
 de accesibilidad o rendimiento medibles, o una tecnología expresamente exigida.
 Ejemplo: Usar Room puede ser una restricción; el diseño de entidades va en PLAN.md.
 No conviertas una preferencia del agente en una restricción. -->

- Android nativo, Kotlin, Jetpack Compose, minSdk 29.
- Nombre MyHome; español inicial con preparación para traducciones.
- Diseño minimalista, moderno, personalizado; temas claro, oscuro y sistema; opción de colores propios/dinámicos.
- Coste recurrente de infraestructura 0 €; no activar facturación.
- Metodología: desarrollo manual guiado. El agente redacta documentación, guía paso a paso y revisa; no modifica código ni configuración sin autorización explícita y limitada. Ver `AGENTS.md` y `docs/MENTOR_WORKFLOW.md`.
- Arquitectura global aprobada como punto de partida, revisable en PLAN. Versiones, dependencias, módulos, applicationId y mecanismos de persistencia concretos se decidirán en PLAN; no están fijados aquí.

## Criterios de aceptación

<!-- Resultados observables que permitan decidir si se cumple cada requisito.
Incluye los casos alternativos acordados. No uses Funciona correctamente.
Repite el formato según sea necesario. -->

Criterios aprobados; ninguno validado.

- **CA-01 · RF-01:** Dado un dispositivo API 29 y otro Android posterior compatible, cuando se instala y abre MyHome, entonces se identifica con ese nombre y muestra el inicio sin cierre inesperado.
- **CA-02 · RF-02:** Dada una instalación nueva sin conexión ni cuenta, cuando se abre, entonces se accede al inicio sin solicitar autenticación ni bloquear el acceso.
- **CA-03 · RF-03:** Dado el inicio, cuando se selecciona un destino habilitado, entonces se muestra el destino correspondiente; los no implementados no aparecen como funcionales. Se muestran Inicio, Compras, Alimentación y Hogar, identificando las tres últimas como no disponibles.
- **CA-04 · RF-04:** Dado el inicio, cuando se abre Ajustes y se pulsa Atrás, entonces se vuelve al inicio.
- **CA-05 · RF-05:** Dado cualquier tema del sistema, cuando se selecciona claro u oscuro, entonces la apariencia respeta el modo seleccionado aunque cambie el sistema.
- **CA-06 · RF-05:** Dado el modo automático, cuando el sistema cambia entre claro y oscuro, entonces MyHome refleja el cambio.
- **CA-07 · RF-06:** Dado un dispositivo con soporte de colores dinámicos, cuando se alterna entre propios y dinámicos, entonces la apariencia refleja la fuente elegida.
- **CA-08 · RF-06:** Dado un dispositivo sin soporte de colores dinámicos, cuando se accede a Ajustes, entonces la opción dinámica está deshabilitada, se explica la incompatibilidad y se aplican colores propios.
- **CA-09 · RF-07:** Dadas preferencias guardadas distintas a las iniciales, cuando se navega, gira la pantalla, pasa a segundo plano o se termina y reabre el proceso sin borrar datos, entonces se mantienen las preferencias elegidas.
- **CA-10 · RF-08:** Dada la instalación inicial, cuando se recorre inicio y ajustes, entonces los textos de la aplicación se muestran en español; la preparación de traducciones se verificará además en revisión técnica, no solo visual.
- **CA-11 · RF-09:** Dados texto ampliado y lector de pantalla, cuando se navega y se cambian preferencias, entonces los controles siguen accesibles y sus estados son identificables sin depender del color.
- **CA-12 · RF-05, RF-06:** Dada una instalación nueva, cuando se abre por primera vez, entonces se aplica el tema automático y los colores propios.
- **CA-13 · RF-07:** Dado un fallo de lectura o guardado de preferencias, cuando se abre la app o se cambia un ajuste, entonces se ofrece información del fallo y una recuperación sin bloqueo ni falsa confirmación de persistencia.
- **CA-14 · RF-03, RF-04:** Dada la pantalla de Ajustes, cuando se recrea la pantalla o se vuelve de segundo plano con el proceso vivo, entonces se conserva el destino; tras terminar el proceso se abre Inicio.
- **CA-15 · RF-02:** Dada la app sin red, cuando se cambia el tema y se vuelve a abrir, entonces el cambio local sigue disponible sin pedir cuenta.

## Cómo se comprueba el comportamiento

<!-- Una fila por criterio: escenario y resultado que debemos comprobar.
La selección de tests, herramientas, comandos y evidencias se desarrolla en PLAN.md.
No marques los criterios como superados durante la especificación. -->

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Instalar y abrir en API 29 y una versión posterior compatible. | MyHome abre Inicio en ambos. |
| CA-02 | Instalar sin cuenta y activar modo avión; abrir. | Inicio accesible. |
| CA-03 | Recorrer destinos acordados. | Inicio, Compras, Alimentación y Hogar visibles; tres secciones no disponibles identificadas; sin acciones falsas. |
| CA-04 | Inicio > Ajustes > Atrás. | Regreso a Inicio. |
| CA-05 | Seleccionar claro/oscuro y variar el tema del sistema. | Se mantiene la selección manual. |
| CA-06 | Activar automático y cambiar tema del sistema. | Se adapta la apariencia. |
| CA-07 | En dispositivo compatible, alternar fuentes de color. | Paleta correspondiente visible. |
| CA-08 | Abrir Ajustes en API 29 sin soporte de colores dinámicos. | Opción dinámica deshabilitada, explicación y colores propios. |
| CA-09 | Guardar preferencias; navegar, rotar, suspender, terminar proceso y reabrir. | Preferencias recuperadas sin borrar datos. |
| CA-10 | Recorrer todos los textos y revisar preparación para traducción. | Español y preparación verificada. |
| CA-11 | Ampliar texto y activar lector de pantalla; recorrer controles. | Navegación y selección accesibles. |
| CA-12 | Abrir una instalación limpia. | Tema automático y colores propios. |
| CA-13 | Simular fallo al recuperar o guardar preferencias. | Aviso, recuperación y sin falsa confirmación. |
| CA-14 | Recrear Ajustes, volver del segundo plano, terminar proceso y reabrir. | Destino preservado con proceso vivo; Inicio tras terminación. |
| CA-15 | Cambiar tema offline y reabrir offline. | Preferencia conservada. |

## Decisiones pendientes

<!-- Al resolverlas, actualiza las secciones afectadas. Escribe Ninguna cuando
no queden pendientes funcionales ni restricciones por decidir. -->

Ninguna decisión funcional pendiente de las cuatro planteadas en el cierre de requisitos.

Registro de resolución:
- D-F001-01: tema automático y colores propios por defecto.
- D-F001-02: Inicio, Compras, Alimentación y Hogar visibles; secciones futuras identificadas como no disponibles; Ajustes desde Inicio.
- D-F001-03: deshabilitar colores dinámicos sin soporte, explicar y usar colores propios.
- D-F001-04: cliente conforme con alcance, exclusiones y comportamientos del borrador.

La aprobación formal de esta revisión se recibió el 05/12/2026. Los detalles técnicos de PLAN (identificador de paquete, versiones, paleta provisional, implementación de navegación y persistencia) no son decisiones funcionales pendientes de SPEC.

<!-- ANTES DE SOLICITAR APROBACIÓN
Comprueba que el alcance está acordado, los flujos son coherentes, los puntos
mobile relevantes están cubiertos y cada requisito tiene criterios comprobables.
Resuelve las dudas y los marcadores pendientes. Mantén el diseño técnico en PLAN.md.
-->
