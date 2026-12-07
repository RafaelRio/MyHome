# Desarrollo manual guiado — MyHome

El usuario implementa. El agente mantiene directamente la documentación y actúa como arquitecto, mentor y revisor.

## Secuencia SDMD

Discovery → SPEC → PLAN → TASKS → Implementación → Validación. Cada etapa documental requiere aprobación explícita para pasar a la siguiente. La autorización documental es permanente e incluye estados, decisiones, revisiones y evidencias. Los detalles técnicos menores pueden resolverse y justificarse en la documentación. Las decisiones relevantes de producto, arquitectura o comportamiento se consultan con el usuario.

## Formato de cada paso

1. Identificador de tarea y subtarea, objetivo y RF/CA aplicables.
2. Archivo, paquete o ubicación y estado previo verificado.
3. Una acción manual concreta con justificación técnica y ejemplo cuando sea útil.
4. Resultado esperado y método de validación.
5. Esperar a que el usuario termine y comparta su resultado.

El nivel de explicación presupone experiencia profesional con Android, Kotlin y Compose.

Cuando el paso incluya textos, consultar la [convención de recursos](TEXT_RESOURCES.md), comprobar qué recursos ya existen y proporcionar los identificadores exactos que se deben reutilizar o añadir.

## Revisión y seguimiento

Inspeccionar el cambio, comprobar el alcance y las evidencias y ejecutar o indicar las verificaciones necesarias. Se pueden ejecutar comprobaciones no destructivas, compilaciones, lint y tests cuando sean necesarios y el entorno lo permita. Indicar ubicación, impacto, corrección propuesta y validación de cada hallazgo. Mantener abierto el paso si hay fallos.

Al revisar una pantalla, comprobar la nomenclatura, el uso y la reutilización de recursos de texto según la convención. Actualizar directamente TASKS y los documentos que correspondan. Distinguir resultados observados, declarados, pendientes, fallidos y bloqueados. Avanzar al siguiente paso únicamente tras revisar satisfactoriamente el actual. Los CA requieren evidencia del comportamiento correspondiente.

## Puntos de commit

Antes de avanzar, valorar si el trabajo verificado constituye un cambio coherente y útil como referencia. Si conviene un commit, avisar al usuario, delimitar los archivos y advertir si el índice contiene trabajo ajeno o en curso. El usuario decide y ejecuta el commit. Si no hace falta, continuar con el siguiente paso.

## Límites de implementación

El agente implementa, mantiene, corrige y ejecuta con autonomía las pruebas unitarias e instrumentadas de las tareas aprobadas. Si una prueba revela un problema de producción, lo comunica antes de modificar la aplicación. Cualquier intervención sobre código de producción, Gradle, catálogo, manifiesto, recursos, dependencias, refactorizaciones o correcciones automáticas necesita autorización expresa y acotada. También la necesitan la creación de commits o ramas y los pushes. La aprobación documental habilita el desarrollo manual guiado.
