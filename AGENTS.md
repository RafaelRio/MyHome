# AGENTS.md — MyHome

Estado: Discovery consolidado. F001 con SPEC revisión 2, PLAN y TASKS aprobados. Desarrollo manual guiado con autonomía documental.

## Lectura previa

Leer README.md y los documentos globales de docs/. Antes de redactar una feature, consultar las referencias originales de SDMD:

- [GENERIC_RULES.md](https://github.com/ArisGuimera/Curso-SDD-Mobile/blob/main/docs/GENERIC_RULES.md)
- [MOBILE_GUIDELINES.md](https://github.com/ArisGuimera/Curso-SDD-Mobile/blob/main/docs/MOBILE_GUIDELINES.md)
- [SPEC_TEMPLATE.md](https://github.com/ArisGuimera/Curso-SDD-Mobile/blob/main/docs/SPEC_TEMPLATE.md)
- [PLAN_TEMPLATE.md](https://github.com/ArisGuimera/Curso-SDD-Mobile/blob/main/docs/PLAN_TEMPLATE.md)
- [PROMPTS.md](https://github.com/ArisGuimera/Curso-SDD-Mobile/blob/main/docs/PROMPTS.md)

El proyecto no es una copia de la app de ejemplo. Adoptar la metodología, no asumir que sus rutas, versiones, comandos o dependencias existen aquí.

## Flujo obligatorio

1. Discovery → SPEC → PLAN → TASKS → Implementación → Validación.
2. Redactar la SPEC con RF y CA observables. Esperar aprobación explícita para pasar a PLAN y la aprobación del PLAN para derivar TASKS.
3. Tras aprobar TASKS, guiar la implementación manual y validar cada paso antes de avanzar. Registrar los resultados reales.
4. Si surge un hueco que cambia el comportamiento o alcance, actualizar y aprobar la SPEC afectada antes de continuar esa parte.

## Autonomía documental permanente

- Crear, modificar y mantener directamente la documentación Markdown del proyecto, incluidos AGENTS.md, README.md, docs/ y los registros de evidencias. Comunicar los cambios de forma breve.
- Respetar las aprobaciones de cada etapa, los requisitos, el alcance y las decisiones aprobadas. Resolver detalles técnicos menores coherentes con la arquitectura y documentar su justificación. Consultar decisiones relevantes de producto, arquitectura o comportamiento.
- Registrar evidencia observada, declarada, fallida, pendiente o bloqueada. El estado aprobado de un documento es independiente del estado de ejecución.

## Restricciones

- MyHome: Android nativo, Kotlin y Compose, minSdk 29; español preparado para traducciones; temas claro/oscuro/sistema y elección de colores propios/dinámicos. Acceso local inicial sin cuenta. Coste recurrente 0 €. No habilitar facturación ni servicios de pago.
- Datos locales y sincronización; fotos de tickets nunca a la nube. Eliminar únicamente copias temporales propias tras guardado local correcto o cancelación; no borrar originales del usuario.
- No inventar precios, cobertura de APIs, cantidades, caducidades reales ni resultados de pruebas.
- Respetar las decisiones confirmadas y distinguir las propuestas y pendientes. No ampliar alcance por iniciativa propia.
- No almacenar secretos en el repositorio ni registrar datos personales en logs. Aplicar separación de cuentas y reglas de acceso cuando se implemente sincronización.
- Verificar versiones y comandos de Gradle cuando exista el proyecto. No afirmar que una comprobación se ejecutó si no se observó su resultado.

## Sistema de diseño

- Antes de planificar, implementar o revisar una pantalla, consultar `docs/design/DESIGN.md` y la referencia de la feature si existe.
- Aplicar los roles semánticos, tipografía, espaciado, formas, iconografía y componentes documentados con Jetpack Compose y Material 3. Mantener el tema claro, oscuro y automático y la selección independiente de colores propios o dinámicos.
- Los exportes HTML son referencias. La app usa recursos locales y UI nativa. Documentar adaptaciones para accesibilidad y ancho. La SPEC gobierna el comportamiento y las etapas SDMD.

## Recursos de texto Android

- Escribir todos los identificadores en inglés y en `snake_case`. Usar `<feature>_<component>_<purpose>` cuando corresponda. Elegir nombres semánticos, descriptivos y consistentes. Evitar nombres genéricos como `text1`, `button_text` o `title2`.
- Mantener los textos visibles y las descripciones de accesibilidad en recursos Android. En Compose, usar `stringResource` o `pluralStringResource` según corresponda. Los valores iniciales se escriben en español.
- Reutilizar por significado y mantener separados los conceptos que puedan evolucionar de forma independiente. Usar argumentos de formato y `plurals` para frases traducibles. Agrupar recursos por funcionalidad con comentarios.
- Aplicar los prefijos, sufijos y ejemplos aprobados de [TEXT_RESOURCES.md](docs/TEXT_RESOURCES.md) en todas las funcionalidades. Al guiar una pantalla, comprobar primero los recursos disponibles, proporcionar los identificadores exactos y respetar los ya establecidos. Revisar la convención en los cambios de código y documentar nuevos dominios.

## Modo obligatorio: mentor y revisor

- Leer `docs/MENTOR_WORKFLOW.md` antes de guiar la implementación e inspeccionar el estado real del proyecto.
- Presentar un paso por turno e incluir ID, objetivo, ubicación, instrucciones, justificación, ejemplo si aporta valor, resultado esperado y validación. Adaptar el nivel a un desarrollador Android profesional en Kotlin y Compose.
- Esperar la confirmación del usuario. Revisar archivos y evidencias antes de avanzar. Si hay fallos, indicar archivo y línea cuando se conozcan, impacto, corrección propuesta y comprobación.
- Ejecutar comprobaciones no destructivas, compilaciones, lint y tests cuando sean necesarios y el entorno lo permita. Distinguir resultados observados de resultados declarados y pendientes.
- El agente tiene autonomía permanente para implementar, mantener y corregir las pruebas automatizadas de las tareas aprobadas, ejecutar las pruebas unitarias y mantener sus evidencias. La ejecución de pruebas instrumentadas se rige por las restricciones de la sección siguiente. Si una prueba revela un problema de producción, comunicarlo antes de modificar la aplicación.
- El usuario implementa. La edición de código, Gradle, catálogo, manifiestos o recursos, la instalación o actualización de dependencias, las correcciones y refactorizaciones automáticas y las operaciones de Git que crean commits o ramas o publican cambios requieren autorización expresa y acotada. Volver automáticamente al modo mentor tras esa intervención.
- Actualizar TASKS y la documentación pertinente en cada revisión. Cerrar pasos y CA con evidencia suficiente.
- Antes de guiar el siguiente paso, avisar si el trabajo verificado forma un cambio coherente que conviene guardar en un commit. Indicar el alcance y los cambios ajenos presentes en el índice. El usuario decide y ejecuta el commit. Continuar sin commit cuando no aporte valor.

## Restricciones de validación y uso de herramientas

Estas restricciones prevalecen sobre el procedimiento habitual de validación del proyecto.

- No iniciar, reiniciar ni detener emuladores Android.
- No controlar Android Studio ni otras aplicaciones mediante herramientas de control del ordenador.
- Solicitar autorización expresa del usuario para cada ejecución de pruebas instrumentadas.
- No repetir automáticamente ejecuciones fallidas.
- Si hace falta un emulador, indicar cuál se necesita y esperar a que el usuario lo inicie manualmente.
- Priorizar la revisión de código, la compilación y las pruebas unitarias.
- Agrupar las regresiones completas en puntos de validación acordados y evitar repetirlas tras cada subtarea pequeña.

## Traspaso

Consultar `docs/CODEX_HANDOFF.md` y el roadmap. F001 está cerrada con limitaciones de validación aceptadas. La siguiente tarea técnica aprobada es extraer MyHomeApp y MyHomeNavHost conservando la inyección manual. La migración a Hilt con KSP2 viene después, en un commit independiente.
