# Convención de recursos de texto de MyHome

Aplicable a todas las funcionalidades y a los recursos de texto Android. Los
identificadores se escriben en inglés y en `snake_case`. Los valores iniciales
se escriben en español. Usar `<feature>_<component>_<purpose>` cuando el
componente y el propósito ayuden a identificar el concepto. Elegir nombres
semánticos, descriptivos y consistentes. Evitar `text1`, `button_text` y `title2`.

## Prefijos por ámbito

| Prefijo | Ámbito |
| --- | --- |
| `app_` | Información de la aplicación |
| `common_` | Textos comunes y reutilizables |
| `navigation_` | Destinos de navegación |
| `accessibility_` | Textos de accesibilidad |
| `home_` | Inicio |
| `settings_` | Ajustes |
| `auth_` | Autenticación |
| `shopping_` | Compras |
| `food_` | Alimentación |
| `household_` | Hogar |
| `inventory_` | Inventario |
| `recipes_` | Recetas |

Las futuras funcionalidades usan un prefijo coherente con su dominio. Registrar
aquí los nuevos prefijos y respetar los identificadores ya establecidos.

## Sufijos semánticos

Usar un sufijo cuando aclare el propósito del recurso.

| Sufijo | Propósito |
| --- | --- |
| `_title` | Título |
| `_subtitle` | Subtítulo |
| `_description` | Descripción |
| `_label` | Etiqueta |
| `_hint` | Texto de ayuda |
| `_placeholder` | Marcador de posición |
| `_action` | Acción |
| `_message` | Mensaje informativo |
| `_error` | Mensaje de error |
| `_content_description` | Descripción de accesibilidad |

## Reutilización y traducción

- Reutilizar un recurso cuando represente el mismo concepto semántico. Evitar
  duplicidades y mantener recursos separados cuando los conceptos puedan
  evolucionar por separado, aunque el texto actual coincida.
- Guardar los textos visibles y de accesibilidad en recursos. Usar
  `stringResource` y `pluralStringResource` en los Composables según corresponda.
- Para frases traducibles, usar argumentos de formato y recursos `plurals`
  cuando proceda. La frase completa queda disponible para traducir y reordenar.
- Agrupar los recursos de `strings.xml` por funcionalidad mediante comentarios.
- Antes de guiar una pantalla, revisar los recursos existentes y dar los
  identificadores exactos que usará. En revisión de código, comprobar nombres,
  reutilización, formato, agrupación y uso de recursos en la interfaz.

## Ejemplos aprobados

- `app_name`
- `common_settings`
- `common_not_available`
- `navigation_home`
- `navigation_shopping`
- `navigation_food`
- `navigation_household`
- `home_title`
- `home_welcome_title`
- `home_welcome_description`
- `home_areas_title`
- `home_shopping_description`
- `home_food_description`
- `home_household_description`
- `accessibility_main_navigation`
