# Decisiones pendientes

No bloquean todas las features a la vez. Resolver cada punto antes de aprobar la SPEC/PLAN afectada. Las recomendaciones no son decisiones del cliente.

| ID | Área | Pregunta o decisión |
|---|---|---|
| D-01 | Identidad | MyHome y minSdk 29 confirmados. Para F001 se aprueban `com.rafario.myhome`, compileSdk 37 y targetSdk 37 según el PLAN. |
| D-02 | Acceso | Resuelto para F002 en la [SPEC aprobada](features/F002-google-authentication/SPEC.md). La asociación de datos de negocio, la eliminación de cuenta y la revocación del acceso a Google quedan para tareas posteriores. |
| D-03 | Sync | Proveedor definitivo, política de restauración, conflictos concurrentes, borrados y sincronización en varios dispositivos. |
| D-04 | Precios | Antigüedad y ahorro mínimos predeterminados; desempates; precio normal vs promociones y sucursales. |
| D-05 | Productos | Equivalencia de variantes, conversiones, unidades, productos de peso variable y duplicados. |
| D-06 | Compras | Compras parciales, deshacer marcado, conciliación de ticket, edición tras consumo y prevención de duplicados. |
| D-07 | Inventario | Cantidad desconocida, lotes, ubicaciones, consumo manual, fechas y fuentes fiables de conservación. |
| D-08 | Recetas | Proveedores, licencia y cuota, umbral casi disponible, ingredientes opcionales, sustituciones, edición manual y comportamiento offline. |
| D-09 | Nutrición | Unidades, cálculo por ración, objetivos, edición, datos desconocidos y privacidad. |
| D-10 | Temporizadores | Simultaneidad, avisos previos, pausa, cancelación, sonido/vibración, restauración y qué dispositivo notifica. |
| D-11 | Tareas | Recurrencias, vencimientos, aplazamiento y guía de lavado. |
| D-12 | Infraestructura | Verificar versiones, cuotas y compatibilidad; estrategia de exportación, backups y protección de datos. |
| D-13 | UX | Resuelto para F001: tema automático y colores propios iniciales; Inicio, Compras, Alimentación y Hogar visibles con secciones futuras no disponibles; colores dinámicos deshabilitados con explicación sin soporte; alcance y comportamientos aceptados. |
| D-14 | OCR | Borrador recuperable, reglas de limpieza de temporales tras interrupción y conciliación de tickets. |

La plantilla Android ya está creada. Firebase y la estrategia global de copias y transferencia quedan para fases posteriores.

F001: SPEC revisión 2 aprobada el 05/12/2026. PLAN y TASKS aprobados el 06/12/2026. La versión concreta de Navigation 3 queda sujeta a la comprobación de compatibilidad prevista en TASKS.
