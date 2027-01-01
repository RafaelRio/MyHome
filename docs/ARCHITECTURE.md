# Arquitectura técnica propuesta

**Estado:** arquitectura global aprobada como punto de partida el 05/12/2026, sujeta a validación en los PLAN de cada feature. No implica aprobación de versiones, contratos o proveedores concretos. La plantilla Android y las decisiones específicas de F001 se recogen en su PLAN aprobado.

## Estilo

Android nativo, Clean Architecture + MVVM + UDF y Local First. Organización por feature con separación de presentación, dominio y datos. Modularización Gradle progresiva: no crear un módulo por cada capa desde el inicio. El dominio no depende de Android, Room o Firebase; presentación y datos dependen de contratos de dominio.

En `feature/settings`, `domain` agrupa las preferencias de apariencia, sus enumeraciones y el contrato del repositorio. `data` contiene DataStore, su adaptador y el módulo Hilt. `presentation` contiene el ViewModel, el estado y la pantalla, con las piezas visuales de Ajustes en `presentation/components`. Esta organización se mantiene dentro de `:app`. Los resolutores del tema global siguen en `ui/theme` y consumen los tipos de dominio.

## Componentes candidatos

| Componente | Tecnología propuesta |
|---|---|
| UI y diseño | Compose y Material 3 con el [sistema de diseño de MyHome](design/DESIGN.md). Los HTML se conservan como referencia visual en documentación. |
| Estado | ViewModel, StateFlow, Coroutines, Flow |
| DI | Inyección manual con contratos y fábricas explícitas hasta cerrar F001. Migración a Hilt con KSP2 aprobada como tarea técnica independiente entre F001 y F002. |
| Navegación | Navigation 3 aprobado para F001. La versión concreta queda sujeta a validación sobre la línea base. |
| Persistencia | Room como fuente de verdad local, DataStore para preferencias |
| Identidad | Credential Manager + Firebase Authentication con Google |
| Nube | Cloud Firestore Spark, sin habilitar facturación |
| Sincronización | WorkManager, cola persistente de cambios, reintentos y reconciliación |
| Red | Retrofit, OkHttp, Kotlinx Serialization cuando se necesiten |
| Cámara / OCR | CameraX y ML Kit local |
| Códigos de barras | ML Kit y posible consulta Open Food Facts |
| Alarmas | AlarmManager y notificaciones Android |
| Pruebas | JUnit, Turbine, MockK, Compose UI Test según necesidad |
| CI | GitHub Actions, dentro de cuota gratuita |

Confirmado por usuario: Kotlin, Compose, Google, local+nube, 0 € y fotos solo locales. También confirmados: nombre MyHome, minSdk 29, acceso local sin cuenta inicial, español preparado para traducciones y temas claro/oscuro/sistema con elección de colores propios/dinámicos. El resto son propuestas técnicas que concretar y verificar en PLAN. No se garantiza disponibilidad indefinida de planes gratuitos ni cobertura de APIs.

## Composición raíz y navegación

F001 conserva la composición prevista en su PLAN. Tras cerrar F001 y antes de migrar a Hilt con KSP2, se extraen `MyHomeApp` y `MyHomeNavHost` en la [tarea técnica aprobada del roadmap](ROADMAP.md#extracción-de-myhomeapp-y-myhomenavhost).

- `MainActivity` configura edge-to-edge, obtiene los ViewModels con alcance de actividad y monta `MyHomeApp`. El ensamblaje se mantiene manual durante la extracción.
- `MyHomeApp` compone el tema global a partir de las preferencias confirmadas y la configuración del dispositivo, y monta `MyHomeNavHost`. Los estados de presentación propios de Ajustes se recogen en el destino.
- `MyHomeNavHost` concentra `NavDisplay` y el registro de destinos. Recibe la pila y las acciones. `MyHomeNavigationViewModel` sigue siendo el propietario de la pila.

La extracción y la migración tienen criterios de aceptación, regresiones y commits independientes.

### Propuesta pendiente de aprobación — Obtención de ViewModels en Compose

- Mantener `MainActivity` como punto de entrada Hilt, aplicar edge-to-edge y usar `setContent { MyHomeApp() }`. Capturar el `ViewModelStoreOwner` de actividad en la raíz, antes de `NavDisplay`. Usarlo explícitamente para obtener los tres ViewModels actuales con sus claves predeterminadas. `MyHomeApp` obtiene navegación mediante `viewModel()` y apariencia y autenticación mediante `hiltViewModel()`. Mantener la creación de Auth en raíz para preservar el inicio de su observación eager al lanzar la app.

- Extraer `SettingsRoute` para recoger la sesión, el guardado y el error de escritura dentro de Ajustes. Pasar desde la raíz el Flow de sesión y los valores que comparte el tema, con acciones de navegación como callbacks. Si la ruta obtiene el ViewModel de apariencia para sus operaciones, usar el mismo propietario y clave que la raíz. `SettingsScreen` recibe valores y eventos. `MyHomeNavHost` conserva su contrato de destinos.

- Las futuras rutas podrán obtener sus ViewModels cerca del destino. Si una funcionalidad necesita alcance de entrada, definirlo explícitamente y revisar los decoradores de Navigation 3 en su planificación. Los tres ViewModels existentes continúan en el almacén de actividad.

- Candidatas para verificación tras aprobación: `androidx.hilt:hilt-lifecycle-viewmodel-compose:1.3.0` y `androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0` mediante el catálogo. El classpath de compilación actual carece del segundo artefacto. El primero añade la API de Compose separada de Navigation 2. Ambos son incorporaciones propuestas. Conservar AGP, Kotlin, Hilt/Dagger, KSP, Lifecycle y Navigation 3 en las versiones actuales. Verificar resolución de compile/runtime, metadata Kotlin y AAR, KSP y compilación antes de mover el código. [AndroidX Hilt](https://developer.android.com/jetpack/androidx/releases/hilt#1.3.0) · [Ámbitos de Navigation 3](https://developer.android.com/guide/navigation/navigation-3/save-state)

- Regresión propuesta: ampliar las pruebas de ámbito para comprobar las tres instancias efectivamente usadas por Compose tras recreación y al volver a Ajustes. Las comprobaciones que llaman directamente a ViewModelProvider validan la factoría, por lo que también hay que verificar la ruta Compose. Mantener el avance del guardado al salir, tema global, escucha de Auth y navegación.

- Punto de commit independiente propuesto, `refactor: resolve activity view models in Compose`, después de guardar T02.3 y antes de iniciar la UI de Cuenta.

## Transición de inyección de dependencias

F001 se completa con inyección manual. Tras verificar la extracción de la raíz y antes de iniciar F002 (Autenticación Google), se incorpora Hilt con KSP2 mediante la [tarea técnica del roadmap](ROADMAP.md#migración-a-hilt-con-ksp2). La migración conserva la inyección por constructor y los contratos existentes.

Mantener el comportamiento de F001, las preferencias ya escritas en el mismo archivo y el DataStore único con ámbito de aplicación. Conservar el alcance de actividad de los ViewModel y la política de navegación de F001, incluida la conservación del destino al recrear la actividad y el regreso a Inicio tras perder el proceso. Verificar la compatibilidad de las versiones de Hilt y KSP2 con Gradle, AGP y Kotlin integrado antes de fijarlas, y ejecutar las regresiones de F001 antes de iniciar F002.

## Flujo de datos

UI -> ViewModel -> casos de uso -> repositorios -> Room. Room emite cambios hacia UI. Un motor de sincronización independiente observa cambios persistidos y sincroniza con Firestore; los cambios remotos se aplican a Room. Definir IDs, versiones, conflictos, borrados, idempotencia, seguridad por usuario y recuperación antes de implementar sync. Evitar que la caché de Firestore sea una segunda fuente de verdad de UI. El trabajo en segundo plano no garantiza sincronización inmediata.

## Límites funcionales propuestos

- shopping: catálogo, listas y sesiones de compra; prices: observaciones, ofertas y cestas.
- inventory: existencias, lotes y caducidades; recipes: catálogo, fuentes, normalización, disponibilidad y menús.
- nutrition: diario y objetivos; household: temporizadores, tareas y guía de lavado.
- core: diseño, persistencia, red, sincronización, notificaciones y utilidades según necesidad.

Casos de uso transversales coordinan cambios de compra e inventario sin que una feature dependa de la presentación de otra. Una transacción local y una operación de sync idempotente se proponen para evitar duplicados. No diseñar aún entidades Room, índices ni esquema Firestore definitivos.

## Integraciones y coste

Firestore Spark como candidato: no activar Blaze ni vincular facturación. Revisar cuotas y condiciones antes de aprobar el PLAN de infraestructura. Si se agota cuota, conservar datos localmente y mostrar sync pendiente; política definitiva pendiente. Fotos de ticket en archivo temporal privado, OCR en dispositivo, confirmación, persistencia local, eliminación y sync de datos estructurados. No usar almacenamiento de fotos remoto.

Recetas: catálogo propio y adaptadores sustituibles para proveedores remotos; comprobar licencias, condiciones, cobertura en español y cuota. TheMealDB es candidato, no dependencia aprobada; no asumir búsqueda multiingrediente gratuita ni permiso para publicación. Open Food Facts candidato para datos de producto/nutrición, no garantía de cobertura. Extracción web de recetas condicionada por disponibilidad, permisos y formatos; edición manual como alternativa.

## Temporizadores

Persistir instante/duración y estado; calcular cuenta atrás en lugar de depender de una corrutina viva. AlarmManager para finalización que requiera precisión, WorkManager no es sustituto de una alarma exacta. Diseñar restauración tras reinicio, permisos, cambios de hora y comportamiento en varios dispositivos. No garantizar aviso con móvil apagado, detención forzosa, restricciones del sistema o permisos denegados. Verificar en dispositivo real.

## Validación

Cada PLAN mapeará CA a pruebas unitarias, integración, UI o manuales. Validar duplicados, pérdida de proceso, persistencia, migraciones, sin conexión, conflictos, permisos y estados de error. No hay compilaciones ni pruebas ejecutadas en esta entrega documental.

## Modalidad de desarrollo

Desarrollo manual guiado confirmado por el cliente. El agente mantiene directamente SPEC, PLAN, TASKS y evidencias, guía un paso por turno y revisa los cambios del usuario. Ver AGENTS.md y MENTOR_WORKFLOW.md.
