# TASKS — F002 Autenticación con Google

**Estado:** Aprobado.  
**Aprobación:** explícita, 29/12/2026.  
**Referencias:** [SPEC aprobada](SPEC.md) · [PLAN aprobado](PLAN.md) · [Diseño de Cuenta](../../design/DESIGN.md#cuenta-en-ajustes--f002).  
**Ejecución:** Todas las subtareas y todas las validaciones de F002 están pendientes.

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

**Punto de commit propuesto.** `build: configure Google authentication dependencies`. Revisar exclusiones y cambios preparados.

## F002-T02 — Contratos, observación y restauración de sesión

**Objetivo y alcance.** Obtener la identidad local desde Firebase con responsabilidades separadas. **Depende de** F002-T01. **Trazabilidad** RF-01, RF-03, RF-05 · CA-01, CA-05, CA-07.

| ID | Paso y archivos implicados | Validación y evidencia esperada |
| --- | --- | --- |
| F002-T02.1 | Definir bajo `feature/auth/domain/` el contrato y modelos de sesión, perfil y operación. | Pruebas JVM separan sesión por resolver, ausente y reconocida localmente. Un perfil incompleto sigue representando la misma sesión. |
| F002-T02.2 | Adaptar `AuthStateListener` bajo `feature/auth/data/` y aportar el binding Hilt. | Primera emisión, cambios y retirada del observador. Ninguna referencia de Activity en los proveedores. KSP y pruebas de adaptación. |
| F002-T02.3 | Crear ViewModel de Cuenta bajo `feature/auth/presentation/` y recoger los estados exclusivos de Cuenta dentro del destino Ajustes según su ciclo de vida. Recogerlos en la raíz solo si se documenta una necesidad concreta. | Pruebas de estados independientes, restauración de la observación al volver a Ajustes y conservación del alcance al recrear. |
| F002-T02.4 | Comprobar qué campos de la sesión conserva Firebase al arrancar en frío sin red, una vez disponible el acceso real de T05.4. | Evidencia de identidad restaurada y ausencia de afirmación de validez remota. Si faltan metadatos, registrar la limitación y revisar la necesidad antes de introducir persistencia adicional. |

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
