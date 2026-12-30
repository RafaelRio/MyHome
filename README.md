# MyHome

Aplicación Android personal de gestión doméstica, compras, alimentación y organización.

**Estado:** F001 cerrada con limitaciones de validación aceptadas. Extracción de la raíz y migración a Hilt con KSP2 completadas. F002 en configuración inicial de Firebase.

## Documentación

- [Visión](docs/PRODUCT_VISION.md)
- [Requisitos globales](docs/PRODUCT_REQUIREMENTS.md)
- [Reglas de negocio](docs/BUSINESS_RULES.md)
- [Arquitectura propuesta](docs/ARCHITECTURE.md)
- [Glosario](docs/GLOSSARY.md)
- [Roadmap](docs/ROADMAP.md)
- [Decisiones pendientes](docs/OPEN_DECISIONS.md)
- [Instrucciones para agentes](AGENTS.md)
- [Modo mentor y revisor](docs/MENTOR_WORKFLOW.md)

- [F001 — SPEC aprobada](docs/features/F001-project-foundation/SPEC.md)

- [Sistema de diseño de MyHome](docs/design/DESIGN.md)

## Compilar desde un checkout nuevo

1. Abre el proyecto en Android Studio y prepara el SDK Android 37 y el daemon de Gradle con Java 25. Usa el wrapper del repositorio.
2. En la consola de Firebase, abre el proyecto **MyHome** en **Spark**, sin facturación. Solicita acceso al proyecto si tu cuenta aún no lo tiene.
3. En **Configuración del proyecto → General → Tus aplicaciones**, selecciona la app Android `com.rafario.myhome`. Para probar el inicio de sesión desde una nueva firma debug, consulta `./gradlew :app:signingReport` y registra su SHA-1 en esa app si todavía no figura. El proveedor Google debe estar habilitado en Firebase Authentication.
4. Descarga el `google-services.json` de esa app después de habilitar Google y colócalo en `app/google-services.json`. Usa un archivo suministrado por el entorno y mantenlo fuera de Git. La configuración actual usa el proyecto MyHome en Spark, con un único módulo `:app`.
5. Sincroniza Gradle en Android Studio y ejecuta `./gradlew :app:processDebugGoogleServices :app:assembleDebug`. El procesamiento debe generar `default_web_client_id` a partir del cliente OAuth web incluido en el JSON. Comprueba la presencia del recurso sin copiar el contenido del archivo generado a logs o incidencias.

[Configuración de Firebase para Android](https://firebase.google.com/docs/android/setup) · [Autenticación con Google](https://firebase.google.com/docs/auth/android/google-signin)

## Metodología

SDMD (Spec-Driven Mobile Development), según [Curso-SDD-Mobile de AristiDevs](https://github.com/ArisGuimera/Curso-SDD-Mobile). Cada feature tendrá `SPEC.md`, `PLAN.md` y `TASKS.md` en `docs/features/<feature>/`. Las plantillas originales no se incluyen en este paquete; sus enlaces están en AGENTS.md.

- [F001 — PLAN aprobado](docs/features/F001-project-foundation/PLAN.md)
- [F001 — TASKS aprobadas](docs/features/F001-project-foundation/TASKS.md)
- [Traspaso de MyHome](docs/CODEX_HANDOFF.md)
