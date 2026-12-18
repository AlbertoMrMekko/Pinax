# Instrucciones para implementar Pinax

- Leer `DESIGN_DOCUMENT.md` antes de implementar o modificar funcionalidades. Sus decisiones confirmadas son el contrato del producto.
- El documento está cerrado como base inicial, pero sigue vivo durante el desarrollo. Los pendientes no son requisitos aprobados.
- Consultar al propietario ante dudas, inconsistencias o cualquier propuesta de apartarse del contrato, aunque se considere una mejora. No implementar esa desviación sin acuerdo.
- Registrar las decisiones técnicas que el contrato no concrete en `IMPLEMENTATION_NOTES.md` y explicarlas al usuario. Las decisiones rutinarias compatibles con el contrato pueden ejecutarse; los pendientes requieren consulta antes de implementar la parte afectada.
- Trabajar por etapas verificables. Informar de los cambios, las comprobaciones realizadas y sus límites; no afirmar que algo compila o funciona sin haberlo comprobado.
- Mantener Kotlin, Compose, MVVM, Repository e inyección manual y las versiones acordadas. No añadir funcionalidades al alcance por iniciativa propia.
- Mantener claves, contraseñas, rutas locales y herramientas descargadas fuera de Git.
- Añadir al staging con `git add` los cambios que deban compartirse en el repositorio. El propietario revisará los cambios y hará el commit.

## Comprobaciones

- Compilación y análisis estático: `gradlew.bat :app:assembleDebug :app:lintDebug`.
- Pruebas locales: `gradlew.bat :app:testDebugUnitTest`.
- Pruebas en dispositivo/emulador: `gradlew.bat :app:connectedDebugAndroidTest` cuando exista un dispositivo disponible.
- Usar JDK 17. El entorno local y los resultados de esta primera fase se documentan en `IMPLEMENTATION_NOTES.md`.
