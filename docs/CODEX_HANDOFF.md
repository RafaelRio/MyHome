# Traspaso de MyHome

1. Abrir la sesión desde la raíz de MyHome con lectura del proyecto y escritura de documentación Markdown. Leer AGENTS.md, README.md y MENTOR_WORKFLOW.md.
2. Consultar SPEC, PLAN y TASKS de la feature activa. Continuar desde el primer paso pendiente y revisar primero el estado real y las evidencias disponibles.
3. Mantener directamente los documentos y el registro de progreso. Respetar las aprobaciones de SDMD y guiar una sola acción manual por turno. Aplicar los límites de implementación de AGENTS.md.

Android Studio ya generó la plantilla Compose en el módulo `:app`. F001 tiene la SPEC revisión 2, el PLAN y TASKS aprobados. La inicialización local de Git y la revisión de exclusiones (F001-T01) están verificadas. Sync y compilación debug verificados. El usuario confirmó el arranque en Android 17 (37.1). La línea base quedó registrada en `75e8c05`. El usuario confirmó el arranque en API 29 con Navigation 3 1.0.1. Las paletas propias están verificadas por revisión y compilación. La tipografía y las formas también están verificadas por revisión y compilación. Inicio quedó revisado y registrado en `28f9d88`. La integración de NavDisplay y la pila en memoria se revisaron y compilaron. F001-T04.4 quedó cerrada tras revisar la transición de vuelta y registrar las pruebas manuales del usuario. La integración de navegación quedó en `734d114`. Las tres pruebas UI de F001-T04.5 se ejecutaron correctamente en Pixel_10 (AVD), Android 17. Decidir el commit de pruebas antes de iniciar F001-T04.6. Consultar [DESIGN.md](design/DESIGN.md).

La documentación del proyecto recoge las decisiones y las evidencias para continuar entre sesiones.
