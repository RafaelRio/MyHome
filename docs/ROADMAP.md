# Roadmap propuesto

**Estado:** orden para revisión. La prioridad compras y precios sí está confirmada; los IDs y secuencia técnica son propuestas. No fechas ni estimaciones de esfuerzo aprobadas. Cada feature tiene ciclo SDMD independiente.

| Bloque | ID | Feature | Dependencias principales propuestas |
|---|---|---|---|
| Fundamentos | F001 | Base de proyecto y navegación | — |
| Fundamentos | F002 | Autenticación Google | F001 |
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

## Próximo paso

F001 tiene [SPEC revisión 2](features/F001-project-foundation/SPEC.md), [PLAN](features/F001-project-foundation/PLAN.md) y [TASKS](features/F001-project-foundation/TASKS.md) aprobados. Git local inicializado y verificado. La línea base ejecutable se registró en el commit local `75e8c05`. F001-T04.3 y F001-T04.4 cerradas. CA-04 comprobado manualmente por el usuario y verificado después por pruebas UI. La regresión final sigue pendiente. Navegación registrada en `734d114`. F001-T04.5 completada con tres pruebas UI correctas en Android 17. F001-T04.6 verificó el ciclo de vida del destino en Android 17. La regresión integrada y el arranque en API 29 siguen pendientes. Prueba de ciclo de vida registrada en `5082c06`. Modelo y dependencia Preferences DataStore 1.2.1 verificados. Lectura de preferencias verificada con siete pruebas unitarias. Las escrituras por campo se verificaron con pruebas unitarias. F001-T05.5 verificó la reapertura del archivo con DataStore real. Revisar el commit de persistencia antes de F001-T06.1.
