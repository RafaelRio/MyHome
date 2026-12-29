# SPEC: F002 — Autenticación con Google

**Estado:** Aprobada <!-- Borrador | En revisión | Aprobada -->

<!-- PARA LA PERSONA
SPEC.md define qué debe cumplirse; PLAN.md desarrolla cómo implementarlo;
TASKS.md organiza los pasos de ejecución.
-->

<!-- PARA EL AGENTE
Distingue propuestas de decisiones confirmadas. Resuelve con la persona los
pendientes de alcance antes de solicitar aprobación. No implementes durante
la redacción de la SPEC.
-->

**Aprobación:** aprobación formal del usuario registrada el 24/12/2026.

## Qué construimos y para quién

El usuario de MyHome podrá iniciar sesión con Google después de empezar a utilizar la aplicación en local. Esta funcionalidad establece la identidad necesaria para las futuras operaciones asociadas a una cuenta.

## Situación actual

MyHome abre Inicio sin cuenta, admite la navegación entre Inicio y Ajustes y conserva las preferencias de apariencia en el dispositivo. F001 está cerrada con sus limitaciones de validación aceptadas. La extracción de la raíz y el host de navegación y la migración a Hilt con KSP2 están cerradas.

## Dentro del alcance

- **RF-01.** Inicio y Ajustes permanecen disponibles con o sin sesión, incluso durante la restauración, sin conexión o tras un fallo. RG-39.
- **RF-02.** Ajustes incluye la sección Cuenta antes de Apariencia. El inicio de sesión con Google se inicia por una acción explícita. Al completarlo, el usuario permanece en Ajustes. RG-03, RG-39.
- **RF-03.** Cuenta muestra el nombre, el correo y la foto de Google de la sesión actual. Omite nombre o correo ausentes. Si falta la foto o falla su carga, muestra las iniciales del nombre. Si falta el nombre, usa la inicial del correo. Si faltan ambos, muestra un icono de cuenta.
- **RF-04.** Se puede cerrar sesión y elegir otra cuenta al iniciar sesión de nuevo. La navegación y las preferencias de apariencia de F001 se conservan.
- **RF-05.** Al reabrir, MyHome restaura la sesión reconocida por Firebase. Sin conexión, muestra la última identidad conocida si existe una sesión persistida para esa identidad.
- **RF-06.** Cancelar devuelve a Ajustes sin mostrar un error. La falta de conexión y los errores de autenticación muestran mensajes comprensibles y permiten reintentar. El proveedor incompatible tiene un aviso explicativo sin reintento en el propio aviso. En todos los casos permanece disponible el uso local.
- **RF-07.** Mantener coste recurrente de infraestructura de 0 €, sin habilitar facturación. Mantener minSdk 29 y textos en español preparados para traducción.

## Fuera del alcance

La eliminación de cuenta, la revocación del acceso a Google y la asociación de datos de negocio se aplazan a tareas posteriores. La persistencia y sincronización base corresponden a F003 según el roadmap. Las fotos de tickets permanecen locales.

## Criterios de aceptación

| ID | Requisito | Comportamiento observable |
|---|---|---|
| CA-01 | RF-01 | Con una instalación sin sesión, incluso sin red, se puede llegar a Inicio y abrir Ajustes sin que aparezca automáticamente el selector de Google. Durante la restauración y ante un fallo siguen disponibles ambos destinos. |
| CA-02 | RF-02 | En Ajustes, Cuenta precede a Apariencia. Al activar el acceso con Google y completarlo, Ajustes permanece visible y Cuenta refleja la sesión resultante. |
| CA-03 | RF-04 | Las preferencias de tema y fuente de color se mantienen al iniciar sesión, cerrar sesión, iniciar con otra cuenta y volver a abrir la app. Inicio y Ajustes siguen accesibles. |
| CA-04 | RF-07 | Se verifica en la consola que el proyecto de autenticación usa Spark sin cuenta de facturación vinculada. La app conserva el acceso local desde API 29. |
| CA-05 | RF-03 | Con un perfil que aporta nombre, correo y foto disponible, Cuenta muestra los tres. Si la foto falta o no se puede cargar, usa las iniciales del nombre, la inicial del correo si falta el nombre o un icono de cuenta si faltan ambos. Los datos ausentes se omiten. |
| CA-06 | RF-04 | Tras cerrar sesión, Cuenta vuelve al estado sin sesión y deja de mostrar la identidad anterior. Un nuevo inicio permite elegir otra cuenta y muestra únicamente la identidad de la sesión resultante. |
| CA-07 | RF-05 | Tras reabrir con una sesión que Firebase reconoce, Cuenta muestra su identidad. Al reabrir sin red con la sesión persistida y una identidad conocida para ella, muestra esa identidad. Tras cerrar sesión y reabrir sin red, la identidad anterior no aparece. |
| CA-08 | RF-06 | Cancelar vuelve a Ajustes sin error. Sin conexión se muestra un mensaje específico y reintento. Un fallo de autenticación muestra un mensaje comprensible y reintento. Un proveedor incompatible muestra una explicación sin acción de reintento en el aviso. Inicio y Ajustes siguen disponibles en los cuatro casos. |

## Restricciones y comprobaciones para el PLAN

Conservar la arquitectura actual con Hilt, KSP2 y Navigation 3. La combinación prevista es Credential Manager con el proveedor de Google Play services y Firebase Authentication con el proveedor Google. Firebase documenta el intercambio del ID token de Google por una sesión, el registro de la huella SHA-1 y el archivo de configuración actualizado. Android documenta la limpieza del estado del proveedor al cerrar sesión. Las versiones estables, las variantes, las firmas, el proyecto Spark y la matriz de pruebas con y sin servicios de Google quedan por verificar al planificar. Spark incluye el acceso social sin facturación, sujeto a sus límites.

Fuentes oficiales: [Firebase Authentication para Android](https://firebase.google.com/docs/auth/android/google-signin), [Credential Manager](https://developer.android.com/identity/sign-in/credential-manager-siwg-implementation), [plan Spark](https://firebase.google.com/docs/projects/billing/firebase-pricing-plans) y [límites de autenticación](https://firebase.google.com/docs/auth/limits).
