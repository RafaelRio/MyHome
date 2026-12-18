# TASKS — F001 Project Foundation

**Estado:** Aprobado  
**Aprobación:** explícita, 06/12/2026.  
**Referencias:** [SPEC.md](SPEC.md), revisión 2 · [PLAN.md](PLAN.md), aprobado.  
**Ejecución:** F001-T01, F001-T02 y F001-T03 completadas. F001-T04 completada en el alcance de navegación. F001-T05 completada. CA-03, CA-04 y CA-14 verificados en Android 17. La validación en API 29 de la app integrada, la regresión final y los demás CA siguen pendientes.

**Estado de implementación:** F001-T06.2c cerrada. F001-T06.2d pendiente de inicio.

El usuario realiza los pasos de implementación de la aplicación. El agente implementa y ejecuta las pruebas por delegación del usuario. El mentor presenta una sola acción con ubicación,
justificación, resultado esperado y validación. Tras la confirmación del usuario,
revisa el cambio y actualiza este registro antes de avanzar.

## F001-T01 — Inicializar Git y revisar las exclusiones

- **Estado:** Completada.
- **Objetivo y alcance.** Preparar el repositorio local en la raíz y revisar los candidatos al primer commit.
- **Depende de:** Aprobación de TASKS.
- **Trazabilidad:** RF-01 · CA-01 como soporte de la línea base.
- **Pasos.**
  1. `F001-T01.1` Inicializar Git en la raíz que contiene settings.gradle.kts. **Verificada.**
  2. `F001-T01.2` Revisar archivos candidatos y los .gitignore. Corregir exclusiones de rutas locales, salidas, datos privados del IDE o credenciales si aparecen. **Verificada.**
- **Validación y evidencia esperada.** Raíz reconocida por Git y revisión de estado y exclusiones de archivos locales, generados y privados.

## F001-T02 — Validar y registrar la plantilla original

- **Estado:** Completada.
- **Objetivo y alcance.** Obtener una línea base reproducible antes de añadir dependencias de F001.
- **Depende de:** F001-T01.
- **Trazabilidad:** RF-01 · CA-01 como comprobación previa.
- **Pasos pendientes.**
  1. `F001-T02.1` Comprobar el wrapper y la JVM utilizados. **Verificada la salida de versión y el criterio del daemon.**
  2. `F001-T02.2` Ejecutar Gradle Sync en Android Studio. **Verificada según la salida aportada.**
  3. `F001-T02.3` Enumerar tareas de :app. **Verificada según la salida aportada.**
  4. `F001-T02.4` Compilar la variante debug de la plantilla. **Verificada.**
  5. `F001-T02.5` Instalar y arrancar la plantilla en un entorno compatible. **Verificada según el resultado aportado.**
  6. `F001-T02.6` Preparar y revisar el contenido del primer commit. **Verificada.**
  7. `F001-T02.7` Crear el commit local de referencia. **Verificada.**
- **Validación y evidencia esperada.** Registrar distribución, JVM efectiva, SDK, Sync, compilación, API de ejecución, saludo de plantilla y hash. Revisar el contenido preparado antes del commit.

## F001-T03 — Confirmar compatibilidad de Navigation 3

- **Estado:** Completada.
- **Objetivo y alcance.** Evaluar 1.2.2 primero y recurrir a 1.0.1 si hay un motivo de compatibilidad documentado.
- **Depende de:** F001-T02.
- **Trazabilidad:** RF-01, RF-03, RF-04 · CA-01, CA-03, CA-04, CA-14.
- **Pasos pendientes.**
  1. `F001-T03.1` Registrar el grafo debug de la línea base. **Verificada.**
  2. `F001-T03.2` Declarar navigation3-runtime y navigation3-ui con versión fija en el catálogo y conectarlos en :app. **Verificada por revisión del diff.**
  3. `F001-T03.3` Resolver el grafo y comparar Compose, Lifecycle y NavigationEvent. **Verificada con 1.0.1.**
  4. `F001-T03.4` Compilar debug y comprobar requisitos AAR y Kotlin. **Verificada.**
  5. `F001-T03.5` Arrancar en API 29 y registrar la decisión provisional. La prueba con NavDisplay corresponde a F001-T04. **Verificada según el resultado aportado.**
- **Validación y evidencia esperada.** Comparación de grafos debug, versiones declaradas y resueltas, cambios transitivos justificados, compilación y arranque. Si falla 1.2.2, documentar la causa y aplicar los mismos controles a 1.0.1. Si ninguna encaja, mantener abierta la tarea y revisar el PLAN antes de cambiar la línea base.

## F001-T04 — Implementar Inicio, Ajustes y el ciclo de vida del destino

- **Estado:** Completada. Validación integrada y arranque de NavDisplay en API 29 pendientes en F001-T08.
- **Objetivo y alcance.** Construir la navegación y la presentación de Inicio en :app. Integrar la apariencia en F001-T06 y F001-T07.
- **Depende de:** F001-T03.
- **Trazabilidad:** RF-01, RF-02, RF-03, RF-04, RF-08, RF-09 · CA-01, CA-02, CA-03, CA-04, CA-10, CA-11, CA-14.
- **Pasos pendientes.**
  1. `F001-T04.1` Incorporar Lifecycle para el estado de actividad y su recogida en Compose. **Verificada.**
  2. `F001-T04.2` Crear Inicio con recursos en español, las cuatro secciones y el acceso a Ajustes.
     - `F001-T04.2a` Definir las paletas propias de [DESIGN.md](../../design/DESIGN.md) en el tema existente y comprobar la selección inicial. **Verificada por revisión y compilación.**
     - `F001-T04.2b` Incorporar los tokens tipográficos y de forma usados por Inicio. **Verificada por revisión y compilación.**
     - `F001-T04.2c` Completar Inicio con los componentes y recursos documentados, respetando los insets del Scaffold. **Verificada y cerrada.**
  3. `F001-T04.3` Conectar NavDisplay con ambos destinos y la pila en memoria del ViewModel de actividad. **Verificada por revisión y compilación.**
  4. `F001-T04.4` Conectar Atrás del sistema y el control de volver a la misma transición. **Cerrada por revisión, compilación y prueba manual declarada.**
  5. `F001-T04.5` Añadir y ejecutar pruebas UI instrumentadas con la actividad real.
     - `F001-T04.5a` Cubrir CA-03 con una prueba de Inicio seleccionado y de los tres destinos futuros visibles, no disponibles y sin acción semántica de clic. **Verificada.**
     - `F001-T04.5b` Cubrir CA-04 con dos casos independientes: apertura de Ajustes y vuelta por el control visible, y apertura y vuelta por Atrás del sistema. **Verificadas.**
     - `F001-T04.5c` Ejecutar las pruebas instrumentadas y registrar dispositivo, API, casos y resultados. La restauración del destino se conserva en F001-T04.6. **Verificada la ejecución de los tres casos.**
     - Usar la infraestructura de `app/src/androidTest`, AndroidJUnitRunner y Compose UI Test JUnit4 ya declarados. Consultar las etiquetas desde recursos y distinguir la barra de las tarjetas por semántica.
  6. `F001-T04.6` Comprobar recreación, regreso del fondo y apertura tras terminar el proceso. **Verificada en Android 17.**
- **Validación y evidencia esperada.** Pruebas UI de CA-03 y CA-04, arranque de NavDisplay en API 29 y otra compatible, y secuencia de CA-14 con PID o equivalente. Confirmar la versión de Navigation 3 con los resultados y repetir las regresiones pertinentes en la app integrada.

## F001-T05 — Definir y persistir las preferencias de apariencia

- **Estado:** Completada. La creación con ámbito de aplicación y la conexión al ViewModel se verifican en F001-T06.1.
- **Objetivo y alcance.** Implementar modelo, contrato y Preferences DataStore con una instancia de aplicación.
- **Depende de:** F001-T04.
- **Trazabilidad:** RF-05, RF-06, RF-07 · CA-08, CA-09, CA-12, CA-13.
- **Pasos pendientes.**
  1. `F001-T05.1` Definir el modelo, valores iniciales y contrato. **Verificada por revisión, compilación y pruebas unitarias.**
  2. `F001-T05.2` Incorporar Preferences DataStore mediante el catálogo. **Verificada por revisión y resolución de Gradle.**
  3. `F001-T05.3` Implementar lectura y tratamiento de claves ausentes o valores desconocidos. **Verificada por revisión y pruebas unitarias.**
  4. `F001-T05.4` Implementar escrituras por campo y comunicar fallos. **Verificada por revisión y pruebas unitarias.**
  5. `F001-T05.5` Comprobar el contrato y almacenamiento con datos de prueba, incluida lectura después de escribir. **Verificada con DataStore real.**
- **Validación y evidencia esperada.** Revisar el contrato y reproducir los valores iniciales, la recuperación de valores escritos y la conservación del otro campo al actualizar. Validar ciclo de vida en la aplicación integrada.

## F001-T06 — Conectar UDF, Ajustes y recuperación de errores

- **Estado:** En curso.
- **Objetivo y alcance.** Conectar el repositorio al ViewModel de actividad con fábrica explícita y completar las acciones de Ajustes.
- **Depende de:** F001-T05.
- **Trazabilidad:** RF-05 a RF-09 · CA-05 a CA-13.
- **Pasos pendientes.**
  1. `F001-T06.1` Conectar repositorio y lectura observable mediante fábrica y StateFlow.
     - `F001-T06.1a` Proveer el DataStore de apariencia con ámbito de aplicación y un nombre de archivo estable. Verificar una única instancia por archivo. **Verificada por revisión y compilación.**
     - `F001-T06.1b` Crear el ViewModel de apariencia con el repositorio inyectado y exponer los estados de lectura mediante StateFlow. **Verificada por revisión y pruebas instrumentadas.**
     - `F001-T06.1c` Crear la fábrica explícita e integrar el ViewModel de apariencia con alcance de actividad usando el DataStore de aplicación. **Verificada por revisión y pruebas.**
  2. `F001-T06.2` Presentar controles y estados de Ajustes con recursos en español y semántica.
     - `F001-T06.2a` Construir la estructura de Ajustes con encabezado, Volver, sección Apariencia, desplazamiento e insets. Comprobar el contenedor en claro y oscuro. **Cerrada por revisión, pruebas instrumentadas y previews declaradas.**
     - `F001-T06.2b` Componer la tarjeta de grupo y la fila reutilizable para las opciones de Tema. Verificar roles, selección única y semántica con estado de muestra controlado. **Verificada y cerrada.**
       1. `F001-T06.2b.1` Crear la tarjeta reutilizable de grupo con un título traducible, semántica de encabezado y contenido suministrado por el llamador. Comprobar los tokens en Preview. **Verificada y cerrada.**
       2. `F001-T06.2b.2` Crear la fila reutilizable con selección, disponibilidad y callback externos. Usar `RadioButton` pasivo con los cuatro colores de [DESIGN.md](../../design/DESIGN.md) y conservar su tamaño natural. La fila habilitada usa `selectable` con `Role.RadioButton`. La deshabilitada expone rol y selección sin acción de pulsación. Al integrar las opciones, aplicar `selectableGroup()` al contenedor. Comprobar los cuatro estados, el mínimo táctil, la adaptación a texto ampliado y la semántica de la fila. **Verificada y cerrada.**
       3. `F001-T06.2b.3` Componer el grupo de Tema con ThemeMode, recursos locales y semántica de selección exclusiva. Verificar sus variantes con estado de muestra controlado. Mantener independientes de DataStore y ViewModel la tarjeta y la fila. **Verificada y cerrada.**
       4. `F001-T06.2b.4` Integrar el grupo en la sección Apariencia con estado y callbacks externos. Aplicar los 4 dp locales del encabezado y los 32 dp inferiores. Revisar los imports obsoletos de MainActivity y los espacios finales de strings.xml. Validar la sección y la regresión sin conectar aún el guardado. **Verificada y cerrada.**
     - `F001-T06.2c` Reutilizar esos componentes para Fuente de color. Añadir la muestra fija de MyHome y la fila dinámica no disponible. Verificar contraste, distinción entre preferencia guardada y paleta efectiva y ausencia de acción en la opción incompatible. **Verificada y cerrada en su alcance de presentación.**
       1. `F001-T06.2c.1` Ampliar PreferenceOptionRow con un slot opcional junto al título, que pueda pasar a otra línea. Preservar el layout y la semántica de Tema sin slot. **Verificada y cerrada.**
       2. `F001-T06.2c.2` Crear la muestra decorativa con tokens de la paleta propia del modo claro u oscuro efectivo. Aplicar los roles del esquema activo a la cápsula y verificar contraste y adaptación. **Verificada y cerrada.**
       3. `F001-T06.2c.3` Componer el grupo con ColorSource, recursos locales, selección exclusiva y disponibilidad externa. Contemplar Android 12 o posterior con soporte y la variante incompatible con aviso accesible, incluida la distinción entre Dynamic guardado y Own efectivo. Mantener el valor guardado intacto. **Verificada y cerrada en su alcance funcional.**
       4. `F001-T06.2c.4` Integrar el grupo en Apariencia con estado temporal y callbacks. Validar selección, compatibilidad, texto ampliado y desplazamiento. Mantener el guardado y la aplicación global en F001-T06.3 y F001-T07. F001-T06.2d cubre la presentación de carga, guardado y errores generales. **Verificada y cerrada.**
     - `F001-T06.2d` Componer los estados visuales de carga, guardado y fallo con progreso, esqueletos y aviso reutilizable. Comprobar presentación con estados controlados. La ejecución de guardado y reintentos corresponde a F001-T06.3 a T06.5.
     - `F001-T06.2e` Integrar la pantalla en el destino Ajustes y presentar los estados de lectura disponibles. Revisar recursos en español, texto ampliado, ventanas estrechas, insets, TalkBack y navegación. Registrar por separado las interacciones y la persistencia que dependan de tareas posteriores.
  3. `F001-T06.3` Conectar las acciones de guardado y el estado pendiente.
  4. `F001-T06.4` Incorporar aviso y reintento de lectura.
  5. `F001-T06.5` Incorporar aviso y reintento de escritura, manteniendo el último valor confirmado si falla.
  6. `F001-T06.6` Ejecutar pruebas de fallo y recuperación con un repositorio de prueba y comprobar la salida de Ajustes durante el guardado.
- **Validación y evidencia esperada.** Pruebas de ambos fallos y reintentos, navegación disponible, ausencia de falsa confirmación y evidencia de que se puede completar el guardado al volver desde Ajustes.

## F001-T07 — Aplicar tema y fuente de color en Material 3

- **Estado:** Pendiente.
- **Objetivo y alcance.** Resolver la apariencia global con preferencias confirmadas, tema del sistema y soporte dinámico.
- **Depende de:** F001-T06.
- **Trazabilidad:** RF-05, RF-06, RF-08, RF-09 · CA-05, CA-06, CA-07, CA-08, CA-10, CA-11, CA-12.
- **Pasos pendientes.**
  1. `F001-T07.1` Conectar a la raíz los tres modos usando las paletas propias de F001-T04.2a.
  2. `F001-T07.2` Aplicar la fuente dinámica cuando se elija y esté disponible.
  3. `F001-T07.3` Conectar disponibilidad a Ajustes y comprobar un valor dinámico guardado en un entorno incompatible.
  4. `F001-T07.4` Comprobar cambios del sistema, contraste y ausencia de recortes en Inicio y Ajustes.
- **Validación y evidencia esperada.** Registro visual en API 29 y API 31+ compatible. Con Dynamic precargado en entorno incompatible, comprobar paleta propia efectiva y valor almacenado conservado.

## F001-T08 — Validar la entrega integrada y revisar evidencias

- **Estado:** Pendiente.
- **Objetivo y alcance.** Ejecutar la matriz del PLAN con el APK integrado y registrar los 15 CA.
- **Depende de:** F001-T07.
- **Trazabilidad:** RF-01 a RF-09 · CA-01 a CA-15.
- **Pasos pendientes.**
  1. `F001-T08.1` Compilar debug final y revisar el manifiesto combinado.
  2. `F001-T08.2` Ejecutar pruebas unitarias aplicables.
  3. `F001-T08.3` Ejecutar lint.
  4. `F001-T08.4` Ejecutar pruebas instrumentadas aplicables.
  5. `F001-T08.5` Comprobar instalación y arranque en API 29.
  6. `F001-T08.6` Comprobar instalación y arranque en Android posterior.
  7. `F001-T08.7` Comprobar el primer inicio offline sin cuenta.
  8. `F001-T08.8` Comprobar valores iniciales sin restauración previa.
  9. `F001-T08.9` Recorrer los modos de tema con cambios del sistema.
  10. `F001-T08.10` Recorrer las fuentes de color en ambas API.
  11. `F001-T08.11` Comprobar conservación de preferencias con DataStore real.
  12. `F001-T08.12` Comprobar el destino durante recreación, fondo y muerte del proceso.
  13. `F001-T08.13` Cambiar el tema y reabrir sin red.
  14. `F001-T08.14` Revisar interfaz en español y recursos traducibles.
  15. `F001-T08.15` Recorrer Inicio y Ajustes con TalkBack y texto ampliado.
  16. `F001-T08.16` Revisar la matriz con el mentor y registrar fallos y comprobaciones pendientes.
- **Validación y evidencia esperada.** Resultados de build, lint y pruebas. Identidad de la revisión, API, condiciones, secuencia y resultado por CA. Capturas para aspectos visuales y procedimientos reproducibles para persistencia, accesibilidad y ciclo de vida.

## Cobertura de aceptación

| Criterio | RF | Tareas con evidencia prevista | Estado |
| --- | --- | --- | --- |
| CA-01 | RF-01 | F001-T08 | Pendiente |
| CA-02 | RF-02 | F001-T08 | Pendiente |
| CA-03 | RF-03 | F001-T04, F001-T08 | Verificado en prueba UI en Android 17. Regresión final pendiente. |
| CA-04 | RF-04 | F001-T04, F001-T08 | Verificado en las dos pruebas UI en Android 17. Prueba manual previa declarada por el usuario. Regresión final pendiente. |
| CA-05 | RF-05 | F001-T07, F001-T08 | Pendiente |
| CA-06 | RF-05 | F001-T07, F001-T08 | Pendiente |
| CA-07 | RF-06 | F001-T07, F001-T08 | Pendiente |
| CA-08 | RF-06 | F001-T07, F001-T08 | Pendiente |
| CA-09 | RF-07 | F001-T08 | Pendiente |
| CA-10 | RF-08 | F001-T08 | Pendiente |
| CA-11 | RF-09 | F001-T08 | Pendiente |
| CA-12 | RF-05, RF-06 | F001-T08 | Pendiente |
| CA-13 | RF-07 | F001-T06, F001-T08 | Pendiente |
| CA-14 | RF-03, RF-04 | F001-T04, F001-T08 | Verificado en Android 17 mediante recreación instrumentada, regreso desde Recientes con el mismo PID y reapertura de la tarea previa con PID nuevo. Regresión final pendiente. |
| CA-15 | RF-02 | F001-T08 | Pendiente |

## Registro de evidencias

| Tarea o CA | Paso o comprobación | Revisión y entorno | Resultado | Evidencia |
| --- | --- | --- | --- | --- |
| F001-T01.1 | Inicialización local de Git | Raíz de MyHome, repositorio recién inicializado | Verificada | El usuario compartió la salida de `git init`. El agente confirmó con `git rev-parse --show-toplevel` la ruta `/Users/rafaelrio/StudioProjects/MyHome`. |
| F001-T01.2 | Revisión de candidatos y exclusiones | Raíz de MyHome, antes del primer commit | Verificada | El listado del usuario coincide con `git ls-files --others --exclude-standard` observado. `git check-ignore` confirma `local.properties`, `.gradle/`, `app/build/` y `.idea/workspace.xml`. De `.idea/` solo figura su `.gitignore`. |
| F001-T02.1 | Versión del wrapper y criterio del daemon | macOS 27.2.1 aarch64 | Verificada según salida aportada por el usuario | `./gradlew --version` informa Gradle 9.5.0, Launcher JVM Homebrew 17.0.20.1 y criterio Java 25 para el daemon. La JVM efectiva del daemon queda pendiente de una ejecución con daemon. |
| F001-T02.2 | Gradle Sync de la plantilla | Android Studio | Verificada según salida aportada por el usuario | `:prepareKotlinBuildScriptModel UP-TO-DATE` y `BUILD SUCCESSFUL in 273ms`. Compilación del APK y arranque pendientes. |
| F001-T02.3 | Inventario de tareas Gradle | Módulo `:app`, plantilla | Verificada según salida aportada por el usuario | `./gradlew :app:tasks --all` terminó con `BUILD SUCCESSFUL in 894ms` y listó `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `connectedDebugAndroidTest`. |
| F001-T02.4 | Compilación debug de la plantilla | `:app:assembleDebug` | Verificada | El usuario aportó `BUILD SUCCESSFUL in 20s` y 36 tareas ejecutadas. El agente comprobó `app/build/outputs/apk/debug/app-debug.apk` y sus metadatos de variante e identificador. Gradle empaquetó `libandroidx.graphics.path.so` sin eliminar símbolos. |
| F001-T02.5 | Arranque de la plantilla | Android 17 (37.1), declarado por el usuario | Verificada según el resultado aportado | El usuario confirmó el arranque correcto de la plantilla y la versión de su entorno. ADB no pudo verificar la API de forma independiente desde la sesión del agente. |
| F001-T02.6 | Revisión del índice antes del commit | Raíz de MyHome | Verificada | 55 entradas preparadas. Sin archivos de configuración local ni salidas generadas entre las rutas revisadas. De `.idea/` solo figura `.idea/.gitignore`. `gradlew` conserva el modo ejecutable. |
| F001-T02.7 | Commit local de referencia | Rama `main` | Verificada | `75e8c05` · `chore: establish MyHome Android baseline`. Usuario y agente observaron un árbol limpio antes de registrar la evidencia documental. |
| F001-T03.1 | Grafos debug de la línea base | Commit `75e8c05`, Gradle 9.5.0 | Verificada | Informes en `/tmp/myhome-f001-baseline-debug-compile.txt` y `/tmp/myhome-f001-baseline-debug-runtime.txt`. Ambas configuraciones se listaron correctamente. Referencia para la comparación: Compose UI 1.10.4, BOM 2026.02.01, Lifecycle Runtime KTX 2.11.0 y NavigationEvent 1.0.0. |
| F001-T03.2 | Declaración de Navigation 3 1.2.2 | Catálogo de versiones y módulo `:app` | Verificada por revisión del diff | Los dos alias comparten la versión fija y coinciden con las dependencias de `:app`. La BOM y las demás versiones declaradas se mantienen. `git diff --check` pasó en ambos archivos. Resolución pendiente. |
| F001-T03.3 | Comparación con Navigation 3 1.2.2 | Classpaths debug de compilación y ejecución | En curso. Candidata descartada para la línea base | Ambos informes resolvieron Navigation 3 Runtime y UI 1.2.2 sin FAILED. Compose UI permanece en 1.10.4 al compilar y sube a 1.11.0-rc01 en ejecución. La ruta transitiva incluye NavigationEvent Compose 1.1.1, que solicita esa RC. Lifecycle se mantiene en 2.11.0. Se aplica la alternativa 1.0.1 prevista en el PLAN. |
| F001-T03.3 | Ajuste a la candidata alternativa | Catálogo de versiones y módulo `:app` | Cambio verificado por revisión del diff | Los dos alias apuntan a Navigation 3 1.0.1. La BOM y las demás versiones declaradas se mantienen. Queda pendiente comparar la resolución. |
| F001-T03.3 | Comparación con Navigation 3 1.0.1 | Classpaths debug de compilación y ejecución | Verificada | Ambos informes terminaron con BUILD SUCCESSFUL y sin FAILED. Navigation 3 Runtime y UI resuelven 1.0.1. Compose UI y Animation conservan 1.10.4, Compose Runtime 1.11.0 y Lifecycle Runtime 2.11.0. NavigationEvent y NavigationEvent Compose pasan de 1.0.0 a 1.0.2 en ambos grafos. Compilación y arranque pendientes. |
| F001-T03.4 | Compilación debug con Navigation 3 1.0.1 | `:app:assembleDebug` | Verificada | El usuario comunicó el resultado satisfactorio y el agente comprobó el APK debug actualizado con 1.0.1 declarada. Arranque en API 29 pendiente. |
| F001-T03.5 | Arranque debug con Navigation 3 1.0.1 | Android 10 (API 29) | Verificada según el resultado aportado | El usuario confirmó el arranque correcto. Se mantiene 1.0.1 como elección provisional hasta probar NavDisplay en F001-T04. |
| F001-T04.1 | Dependencias directas de Lifecycle | Catálogo de versiones y módulo `:app` | En curso. Declaración verificada, compilación pendiente | El agente añadió Lifecycle ViewModel y Runtime Compose 2.11.0 con autorización puntual y comprobó los alias y referencias. El wrapper no pudo abrir el archivo de bloqueo de su distribución desde el entorno del agente. |
| F001-T04.1 | Compilación con Lifecycle 2.11.0 | `:app:assembleDebug` | Verificada | El usuario comunicó el resultado satisfactorio y el agente comprobó la actualización del APK debug. |
| F001-T04.2 | Revisión previa de identidad visual y de implementación | Referencias Stitch claro/oscuro y fuentes Android | En curso | Identidad aprobada documentada en `docs/design/DESIGN.md`. `HomeScreen` ya tiene la firma acordada y el cuerpo vacío. La llamada de `MainActivity` aún no aplica el padding del Scaffold. Se adelantan color, tipografía y formas antes de completar Inicio. |
| F001-T04.2a | Paletas propias y selección de esquema | Color.kt y Theme.kt | Verificada por revisión y compilación | 72 valores coinciden con DESIGN.md y los 70 roles aplicables están conectados a ColorScheme. No se hallaron colores de plantilla en las fuentes Kotlin. Automático y propios por defecto, dinámicos condicionados a selección y API 31+. `./gradlew :app:assembleDebug` terminó con `BUILD SUCCESSFUL in 1s` (9 tareas ejecutadas, 27 al día). La comprobación visual en dispositivo y los CA de apariencia quedan pendientes. |
| F001-T04.2b | Tipografía y formas de MyHome | Type.kt, Shape.kt y Theme.kt | Verificada | Los 13 estilos Material y los siete tokens de forma coinciden con DESIGN.md. display-sm-mobile queda como variante de referencia sin uso en Inicio. MaterialTheme recibe la tipografía y las formas. `./gradlew :app:assembleDebug --rerun-tasks` terminó con BUILD SUCCESSFUL, 36 tareas ejecutadas, incluido compileDebugKotlin. |
| F001-T04.2b | Commit de la base del sistema de diseño | `e14768c` | Verificado | Incluye Gradle, tema y documentación. MainActivity y HomeScreen quedaron como trabajo local de F001-T04.2c. |
| F001-T04.2c | Compilación durante la construcción de Inicio | `:app:compileDebugKotlin` | Fallida, corrección pendiente | `HomeScreen.kt:33`: la llamada con `painter` no coincide con el parámetro `ImageVector` y el compilador señala el constructor del `Icon` de Android. Corregir el import y usar la sobrecarga Material 3 adecuada. |
| F001-T04.2c | Revisión de Inicio y compilación debug | HomeScreen, MainActivity, strings.xml y siete vectores locales | Compilación verificada, revisión abierta | `./gradlew :app:assembleDebug` terminó con `BUILD SUCCESSFUL in 1s` (7 tareas ejecutadas, 29 al día). Se resolvió el fallo anterior de Icon. Inicio está desacoplado de Navigation 3, usa recursos traducibles y tiene un único Scaffold. Las tarjetas futuras son estáticas y las entradas de barra deshabilitan la pulsación normal, pero conservan OnClick en la semántica de Compose. La estimación de ancho de la barra omite 8 dp entre elementos y el recurso accessibility_main_navigation queda sin uso. Pendientes: corregir la semántica de las entradas futuras y comprobar en dispositivo el claro/oscuro, texto ampliado y ventana estrecha, TalkBack e insets con gestos y tres botones. Ningún CA se cierra con esta compilación. |
| F001-T04.2c | Segunda revisión de la barra inferior | HomeScreen y recursos de Inicio | Correcciones verificadas por lectura y compilación | Las entradas futuras son informativas y conservan la etiqueta de estado, sin OnClick en su implementación. La decisión de filas y el ancho usan 8 dp entre destinos. El usuario declara cuatro destinos en una fila con letra normal. El agente observó BUILD SUCCESSFUL en 856 ms con assembleDebug (7 tareas ejecutadas, 29 al día). accessibility_main_navigation está definido pero no se consume. Pendientes: etiqueta semántica del grupo y validación visual y con TalkBack de escalado, temas e insets. Sin cierre de CA ni avance de subtarea. |
| F001-T04.2c | Commit de Inicio y revisión final | `28f9d8809e9cf6a9873fdb539244d97cccd74367` | Verificados por el agente | Incluye HomeScreen.kt, MainActivity.kt, strings.xml, siete vectores, documentación y .gitignore. Ningún archivo de .idea fue incluido. El grupo usa accessibility_main_navigation, contentDescription e isTraversalGroup sin fusionar descendientes. Las entradas futuras siguen siendo informativas. `./gradlew :app:assembleDebug` terminó con BUILD SUCCESSFUL en 745 ms (7 tareas ejecutadas, 29 al día). |
| F001-T04.2c | TalkBack en Inicio | Dispositivo o emulador sin detalle de entorno | Satisfactoria según el usuario | El usuario declara funcionamiento correcto de TalkBack tras añadir la semántica del grupo. No se repitió la prueba en la sesión del agente. |
| F001-T04.2c | Validación integrada pendiente | API 29 y versión posterior, según PLAN | Pendiente | Confirmar temas, texto ampliado y ventana estrecha, insets con gestos y tres botones y recorrido completo con TalkBack. Mantener los CA pendientes según la matriz de F001. |
| F001-T04.3 | Integración de NavDisplay y pila en memoria | MainActivity, MyHomeDestination y MyHomeNavigationViewModel | Verificada por revisión y compilación | ViewModelProvider de MainActivity da alcance de actividad. El StateFlow se inicializa en Home para una instancia nueva y openSettings actualiza la pila sin duplicados. HomeScreen recibe un callback y carece de dependencias de Navigation 3. assembleDebug terminó con BUILD SUCCESSFUL en 1 s (7 tareas ejecutadas, 29 al día, compileDebugKotlin al día). Pendientes en dispositivo: apertura de Ajustes, recreación, fondo y muerte del proceso. Atrás se conecta en F001-T04.4. |
| F001-T04.3 y F001-T04.4 | Revisión de navegación y compilación debug | MainActivity, MyHomeDestination, MyHomeNavigationViewModel y strings.xml | Verificadas por el agente | Claves Home y Settings, ViewModel ligado a la actividad, pila en memoria sin duplicados. NavDisplay y el botón Volver invocan goBack, que retira Settings y conserva Home. HomeScreen permanece desacoplada y Ajustes aplica safeDrawingPadding. Los textos usan common_settings y common_back_action. assembleDebug terminó con BUILD SUCCESSFUL en 839 ms (8 tareas ejecutadas, 28 al día). |
| F001-T04.3 y F001-T04.4 · CA-04 | Ida y vuelta entre pantallas | Dispositivo del usuario, API sin registrar | Satisfactoria según prueba manual declarada | Arranque en Inicio, apertura de Ajustes y vuelta a Inicio por Atrás del sistema y por el botón Volver. Pendiente el test UI previsto. |
| CA-14 | Ciclo de vida y arranque tras detención forzada | Dispositivo del usuario, API sin registrar | Evidencia parcial declarada | Ajustes se conservó tras rotar y regresar de segundo plano. Tras forzar la detención, la app abrió Inicio. Queda pendiente comprobar la reanudación desde la tarea previa tras perder el proceso y registrar PID o equivalente, además de la recreación instrumentada. |
| F001-T04.3 y F001-T04.4 | Commit de navegación | `734d114` · `feat: connect Home and Settings navigation` | Verificado por el agente | Incluye MainActivity.kt, las dos clases de navigation, strings.xml y documentación de seguimiento. |
| F001-T04.5 | Tres pruebas de HomeNavigationTest | androidTest con la actividad real | Implementadas, ejecución bloqueada | CA-03 comprueba selección, visibilidad, estado y ausencia de acción de clic. Dos pruebas de CA-04 cubren Volver y Atrás del sistema. El wrapper no pudo abrir su lock local. El intento con caché temporal falló al abrir el socket de Gradle. ADB tampoco pudo iniciar su servidor por permisos. Quedan pendientes la compilación instrumentada y los resultados en dispositivo. |
| F001-T04.5 · CA-03 y CA-04 | Ejecución instrumentada de HomeNavigationTest | Pixel_10 (AVD), Android 17, 07/12/2026 | Verificada por el agente | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.rafario.myhome.HomeNavigationTest` compiló el APK de pruebas y terminó con BUILD SUCCESSFUL en 26 s. El XML de `app/build/outputs/androidTest-results/connected/debug/` registra 3 pruebas, 0 fallos, 0 errores y 0 omitidas. |
| F001-T04.5 | Commit de pruebas UI | `12ac7d1` · `test: cover Home navigation and unavailable destinations` | Verificado por el agente | Incluye HomeNavigationTest, retirada de ExampleInstrumentedTest y documentación de seguimiento y mentoría. |
| F001-T04.6 · CA-14 | Recreación instrumentada de Ajustes y regresión de navegación | Pixel_10 (AVD), Android 17, API 37 | Verificada por el agente | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.rafario.myhome.HomeNavigationTest` terminó con BUILD SUCCESSFUL en 8 s. XML: 4 pruebas, 0 fallos, 0 errores y 0 omitidas. settingsRemainsVisibleAfterActivityRecreation verifica Ajustes después de ActivityScenario.recreate(). |
| F001-T04.6 · CA-14 | Segundo plano y reapertura desde la tarea previa | Pixel_10 (AVD), Android 17, API 37 | Verificada por el agente | Desde Ajustes, pulsar Inicio del sistema y volver desde la tarjeta MyHome de Recientes conservó Ajustes y PID 30319. Con Ajustes abierto, enviar al fondo y ejecutar `adb shell am kill com.rafario.myhome`. `pidof` dejó de devolver un PID. La tarea MyHome seguía en Recientes. Al abrir su tarjeta se observó Inicio y un nuevo PID 30573. |
| F001-T04.6 | Commit de pruebas de ciclo de vida | `5082c06` · `test: verify navigation across activity recreation` | Verificado por el agente | Incluye el caso de recreación de Ajustes en HomeNavigationTest y la documentación de seguimiento. El árbol de trabajo estaba limpio antes de registrar el commit. |
| F001-T05.1 | Modelo y contrato de preferencias | AppearancePreferences.kt, AppearancePreferencesRepository.kt y AppearancePreferencesTest.kt | Verificada por el agente | Modelo Kotlin con System y Own por defecto. Lectura mediante Flow<Result<AppearancePreferences>> y escrituras suspendidas por campo con Result<Unit>. assembleDebug y testDebugUnitTest finalizaron con BUILD SUCCESSFUL. Dos tests nuevos comprobaron los valores iniciales y las seis combinaciones. La persistencia y recuperación reales quedan pendientes. |
| F001-T05.2 | Incorporación de Preferences DataStore | Catálogo de versiones y módulo `:app` | Verificada | El agente revisó el alias y su uso con implementation. `./gradlew :app:dependencyInsight --configuration debugRuntimeClasspath --dependency androidx.datastore:datastore-preferences` confirmó el artefacto y su variante Android en 1.2.1, con BUILD SUCCESSFUL. El usuario comunicó que assembleDebug terminó correctamente. |
| F001-T05.3 | Revisión y pruebas de lectura de DataStore | DataStoreAppearancePreferencesRepository y su suite unitaria | En curso. 6 de 7 pruebas de lectura correctas | assembleDebug llegó a completarse; la ejecución combinada con testDebugUnitTest terminó con 10 pruebas y 1 fallo. Pasan valores válidos, predeterminados independientes ante ausencias y valores desconocidos, fallo de E/S y cancelación del colector. Una CancellationException explícita del flujo de origen se convierte en Result.failure con el Job recolector activo. Pendiente propagar también esa cancelación. |
| F001-T05.3 | Reejecución tras corregir la cancelación | DataStoreAppearancePreferencesRepositoryTest | Verificada por el agente | El catch propaga CancellationException y emite Result.failure para otros fallos. testDebugUnitTest filtrado a la clase terminó con BUILD SUCCESSFUL. El XML confirma 7 pruebas, 0 fallos, 0 errores y 0 omitidas. Persistencia real pendiente. |
| F001-T05.4 | Escrituras por campo, fallos y cancelaciones | DataStoreAppearancePreferencesRepository y DataStoreAppearancePreferencesWriteTest | Verificada por el agente | updateKey modifica una sola clave dentro de edit y confirma éxito al terminar. Cuatro pruebas con un DataStore de prueba verificaron ambas escrituras, conservación de las demás claves, fallo de confirmación y propagación de cancelación para ambas operaciones. assembleDebug y testDebugUnitTest finalizaron con BUILD SUCCESSFUL. Los XML registraron 14 pruebas sin fallos, errores ni omisiones. La validación en archivo real queda en F001-T05.5. |
| F001-T05.5 | Persistencia de ambas preferencias con DataStore real | JVM, archivo temporal appearance.preferences_pb | Verificada por el agente | DataStore nuevo leyó System y Own. Tras escribir Dark y Dynamic, la prueba canceló y esperó el cierre del ámbito de la primera instancia y reabrió el mismo archivo con un ámbito nuevo. Ambas preferencias se recuperaron. assembleDebug y testDebugUnitTest terminaron con BUILD SUCCESSFUL, 15 pruebas sin fallos, errores ni omisiones. Aviso de sun.misc.Unsafe en protobuf de DataStore. Validación de CA-09 y CA-12 en la app integrada pendiente. |
| F001-T05 | Commit de persistencia | `31da210` · `feat: persist appearance preferences with DataStore` | Verificado por el agente | Incluye el modelo, contrato y repositorio, declaraciones Gradle, cuatro clases de pruebas y documentación. El árbol estaba limpio antes de registrar la evidencia. |
| F001-T06.1a | Proveedor de DataStore de apariencia | AppearanceDataStore.kt y delegado de Preferences DataStore 1.2.1 | Verificada por el agente | Única declaración de nivel superior para appearance_preferences en producción. El delegado usa applicationContext y cachea una instancia por delegado y proceso. assembleDebug terminó con BUILD SUCCESSFUL en 231 ms, 36 tareas al día. La conexión a la actividad queda pendiente. |
| F001-T06.1b | Estados de lectura y cancelación del ViewModel | AppearanceViewModelTest en Pixel_10 (AVD), Android 17 | Verificada por el agente | Cinco pruebas instrumentadas con repositorio controlado cubren Loading, lectura válida, actualización de preferencias, identidad del error y cancelación al limpiar ViewModelStore sin pasar a Error. assembleDebug, testDebugUnitTest y connectedDebugAndroidTest terminaron con BUILD SUCCESSFUL: 15 unitarias y 9 instrumentadas sin fallos, errores ni omisiones. La conexión de producción y la validación de CA siguen pendientes. |
| F001-T06.1c | Fábrica explícita y alcance de actividad | MainActivity, AppearanceViewModelFactory y Pixel_10 (AVD), Android 17 | Verificada por el agente | MainActivity obtiene DataStore con applicationContext y crea el ViewModel con ViewModelProvider y propietario de actividad. Una prueba unitaria verifica rechazo de clases no admitidas. La suite de estado usa la fábrica real con repositorio controlado. AppearanceActivityScopeTest confirma que la actividad ya tiene el ViewModel y que conserva la misma instancia al recrearse. assembleDebug, assembleDebugAndroidTest, testDebugUnitTest y connectedDebugAndroidTest correctas: 16 unitarias y 10 instrumentadas sin fallos, errores ni omisiones. La interfaz y las validaciones de apariencia integradas quedan pendientes. |
| F001-T06.1 | Commit de ensamblaje de apariencia | `49ef261` · `feat: wire appearance preferences into MainActivity` | Verificado por el agente | HEAD al iniciar la revisión de diseño. |
| F001-T06.2 | Aprobación visual y exportación | Siete variantes de Ajustes en Stitch y proyecto MyHome en Figma | Aportada por el usuario | El usuario confirmó revisión visual, aprobación y exportación de las siete variantes. |
| F001-T06.2 | Revisión estática de los HTML | `docs/design/references/F001/settings-*.html` | Verificada por el agente | Los siete archivos existen y comparten exactamente la configuración de tokens de Inicio. Se cotejaron estructura, roles claros y oscuros, carga, guardado, avisos y opción incompatible con el brief, SPEC y PLAN. DESIGN.md aclara la muestra de marca, el fallback sin sobrescribir preferencias y la aplicación de roles desde el estado nativo. Accesibilidad, persistencia e interacciones de Ajustes en Compose pendientes. |
| F001-T06.2 | Commit de diseño de Ajustes | `725c622` · `docs: approve MyHome settings design` | Verificado por el agente | Incluye los siete HTML, el brief, DESIGN.md y documentación de seguimiento. El árbol de trabajo estaba limpio antes de registrar la evidencia. |
| F001-T06.2a | Estructura de Ajustes y alineación con Inicio | SettingsScreen, MainActivity, HomeHeader y recursos | Revisada por el agente | Pantalla conectada anticipadamente al destino con el mismo goBack del sistema. Desplazamiento vertical, safeDrawingPadding aplicado una vez, encabezados semánticos y textos de recursos. Se documentaron la flecha Rounded arrow_back_ios_new, cápsula de 40 dp con área táctil de 48 dp, alineación, retirada del padding superior adicional y separación de 16 dp. |
| F001-T06.2a | Compilación y regresión de navegación y semántica | Pixel_10 (AVD), Android 17 | Verificada por el agente | assembleDebug, testDebugUnitTest y connectedDebugAndroidTest pasaron en una ejecución. XML: 16 unitarias y 10 instrumentadas, sin fallos, errores ni omisiones. HomeNavigationTest comprueba Inicio y destinos futuros, Ajustes y Apariencia como encabezados, descripción, botón de vuelta accesible con acción y área táctil de 48 × 48 dp, retorno por ambos caminos y recreación. CA-04 cubierto en esta revisión. |
| F001-T06.2a | Previews de la estructura | Tema claro, oscuro y ventana estrecha con fontScale 2f | Aportada por el usuario | El usuario confirmó que las tres vistas se muestran correctamente. Pendientes: TalkBack, texto ampliado e insets en dispositivo con gestos y tres botones, comparación visual de cabeceras en dispositivo, arranque en API 29 y regresión final. CA-10 y CA-11 siguen pendientes para la pantalla completa. Reaplicar al completar la sección el margen local de 4 dp de Apariencia y el espacio inferior de 32 dp de DESIGN.md. |
| F001-T06.2a | Commit de estructura de Ajustes | `d016a38` · `feat: add MyHome settings screen structure` | Verificado por el agente | Incluye SettingsScreen, integración en MainActivity, ajuste de HomeHeader, textos y vector local, HomeNavigationTest y documentación. Árbol limpio al iniciar la revisión. |
| F001-T06.2b.1 | Revisión de PreferenceGroupCard y de su integración provisional | Compose, Pixel_10 (AVD), Android 17 | Tarjeta verificada. Subtarea abierta por textos provisionales en producción. | El agente confirmó Modifier aplicado a la raíz, encabezado semántico, contenido de slot, roles y dimensiones de la tarjeta y 32 dp inferiores en Apariencia. Prueba instrumentada a fontScale 2f con 240 dp de ancho confirma ancho, encabezado y contenido visibles. assembleDebug, testDebugUnitTest y connectedDebugAndroidTest pasaron: 16 unitarias y 11 instrumentadas, sin fallos ni omisiones. Previews claro y oscuro declaradas correctas por el usuario. Retirar del destino activo los tres textos hardcodeados o limitarlos a Preview. El margen local de 4 dp de Apariencia sigue pendiente en F001-T06.2b.4. |
| F001-T06.2b.1 | Retirada de contenido provisional de Ajustes | SettingsScreen.kt | Verificada por el agente | SettingsAppearanceSection ya no muestra la tarjeta de ejemplo ni textos de opciones incrustados. Se conservan el componente reutilizable y su prueba instrumentada previamente verificada. assembleDebug recompiló Kotlin y terminó con BUILD SUCCESSFUL en 941 ms. |
| F001-T06.2b.2 | Revisión de PreferenceOptionRow y previews | Compose, DESIGN.md y referencias claro, oscuro y guardado | Revisión estática observada. Previews satisfactorias declaradas por el usuario. | El agente confirmó Modifier en la raíz, selección externa, los cuatro estados cromáticos, tokens Seal y Small, tipografías, descripción opcional, radio pasivo y semántica de deshabilitado sin acción. El color recibido para la fila editable no seleccionada permite que el llamador aplique el modo efectivo. La integración de ese color y la selección exclusiva del grupo quedan pendientes. |
| F001-T06.2b.2 | Compilación y pruebas | Gradle 9.5.0 y ADB | Bloqueadas en el entorno del agente. | Añadidas tres pruebas instrumentadas para semántica de los cuatro estados, toques únicos y selección externa, tamaño mínimo y texto ampliado con descripción opcional. El wrapper falló al abrir su archivo de bloqueo. Una copia temporal del caché superó ese punto y Gradle se detuvo al crear el socket de coordinación. ADB tampoco pudo iniciar su servidor. El usuario ejecutó después las tres tareas desde su terminal y el agente contrastó los informes XML. |
| F001-T06.2b.2 | Compilación y pruebas desde el terminal del usuario | Pixel 10 (AVD), Android 17 | Verificada y cerrada | El usuario comunicó BUILD SUCCESSFUL en 18 s, con 73 tareas (16 ejecutadas y 57 actualizadas) y una advertencia no bloqueante de sun.misc.Unsafe procedente de Preferences DataStore 1.2.1. El agente confirmó en XML 16 pruebas unitarias y 14 instrumentadas, incluidas las tres de PreferenceOptionRow, con cero fallos, errores u omisiones. CA-11 y la validación del grupo integrado siguen pendientes. |
| F001-T06.2b.1–2 | Commit de componentes reutilizables | `f516969` · `feat: add reusable MyHome preference controls` | Verificado por el agente | Incluye ambos componentes completos, sus pruebas instrumentadas, settings_theme_title, el diseño y los documentos de seguimiento. |
| F001-T06.2b.3 | Revisión de ThemePreferenceGroup | Código, recursos de texto, vectores y DESIGN.md | Revisión estática observada. Previews interactivas declaradas por el usuario. | Confirmados orden, mapeo de ThemeMode, selección y callbacks externos, semántica de grupo, separación de 8 dp y fondos según modo efectivo. El usuario observó un fondo grisáceo residual en Automático en Preview. La fila deseleccionada vuelve por código al mismo rol que las demás filas editables. La indicación de foco o puntero es una hipótesis pendiente de contraste en dispositivo. |
| F001-T06.2b.3 | Compilación y pruebas | Gradle 9.5.0 | Bloqueadas en el entorno del agente. | Añadidas tres pruebas instrumentadas para selección exclusiva y callbacks, grupo deshabilitado y comparación del fondo de Automático tras seleccionar Claro mediante toque en ambos modos. El wrapper falló al abrir su archivo de bloqueo. El usuario ejecutó después las tres tareas desde su terminal. |
| F001-T06.2b.3 | Compilación y pruebas desde el terminal del usuario | Pixel 10 (AVD), Android 17 | Verificada y cerrada | El usuario comunicó BUILD SUCCESSFUL en 18 s, 73 tareas (17 ejecutadas y 56 actualizadas) y la advertencia conocida de DataStore. El agente confirmó en XML 16 pruebas unitarias y 17 instrumentadas, con cero fallos, errores u omisiones. Pasaron las tres pruebas de ThemePreferenceGroup, incluida la comparación del fondo en reposo de Automático tras seleccionar Claro en ambos temas. La causa del efecto observado en Preview sigue sin confirmar. Quedan pendientes la integración y su validación visual y con TalkBack. |
| F001-T06.2b.4 | Integración y regresión de Inicio y Ajustes | Pixel 10 (AVD), Android 17 | Verificada por el agente | assembleDebug, testDebugUnitTest y connectedDebugAndroidTest terminaron con BUILD SUCCESSFUL en 20 s. XML: 16 unitarias y 18 instrumentadas, sin fallos, errores ni omisiones. La nueva prueba comprueba selección exclusiva, recreación, preferencias almacenadas intactas, regreso a Inicio y selección temporal reiniciada al volver a abrir Ajustes. Pasaron también los casos de retorno visible y Atrás del sistema. Por código, la selección temporal no controla MyHomeTheme. Se confirmaron los márgenes de 4, 16 y 32 dp, insets del sistema y desplazamiento del contenedor. |
| F001-T06.2b.4 | Validación visual y comprobaciones pendientes | Emulador del usuario | Validación visual declarada por el usuario | Grupo visible y selección funcional. El gris residual de Automático de la Preview no se reproduce en el emulador del usuario. Pendientes las pruebas manuales de TalkBack, texto ampliado y ventana estrecha en Ajustes integrado, incluidos anuncios y orden de foco y recorrido con navegación por gestos y tres botones. CA-10 y CA-11 siguen abiertos. |
| F001-T06.2b.4 | Limpieza final | MainActivity.kt y strings.xml | Verificada por revisión estática | El usuario retiró los imports obsoletos y las líneas en blanco finales. La revisión confirmó que los cambios adicionales de formato de MainActivity no alteran su comportamiento y que strings.xml es válido, sin claves duplicadas ni espacios finales. El wrapper bloqueó el intento de recompilar por permisos sobre su lock local. Se conserva la evidencia de compilación y pruebas de la integración anterior a la limpieza. |
| F001-T06.2b | Commit del grupo de Tema integrado | `5c879dc` · `feat: integrate theme options into MyHome settings.` | Verificado por el agente | Incluye los 15 archivos revisados de integración, recursos, pruebas y seguimiento. El árbol de trabajo estaba limpio antes de registrar el commit. |
| F001-T06.2c.1 | Revisión del slot y regresión de Tema | PreferenceOptionRow y pruebas Compose | Revisión estática y compilación observadas. Previews declaradas por el usuario. | Confirmados FlowRow con 8 dp horizontales y 4 dp verticales, título y descripción accesibles y conservación del camino sin accesorio de Tema. El usuario comprobó las previews a 360 dp y a 240 dp con fontScale 2f. assembleDebug y testDebugUnitTest completados. Las dos pruebas nuevas de disposición y acción única compilaron. connectedDebugAndroidTest se detuvo por falta de dispositivo y ADB no pudo abrir su socket por permisos. El usuario ejecutó después la suite instrumentada desde su terminal. CA-10 y CA-11 siguen abiertos. |
| F001-T06.2c.1 | Validación instrumentada y regresión de Tema | Pixel 10 (AVD), Android 17 | Verificada y cerrada | El usuario comunicó BUILD SUCCESSFUL. El agente confirmó en el XML 20 pruebas, con cero fallos, errores u omisiones. Pasaron los dos casos nuevos de disposición y acción del accesorio, los tres casos de ThemePreferenceGroupTest y los cinco de HomeNavigationTest. |
| F001-T06.2c.2 | Muestra de colores propios | Pixel 10 (AVD), Android 17 | Verificada y cerrada | El usuario confirmó previews en claro, oscuro, colores dinámicos y 240 dp con fontScale 2f. La revisión confirmó tokens, roles y composición decorativa. Las dos pruebas nuevas comprobaron por píxel los tres colores propios y el fondo de la cápsula bajo esquemas de prueba distintos en ambos modos. La primera ejecución detectó una tolerancia de medida demasiado estricta para el redondeo de píxeles. Con la prueba ajustada, assembleDebug, testDebugUnitTest y connectedDebugAndroidTest pasaron en 26 s. XML: 16 unitarias y 22 instrumentadas, sin fallos, errores ni omisiones. CA-10 y CA-11 siguen abiertos. |
| F001-T06.2c.3 | Grupo de Fuente de color y recursos | Pixel 10 (AVD), Android 17 | Verificada y cerrada en su alcance funcional | assembleDebug, testDebugUnitTest y connectedDebugAndroidTest pasaron en 27 s. XML: 16 unitarias y 24 instrumentadas sin fallos, errores ni omisiones. Los dos casos nuevos ejercitan los cuatro escenarios mediante disponibilidad inyectada, selección externa, acción explícita y semántica de la fila incompatible. Los tres vectores constan en R.txt de debug y se cargaron en Compose en el emulador. El usuario comunicó NoSuchFieldError de ic_palette en Preview. La causa en Preview queda sin confirmar y la revisión visual se hará en el emulador durante la integración. CA-07, CA-08, CA-10 y CA-11 siguen pendientes. |
| F001-T06.2c.4 | Integración y regresión de Apariencia | Pixel 10 (AVD), Android 17 | Verificada y cerrada | assembleDebug, testDebugUnitTest y connectedDebugAndroidTest pasaron en 25 s. XML: 16 unitarias y 24 instrumentadas sin fallos, errores ni omisiones. La prueba del destino real comprobó los valores iniciales temporales, una selección por grupo, independencia, recreación, DataStore intacto y reinicio de la selección al salir y volver. El usuario confirmó la validación visual en el emulador. CA-07 queda pendiente de aplicar la fuente global. CA-08 tiene evidencia del componente con disponibilidad inyectada y queda pendiente la ejecución del destino real en API 29–30. CA-09 y CA-12 quedan pendientes de persistencia y arranque integrado. CA-10 y CA-11 siguen abiertos para la revisión de textos y las comprobaciones manuales de texto ampliado y TalkBack. |

Registrar resultados observados y declarados por el usuario como tales.
Identificar comprobaciones pendientes, fallidas o bloqueadas. Cerrar cada
tarea tras revisar el cambio y su evidencia. F001 se cierra al verificar los
15 CA.
