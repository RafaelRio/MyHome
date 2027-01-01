# TASKS — F002 Autenticación con Google

**Estado:** Aprobado.  
**Aprobación:** explícita, 29/12/2026.  
**Referencias:** [SPEC aprobada](SPEC.md) · [PLAN aprobado](PLAN.md) · [Diseño de Cuenta](../../design/DESIGN.md#cuenta-en-ajustes--f002).  
**Ejecución:** F002-T01 cerrada el 30/12/2026. Configuración verificada en `4d9428e` y cierre documental en `8e70e2e`. F002-T02.1 en curso. Los criterios de aceptación integrados siguen pendientes.

El usuario implementa producción y realiza los commits. El mentor mantiene la documentación, revisa los cambios e implementa y ejecuta las pruebas automatizadas. Tras aprobar este documento, guiar un único paso por turno con objetivo, ubicación, instrucciones, justificación, resultado esperado y validación. Revisar la evidencia antes de continuar. Las rutas nuevas son orientativas y se indican relativas a `app/src/main/java/com/rafario/myhome/` salvo indicación distinta.

## F002-T01 — Línea base y configuración de Firebase

**Objetivo y alcance.** Preparar una integración reproducible de Auth en Spark y comprobar compatibilidad antes de incorporar lógica de producto. **Depende de** la aprobación de TASKS y la integración Hilt de F001. **Trazabilidad** RF-01, RF-07 · CA-01, CA-04.

| ID | Paso y archivos implicados | Validación y evidencia esperada |
| --- | --- | --- |
| F002-T01.1 | Registrar HEAD, Gradle, JVM, SDK, catálogo y línea base de `:app`. | Estado de Git, Sync, compilación y arranque local. Separar las limitaciones preexistentes. |
| F002-T01.2 | Registrar variante y firma con `signingReport`. Configurar el proyecto Spark, app Android, consentimiento y proveedor Google en consola. | Spark sin facturación, aplicación y firma coherentes. Registrar verificación sin exponer claves ni cuentas de prueba. |
| F002-T01.3 | Incorporar plugin Google Services y BOM/Auth en `libs.versions.toml`, Gradle raíz y módulo. Antes de incorporar `google-services.json`, acordar y documentar dónde se almacena, si se versiona y cómo se obtiene y coloca por entorno y variante. | Política registrada y configuración reproducible desde un checkout limpio. Sync, recurso OAuth web generado, manifiesto combinado, variante correcta y arranque local incluso sin red. |
| F002-T01.4 | Resolver Credentials, puente Play services y Google ID. Evaluar `kotlinx-coroutines-play-services` si se usa `Task.await()`. | `dependencyInsight` de compile/runtime, metadata AAR/Kotlin, compatibilidad del grafo Coroutines y constancia de las versiones base conservadas. |
| F002-T01.5 | Comprobar `kspDebugKotlin`, debug, Lint y arranque desde API 29, con y sin servicios compatibles. | Salidas Gradle y evidencia de dispositivo. El arranque local funciona en ambos entornos. La autenticación real se valida en T07. |

### Evidencia de F002-T01.1 — Cerrada

- Commit documental `bd367b8`, verificado el 29/12/2026. Contiene SPEC, PLAN y TASKS aprobados, el diseño y los 20 HTML íntegros.
- Árbol de trabajo limpio al comenzar la revisión. Git no mostró diff local de `HomeScreen.kt` ni cambios en ese archivo en el commit documental. Se conservó su estado en disco.
- Wrapper Gradle 9.5.0, JVM de lanzamiento Homebrew 17.0.20.1 y criterio Java 25 para el daemon. El Kotlin 2.3.20 de `gradlew --version` corresponde a Gradle. El catálogo conserva AGP 9.3.3, plugin Compose 2.2.10, Hilt 2.59.2, KSP2 2.3.6 y Navigation 3 1.0.1. `:app` declara minSdk 29 y compileSdk/targetSdk 37.
- `./gradlew :app:assembleDebug` terminó correctamente con 41 tareas, una ejecutada y 40 al día. La tarea de modelo de scripts solicitada en `:app` no existe como tarea CLI del módulo. La sincronización se verificó posteriormente desde el IDE según el resultado aportado por el usuario.
- ADB no detectó dispositivos activos. El arranque del Pixel 10 por CLI terminó con código 134 y un error de Qt relativo a NEON. El usuario confirmó posteriormente el arranque desde Android Studio en el Pixel 10 y la navegación entre Inicio y Ajustes. Se conservan las limitaciones preexistentes de F001.

### Evidencia de F002-T01.2 — Cerrada

- El usuario confirma que creó el proyecto MyHome en Firebase con plan Spark y sin cuenta de facturación vinculada. Google Analytics está habilitado en el proyecto de Firebase. Su integración en Android queda fuera de F002.
- Se comprobó en `app/build.gradle.kts` el `applicationId` `com.rafario.myhome`, sin sufijo declarado para debug. El usuario confirma el registro de la app Android. El JSON local contiene ese paquete. `signingReport` confirmó una firma debug con SHA-1 y SHA-256 disponibles. El usuario confirma que registró la SHA-1 de debug y que aparece en la configuración de la aplicación Android. El usuario confirma el proveedor Google habilitado, correo de asistencia configurado y audiencia External / In production. El alcance acordado se limita a identidad básica de Google (`openid`, `email`, `profile`). Los permisos de consola no se inspeccionaron directamente. La comprobación de OAuth real queda para T05.4.

### Evidencia de F002-T01.3 — Cerrada

- El catálogo declara Google Services 4.6.0 y Firebase Auth mediante la BoM. El usuario comunicó que BoM 35.3.0 con Auth 25.0.0 fallaba al compilar por metadata Kotlin 2.4.0. El cambio a 34.19.0 conserva la configuración Kotlin, AGP, Hilt, KSP2 y Navigation 3.
- Gradle resolvió Firebase Auth 24.2.0 con Firebase Common 22.2.1, Credentials y puente Play services 1.2.0-rc01 transitivos, Play services Tasks 18.4.0 y Coroutines Play Services 1.9.0. Firebase Analytics está ausente en debugCompileClasspath y debugRuntimeClasspath. Revisar la sustitución de Credentials transitivo por la candidata estable 1.6.0 en T01.4.
- `processDebugGoogleServices` y `assembleDebug` pasaron con la nueva BoM. El manifiesto combinado de debug conserva `com.rafario.myhome`, minSdk 29, targetSdk 37 y contiene FirebaseInitProvider. El usuario confirmó Gradle Sync, arranque sin conexión en Pixel 10 y navegación entre Inicio y Ajustes con la configuración final.
- El JSON del árbol de trabajo contiene un cliente OAuth Android (tipo 1) para `com.rafario.myhome` y un cliente web (tipo 3). `./gradlew :app:processDebugGoogleServices` pasó y el recurso generado `default_web_client_id` coincide con el cliente web del JSON. El usuario aprobó mantener `app/google-services.json` fuera de Git y que cada entorno suministre su archivo. Se usa MyHome en Spark. El [README](../../../README.md#compilar-desde-un-checkout-nuevo) recoge el procedimiento. El usuario retiró la copia del índice con `git restore --staged`. El agente confirmó que el JSON local sigue presente y que Git aplica la exclusión sin rastrear el archivo.

### Evidencia de F002-T01.4 — Cerrada

- El usuario comunicó un fallo de metadata Kotlin 2.4.0 con Google ID 1.2.1 y compilación correcta tras sustituirlo por 1.2.0. Se conservó la configuración base.
- Ambos classpaths debug resuelven Credentials y su puente Play Services 1.6.0, Google ID 1.2.0, Auth 24.2.0 y Coroutines Play Services 1.9.0. El grafo selecciona Credentials 1.6.0 frente a la petición beta de Google ID y la RC de Auth. Play Services Tasks resuelve 18.2.0 en compilación y 18.4.0 en ejecución. En runtime, el puente incorpora Play Services Identity Credentials 16.0.0-alpha08 como transitiva. Firebase Analytics sigue ausente.
- `checkDebugAarMetadata` y `assembleDebug` finalizaron correctamente con las tareas al día. Declarar Coroutines Play Services directamente cuando se importe `Task.await()`. La versión actualmente alineada es 1.9.0. La cancelación de la espera no libera por sí sola la exclusión descrita en T04.2.

### Evidencia de F002-T01.5 — Cerrada

- `kspDebugKotlin` quedó al día y `lintDebug` terminó correctamente con 0 errores y 26 advertencias. El usuario confirmó el arranque y la navegación entre Inicio y Ajustes en Pixel 4 con Android 10 (API 29). El usuario confirmó también el arranque y la navegación entre Inicio y Ajustes en un AVD AOSP ARM64 con Android 11 (`emulator-5556`). Según su comprobación por ADB, `getprop ro.build.version.sdk` devolvió 30 y `pm path com.google.android.gms` no devolvió ninguna ruta. Esta evidencia acredita el arranque local sin Google Play Services en API 30. El acceso OAuth real queda pendiente de T05.4 y T07.

**Punto de commit propuesto.** `build: configure Google authentication dependencies`. Recomendado tras el cierre de T01. Git confirma que `app/google-services.json` existe localmente, está excluido por `.gitignore` y no figura en el índice. Los commits `4d9428e` y `8e70e2e` contienen los nueve archivos previstos para este punto de control.

## F002-T02 — Contratos, observación y restauración de sesión

**Objetivo y alcance.** Obtener la identidad local desde Firebase con responsabilidades separadas. **Depende de** F002-T01. **Trazabilidad** RF-01, RF-03, RF-05 · CA-01, CA-05, CA-07.

| ID | Paso y archivos implicados | Validación y evidencia esperada |
| --- | --- | --- |
| F002-T02.1 | Definir bajo `feature/auth/domain/` el contrato y modelos de sesión, perfil y operación. | Pruebas JVM separan sesión por resolver, ausente y reconocida localmente. Un perfil incompleto sigue representando la misma sesión. |
| F002-T02.2 | Adaptar `AuthStateListener` bajo `feature/auth/data/` y aportar el binding Hilt. | Primera emisión, cambios y retirada del observador. Ninguna referencia de Activity en los proveedores. KSP y pruebas de adaptación. |
| F002-T02.3 | Crear ViewModel de Cuenta bajo `feature/auth/presentation/` y recoger los estados exclusivos de Cuenta dentro del destino Ajustes según su ciclo de vida. Recogerlos en la raíz solo si se documenta una necesidad concreta. | Pruebas de estados independientes, restauración de la observación al volver a Ajustes y conservación del alcance al recrear. |
| F002-T02.4 | Comprobar qué campos de la sesión conserva Firebase al arrancar en frío sin red, una vez disponible el acceso real de T05.4. | Evidencia de identidad restaurada y ausencia de afirmación de validez remota. Si faltan metadatos, registrar la limitación y revisar la necesidad antes de introducir persistencia adicional. |

Desglose de F002-T02.1, en orden y pendiente de revisión por paso:

1. `F002-T02.1a` Modelar identidad y sesión local en `feature/auth/domain/`. **Cerrada.**
2. `F002-T02.1b` Modelar operaciones y fallos tipados por separado. **Cerrada.**
3. `F002-T02.1c` Definir el contrato de observación y operaciones y verificarlo con pruebas JVM. **Cerrada.**

**Evidencia de T02.1a.** Revisión de `AuthProfile.kt` y `AuthSession.kt`: modelos Kotlin puros, UID obligatorio, tres campos de perfil opcionales y sesión local diferenciada de la resolución inicial y de la ausencia de sesión. El usuario comunicó compilación correcta. El agente ejecutó `assembleDebug` y `testDebugUnitTest`: 28 pruebas JVM superadas sin fallos ni omisiones, incluidas las tres de `AuthSessionTest`. CA-05 y CA-07 siguen pendientes de validación integrada.

**Evidencia de T02.1b.** Revisión de `AuthError.kt` y `AuthOperation.kt`: modelos Kotlin puros, operación independiente de la sesión y fallos tipados. El agente ejecutó `assembleDebug` y `testDebugUnitTest`. Pasaron 30 pruebas JVM sin fallos ni omisiones, incluidas las dos de `AuthOperationTest`. La cancelación y las transiciones con SDK se verificarán al conectar el flujo.

**Evidencia de T02.1c y T02.1 — Cerradas.** Revisión de `AuthRepository` y `AuthResult`: observación separada de las mutaciones, resultado tipado, alcance local de la sesión y limpieza del proveedor separada. El agente ejecutó assembleDebug y testDebugUnitTest. Pasaron 32 pruebas JVM sin fallos ni omisiones, incluidas las dos de `AuthResultTest`. El comportamiento del contrato se comprobará con el adaptador.

F002-T02.2 cerrada, con revisión individual de estos pasos:

1. `F002-T02.2a` Adaptar la observación de Firebase a un flujo de sesión con retirada del listener. **Cerrada.**
2. `F002-T02.2b` Integrar la observación en la implementación del contrato y configurar el binding Hilt según el alcance de esta entrega. Las mutaciones efectivas corresponden a T05 y T06.
3. `F002-T02.2c` Verificar registro, primera emisión, cambios, retirada del listener y generación KSP. **Cerrada.**

**Evidencia de T02.2a.** Revisión de `FirebaseSessionObserver.kt`: primera emisión desde el listener, mapeo de identidad local y retirada de la misma instancia en `awaitClose`. `assembleDebug`, `assembleDebugAndroidTest` y 32 pruebas JVM superadas. Se añadieron dos pruebas instrumentadas con una instancia Firebase aislada y configurada para el emulador. Cubren la primera emisión, cambios con perfil incompleto y nueva recogida tras cancelación. La retirada exacta se comprobó por revisión de código. La primera ejecución aportada por el usuario en Pixel 10 Android 17 registró 1 superada y 1 fallida. El XML situó el fallo en `useEmulator()`. En Firebase Auth 24.2.0, la configuración del emulador notifica callbacks internos agrupados por clave API. El fixture ya usaba nombres únicos, pero compartía una clave ficticia, lo que notificó un callback asociado a la instancia eliminada. Se aisló la clave ficticia por prueba y se mantuvo el proyecto `demo-myhome-auth` y la cancelación de collectors antes de destruir la instancia. Una repetición alcanzó la llamada de red y detectó el bloqueo HTTP de `10.0.2.2`. Se cambió el endpoint de prueba a `127.0.0.1:9099` con `adb -s emulator-5554 reverse tcp:9099 tcp:9099`. Con Auth Emulator local y `myhomeAuthEmulator=true`, la repetición filtrada en Pixel 10 Android 17 terminó en BUILD SUCCESSFUL. El XML confirmó 2 superadas, 0 fallos y 0 omitidas.

### Repetir las pruebas de FirebaseSessionObserver

La prueba de cambios usa Firebase Auth Emulator, un AVD Android 17 (API 37 o superior) y el loopback del dispositivo. Las pruebas crean una instancia secundaria por caso con nombre y clave ficticia únicos, mantienen el proyecto `demo-myhome-auth` y nunca usan el proyecto MyHome de Spark. El colector termina antes de eliminar su instancia. El caso con red local requiere habilitación explícita mediante el argumento del runner.

En una terminal, crea la configuración temporal y mantén Auth Emulator activo:

```bash
myhome_auth_config=$(mktemp -d)
printf '%s\n' '{"emulators":{"auth":{"host":"127.0.0.1","port":9099},"ui":{"enabled":false}}}' > "$myhome_auth_config/firebase.json"
firebase emulators:start --only auth --project demo-myhome-auth --config "$myhome_auth_config/firebase.json"
```

En otra terminal, desde la raíz de MyHome, identifica el AVD con `adb devices -l`. Sustituye el valor de ejemplo por su serial. Para la ejecución Gradle, deja ese AVD como único dispositivo activo.

```bash
myhome_avd=emulator-5554
adb -s "$myhome_avd" reverse tcp:9099 tcp:9099
adb -s "$myhome_avd" reverse --list
./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.rafario.myhome.feature.auth.data.FirebaseSessionObserverTest \
  -Pandroid.testInstrumentationRunnerArguments.myhomeAuthEmulator=true
```

El resultado esperado es 2 pruebas superadas y 0 omitidas. Revisar el XML bajo `app/build/outputs/androidTest-results/connected/debug/`. Al terminar, retirar el reenvío con `adb -s "$myhome_avd" reverse --remove tcp:9099` y detener Auth Emulator con Ctrl+C. El loopback evita habilitar HTTP para hosts externos en el manifiesto.

[Ruta de red y configuración del emulador de Auth](https://firebase.google.com/docs/emulator-suite/connect_auth) · [Configuración de seguridad de red de Android](https://developer.android.com/privacy-and-security/security-config#localhost)

F002-T02.2b se revisará en dos pasos:

1. `F002-T02.2b.1` Implementar la delegación de lectura de `AuthRepository` al observador, sin consumidores de las mutaciones. **Cerrada.**
2. `F002-T02.2b.2` Proveer FirebaseAuth y enlazar el contrato en Hilt con ámbito de aplicación. **Cerrada.**

**Evidencia de T02.2b.1.** `FirebaseAuthRepository` conserva las firmas y devuelve directamente el flujo del observador. Sus dos mutaciones temporales lanzan `NotImplementedError` y la búsqueda en el código de la app no mostró consumidores. El agente confirmó assembleDebug y 32 pruebas JVM sin fallos ni omisiones. La verificación del grafo Hilt y de la observación desde el contrato queda para los siguientes pasos.

**Evidencia de T02.2b.2.** `AuthModule` instala tres proveedores Singleton en `SingletonComponent` y conecta la instancia Firebase predeterminada con el observador y la interfaz `AuthRepository`, sin referencias de actividad. KSP generó las tres factorías y los metadatos de instalación. El componente generado aún carece de una ruta de consumo de Auth, prevista para T02.3. La ejecución sobre el árbol local, que ya incluía movimientos de paquetes de Ajustes, pasó KSP, assembleDebug, assembleDebugAndroidTest y 32 pruebas JVM sin fallos ni omisiones. T02.2c conserva pendiente la validación final de esta integración.

**Commit intermedio verificado.** `6615b28` (`feat: add Firebase authentication session foundation`) incluye el dominio, repositorio, observador, módulo, pruebas de Auth y documentación de seguimiento. La reorganización de Ajustes queda en una tarea técnica independiente. Cerrada con documentación en `259383c` y cambio Kotlin en `fe3e747`.

**Evidencia de T02.2c.** Desde `fe3e747`, con el árbol limpio antes de registrar la evidencia, pasaron KSP, assembleDebug, la tarea JVM al día y la repetición instrumentada filtrada con Auth Emulator. Pixel 10, Android 17: 2 pruebas superadas, 0 fallos y 0 omitidas. El observador registró primera emisión, cambios de sesión y nueva recogida tras cancelación. La retirada de la misma instancia en awaitClose se verificó por revisión. KSP generó las tres factorías de Auth y los metadatos de SingletonComponent. La resolución efectiva del repositorio desde un consumidor corresponde a T02.3.

**F002-T02.3a — Cerrada.** ViewModel de lectura con `stateIn(viewModelScope, SharingStarted.Eagerly, AuthSession.Loading)`. KSP y el componente generado resuelven `AuthRepository` mediante el módulo de Auth. Pasaron assembleDebug, 32 pruebas JVM y 5 instrumentadas en Pixel 10 Android 17, sin fallos ni omisiones. Las instrumentadas comprobaron Loading, primera emisión SignedOut o SignedIn, cambios posteriores, cancelación al limpiar el ViewModelStore y resolución por la factoría Hilt de actividad con conservación de la instancia al recrearla.

**F002-T02.3b y F002-T02.3 — Cerradas.** MainActivity obtiene AuthViewModel con el almacén de actividad y la factoría Hilt. MyHomeApp recoge la sesión exclusivamente en settingsContent con collectAsStateWithLifecycle. SettingsScreen recibe el estado como parámetro para la futura sección Cuenta. La primera compilación instrumentada detectó cuatro llamadas directas de pruebas a SettingsScreen sin el argumento session. Se actualizó solo testing con una sesión SignedOut controlada. La regresión final confirmó assembleDebug, 32 JVM, 56 instrumentadas superadas en Pixel 10 Android 17, 0 fallos, 1 omitida por no activar Auth Emulator y Lint con 0 errores y 26 advertencias. La visualización de los cambios de sesión en Cuenta corresponde a T03. Commit recomendado para T02.3, `feat: connect authentication session to settings`.

**Seguimiento.** Commit de T02.3 verificado en `bc79bf9`. La [tarea técnica TT-COMPOSE-VM](../../ROADMAP.md#tt-compose-vm--obtención-de-viewmodels-en-compose) se realiza antes de la UI de Cuenta con commit independiente.

T02.4 es una comprobación diferida y no bloquea la composición ni la conexión del acceso.

## F002-T03 — Composición de Cuenta en Ajustes

**Objetivo y alcance.** Trasladar las referencias a una sección nativa reutilizable con estados controlados. **Depende de** F002-T02.1 a T02.3. **Trazabilidad** RF-01 a RF-03, RF-06 · CA-01, CA-02, CA-05, CA-08.

| ID | Paso y archivos implicados | Validación y evidencia esperada |
| --- | --- | --- |
| F002-T03.1 | Integrar el espacio de Cuenta antes de Apariencia en `SettingsScreen.kt`. Retirar el subtítulo y revisar el recurso en `strings.xml`. | Volver, scrolling, insets y Apariencia conservados. Prueba de navegación y encabezados semánticos. |
| F002-T03.2 | Incorporar contenedor de Cuenta, vista local y botón de marca en `feature/auth/presentation/`, con textos y activos autorizados en `res/`. | Botón explícito, contraste y marca en claro, oscuro y dinámicos, acción táctil mínima de 48 dp. |
| F002-T03.3 | Componer perfil, distintivo, salida y alternativas de avatar a partir de datos controlados. | Pruebas Compose de nombre/correo opcionales, iniciales, perfil mínimo, direcciones largas, 240 dp y escala 2. |
| F002-T03.4 | Componer progreso, esqueleto y avisos, con reintento donde corresponda. | Estados de carga, entrada y salida sin duplicar operaciones. Avisos de conexión, autenticación e incompatibilidad. Volver y Apariencia disponibles. Evidencia por nodo y variante. |

**Punto de commit propuesto.** `feat: add account presentation to MyHome settings`. Incluir el contrato y la observación de T02 si forman un cambio funcional coherente con la UI.

## F002-T04 — Exclusión mutua y finalización de operaciones

**Objetivo y alcance.** Asegurar la coordinación de operaciones con independencia del destino y de la vida del consumidor. **Depende de** F002-T02.1 a T02.3. **Trazabilidad** RF-02, RF-04 a RF-06 · CA-02, CA-06 a CA-08.

| ID | Paso y archivos implicados | Validación y evidencia esperada |
| --- | --- | --- |
| F002-T04.1 | Reservar e identificar un intento de Cuenta en ViewModel y contrato de coordinación. | Pruebas JVM de solicitudes duplicadas, callbacks tardíos y liberación al cancelar el selector. |
| F002-T04.2 | Mantener la exclusión de mutaciones Firebase en un coordinador de datos con ámbito de aplicación hasta la finalización real de la tarea subyacente, con independencia del ViewModel y de la corrutina consumidora. | Con una tarea controlada, cancelar al consumidor y liberar el ViewModel. Verificar que otro consumidor no puede iniciar una mutación hasta que termine la tarea original. |
| F002-T04.3 | Conciliar la sesión observada y el resultado del intento vigente. | Pruebas de terminación tardía, liberación única, ausencia de sobrescritura de errores nuevos y conservación de la sesión real publicada por Firebase. |

## F002-T05 — Acceso explícito y clasificación de fallos

**Objetivo y alcance.** Conectar el selector a la actividad y el intercambio a Firebase. **Depende de** F002-T03 y F002-T04. **Trazabilidad** RF-01, RF-02, RF-05, RF-06 · CA-01, CA-02, CA-07, CA-08.

| ID | Paso y archivos implicados | Validación y evidencia esperada |
| --- | --- | --- |
| F002-T05.1 | Conectar en el límite de `MainActivity.kt` el puente Credential Manager con `GetSignInWithGoogleOption` y cliente web. | Un selector por acción, sin relanzamiento al recrear ni referencia a Activity retenida en Hilt o el ViewModel. |
| F002-T05.2 | Intercambiar la credencial en el adaptador Firebase y enlazar resultados al estado de Cuenta. | Pruebas de credencial válida, respuesta tardía y dos pulsaciones. Token en memoria solo para el intercambio y ausente de logs. |
| F002-T05.3 | Mapear cancelación, ausencia de cuentas, incompatibilidad, configuración y red. Conectar reintentos. | Pruebas JVM y Compose: no se confunde `NoCredentialException` con incompatibilidad. Cancelar vuelve sin error. Red y errores recuperables permiten reintento. El aviso incompatible carece de reintento. |
| F002-T05.4 | Verificar el flujo Google real y la restauración de T02.4 en dispositivo con Play services. | Selector e intercambio correctos, permanencia en Ajustes y arranque en frío sin red con la última identidad conocida. Registrar API y entorno. |

**Punto de commit propuesto.** `feat: sign in with Google from MyHome settings`.

## F002-T06 — Fotografía, cierre de sesión y cambio de cuenta

**Objetivo y alcance.** Completar identidad y salida manteniendo el aislamiento entre cuentas y las preferencias locales. **Depende de** F002-T05. **Trazabilidad** RF-03 a RF-05 · CA-03, CA-05 a CA-07.

| ID | Paso y archivos implicados | Validación y evidencia esperada |
| --- | --- | --- |
| F002-T06.1 | Comprobar la candidata Coil en catálogo y módulo. Conectar cargador HTTPS en la presentación y limitar la caché en memoria a la sesión y cancelarla o limpiar sus entradas al cerrar sesión o cambiar de cuenta. | Grafo Gradle compatible, foto válida, ausencia/error de foto y fallback. Verificar que se retiran las entradas anteriores tanto al cerrar como al cambiar de cuenta y que un resultado tardío no repuebla la caché ni muestra la foto anterior. |
| F002-T06.2 | Conectar salida de Firebase y limpieza de Credential Manager mediante el puente de actividad. | Pruebas de cierre, fallo de limpieza y exclusión mutua. La identidad desaparece tras cerrar y no reaparece al iniciar sin red. |
| F002-T06.3 | Verificar el cambio con dos cuentas y la conservación de Apariencia. | Elegir otra cuenta tras cerrar, incluido el caso de fallo de limpieza controlado. Registrar si se logró elegir con el proveedor real. Preferencias y navegación de F001 intactas. |

**Punto de commit propuesto.** `feat: complete Google account profile and sign-out`.

## F002-T07 — Validación integrada y cierre

**Objetivo y alcance.** Consolidar evidencia por criterio, dispositivo y origen. **Depende de** F002-T01 a F002-T06. **Trazabilidad** RF-01 a RF-07 · CA-01 a CA-08.

| ID | Paso y archivos implicados | Validación y evidencia esperada |
| --- | --- | --- |
| F002-T07.1 | Ejecutar assembleDebug, unitarias, instrumentadas y Android Lint. Registrar informes y regresión F001. | Resultados con recuento de superadas, fallidas, omitidas y bloqueadas. Separar limitaciones aceptadas de F001. |
| F002-T07.2 | Ejecutar OAuth real en API 29 y Android reciente y verificar el escenario sin proveedor. | Evidencia por API, variante y entorno, diferenciando dispositivos reales, emulados y simulaciones. Confirmar Spark sin facturación. |
| F002-T07.3 | Validar navegación, rotación, segundo plano, pérdida de proceso, arranque sin red, foco y TalkBack. | Resultados por dispositivo, texto ampliado y ventana estrecha. Registrar pruebas manuales y resultados aportados por el usuario por separado. |
| F002-T07.4 | Revisar los criterios y actualizar TASKS, ROADMAP y CODEX_HANDOFF. | Vincular informes por CA. Dejar abierto todo criterio con evidencia insuficiente. Revisar el índice antes de recomendar el commit de cierre. |

**Punto de commit propuesto.** `docs: record F002 authentication validation` cuando existan evidencias para el cierre.

## Matriz inicial de aceptación

| Criterio | Evidencia principal prevista | Estado |
| --- | --- | --- |
| CA-01 | Arranque local, navegación y operaciones de Cuenta no bloqueantes · T01.5, T03.1, T07.2–3 | Pendiente |
| CA-02 | Orden de secciones, gesto explícito, acceso real y permanencia en Ajustes · T03.1–2, T05.4, T07.2 | Pendiente |
| CA-03 | Regresión de preferencias al entrar, salir, cambiar cuenta y reabrir · T06.3, T07.1–3 | Pendiente |
| CA-04 | Spark sin facturación y arranque API 29 · T01.2, T01.5, T07.2 | Pendiente |
| CA-05 | Perfil completo, incompleto y fallo de foto · T03.3, T06.1 | Pendiente |
| CA-06 | Salida, limpieza fallida, selección real de otra cuenta y ausencia de identidad anterior · T06.2–3 | Pendiente |
| CA-07 | Restauración en frío sin red y ausencia de perfil después de cerrar · T02.4, T06.2, T07.3 | Pendiente |
| CA-08 | Cancelación, red, autenticación y proveedor incompatible con uso local disponible · T03.4, T05.3, T07.2 | Pendiente |
