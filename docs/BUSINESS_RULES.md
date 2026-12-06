# Reglas de negocio

**Estado:** borrador. C = decisión confirmada; P = regla propuesta para revisión y posterior SPEC.

| ID | Estado | Regla |
|---|---|---|
| RN-01 | C | Añadir un duplicado acumula cantidades compatibles; equivalencia exacta y unidades a definir. |
| RN-02 | C | La lista principal permanece; sus completados se archivan y son reutilizables. |
| RN-03 | C | Marcar como comprado incorpora el producto al inventario correspondiente; registrar el ticket puede ocurrir después. |
| RN-04 | P | Conciliar marcado y ticket sin duplicar existencias; guardar cambios relacionados de forma atómica en local. |
| RN-05 | P | Un precio nuevo no sobrescribe el histórico. Mostrar fecha, ámbito y procedencia. |
| RN-06 | P | Precio desconocido no equivale a cero. Cesta incompleta no compite como completa; identificar faltantes y subtotal conocido. |
| RN-07 | C | La antigüedad máxima es configurable y la inclusión de precios antiguos es seleccionable. |
| RN-08 | P | No presentar precio histórico como garantizado actual. Una oferta vencida no se aplica como vigente. |
| RN-09 | C | Registrar condiciones de ofertas, cupones y sucursal opcional. |
| RN-10 | P | Una oferta local no se extrapola a otra sucursal sin evidencia; cupón solo si cumple condiciones conocidas. |
| RN-11 | P | Comparar unidades compatibles y distinguir coste proporcional del desembolso real en envases completos. |
| RN-12 | C | Comparar compra en una tienda y combinando tiendas; aplicar umbral mínimo configurable a recomendación de varias. |
| RN-13 | P | Importes monetarios con representación exacta (céntimos o decimal según necesidad), no coma flotante binaria. |
| RN-14 | C | Separar inventario alimentario y doméstico; permitir presencia o cantidades. |
| RN-15 | C | Estimaciones de conservación no se presentan como caducidades reales. |
| RN-16 | P | Una cantidad desconocida no acredita que una receta sea realizable para una cantidad requerida; informar incertidumbre. |
| RN-17 | C | Recalcular disponibilidad de recetas tras cambiar inventario y añadir faltantes a la lista. |
| RN-18 | C | Preparar receta requiere revisar y confirmar cantidades a descontar. |
| RN-19 | C | No crear lotes de comida preparada; diario nutricional independiente del inventario de ingredientes. |
| RN-20 | P | Cocinar no implica consumir todas las raciones; registrar solo lo efectivamente consumido. |
| RN-21 | C | OCR local; tras confirmar y guardar los datos correctamente, eliminar copia temporal; no subir fotos. |
| RN-22 | P | En fallo de guardado, conservar borrador recuperable según política pendiente; en cancelación limpiar temporales propios. |
| RN-23 | P | Datos nutricionales desconocidos se identifican como tales, no se sustituyen por cero. |

## Límites

Las reglas de equivalencia de productos, conciliación parcial, redondeo, conflicto de sincronización, fechas, descuentos complejos y unidades deberán concretarse en la SPEC de su feature. No son implementables de forma inequívoca todavía.
