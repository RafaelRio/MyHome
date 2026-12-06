# PLAN: F001 — Project Foundation

**SPEC de referencia:** [SPEC.md](SPEC.md)  
**Versión de la spec revisada:** revisión 2, aprobada el 05/12/2026  
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->  
**Aprobación:** explícita, 06/12/2026.

<!-- PARA LA PERSONA
Este PLAN establece la solución técnica de la SPEC aprobada.
Su aprobación permite preparar TASKS para revisión.
-->

<!-- PARA EL AGENTE
Contrastar la SPEC, las guías mobile y los archivos reales del proyecto.
Mantener trazabilidad por RF y CA. Justificar las dependencias y distinguir
las decisiones aprobadas de las verificaciones pendientes. Si cambia un
comportamiento acordado, revisar primero la SPEC con el usuario. Conservar
los comentarios y aplicar el flujo de desarrollo manual de MyHome.
-->

## Contexto técnico verificado

<!-- Inventario actual y papel de cada componente en F001. -->

| Componente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| Proyecto | `settings.gradle.kts`, `build.gradle.kts` | Kotlin DSL, MyHome, un único módulo `:app`, Google Maven y Maven Central. |
| Wrapper y JVM | `gradle/wrapper/gradle-wrapper.properties`, `gradle/gradle-daemon-jvm.properties`, `gradle.properties` | Gradle 9.5.0, criterio Java 25 para el daemon, caché de configuración habilitada. Foojay Resolver 1.0.0 en settings. |
| Android | `app/build.gradle.kts` | `namespace` y `applicationId` `com.rafario.myhome`, minSdk 29, compileSdk y targetSdk 37, versión 1.0 y código 1. Compilación Java 11, Compose y AndroidJUnitRunner. |
| Catálogo | `gradle/libs.versions.toml` | AGP 9.3.3, plugin de Compose 2.2.10, BOM 2026.02.01, Core KTX 1.19.1, Lifecycle Runtime KTX 2.11.0, Activity Compose 1.13.0 y Material 3. |
| Actividad, tema y recursos | `app/src/main/java/com/rafario/myhome/MainActivity.kt`, `app/src/main/java/com/rafario/myhome/ui/theme/`, `app/src/main/res/values/strings.xml` | Actividad Compose con edge-to-edge, Scaffold y saludo inglés. Tema de plantilla con dinámicos por defecto desde API 31. Nombre MyHome en recursos. |
| Manifiesto y copias | `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/backup_rules.xml`, `app/src/main/res/xml/data_extraction_rules.xml` | Actividad de lanzamiento, sin permisos declarados en origen. Auto Backup habilitado con reglas de plantilla. |
| Pruebas | `app/src/test/java/com/rafario/myhome/ExampleUnitTest.kt`, `app/src/androidTest/java/com/rafario/myhome/ExampleInstrumentedTest.kt` | Prueba de suma e identificador. JUnit 4.13.2, AndroidX Test JUnit 1.3.0, Espresso 3.7.0 y Compose UI Test mediante la BOM. |
| Control de versiones | `.gitignore`, `app/.gitignore` | Exclusiones de plantilla, incluido local.properties. Git aún no identifica un repositorio en la raíz. |

**Convenciones y patrón de referencia.** Un solo módulo, organización por funcionalidades y modularización progresiva. Material 3, MVVM y UDF con StateFlow. Persistencia detrás de un contrato Kotlin.

## Solución propuesta

<!-- Describir responsabilidades, flujo de datos y decisiones de diseño. -->

MainActivity aloja la composición raíz, el tema y NavDisplay. Navigation 3 renderiza Inicio y Ajustes. Inicio muestra Compras, Alimentación y Hogar con «No disponible», sin destinos navegables para esas tres secciones. Abrir Ajustes evita duplicar la entrada. El control de volver y Atrás del sistema quitan Ajustes de la misma pila y respetan Inicio como raíz.

Un ViewModel de actividad conserva en memoria una pila observable con claves tipadas, sin serializar las claves. Ajustes emite acciones y el ViewModel las delega al repositorio tras validarlas. DataStore publica las preferencias confirmadas. La raíz y Ajustes observan el estado con el ciclo de vida de Compose. La raíz combina las preferencias y la configuración del dispositivo. Una fábrica explícita conecta el ViewModel con el repositorio de aplicación.

## Módulos y componentes afectados

<!-- Indicar responsabilidades y dirección de dependencias. -->

| Módulo | Existe / nuevo | Responsabilidad y cambios | Dependencias afectadas |
| --- | --- | --- | --- |
| `:app` | Existente | Composición Android, Inicio, Ajustes, navegación y almacenamiento de apariencia. | Incorporaciones AndroidX. |

<!-- Las rutas nuevas son propuestas. Las rutas Kotlin son relativas a
app/src/main/java/com/rafario/myhome/. -->

| Componente o ruta | Acción | Responsabilidad | Requisitos |
| --- | --- | --- | --- |
| `MainActivity.kt` y raíz Compose | Modificar | Fábrica, estado, host Navigation 3 y tema. Sustituir el saludo. | RF-01 a RF-07 |
| `feature/home/` | Crear | Inicio, secciones futuras y acceso a Ajustes mediante callbacks. | RF-02 a RF-04, RF-08, RF-09 |
| `feature/settings/` | Crear | Opciones, estados y recuperación. Contrato y almacenamiento próximos a la funcionalidad, con responsabilidades separadas. | RF-04 a RF-09 |
| `ui/theme/` | Reutilizar y modificar | Apariencia efectiva y paletas propias aprobadas en [DESIGN.md](../../design/DESIGN.md). | RF-05, RF-06, RF-09 |
| `app/src/main/res/values/strings.xml` | Ampliar | Textos, avisos y etiquetas traducibles. | RF-01, RF-08, RF-09 |
| `gradle/libs.versions.toml`, `app/build.gradle.kts` | Ampliar tras comprobar la línea base | Dependencias de navegación, estado y preferencias. | RF-03 a RF-07 |

La raíz conecta los componentes. Crear paquetes adicionales cuando agrupen código real.

## Datos y contratos

<!-- Incluir los datos, contratos y reglas que intervienen en esta entrega. -->

- **Modelos y contratos de entrada y salida.** AppearancePreferences contiene modo de tema (System, Light, Dark) y fuente de color (Own, Dynamic). Lectura mediante Flow, escrituras suspendidas por campo y resultados distinguibles de lectura y escritura.
- **Identificadores, relaciones y restricciones.** Dos claves con identificadores de texto estables para sus valores. Las claves de navegación viven en memoria.
- **Origen de los datos mostrados y transformaciones.** Los textos proceden de recursos. La apariencia combina preferencias, tema del sistema y soporte dinámico. Si Dynamic está guardado en un dispositivo incompatible, se aplica Own, se explica la limitación en Ajustes y se conserva la preferencia.
- **Persistencia, consultas y actualizaciones.** Una instancia de Preferences DataStore por archivo con ámbito de aplicación. Actualización transaccional por campo. Valores iniciales System y Own para claves ausentes o valores desconocidos. Un fallo de lectura se comunica por separado.
- **Convivencia entre datos locales y remotos.** Preferencias locales, sin cuenta ni sincronización de la aplicación. Política de copia y transferencia aplazada a la estrategia global. Las pruebas limpias parten de un entorno sin restauración.
- **Compatibilidad y migraciones de datos existentes.** La plantilla carece de preferencias de apariencia que migrar. Los cambios confirmados sobreviven al cierre y a la terminación mientras se conserven los datos de la app.

## Estado, operaciones y errores

<!-- Resolver los escenarios mobile de la SPEC y vincularlos a los CA. -->

- **Gestión del estado de interfaz y navegación.** StateFlow recogido con el ciclo de vida de Compose. Inicio como raíz, abrir añade Ajustes y volver lo retira (CA-03, CA-04).
- **Conservación y restauración del estado.** Rotación y regreso del fondo conservan la pila con el ViewModel de actividad. La pila queda fuera de rememberNavBackStack, rememberSaveable y SavedStateHandle. El proceso nuevo abre Inicio y lee DataStore, también al regresar desde la tarea previa (CA-09, CA-14).
- **Ejecución, concurrencia y cancelación de operaciones.** Inicio disponible con valores iniciales durante la lectura. Ajustes indica carga y habilita edición tras lectura válida. Una escritura cada vez en el ámbito del ViewModel. La edición espera durante el guardado y la navegación sigue disponible. El cambio se aplica al confirmar DataStore, sin confirmación adicional del usuario. Salir de Ajustes o recrear la actividad no cancela el guardado (CA-02, CA-05 a CA-09, CA-12, CA-13, CA-15).
- **Errores, reintentos y prevención de duplicados.** En fallo de lectura, valores iniciales, aviso y reintento sin bloquear Inicio. En fallo de escritura se mantiene el último valor confirmado y se ofrece reintentar el cambio fallido. Una selección nueva sustituye el reintento pendiente (CA-13).
- **Otras consideraciones mobile aplicables y su solución.** Automático sigue el sistema, claro y oscuro aplican la selección. Dinámicos desde API 31 si están disponibles. En API 29–30 se aplica paleta propia con explicación. Respetar márgenes del sistema, admitir desplazamiento y texto ampliado y exponer etiquetas y estados semánticos (CA-05 a CA-08, CA-10 a CA-12).

## Dependencias y configuración

<!-- Justificar cada incorporación y registrar el grado de verificación.
La validación de la plantilla precede a la incorporación de dependencias. -->

- **Línea base.** Conservar identificador, SDK y configuración generados. AGP 9.3 requiere Gradle 9.5.0 como mínimo y Gradle 9.5 admite Java 25. Java 11 es el nivel de compilación declarado en el módulo. Registrar JVM efectiva, SDK, Sync, compilación y arranque.
- **Navigation 3.** Evaluar primero `androidx.navigation3:navigation3-runtime` y `androidx.navigation3:navigation3-ui` 1.2.2. Es estable y posterior a 1.0.1. La rama 1.2 depende de Compose 1.10 y documenta compileSdk 36 desde 1.2.1, cubierto por SDK 37. Verificar grafos resueltos debug, Compose, Lifecycle, NavigationEvent, metadata AAR, Kotlin integrado y arranque en API 29. Mantener la BOM y el entorno de la línea base. Si hay incompatibilidad o una actualización innecesaria, registrar el motivo y evaluar 1.0.1 con los mismos controles. Si ninguna encaja, revisar el PLAN antes de cambiar la línea base. Registrar la candidata y confirmar la selección con NavDisplay.
- **Preferencias y estado.** `androidx.datastore:datastore-preferences:1.2.1`, `androidx.lifecycle:lifecycle-viewmodel` y `androidx.lifecycle:lifecycle-runtime-compose` con Lifecycle 2.11.0. Reutilizar Material 3, Activity Compose y las herramientas de pruebas declaradas.
- **Inyección.** Contratos y fábrica explícita. Hilt se mantiene en arquitectura global y se aplaza hasta que el grafo lo justifique. La vía futura con Kotlin integrado es Hilt y KSP2. La guía de AGP 9 toma Hilt 2.59.2+ y KSP 2.3.6+ como referencia. Las versiones concretas y la generación de código se comprobarán entonces.
- **Permisos y servicios.** Revisar el manifiesto combinado. F001 funciona sin permiso de Internet, permisos en tiempo de ejecución, autenticación, servicios remotos ni facturación.

Referencias técnicas:

- [Navigation 3: versiones](https://developer.android.com/jetpack/androidx/releases/navigation3)
- [Navigation 3: estado](https://developer.android.com/guide/navigation/navigation-3/save-state)
- [Compose: mapa de la BOM](https://developer.android.com/develop/ui/compose/bom/bom-mapping)
- [AGP y versiones de Gradle](https://developer.android.com/build/releases/about-agp)
- [Gradle y Java](https://docs.gradle.org/current/userguide/compatibility.html)
- [Preferences DataStore](https://developer.android.com/jetpack/androidx/releases/datastore)
- [Hilt y KSP en AGP 9](https://github.com/android/skills/blob/main/skills/build-system/agp/agp-9-upgrade/SKILL.md)
- [Auto Backup](https://developer.android.com/identity/data/autobackup)

## Estrategia de validación

<!-- Una fila por CA con método, entorno, datos y evidencia. -->

| Criterio | Método | Entorno y datos | Evidencia prevista |
| --- | --- | --- | --- |
| CA-01 · RF-01 | Instalación y arranque manual | API 29 y Android posterior compatible | MyHome llega a Inicio sin cierre en ambos. |
| CA-02 · RF-02 | Primer arranque manual | Instalación limpia, sin restauración ni cuenta, modo avión | Inicio accesible sin autenticación. |
| CA-03 · RF-03 | Test UI nuevo | Inicio | Cuatro secciones visibles, tres identificadas como no disponibles y sin navegación. |
| CA-04 · RF-04 | Test UI nuevo | Inicio y Ajustes | Apertura y vuelta por Atrás del sistema y control de la interfaz. |
| CA-05 · RF-05 | Prueba manual | Sistema claro y oscuro | Selecciones fijas se mantienen al cambiar el sistema. |
| CA-06 · RF-05 | Prueba manual | Automático | Apariencia sigue los cambios del sistema en ambos sentidos. |
| CA-07 · RF-06 | Prueba manual | API 31+ compatible y paleta distinguible | Apariencia cambia al alternar fuente. |
| CA-08 · RF-06 | Test UI nuevo y revisión visual | API 29 y caso adicional con Dynamic precargado | Opción deshabilitada, explicación, paleta propia y valor almacenado conservado en el caso adicional. |
| CA-09 · RF-07 | Secuencia manual sobre DataStore real | Preferencias distintas de las iniciales. Navegación, rotación, fondo, cierre normal y terminación sin borrar datos | Preferencias recuperadas tras cada transición. |
| CA-10 · RF-08 | Revisión y recorrido manual | Inicio, Ajustes y recursos | Español y recursos traducibles. |
| CA-11 · RF-09 | Recorrido manual | TalkBack, texto ampliado y ventana compacta | Foco y controles utilizables, estados distinguibles sin depender del color. |
| CA-12 · RF-05, RF-06 | Primer arranque manual | Instalación limpia en API 31+ compatible sin restauración | Automático y colores propios coinciden con la apariencia inicial. |
| CA-13 · RF-07 | Pruebas nuevas con repositorio de prueba | Fallos de lectura y escritura por separado y éxito tras reintento | Aviso, navegación disponible, valores iniciales tras fallo de lectura, último valor confirmado tras fallo de escritura y recuperación. |
| CA-14 · RF-03, RF-04 | Recreación instrumentada y prueba manual | Ajustes, recreación, fondo y regreso con proceso vivo, terminación y regreso desde tarea previa | Ajustes con proceso vivo e Inicio en proceso nuevo. Registrar PID o equivalente. |
| CA-15 · RF-02 | Cambio y reapertura manual | Modo avión antes del cambio y durante la reapertura | Tema guardado y recuperado sin cuenta ni conexión. |

**Comprobaciones de regresión.** Sync, compilación, instalación y arranque de plantilla antes de añadir dependencias. Repetir arranque tras las incorporaciones. Los tests generados comprueban aspectos básicos del entorno y del identificador.

**Comandos verificados para compilar y ejecutar tests.** La salida aportada por el usuario de `./gradlew --version` confirma Gradle 9.5.0. `./gradlew :app:tasks --all` confirma la disponibilidad de `./gradlew :app:assembleDebug`, `./gradlew :app:testDebugUnitTest`, `./gradlew :app:lintDebug` y `./gradlew :app:connectedDebugAndroidTest`. La compilación de la plantilla con `:app:assembleDebug` se verificó en F001-T02.4. Las tareas de pruebas y lint siguen pendientes. Para Navigation 3, comparar grafos debug con `dependencies` e identificar diferencias con `dependencyInsight`.

**Pruebas en dispositivo, emulador o simulador.** API 29 y API posterior compatible con dinámicos. Usar un entorno con TalkBack operativo. Registrar procedimientos reproducibles para persistencia, accesibilidad y ciclo de vida.

**Limitaciones del entorno.** El usuario aportó resultados satisfactorios de Sync, listado de tareas y compilación debug. Se comprobó el APK generado. La JVM efectiva del daemon, el inventario del SDK, el grafo resuelto y las comprobaciones en dispositivo quedan pendientes de registro. Todos los CA están pendientes.

<!-- Registrar ejecución y resultados durante la implementación.
Cada criterio requiere evidencia adecuada a su comportamiento. -->

## Orden de implementación

<!-- Etapas y dependencias del trabajo. TASKS detalla los pasos. -->

1. Inicializar Git localmente y revisar exclusiones y archivos candidatos.
2. Sincronizar, compilar, instalar y ejecutar la plantilla. Registrar entorno y resultados y crear el commit de referencia.
3. Evaluar Navigation 3 sobre la línea base. Antes de completar Inicio, establecer los tokens visuales de la [identidad aprobada](../../design/DESIGN.md) en el tema existente. Construir Inicio, Ajustes y Atrás y comprobar la política de destino.
4. Integrar contrato, DataStore, estado, Ajustes y selección de apariencia en el tema. Comprobar persistencia, recuperación y paletas.
5. Ejecutar la matriz de aceptación y registrar resultados con el usuario.

La identidad visual fue aprobada por el usuario tras el PLAN inicial. Se adelanta la base visual para reutilizarla desde Inicio. Es un ajuste de orden dentro de F001. Las preferencias, el comportamiento y los 15 CA de la SPEC siguen siendo los aprobados.

## Riesgos y decisiones pendientes

<!-- Cada riesgo tiene una comprobación prevista. Distinguir las decisiones
funcionales de las verificaciones técnicas pendientes. -->

- **Riesgos y medidas acordadas.** La línea base permite atribuir fallos a la plantilla o una dependencia. Comparar la resolución antes de adoptar Navigation 3. Distinguir recreación y muerte del proceso. Usar instalaciones sin restauración y simular fallos mediante el contrato.
- **Decisiones pendientes.** La SPEC tiene cerradas sus decisiones funcionales. Versión concreta de Navigation 3 condicionada a la validación. Política de copias y transferencia aplazada a la estrategia global. Paletas propias de la identidad aprobada. Contraste y adaptación a validar en Compose, también con colores dinámicos.

<!-- Tras la aprobación explícita se derivan TASKS con IDs, dependencias
y comprobaciones. El usuario realiza la implementación manual. -->
