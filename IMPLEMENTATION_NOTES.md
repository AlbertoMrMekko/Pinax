# Preparación de Pinax

Fecha: 9 de diciembre de 2026.

## Alcance de la primera fase

Crear el proyecto Android y verificar su compilación y arranque antes de implementar los flujos funcionales. `DESIGN_DOCUMENT.md` sigue siendo el contrato de producto; este archivo registra decisiones de implementación y resultados, sin sustituirlo.

## Decisiones no concretadas en el contrato

- Un módulo Android `app`, con archivos Gradle Kotlin DSL y catálogo `gradle/libs.versions.toml`. Es suficiente para este MVP y centraliza las versiones; la separación por capas se hará dentro del módulo.
- Kotlin integrado de AGP 9, con el plugin de Compose 2.4.21 para seleccionar la versión acordada de Kotlin. No se aplica el plugin antiguo `kotlin-android`.
- Activity Compose 1.13.0 como integración entre Activity y Compose, versión estable consultada en la documentación oficial. Material 3 se resuelve mediante el BOM acordado.
- `versionCode = 1`, `versionName = 0.1.0` para esta base de desarrollo. La numeración de distribución se revisará al preparar el primer APK de release.
- Pantalla provisional con el texto «Colecciones» y colores oscuros predeterminados de Material 3. No constituye el diseño final ni concreta la paleta pendiente de etiquetas.
- JDK Temurin 17 y SDK locales en `.tools`, excluidos de Git, con autorización del propietario para instalar herramientas. No se modifica el Java global ni el Java integrado de Android Studio.
- Build Tools 36.0.0, versión predeterminada documentada para AGP 9.3. Se instaló inicialmente la plataforma Android 37.0; tras detectar la incompatibilidad del BOM, el propietario aprobó cambiar `compileSdk` a 37.1 manteniendo `targetSdk = 37` y `minSdk = 26`. El contrato se ha actualizado con ese acuerdo.
- Caché de Gradle local en `.tools/gradle-home`, para evitar depender de escrituras fuera del proyecto en este entorno.
- Prueba de arranque en móvil físico por USB, elegida por el propietario; no se instala emulador.
- Los archivos de instrucciones y notas son Markdown en el repositorio para que viajen con el código. Los pendientes del contrato se consultarán antes de implementar las partes afectadas.

## Entorno local

- Android Studio instalado en `C:\Program Files\Android\Android Studio`; incluye Java 25. Para compilar este proyecto se utiliza el JDK 17 separado.
- SDK: `.tools/android-sdk`, indicado en `local.properties` (no versionado).
- JDK: `.tools/jdk-17.0.21.1+2` (no versionado).
- Gradle Wrapper 9.6.1 versionado. Distribución descargada y SHA-256 comprobado: `9c0f7faeeb306cb14e4279a3e084ca6b596894089a0638e68a07c945a32c9e14`.
- Para Android Studio, abrir la raíz del proyecto y seleccionar el JDK 17 de `.tools` como Gradle JDK.
- Para terminal PowerShell: `./scripts/gradle-local.ps1 :app:assembleDebug :app:lintDebug :app:testDebugUnitTest`.

## Verificación

- Generación del wrapper con Gradle 9.6.1 y JDK 17: correcta.
- Primera compilación: detectó que el BOM Compose 2026.12.00 requiere `compileSdk` 37.1. Se resolvió con la aprobación del propietario y la actualización del contrato.
- `:app:assembleDebug`: correcto. APK en `app/build/outputs/apk/debug/app-debug.apk`.
- `:app:lintDebug`: correcto, sin errores. Quedan avisos de versiones más recientes (se mantienen las acordadas) y de icono de aplicación ausente en esta base provisional. Se corrigió un atributo del tema incompatible con Android 26.
- `:app:testDebugUnitTest`: `NO-SOURCE`; todavía no existen pruebas unitarias ni lógica de negocio. No se afirma cobertura ni pruebas funcionales superadas.
- Arranque en móvil: pendiente. ADB se ejecutó y no detectó dispositivos conectados/autorizados. No se ha instalado el APK en un teléfono.
- Room y KSP están configurados. La generación de un esquema real y la prueba de base de datos se realizarán al introducir el modelo en la siguiente etapa; esta base todavía no declara entidades.

## Referencias consultadas

- [Compatibilidad AGP 9.3](https://developer.android.com/build/releases/agp-9-3-0-release-notes).
- [Kotlin integrado en AGP y selección de su versión](https://developer.android.com/build/migrate-to-built-in-kotlin).
- [Activity](https://developer.android.com/jetpack/androidx/releases/activity).
- [Room 3 y configuración de KSP](https://developer.android.com/jetpack/androidx/releases/room3).
