# Requisitos globales

**Estado:** borrador para revisión. IDs RG estables de producto; las futuras SPEC usarán RF/CA propios y trazabilidad a RG. C = confirmado en entrevistas; P = propuesta, no aprobada. Los detalles no resueltos se recogen en OPEN_DECISIONS.md.

| ID | Estado | Requisito |
|---|---|---|
| RG-01 | C | Android nativo con Kotlin y Jetpack Compose. |
| RG-02 | C | Uso personal y portfolio; coste recurrente 0 €. |
| RG-03 | C | Inicio de sesión con Google; almacenamiento local y sincronización en nube de datos salvo fotografías. |
| RG-04 | C | Diseño minimalista, moderno y personalizado. |
| RG-05 | C | Varias listas de compra y una principal permanente. |
| RG-06 | C | Catálogo inicial, creación manual de productos y búsqueda por código de barras. |
| RG-07 | C | Catálogo inicial de Mercadona, Aldi, Consum, Plusfresc, Lidl, Carrefour, Bonpreu / Esclat, BonÀrea y Alcampo; sucursal opcional. |
| RG-08 | C | Aumentar cantidad al añadir un producto duplicado si es compatible. |
| RG-09 | C | Marcar productos comprados y registrar la compra al finalizar; archivar completados de lista permanente y permitir volver a añadirlos. |
| RG-10 | C | Registrar manualmente precios, cantidades y datos de tickets. |
| RG-11 | C | Conservar histórico de compras y estadísticas mensuales de gasto en supermercados. |
| RG-12 | C | Registrar ofertas utilizadas o futuras, cupones y condiciones, incluyendo fidelización. |
| RG-13 | C | Comparar por supermercado y combinando tiendas; mostrar desglose por artículo de lista. |
| RG-14 | C | Configurar antigüedad máxima del precio y permitir incluir/excluir precios antiguos. |
| RG-15 | C | Mostrar cestas incompletas e identificar productos sin precio. |
| RG-16 | C | Configurar ahorro mínimo para recomendar visitar varias tiendas. |
| RG-17 | C | Escanear tickets, extraer datos localmente, revisarlos y conservar solo datos confirmados; desechar copia temporal de imagen. |
| RG-18 | C | Incorporar productos comprados al inventario, separando alimentos y productos domésticos. |
| RG-19 | C | Inventario con control simple de presencia o cantidades detalladas. |
| RG-20 | C | Sugerir fechas orientativas de conservación editables, diferenciadas de caducidad real. |
| RG-21 | C | Recetas en catálogo inicial, propias y remotas; preferiblemente español, admitir otros idiomas. |
| RG-22 | C | Importar recetas mediante proveedores compatibles y enlaces, con edición manual si falla extracción. |
| RG-23 | C | Mostrar recetas disponibles, casi disponibles y de descubrimiento; recalcular al cambiar inventario. |
| RG-24 | C | Identificar ingredientes faltantes y permitir añadirlos a lista de compra. |
| RG-25 | C | Mostrar cantidades a descontar al preparar una receta y pedir confirmación. |
| RG-26 | C | No gestionar inventario de tuppers ni comida preparada. |
| RG-27 | C | Registrar comidas, calorías y nutrientes; objetivos diarios configurables. |
| RG-28 | C | Planificación manual y propuestas de menú semanal; generar lista de ingredientes necesarios. |
| RG-29 | C | Temporizadores domésticos con aviso al finalizar fuera de la app, sujeto a restricciones del sistema. |
| RG-30 | C | Tareas y recordatorios domésticos; guía de lavado de ropa. |
| RG-31 | P | Dashboard con accesos rápidos, resumen de precios, tareas y temporizadores. |
| RG-32 | P | Programas guardados, varios temporizadores simultáneos, avisos previos y notificaciones accionables. |
| RG-33 | P | Widgets, estimaciones de coste por receta, priorización por caducidad y estadísticas de ahorro. |
| RG-34 | P | Detección de tickets duplicados, conciliación de compra e inventario y deshacer acciones accidentales. |
| RG-35 | P | Operaciones locales sin conexión, reintentos de sincronización y recuperación de datos. |
| RG-36 | P | Ajustar ingredientes por raciones sin crear inventario de comida preparada. |
| RG-37 | C | Nombre MyHome; compatibilidad desde Android 10 (API 29). |
| RG-38 | C | Temas claro, oscuro y automático; por defecto automático y colores propios. Opción de colores dinámicos cuando sean compatibles; deshabilitada con explicación y colores propios efectivos cuando no lo sean. |
| RG-39 | C | Primer acceso local sin registro obligatorio; inicio de sesión Google posterior. |
| RG-40 | C | Español inicialmente, preparado para traducciones. |
| RG-41 | C | Navegación base con Inicio, Compras, Alimentación y Hogar; identificar las secciones aún no disponibles y ofrecer Ajustes desde Inicio. |

## Trazabilidad de prioridades

RG-05 a RG-16 son el núcleo de la primera versión funcional. RG-18 a RG-28 forman el ciclo de alimentación; RG-29 y RG-30 son funcionalidades domésticas independientes. Los fundamentos técnicos deben habilitar los requisitos sin implementar anticipadamente toda la aplicación.
