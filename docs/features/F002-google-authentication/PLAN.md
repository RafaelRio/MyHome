# PLAN: F002 — Autenticación con Google

**SPEC de referencia:** [SPEC.md](SPEC.md), aprobada el 24/12/2026.  
**Diseño de referencia:** [Cuenta en Ajustes](../../design/DESIGN.md#cuenta-en-ajustes--f002), aprobado por el usuario.  
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->  
**Aprobación:** explícita, 24/12/2026.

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

Un módulo `:app`, `com.rafario.myhome`, minSdk 29 y compileSdk/targetSdk 37. Gradle 9.5.0, daemon configurado para Java 25, Java 11 como objetivo del módulo, AGP 9.3.3 con Kotlin integrado, plugin Compose 2.2.10, Compose BOM 2026.02.01, Lifecycle 2.11.0, Hilt 2.59.2, KSP2 2.3.6 y Navigation 3 1.0.1. `MainActivity` obtiene los ViewModels de actividad. `MyHomeApp` compone el tema y `MyHomeNavHost` monta Inicio y Ajustes. Apariencia usa su repositorio Singleton y DataStore Preferences 1.2.1. Hilt está validado en `eb880d3` con los límites de F001.

## Solución aprobada

| Capa | Responsabilidad |
| --- | --- |
| Dominio de autenticación | Contratos locales para observar sesión y ejecutar operaciones. Identidad mínima con identificador opaco, nombre, correo y URL de foto opcionales. Errores tipados y sin dependencias de SDK. |
| Datos | Adaptador de Firebase Auth. Observar sesión mediante AuthStateListener, publicar la primera observación y retirar el listener cuando termine su ámbito. Intercambiar el ID token de Google mediante el proveedor oficial. Mapear excepciones en el límite del SDK y propagar cancelación estructurada. |
| Integración Android | Puente a Credential Manager con el contexto de la actividad actual, solo al recibir la acción explícita. Evitar referencias a la actividad en Singletons y ViewModels. Usar el flujo de botón con GetSignInWithGoogleOption, el ID de cliente OAuth web y la credencial Google ID reconocida. |
| Presentación | Un ViewModel de actividad inyectado con Hilt compone mediante UDF el estado de sesión y el estado de operación como dos ejes independientes. La foto ausente, su fallo de carga y los perfiles incompletos son variantes de presentación. Se recoge con el ciclo de vida en el contenido de Ajustes. La UI presenta estados y emite acciones. La foto se gestiona en presentación con un cargador cancelable. |
| Composición | Mantener el host Navigation 3 independiente de ViewModels y sin rutas de login nuevas. Montar Cuenta antes de Apariencia en el destino existente. Retirar el subtítulo de Ajustes, mantener el botón Volver y sus insets de F001 y conservar el tema y el repositorio de apariencia separados. |

Referencias de integración: [Firebase con Google](https://firebase.google.com/docs/auth/android/google-signin), [Credential Manager](https://developer.android.com/identity/sign-in/credential-manager-siwg-implementation) y [FirebaseAuth](https://firebase.google.com/docs/reference/android/com/google/firebase/auth/FirebaseAuth).

## Traslado del diseño aprobado

Componer las diez variantes visuales en una sola sección nativa con tarjeta, identidad, avatar, distintivo, progreso y aviso contextual reutilizables. Aplicar los roles y componentes de [DESIGN.md](../../design/DESIGN.md#cuenta-en-ajustes--f002), incluida la identidad oficial de Google para la acción de entrada. Mantener Volver y Apariencia disponibles incluso cuando las acciones de Cuenta estén deshabilitadas. El estado restaurado sin red reutiliza la tarjeta de sesión y la cancelación vuelve a la tarjeta sin sesión. Para la sesión iniciada en claro usar el HTML validado junto con el nodo Figma 61:223. Usar Kotlin, Compose y Material 3. Los HTML, CSS, imágenes ficticias y scripts de Stitch son referencias de revisión.

## Datos, sesión y ciclo de vida

- Firebase Authentication es la fuente de verdad de sesión. La primera observación distingue sesión aún por resolver, sin sesión y sesión reconocida localmente. Los campos restaurados permiten mostrar la última identidad conocida sin red. La restauración local carece de confirmación de vigencia frente al servidor hasta que el SDK o una operación remota la aporte. Una falta de red por sí sola conserva el acceso local y la identidad de la sesión restaurada. Comprobar el arranque en frío sin conexión antes de plantear persistencia adicional. Si los metadatos del SDK resultan insuficientes para CA-07, revisar la evidencia y la alternativa antes de añadir un almacén.
- El estado de operación recoge la espera del selector, intercambio, salida y fallos. El perfil se proyecta desde la sesión. Al cerrar o cambiar de cuenta, retirar la identidad anterior y cancelar cargas de foto obsoletas. Cargar fotos por HTTPS con caché opcional en memoria acotada a la sesión y sin caché de disco. Aplicar las alternativas de CA-05 y del diseño. No solicitar permisos de contactos ni almacenamiento.
- Credential Manager usa la actividad vigente y `GetSignInWithGoogleOption` solo por interacción explícita. Al perder la actividad, invalidar el intento de selector y descartar su resultado tardío. Tras aceptar una credencial, permitir que el intercambio continúe durante la recreación. Al volver al destino, recoger el estado actual. Ante un proceso nuevo, retomar la sesión que observe Firebase y conservar la política de arranque de Navigation 3 de F001.
- Reservar una operación de Cuenta antes de invocar el proveedor. Usar un identificador de intento y comprobarlo en cada entrega de credenciales, error o finalización. Las solicitudes simultáneas, incluido cerrar sesión durante un intercambio, quedan fuera de la operación activa. Apariencia mantiene sus operaciones independientes.
- La cancelación de la corrutina que espera una `Task` de Firebase puede dejar activa la operación del SDK. El coordinador de datos, con ámbito de aplicación y sin referencias a Activity, conserva la exclusión desde el envío a Firebase hasta que la `Task` subyacente termina, mediante su finalización observable aunque desaparezca el consumidor de UI. Conciliar la sesión resultante con el observador de Firebase. Un callback obsoleto no puede cambiar el estado de otra operación. Comprobar que la finalización tardía libera una sola vez la reserva y que ninguna mutación posterior se solapa. [Contrato de Task.await](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-play-services/kotlinx.coroutines.tasks/await.html) · [FirebaseAuth](https://firebase.google.com/docs/reference/android/com/google/firebase/auth/FirebaseAuth)
- Distinguir cancelación del selector, ausencia de cuentas elegibles, proveedor incompatible con evidencia específica, configuración incorrecta, fallo de conexión y otros errores de autenticación. Tratar `NoCredentialException` como ausencia de credencial disponible salvo evidencia independiente de incompatibilidad. Cancelar vuelve a Ajustes sin error. Red y errores recuperables permiten reintento explícito. Para configuración y ausencia de cuentas conservar diagnósticos tipados sin exponer información técnica sensible. Proyectarlos sobre los avisos aprobados según la causa, sin crear destinos o flujos de alta adicionales.
- Cerrar sesión en Firebase y limpiar el estado del proveedor mediante `clearCredentialState()`. Una limpieza fallida mantiene el cierre local. Registrar solo un diagnóstico seguro. Verificar que la siguiente solicitud explícita ofrece otra cuenta, con dos cuentas de prueba y un fallo controlado de limpieza. Mantener CA-06 abierto si esa elección queda impedida.

## Dependencias y configuración

| Dependencia | Candidata y comprobación |
| --- | --- |
| Firebase Android BOM y Auth | BoM 34.19.0 con `firebase-auth` 24.2.0, verificado por Gradle en T01.3. Se descartó la candidata 35.3.0 con Auth 25.0.0 tras el error de compilación comunicado por el usuario por metadata Kotlin 2.4.0. Se conserva Kotlin integrado. Usar el módulo principal. El manifiesto combinado conserva minSdk 29. [Notas de Firebase](https://firebase.google.com/support/release-notes/android) |
| Plugin Google Services | `com.google.gms.google-services` 4.6.0 según la tabla oficial. Verificar tareas por variante, configuración cache y generación del recurso web OAuth con AGP 9.3.3. [Notas de Firebase](https://firebase.google.com/support/release-notes/android) |
| Credential Manager y puente Play services | `credentials` y `credentials-play-services-auth` 1.6.0 estable en la misma versión. La guía actual también muestra una alfa y este flujo se planifica sobre estable. El mínimo documentado de la línea queda por debajo de API 29. [Notas de AndroidX](https://developer.android.com/jetpack/androidx/releases/credentials) |
| Google ID | `googleid` 1.2.0 resuelto y compilado con Credentials 1.6.0 en T01.4. Se descartó 1.2.1 tras el error de metadata Kotlin 2.4.0 comunicado por el usuario. Sigue pendiente verificar la forma de la credencial en el flujo real. [Google Maven](https://maven.google.com/web/index.html#com.google.android.libraries.identity.googleid:googleid) |
| Adaptación de Task a corrutinas | Gradle ya resuelve `kotlinx-coroutines-play-services` 1.9.0 en ambos classpaths debug. Declararlo explícitamente en el catálogo y en `:app` cuando el adaptador importe `Task.await()`, alineado con la versión de Coroutines entonces resuelta. Verificar con `dependencyInsight` Core, Android, Test y Play services. La espera cancelable sigue sujeta al límite de operación descrito arriba. |
| Carga de foto | Evaluar `coil-compose` y `coil-network-okhttp` 3.3.0 como candidata para conservar la línea actual. Coil 3.7.0 documenta Kotlin mínimo 2.3 y compile SDK 37.1. Validar metadata de Kotlin, Compose y AAR y el grafo resuelto antes de fijar la candidata de imagen. [Notas de Coil](https://coil-kt.github.io/coil/changelog/) |

Las versiones son candidatas documentales. En la futura validación inicial, ejecutar Sync y resolución de compile/runtime con `dependencyInsight`, inspeccionar cambios en Kotlin, Compose, Play services y coroutines, comprobar metadata AAR, `kspDebugKotlin`, build, lint y arranque API 29. Resolver discrepancias antes de introducir lógica de producto. Conservar Hilt, KSP2, Kotlin integrado, AGP y Navigation 3 en las versiones actuales salvo incompatibilidad justificada y documentada.

Configurar Firebase en Spark sin cuenta de facturación. Registrar cada aplicación Android con el applicationId efectivo de su variante y activar Google. Obtener las huellas SHA del certificado de debug con `signingReport` y registrar SHA-1 para OAuth, y SHA-256 cuando lo requiera la configuración de firma. Para una distribución futura verificar los certificados de release y Play App Signing según el canal. Revisar la pantalla de consentimiento y usuarios de prueba según el modo OAuth. Descargar la configuración actualizada tras habilitar Google y comprobar la coincidencia entre variante, firma y cliente web. Documentar la entrega reproducible de `google-services.json` por entorno antes de incorporarla. Los identificadores de cliente y la configuración Android sirven a la app y no conceden privilegios de servidor. Excluir credenciales de servicio, claves privadas, almacenes de firma y tokens del repositorio. Validar la separación del entorno de pruebas frente a una eventual publicación. [Alta de Firebase Android](https://firebase.google.com/docs/android/setup) · [Firma Android](https://developer.android.com/studio/publish/app-signing)

Mantener tokens dentro del flujo del SDK y usar el ID token recibido únicamente para el intercambio. Excluir tokens, UID, correo, URL de foto y excepciones crudas de logs y artefactos de prueba. Verificar reglas de backup y transferencia aplicables a datos de autenticación sin cambiar la política de apariencia. Usar HTTPS en producción y confinar el emulador a pruebas. Spark admite autenticación social con los límites publicados. Mantener el acceso local frente a interrupciones o cuotas. [Planes Firebase](https://firebase.google.com/docs/projects/billing/firebase-pricing-plans) · [Límites de Auth](https://firebase.google.com/docs/auth/limits)

## Validación propuesta

| Nivel | Evidencias y trazabilidad |
| --- | --- |
| JVM | Transiciones, perfil incompleto, primera observación, restablecimiento tras cancelación, clasificación de fallos, reintento, exclusión mutua, callbacks obsoletos, limpieza de sesión y aislamiento de identidades. CA-01, CA-05 a CA-08. |
| Compose instrumentado | Probar las diez variantes con adaptadores controlados, en claro, oscuro y con roles dinámicos. Comprobar navegación y foco, Apariencia disponible, regreso sin error al cancelar, perfil mínimo, fallo al cargar foto, perfiles largos a 240 dp con escala de fuente 2 y ausencia de reintento en incompatibilidad. Reservar TalkBack y fidelidad visual para comprobación en dispositivo. Verificar las preferencias de F001 al cambiar la sesión. CA-01 a CA-03, CA-05 a CA-08. |
| Integración | Firebase Auth Emulator para probar el adaptador y estímulos controlados cuando resulte útil. El selector, firmas, OAuth y flujo Google real se validan aparte con una cuenta de prueba. Registrar versión Android, configuración de Play services, variante y resultados. [Emulador Auth](https://firebase.google.com/docs/emulator-suite/connect_auth) |
| Dispositivos | API 29 con Google compatible y Android reciente para sesión real, dos cuentas, regreso, rotación, pérdida de proceso, arranque en frío sin red y ausencia de foto. Probar una imagen o dispositivo sin proveedor compatible para el modo local e identificar por separado los escenarios simulados. Confirmar Spark en consola. CA-01 a CA-08. |
| Regresión F001 | Compilar debug, ejecutar unitarias, instrumentadas y Lint. Comprobar Inicio, Volver, preferencias, modos y paletas. Conservar el registro de los dos casos de modo de sistema limitados en API 29 y la cobertura pendiente en API 30. |

## Comprobaciones antes de fijar la configuración

El usuario aprobó las candidatas y la matriz de validación. Queda por verificar el grafo real de Gradle, identificar el proyecto Spark y las firmas de prueba, y comprobar en dispositivo la restauración offline y el cambio de cuenta tras un fallo de limpieza. Registrar esas evidencias en [TASKS.md](TASKS.md).

## Secuencia de trabajo propuesta

1. Confirmar la línea base, firmas y matriz de dependencias por separado.
2. Configurar Firebase y validar el arranque con y sin servicios de Google.
3. Definir el contrato de identidad y observar/restaurar la sesión mediante Firebase.
4. Implementar la sección Cuenta con estados controlados y comprobar el diseño.
5. Conectar el selector, el intercambio y el tratamiento de cancelación y errores.
6. Incorporar el avatar, el comportamiento offline, el cierre y el cambio de cuenta.
7. Validar el flujo real, accesibilidad, coste y regresión.

Las [TASKS aprobadas](TASKS.md) organizan las subtareas, las evidencias por criterio y los puntos de commit. La implementación comienza tras confirmar el commit documental. La sincronización de negocio, la eliminación de cuenta y la revocación del acceso quedan en el alcance posterior acordado en la SPEC.
