# Roadmap propuesto

**Estado:** orden para revisión. La prioridad compras y precios sí está confirmada; los IDs y secuencia técnica son propuestas. No fechas ni estimaciones de esfuerzo aprobadas. Cada feature tiene ciclo SDMD independiente.

| Bloque | ID | Feature | Dependencias principales propuestas |
|---|---|---|---|
| Fundamentos | F001 | Base de proyecto y navegación | — |
| Fundamentos | F002 | Autenticación Google | F001, extracción de MyHomeApp y MyHomeNavHost, y migración a Hilt con KSP2 |
| Fundamentos | F003 | Persistencia local y sincronización base | F001, F002 |
| Compras | F004 | Supermercados y sucursales | F003 |
| Compras | F005 | Catálogo de productos | F003 |
| Compras | F006 | Listas y marcado de compras | F005 |
| Compras | F007 | Registro manual de tickets y precios | F004, F005 |
| Compras | F008 | Ofertas y cupones | F007 |
| Compras | F009 | Comparador individual | F007, F008 |
| Compras | F010 | Comparador de cestas | F006, F009 |
| Inventario | F014 | Inventarios alimentario y doméstico; conciliación de marcado | F005, F006, F007 |
| Hogar | F015 | Temporizadores domésticos | F001, persistencia local |
| Digitalización | F011 | Escáner de códigos de barras | F005 |
| Digitalización | F012 | OCR y conciliación de tickets | F007, F014 |
| Compras | F013 | Dashboard de compras | F006, F010 |
| Inventario | F016 | Caducidades y recordatorios | F014 |
| Alimentación | F017 | Catálogo e importación de recetas | F005 |
| Alimentación | F018 | Disponibilidad, faltantes y consumo de ingredientes | F014, F017, F006 |
| Alimentación | F019 | Menús semanales y listas derivadas | F018 |
| Alimentación | F020 | Nutrición y diario | F005, F017 |
| Hogar | F021 | Tareas y recordatorios | F001, persistencia local |
| Hogar | F022 | Guía de lavado | F001 |
| Estadísticas | F023 | Histórico y estadísticas mensuales de compras | F007 |
| Experiencia | F024 | Dashboard global, personalización y widgets | Según funcionalidad |

Los IDs F001–F013 conservan las propuestas previas; el orden de filas no exige ejecución serial. F015 puede adelantarse sin depender del comparador. F006 no declara cumplido RG-18 hasta que se integre F014: debe acordarse explícitamente la entrega incremental de ese comportamiento. No implementar datos ficticios como funcionalidad final.

## Extracción de MyHomeApp y MyHomeNavHost

**Extracción cerrada en el entorno disponible.** Línea base documental `d994afa`. El commit de implementación queda pendiente de verificación antes de iniciar la migración a Hilt con KSP2.

1. Extraer `MyHomeApp` en el paquete raíz de la aplicación. Recibir los ViewModels ya obtenidos en `MainActivity` y trasladar el bloque Compose con sus suscripciones, tema y navegación actuales. La actividad conserva edge-to-edge, el ensamblaje manual y el alcance de los ViewModels. **Verificada.** La revisión confirmó que las instrucciones de composición coinciden con la línea base. En Pixel 10 con Android 17 pasaron assembleDebug, 26 pruebas unitarias y 49 instrumentadas, sin fallos ni omisiones. Lint registró 0 errores y 21 advertencias. API 29 queda para la regresión conjunta.
2. Extraer `MyHomeNavHost` con `NavDisplay` y los destinos actuales. Mantener el ViewModel de navegación como dueño de la pila. Pasar al host la pila, las acciones de navegación y el contenido de Ajustes, cuya suscripción se mantiene dentro del destino. **Verificada.** El host recibe datos y callbacks. MainActivity conserva el ensamblaje manual y el alcance de actividad. MyHomeApp recoge isSaving y writeError dentro de settingsContent.
3. Ejecutar la regresión prevista y documentar el resultado antes del commit de extracción. **Verificada en Android 17.** assembleDebug, 26 unitarias y 49 instrumentadas correctas, sin fallos ni omisiones. Lint con 0 errores y 21 advertencias, igual a la línea base. Pasaron navegación por ambos controles de vuelta, recreación, apariencia, persistencia, guardado y reintentos. ADB confirmó instalación y arranque, y la reapertura en Inicio tras terminar el proceso mientras Ajustes estaba abierto (PID 22112 → 22223). API 29 no estaba conectado para esta revisión y API 30 sigue sin ejecución. Se conservan las limitaciones aceptadas de F001.

- **Criterios de aceptación.** `MainActivity` monta `MyHomeApp` y conserva el ensamblaje manual. `MyHomeApp` aplica el tema efectivo y `MyHomeNavHost` declara los destinos de Navigation 3. Se conservan el alcance de actividad de los ViewModels, la pila, el comportamiento de Atrás y el almacenamiento existente.
- **Regresión.** Ejecutar compilación, lint y las suites unitarias e instrumentadas aplicables a F001. Verificar Inicio → Ajustes y vuelta, recreación, regreso a Inicio tras pérdida de proceso, apariencia efectiva y lectura de preferencias existentes. Comprobar el arranque en API 29 y en una versión posterior compatible. Registrar las evidencias antes del commit de extracción.

## Migración a Hilt con KSP2

**Aprobada, pendiente de ejecución.** Depende de la extracción verificada de MyHomeApp y MyHomeNavHost. Se registra en un commit independiente antes de iniciar F002. Los identificadores de las funcionalidades se conservan.

**Criterios de aceptación.** Hilt con KSP2 genera y resuelve el grafo con las versiones verificadas de Gradle, AGP y Kotlin integrado. Se conservan los contratos, el comportamiento, el alcance de actividad de los ViewModels y una única instancia de DataStore de aplicación por archivo. Las preferencias existentes siguen disponibles.

1. Registrar los resultados de la línea base de F001 y verificar la compatibilidad de Hilt y KSP2 con el wrapper de Gradle, AGP, Kotlin integrado y la configuración efectiva del proyecto.
2. Migrar el ensamblaje de dependencias conservando los contratos, el comportamiento de F001, las preferencias persistidas, los ámbitos de las dependencias y la navegación. Mantener el archivo de preferencias y una única instancia activa de DataStore por archivo.
3. Ejecutar compilación, lint y las pruebas de regresión unitarias e instrumentadas aplicables. Comprobar el arranque en API 29 y en una versión posterior compatible, la conservación de preferencias existentes y el ciclo de vida de la navegación. Registrar resultados antes de iniciar F002.

## Próximo paso

F001 tiene [SPEC revisión 2](features/F001-project-foundation/SPEC.md), [PLAN](features/F001-project-foundation/PLAN.md) y [TASKS](features/F001-project-foundation/TASKS.md) aprobados. Git local inicializado y verificado. La línea base ejecutable se registró en el commit local `75e8c05`. F001-T04.3 y F001-T04.4 cerradas. CA-04 comprobado manualmente por el usuario y verificado después por pruebas UI. La regresión final sigue pendiente. Navegación registrada en `734d114`. F001-T04.5 completada con tres pruebas UI correctas en Android 17. F001-T04.6 verificó el ciclo de vida del destino en Android 17. La regresión integrada y el arranque en API 29 siguen pendientes. Prueba de ciclo de vida registrada en `5082c06`. Modelo y dependencia Preferences DataStore 1.2.1 verificados. Lectura de preferencias verificada con siete pruebas unitarias. Las escrituras por campo se verificaron con pruebas unitarias. F001-T05.5 verificó la reapertura del archivo con DataStore real. Persistencia registrada en `31da210`. El proveedor de DataStore con ámbito de aplicación está verificado. El ViewModel de lectura está verificado con pruebas instrumentadas. F001-T06.1 está completada con la fábrica y el alcance de actividad verificados. Las siete variantes de Ajustes están aprobadas visualmente según el usuario. El diseño quedó registrado en `725c622`. F001-T06.2a cerrada en `d016a38`. F001-T06.2b, F001-T06.2c y F001-T06.2d.4 cerradas. F001-T06.2e cerrada en su alcance funcional y registrada en `7725c2e`. F001-T06.3 cerrada en su alcance de guardado y registrada en `89056c4`. F001-T06.4 cerrada y registrada en `1303878`. F001-T06.5.1 cerrada. F001-T06.5 cerrada y registrada en `3c2501f`. F001-T06.6 cerrada con regresión de guardado y recuperación en Android 17, registrada en `3210615`. F001-T07.1a cerrada. F001-T07.1 cerrada con regresión en Android 17 y registrada en `d35cef2`. F001-T07.2 cerrada con regresión en Android 17 y registrada en `1cab091`. F001-T07.3 cerrada y CA-08 verificado en Android 10 (API 29). Dos comprobaciones de cambio del modo del sistema quedaron bloqueadas en ese AVD. F001-T07 cerrada por decisión del usuario. API 30 sigue sin validación. F001 cerrada el 20/12/2026 por aceptación explícita de las limitaciones. La [matriz de F001](features/F001-project-foundation/TASKS.md#cobertura-de-aceptación) conserva la evidencia manual declarada, los pendientes de accesibilidad y primer arranque, las dos comprobaciones bloqueadas en API 29 y la ausencia de validación en API 30.
