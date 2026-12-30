# Preparación de Pinax

Fecha: 9 de diciembre de 2026.

La [revisión de Pinax 1.0.0](#revisión-del-contrato-de-pinax-100) recoge el estado del contrato y las comprobaciones de esta versión.

## Pendientes iniciales para continuar el desarrollo

Lista señalada por el propietario para retomar en una conversación posterior:

- Implementar la importación de datos conforme al contrato, incluida la sustitución transaccional confirmada y la reconstrucción de IDs, relaciones y orden.
- Probar conjuntamente exportación e importación, incluida la restauración completa y los casos de error y cancelación.
- Definir los colores finales y sus tonos en los modos claro y oscuro; la paleta actual fue elegida inicialmente por delegación y es revisable.
- Completar los tests de la aplicación, incluida la medición de cobertura exigida por el contrato.
- Rediseñar la interfaz visual de la aplicación.
- Revisar el documento de diseño para identificar funcionalidades pendientes y comprobar los criterios de aceptación.
- Identificar y tratar otras tareas que aún no estén definidas.

La exportación está implementada: las últimas comprobaciones registradas incluyen 8 pruebas locales y 24 instrumentadas de exportación, repositorio y tema. Sigue pendiente probar manualmente la selección de un destino y la escritura mediante un proveedor de documentos real. Las pruebas visuales automatizadas se han visto bloqueadas por MIUI; el propietario prefiere que no se insista con las que el dispositivo bloquee y que se le indiquen para posible comprobación manual. También se aplazó la validación exhaustiva de pictogramas.

El propietario pide autorización antes de acceder al teléfono y antes de modificar el documento de diseño. Los cambios que deban compartirse se añaden al staging sin pedir permiso adicional; el propietario revisa y realiza el commit.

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

## Persistencia inicial — 18 de diciembre de 2026

- Se incorpora el esquema Room 1 exportado, con las cinco tablas, cascadas y clave foránea compuesta acordadas. La inspección del JSON generado confirma `AUTOINCREMENT` en las cuatro entidades principales.
- Además de los dos índices explícitos del contrato original, se declararon índices no únicos en `tag_types(collection_id)`, `tags(tag_type_id)` e `item_tags(tag_id, tag_type_id)` para facilitar accesos por claves foráneas y cascadas. Se han documentado en el contrato a petición del propietario; no se ha medido su rendimiento.
- La revisión del modelo confirmó las cinco tablas, sus campos, claves foráneas e índices frente al contrato. Por decisión del propietario, el atributo y la columna de etiqueta se llaman `color`. Se mantiene el esquema inicial en versión 1: la base aún no está publicada ni conectada a la interfaz, y las pruebas previas solo utilizaron bases en memoria. Si se hubiera creado por otros medios una base persistente anterior, no existe migración para ella.
- Tras unificar el nombre de la columna, el esquema de Room se regeneró y `assembleDebug` y `lintDebug` finalizaron correctamente; `testDebugUnitTest` sigue sin fuentes. Las 3 pruebas instrumentadas pasaron en Android 13, incluida la comprobación de lectura y escritura de los colores.
- Tras corregir el nombre, `:app:assembleDebug` y `:app:lintDebug` terminaron correctamente con JDK 17; las pruebas locales siguen en `NO-SOURCE`. Un primer intento de repetir las instrumentadas fue rechazado por el teléfono (`INSTALL_FAILED_USER_RESTRICTED`); tras autorizar la instalación se repitieron correctamente las 3 pruebas.
- El repositorio encapsula las escrituras mediante transacciones de Room 3. Tras la aclaración del propietario, guardar la edición aplica conjuntamente los cambios y las etiquetas retiradas; las etiquetas conservadas mantienen su identidad y asociaciones. Las prioridades y las posiciones se asignan desde uno, recalculando las posiciones cuando cambia el orden.
- El propietario delegó la elección de la paleta inicial: sus identificadores y valores por tema se han registrado en el contrato. La comprobación de colores usa esos identificadores; todavía no se han aplicado ni probado visualmente.
- La normalización se calcula en memoria, conserva la virgulilla de la ñ y los espacios interiores. La exclusión de pictogramas basada en la categoría Unicode `OTHER_SYMBOL` es una primera aproximación y necesita pruebas y revisión para secuencias de emoji.
- Las reglas comunes de nombres se han extraído a `NameRules` para probarlas localmente; se mantiene la misma normalización. Además se rechazan el selector de presentación emoji y el marcador de tecla combinante, que permitían secuencias como 1️⃣. No se garantiza aún la identificación exhaustiva de pictogramas ni se ha determinado una lista completa de caracteres permitidos.
- Se incorpora JUnit 4.13.2 para pruebas locales. Con JDK 17 se han completado `assembleDebug`, `lintDebug` y 2 pruebas de `testDebugUnitTest`. Se han ejecutado directamente mediante el AndroidJUnitRunner 9 pruebas instrumentadas en Android 13: normalización y ámbitos de unicidad, restricciones SQLite, cascadas, no reutilización de IDs tras borrado, reversión tras escrituras y ordenación lexicográfica. El intento mediante `connectedDebugAndroidTest` no pudo instalar el APK por `INSTALL_FAILED_USER_RESTRICTED`; se instalaron los APK mediante ADB y se ejecutó el mismo paquete de pruebas directamente. No se ha medido aún cobertura global, ni probado la importación/exportación pendiente.

## Flujo inicial de colecciones

- Exportación JSON versión 1: el propietario ha aprobado el esquema y el contrato lo recoge como definitivo. Un exportador dedicado toma la instantánea completa mediante una transacción de lectura de Room, genera JSON UTF-8 y conserva los IDs y prioridades de origen. Se utiliza Gson 2.10.1, disponible en la caché local, para escribir JSON y poder comprobar la serialización en pruebas locales sin dispositivo; no se modifican las versiones previamente acordadas. Se propone un nombre con la fecha UTC y se utiliza el selector de documentos para elegir el destino. La instantánea preparada se mantiene temporalmente en el ViewModel mientras se elige el archivo; si el proceso se destruye durante la selección, no se puede recuperar y se comunica un error para que se reintente. La importación sigue pendiente.
- Verificación de exportación con JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (8 pruebas, incluidas 2 de serialización) y `assembleDebugAndroidTest` correctos. Las pruebas locales verifican el esquema, fecha, nombres con caracteres especiales, asociaciones, IDs de 64 bits, ausencia de `position` y listas vacías. Se han preparado pruebas instrumentadas para la instantánea Room, escritura, cancelación y errores, pero no se han ejecutado por decisión del propietario de posponer las pruebas en teléfono; tampoco se ha probado visualmente el selector ni la escritura en un proveedor de documentos.
- Verificación posterior en teléfono autorizado: se instalaron los APK de aplicación y pruebas y pasaron 24 pruebas instrumentadas de exportación, repositorio y tema, incluidas 4 de exportación sobre Room en memoria, escritura en un archivo temporal de la aplicación, cancelación y error de destino. No se ejecutaron pruebas visuales por el bloqueo de MIUI ya documentado; siguen pendientes la selección manual de un destino y la escritura mediante un proveedor de documentos real. La importación todavía no está implementada, por lo que no se ha verificado una restauración completa.
- Diseño de importación/exportación: el propietario ha indicado que los IDs originales sirven para recuperar el orden y las relaciones, pero deben generarse IDs nuevos al importar; las prioridades y posiciones se compactarán conservando el orden. Se han documentado componentes separados y equivalencias temporales. La implementación de importación/exportación sigue pendiente.
- El propietario ha confirmado que se puede importar con datos existentes: se advierte de su sustitución total, cancelar no cambia nada y confirmar inicia una única transacción de eliminación y reconstrucción. No se reinicia la secuencia de IDs; pueden generarse valores que no empiecen en uno. El contrato incluye pruebas de reversión después de la eliminación. El formato JSON definitivo sigue pendiente de aprobación.
- Búsqueda y filtros de elementos: la búsqueda normaliza temporalmente con `NameRules` y se aplica en memoria sobre la lista ya ordenada por `position`. Las condiciones de etiquetas se combinan mediante AND con el texto, con ausencia de condición para «Todas». El panel es un diálogo con selecciones provisionales; por indicación del propietario, muestra los filtros activos al abrirse y solo los sustituye al pulsar «Aplicar». Sin filtros activos, cada tipo muestra «Todas». Cancelar conserva los filtros anteriores. Los criterios se mantienen al consultar el detalle y se descartan al acceder a otras pantallas o volver a colecciones.
- Corrección de reapertura del panel: el borrador se inicializa a partir de los filtros activos. El contrato se ha actualizado con autorización del propietario. Con JDK 17 pasaron `assembleDebug`, `lintDebug`, `testDebugUnitTest` (6 pruebas) y `assembleDebugAndroidTest`; se instaló el APK y pasaron 20 pruebas instrumentadas, incluida la comprobación de filtros concretos, «Sin etiqueta» y cancelación al reabrir. La comprobación visual del panel queda pendiente por el bloqueo de MIUI ya documentado.
- Verificación de búsqueda y filtros con JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (6 pruebas) y `assembleDebugAndroidTest` correctos. Los APK se instalaron en el teléfono autorizado y pasaron 20 pruebas instrumentadas de repositorio y ViewModel, incluida la aplicación y cancelación de filtros y su actualización tras editar una asociación. Las pruebas locales cubren normalización, ñ compuesta y descompuesta, espacios interiores, AND, ausencia de etiqueta y conservación del orden. No se ejecutaron pruebas visuales por el bloqueo de MIUI ya documentado; requieren revisión manual el panel, la limpieza y la navegación entre pantallas.
- Mejora visual de la ordenación: la fila arrastrada sigue el dedo, se resalta con elevación y se asienta en su nueva posición con una transición al soltarla; las demás filas utilizan animación de colocación. La lista conserva el desplazamiento automático y las acciones de accesibilidad para reordenar. La percepción y la precisión del gesto requieren revisión visual en el teléfono.
- Verificación de la mejora visual con JDK 17: `assembleDebug`, `lintDebug` y `testDebugUnitTest` (4 pruebas) correctos. Se instaló el APK en el teléfono autorizado. No se ejecutaron pruebas visuales automatizadas por el bloqueo de MIUI ya documentado; están pendientes la revisión manual del arrastre y de su comportamiento al desplazarse por la lista.
- Configuración de ordenación: la pantalla mantiene un borrador de tipos y etiquetas, permite arrastrarlos desde sus controles y desplaza el contenido al alcanzar los extremos; también ofrece acciones de accesibilidad para subir o bajar. Al cancelar o volver se descarta el borrador. El repositorio valida el conjunto completo de IDs y guarda las prioridades de ambos niveles y las posiciones recalculadas en una sola transacción. Si el proceso se destruye mientras se edita, se descarta el borrador y se vuelve al listado.
- Verificación de ordenación con JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (4 pruebas) y `assembleDebugAndroidTest` correctos. Los APK se instalaron en el teléfono autorizado y pasaron 19 pruebas instrumentadas de repositorio y ViewModel, incluyendo descarte del borrador, persistencia de ambas prioridades, orden de elementos y reversión al forzar un fallo al actualizar posiciones. No se ejecutaron pruebas visuales por el bloqueo de MIUI ya documentado; quedan pendientes la comprobación manual del arrastre, el desplazamiento automático, las acciones de accesibilidad y la navegación.

- Asociaciones de elementos: el formulario de creación mantiene una selección opcional por tipo como borrador, que se descarta al iniciar otra creación y se envía al repositorio junto con el elemento al guardar. El detalle muestra las asignaciones actuales y persiste inmediatamente cada cambio o retirada; tras cada operación se recargan las asociaciones y el orden materializado. Los selectores y la navegación se deshabilitan mientras se guarda. Los errores se muestran en español y las operaciones se registran en inglés sin datos del usuario.
- Verificación de asociaciones con JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (4 pruebas) y `assembleDebugAndroidTest` correctos. Se instalaron los APK en el teléfono autorizado y pasaron 17 pruebas instrumentadas de datos y ViewModel; la nueva prueba cubre borradores, creación con varios tipos, sustitución y retirada de etiquetas, recarga y reordenación. No se ejecutaron pruebas visuales por el bloqueo de MIUI ya documentado; queda pendiente la comprobación manual de los selectores y la navegación.

- Corrección de navegación de elementos: al finalizar una operación, la acción de volver consulta el estado actual del ViewModel, evitando que una actualización de Compose pendiente mantenga bloqueada la navegación. Se conserva la protección frente a operaciones en curso y frente a salir de la pantalla raíz.
- Verificación de la corrección con JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (4 pruebas) y `assembleDebugAndroidTest` correctos. En el teléfono autorizado se instaló el APK y pasaron 16 pruebas instrumentadas de datos y ViewModel, incluidas las comprobaciones de los callbacks al crear y eliminar. La navegación y el cierre del diálogo no se verificaron visualmente; requieren comprobación manual por el bloqueo de MIUI ya documentado.

- Primera etapa de elementos: la lista usa el orden materializado de Room; se crean por nombre sin asignaciones y se eliminan desde el detalle tras confirmación. El nombre es de solo lectura. Se aprovecha el ViewModel de la colección existente para mantener y recargar la lista tras las operaciones. Los selectores y la edición de asociaciones quedan para la segunda etapa solicitada.
- Verificación de la primera etapa de elementos: `assembleDebug`, `lintDebug`, `testDebugUnitTest` y `assembleDebugAndroidTest` correctos con JDK 17. El APK se instaló en el teléfono autorizado y pasaron 16 pruebas instrumentadas de datos y ViewModel, incluida la creación sin etiquetas, rechazo de duplicados y eliminación. La navegación, el formulario y la confirmación no se probaron visualmente por el bloqueo de MIUI documentado; requieren revisión manual.

- Inicio de tipos y etiquetas: la paleta aprobada se centraliza en `TagColor` como identificadores estables y valores RGB para cada tema; el repositorio valida contra esos mismos identificadores. Se han añadido pruebas para edición de tipos y conservación de identidades y asociaciones. Las pruebas instrumentadas requieren autorización antes de acceder al teléfono.
- El propietario aclaró que retirar etiquetas no requiere confirmación individual y solo se aplica al guardar el tipo. El contrato se actualizó con su autorización. El repositorio acepta el conjunto final de etiquetas y elimina las omitidas con sus asociaciones y el recálculo de posiciones dentro de la misma transacción; rechaza un conjunto vacío.
- Se incorpora navegación desde colecciones hasta una lista básica de elementos y la pantalla de tipos, con creación, edición y eliminación de tipos, edición de etiquetas integrada y selección de la paleta. El formulario mantiene los cambios en el ViewModel hasta guardar. La lista de elementos es todavía una base de acceso: creación, detalle, búsqueda y filtros de elementos, así como la pantalla de reordenación, siguen pendientes. Los borradores de edición se descartan si el proceso se destruye.
- Verificación de esta etapa con JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` y `assembleDebugAndroidTest` correctos. En Android 13 pasaron 15 pruebas instrumentadas de datos y ViewModel, incluida la conservación de una etiqueta retirada antes de guardar y su eliminación al guardar. El APK se instaló en el teléfono con autorización. No se ejecutaron pruebas visuales por el bloqueo de MIUI previamente documentado; quedan pendientes la revisión manual de las pantallas, colores, cancelación y adaptación a tamaños de móvil.

- El menú de ajustes muestra únicamente la acción que activa el modo visual contrario al actual, con los textos «Modo claro» y «Modo oscuro», por indicación del propietario. `assembleDebug`, `lintDebug`, `testDebugUnitTest` y la compilación del APK de pruebas instrumentadas han terminado correctamente con JDK 17; el APK se instaló en el teléfono. La prueba visual actualizada no se ejecutó por el bloqueo de MIUI ya documentado.

- El propietario ha solicitado diálogos tanto para crear como para editar colecciones, iconos de edición/eliminación y el menú de ajustes con cambio de tema. Se implementa la preferencia visual mediante DataStore Preferences 1.3.0, inicialmente oscuro; importar y exportar aparecen deshabilitados hasta sus etapas. Los iconos son vectores locales y tienen descripciones accesibles en español.
- Comprobación de esta etapa con JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (2 pruebas) y `assembleDebugAndroidTest` correctos. En Android 13 pasaron 11 pruebas instrumentadas de datos, incluida una de valor predeterminado y persistencia de tema tras reabrir DataStore. El APK se instaló en el teléfono. Las pruebas visuales de los diálogos, iconos y menú no se han ejecutado por el bloqueo de MIUI ya documentado; tampoco se ha comprobado visualmente el cambio de tema ni la reapertura completa de la app.

- Por decisión del propietario, crear y editar una colección abre un diálogo sobre la lista; cancelar lo cierra sin cambios y guardar un nombre válido lo cierra tras actualizar la lista. Los errores permanecen visibles en el diálogo.
- Comprobación del diálogo: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (2 pruebas) y `assembleDebugAndroidTest` correctos con JDK 17; APK instalado en Android 13 y 10 pruebas instrumentadas de repositorio/ViewModel superadas. La prueba visual se intentó de nuevo, pero MIUI bloqueó el inicio de su actividad y no completó la ejecución. El propietario no encontró el permiso sugerido en los ajustes; queda pendiente verificar el diálogo visualmente y los tamaños de pantalla.

- Verificación de interfaz en preparación: se han añadido pruebas Compose con una base temporal para crear, validar, renombrar, reabrir la base y cancelar o confirmar el borrado, además de dos tamaños simulados. Las pruebas compilan, pero no se han completado: MIUI rechaza el inicio en segundo plano de la actividad de prueba. Las 10 pruebas instrumentadas de datos se han repetido correctamente; queda pendiente ejecutar las visuales. La reapertura prevista de la base no equivale por sí sola a verificar el cierre y reinicio completo del proceso de la app.

- El propietario ha delegado la redacción de los mensajes visibles en español y solicitado logs técnicos en inglés. Se registran inicio, resultado y fallos de operaciones de colecciones sin incluir nombres ni identificadores del usuario.
- Se utiliza un contenedor manual en `Application`, un `ViewModel` con factory y Navigation 3 para el formulario. Se han seleccionado Navigation 3 1.2.2 y Lifecycle ViewModel 2.10.0; la compilación y las pruebas descritas abajo han pasado con las versiones acordadas.
- El menú de ajustes y la navegación a elementos se implementarán en sus etapas correspondientes. La detección exhaustiva de pictogramas se pospone por indicación del propietario.
- Verificación con JDK 17: `assembleDebug`, `lintDebug` y `testDebugUnitTest` correctos (2 pruebas locales). `connectedDebugAndroidTest` correcto en Android 13 (10 pruebas); una prueba nueva comprueba crear, validar duplicados, renombrar y eliminar mediante el ViewModel y Room en memoria. Se ha instalado el APK y abierto la actividad en el teléfono. No se han automatizado aún las interacciones visuales ni probado distintas dimensiones de pantalla o la reapertura de una base persistente desde la interfaz.
- El archivo `gradle/gradle-daemon-jvm.properties` encontrado localmente solicitaba Java 25 y contradecía el JDK 17 acordado. Se ha corregido para exigir Java 17 y se comparte sin rutas locales ni URL de descarga.
- Quedan pendientes las pruebas de comportamiento de Room en dispositivo, incluida la atomicidad, la integridad y el orden. La generación del esquema no demuestra que esas operaciones funcionen en ejecución.
- En esta etapa `:app:assembleDebug` y `:app:lintDebug` han terminado correctamente con JDK 17; `:app:testDebugUnitTest` sigue indicando `NO-SOURCE`. Se ha añadido AndroidX Test runner 1.7.0 y JUnit extension 1.3.0 para pruebas instrumentadas del repositorio. La compilación de esas pruebas requirió acceso a Google Maven fuera del entorno restringido; su ejecución necesita un teléfono autorizado.
- El teléfono Android 13 fue reconocido por ADB. Los primeros intentos rechazaron la instalación con `INSTALL_FAILED_USER_RESTRICTED`; posteriormente la instalación se completó y `:app:connectedDebugAndroidTest` terminó correctamente: 3 pruebas ejecutadas. Comprueban orden y asociaciones, rechazo de nombres duplicados y de asociaciones entre colecciones, y conservación de la última etiqueta. No cubren todavía todos los casos de integridad, atomicidad o validación de nombres.

- Inicio de importación: se ha añadido un decodificador separado que valida la estructura JSON versión 1 y el grafo completo antes de cualquier operación de base de datos. Emplea el lector de Gson para detectar claves duplicadas y aplica las mismas reglas de nombres y paleta existentes. La importación todavía no está conectada a la interfaz ni a Room; quedan pendientes la sustitución transaccional, la lectura UTF-8 y las pruebas en dispositivo.

- Importación versión 1: el selector SAF abre el documento y el lector rechaza UTF-8 incorrecto antes de validar el JSON. El contenido validado se mantiene temporalmente en el ViewModel; si se pierde el proceso antes de confirmar se descarta sin modificar los datos. El repositorio comprueba de nuevo si existen colecciones dentro de la transacción y exige confirmación antes de reemplazarlas. Reconstruye IDs por orden de origen, compacta prioridades y recalcula posiciones; no altera la preferencia visual ni reinicia las secuencias de SQLite. La lista se actualiza al finalizar.
- Verificación de importación con JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` y `assembleDebugAndroidTest` correctos. En Android 13 pasaron primero cinco pruebas instrumentadas aisladas (incluidas cancelación, UTF-8 inválido, conservación del tema y reversión tras borrar) y después una prueba de exportación e importación; posteriormente pasaron 30 pruebas instrumentadas de datos, importación, exportación y tema. `connectedDebugAndroidTest` inició 33 pruebas pero quedó bloqueado en las visuales con el lanzador MIUI en primer plano y se interrumpió. Quedan sin verificar visualmente el selector SAF, el diálogo y el resultado mediante un proveedor de documentos real.

## Revisión del contrato tras implementar importación

- Las operaciones principales de colecciones, tipos, etiquetas, elementos, búsqueda, filtros, ordenación, tema e intercambio cuentan con implementación. La revisión de código y las pruebas registradas no permiten concluir que todos los requisitos estén cumplidos.
- Incumplimiento confirmado de validación de nombres: `NameRules` rechaza `OTHER_SYMBOL`, U+FE0F y U+20E3, pero admite componentes de emoji de otras categorías, por ejemplo U+1F3FB (modificador de tono, `MODIFIER_SYMBOL`). La detección exhaustiva de pictogramas había sido aplazada por el propietario; hace falta concretar el criterio antes de completarla.
- Incumplimiento confirmado de validación de fecha JSON: `Instant.parse` acepta, normalizándola, `2026-11-25T24:00:00.000Z`, aunque el formato aprobado exige una hora UTC válida `HH` de 00 a 23. La expresión regular actual también la admite, por lo que un archivo con esa fecha no se rechaza como inválido. Comprobado con el JDK 17 local. Debe validarse estrictamente la fecha y añadirse una prueba de rechazo antes de considerar completo FR-IO-05.
- La cobertura global mínima del 60 % de líneas (NFR-TEST-01) no se ha medido y no existe configuración de informe de cobertura en el proyecto; se desconoce si se alcanza. Es necesario configurar una medición global que incluya las pruebas locales e instrumentadas y ampliar pruebas si procede.
- El diseño adaptable (NFR-UX-04) no está demostrado: las pruebas visuales quedaron bloqueadas en MIUI. En particular, el listado de elementos dispone los controles superiores en una columna fija y solo desplaza la lista, lo que supone un riesgo de contenido inaccesible en pantallas bajas o con texto ampliado. Deben probarse tamaños y escalas reales y corregir los fallos observados.
- Siguen sin comprobación visual/manual: selector y proveedor reales de importación/exportación, navegación y diálogos, arrastre y desplazamiento de ordenación, accesibilidad, filtros y legibilidad/distinción de colores en ambos temas. Tampoco consta una prueba integral en modo avión ni una restauración de exportación en una instalación vacía separada. Las pruebas de repositorio y la restauración en la misma base no sustituyen esas comprobaciones.
- En aquella revisión quedaba pendiente preparar la distribución de la versión de lanzamiento. No se modificó el diseño ni se inició el rediseño visual durante esta revisión.

## Fecha de importación y medición de cobertura

- La fecha `exportedAt` se valida con `LocalDateTime` y resolución estricta, además de la comprobación previa del formato exacto UTC; se rechazan `24:00`, minutos y segundos fuera de rango y fechas de calendario inválidas. Las pruebas locales incluyen un día bisiesto y la última hora del día válidos. La detección exhaustiva de emojis sigue aplazada por decisión del propietario.
- Se incorporó JaCoCo 0.8.16 mediante la propiedad opcional `-PpinaxCoverage=true` y la tarea `:app:pinaxCoverageReport`. El informe combina datos de pruebas locales e instrumentadas y considera los archivos Kotlin de producción, incluida la interfaz; excluye las clases generadas de Room y los tests. En la ejecución realizada, 634 de 1205 líneas estaban cubiertas: **52,61 %**. No alcanza el umbral contractual del 60 %. Las pruebas visuales no se ejecutaron por el bloqueo MIUI, por lo que la medición refleja las pruebas ejecutadas, no todas las existentes. Informe generado en `app/build/reports/jacoco/pinaxCoverageReport/` (archivo temporal excluido de Git).
- Con cobertura habilitada y JDK 17: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (12 pruebas) y `assembleDebugAndroidTest` correctos. `connectedDebugAndroidTest` ejecutó 30 pruebas instrumentadas de datos sin fallos y generó los datos de cobertura. El informe XML/HTML se produjo con esos datos. Una repetición posterior para probar una nueva aserción instrumental de fecha no se completó: MIUI rechazó la instalación (`INSTALL_FAILED_USER_RESTRICTED`); esa aserción adicional queda sin ejecutar en dispositivo. El segundo intento eliminó el archivo temporal `.ec`, pero el informe generado de la ejecución exitosa se conserva.
- Advertencia para pruebas posteriores: tras ejecutar la tarea de Gradle en el teléfono, `pm list packages` no muestra la aplicación Pinax instalada y el registro del siguiente intento indica intentos de desinstalación de la aplicación y del APK de pruebas. La desinstalación puede borrar los datos locales de la app. Se comunicó inmediatamente al propietario, que confirmó que no había datos importantes. Con su autorización se recompiló y reinstaló la versión normal sin cobertura; no se intentó recuperar datos. Utilizar en adelante un emulador o un entorno de pruebas desechable y verificar el comportamiento de instalación/desinstalación antes de usar un dispositivo con datos reales.


## Actualización inmediata del tema

- El propietario ha comprobado manualmente que la exportación y la importación funcionan y ha decidido posponer el aumento de cobertura. Al cambiar el tema, la entrada de navegación conservada podía usar valores anteriores: ahora cada pantalla lee el tema actual, y la pantalla de colecciones recibe también las acciones y la disponibilidad actuales de importación y exportación. Se mantienen los colores y textos acordados.
- Con JDK 17 han pasado `assembleDebug`, `lintDebug`, `testDebugUnitTest` y `assembleDebugAndroidTest`. Se ha añadido una prueba Compose que usa la navegación real y comprueba el menú y los píxeles del lápiz al cambiar de tema en ambos sentidos sin navegar; la prueba compila, pero no se ha ejecutado por el bloqueo visual de MIUI ya documentado. La aplicación se actualizó sobre la instalación existente mediante ADB, sin desinstalarla ni ejecutar `connectedDebugAndroidTest`. El propietario comprobó en el teléfono que el menú y el lápiz se actualizan correctamente en ambos sentidos sin salir de la pantalla.

## Flechas de navegación

- Por solicitud del propietario, las seis acciones visibles «Volver» se presentan como una flecha hacia la izquierda mediante un vector local y un componente compartido. Se conserva «Volver» como descripción para accesibilidad y se mantienen las condiciones de habilitación y las acciones de navegación existentes.
- El APK se actualizó sobre la instalación existente en el teléfono conectado y se solicitó el inicio de la actividad. No se ejecutaron pruebas instrumentadas en ese teléfono por el riesgo de desinstalación y pérdida de datos documentado anteriormente; la apariencia y la navegación requieren comprobación visual.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`.

## Contorno de colecciones

- Por solicitud del propietario, las colecciones se muestran dentro de un contorno común de esquinas redondeadas, con separadores entre filas y color adaptado al tema. Cuando no hay colecciones se mantiene el mensaje de lista vacía sin contorno.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó sobre la instalación existente en el teléfono y se solicitó abrir la actividad. La apariencia y la interacción requieren comprobación visual; no se ejecutaron pruebas instrumentadas en ese teléfono por el riesgo de pérdida de datos documentado anteriormente.

## Tamaño de colecciones y botón de creación

- Las filas de colecciones tienen mayor altura y usan la tipografía `headlineSmall`, menor que el título `headlineMedium`. El botón de creación permanece en la esquina inferior derecha con un icono de suma; la lista conserva su desplazamiento dentro del espacio disponible.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó sobre la instalación existente en el teléfono y se solicitó abrir la actividad. La apariencia y la interacción requieren comprobación visual; no se ejecutaron pruebas instrumentadas en ese teléfono por el riesgo de pérdida de datos documentado anteriormente.

- Ajuste posterior solicitado por el propietario: los nombres de colecciones usan `titleLarge`, un tamaño menor, con una altura mínima de fila de 80 dp. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual.

## Contorno de elementos

- Por solicitud del propietario, la lista de elementos visibles utiliza el mismo contorno redondeado y separadores que la lista de colecciones, conservando el tamaño de letra de los elementos. Los mensajes de lista vacía o sin coincidencias se mantienen fuera del contorno.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual; no se ejecutaron pruebas instrumentadas por el riesgo de pérdida de datos documentado anteriormente.

## Diseño de la lista de tipos de etiquetas

- Cada tipo se agrupa con sus etiquetas dentro de un contorno común, separado de los demás por una línea. Los controles de edición y eliminación usan los mismos iconos y colores que las colecciones, situados a la derecha del nombre y con descripciones accesibles. Se incrementaron ligeramente los tamaños de los nombres de tipos y etiquetas.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual; no se ejecutaron pruebas instrumentadas por el riesgo de pérdida de datos documentado anteriormente.

## Botones de creación inferiores

- Por solicitud del propietario, las pantallas de tipos y elementos reservan una zona inferior fija para las acciones «+ Crear etiqueta» y «+ Crear elemento», respectivamente. La primera conserva el flujo existente de creación de un tipo con sus etiquetas. Las listas disponen del espacio restante y se desplazan cuando no caben.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual, incluido el desplazamiento con muchos elementos; no se ejecutaron pruebas instrumentadas por el riesgo de pérdida de datos documentado anteriormente.

- Nuevo ajuste solicitado: los nombres de colecciones pasan a 20 sp y la altura mínima de fila a 72 dp, con menor espacio vertical. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual.

- Por solicitud del propietario se eliminó la explicación situada bajo el título de configuración de ordenación, sin cambiar el comportamiento de arrastre. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual.

## Acciones fijas de la colección

- Por solicitud del propietario, «Configurar ordenación» se sitúa arriba a la derecha y «Etiquetas» abajo a la izquierda, junto a «+ Crear elemento» abajo a la derecha. La lista conserva el espacio restante y su desplazamiento; se mantienen las acciones y condiciones de habilitación existentes.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual, especialmente en pantallas estrechas y con letra ampliada; no se ejecutaron pruebas instrumentadas por el riesgo de pérdida de datos documentado anteriormente.

- Por solicitud del propietario, «Etiquetas» y «+ Crear elemento» reparten por igual el ancho de la barra inferior y mantienen la separación entre ambos. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual, en particular con texto ampliado.

## Agrupación visual de ordenación y detalle

- La sección de ordenación de etiquetas rodea cada tipo y sus etiquetas con un contorno; el título de tipo usa una tipografía ligeramente mayor. El contorno se dibuja por segmentos sobre las filas de la lista para conservar los elementos independientes, sus claves y los controles de arrastre y accesibilidad. El nombre del elemento en su detalle se centra horizontalmente.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual del contorno, el desplazamiento y el arrastre, así como del centrado; no se ejecutaron pruebas instrumentadas por el riesgo de pérdida de datos documentado anteriormente.

- Por una nueva solicitud del propietario, los nombres de colecciones pasan a 18 sp y la altura mínima de fila a 64 dp, con menos espacio vertical. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual.

- Por solicitud del propietario, el formulario de creación muestra «Crear tipo de etiqueta» y el campo compartido de creación y edición muestra «Nombre del tipo de etiqueta». Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual.

## Terminología de grupos de etiquetas

- El propietario ha sustituido «tipo de etiqueta» por «grupo de etiquetas» como término del producto. Se actualizaron los textos visibles, incluidos mensajes, edición, eliminación y ordenación, y las referencias conceptuales del documento de diseño. Se conservan los identificadores técnicos existentes, incluido `TagType` y los campos de intercambio; los usos de «tipo» relativos a tipos de datos siguen intactos.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. Una búsqueda de la terminología anterior en código de producción y contrato solo encuentra referencias a tipos de datos. El APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual; no se ejecutaron pruebas instrumentadas por el riesgo de pérdida de datos documentado anteriormente.

- Por solicitud del propietario se ajustaron los títulos a «Grupos de etiquetas», «Nuevo grupo de etiquetas», «Nuevo elemento» y «Nueva colección». Los botones conservan sus textos. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual.

- Por solicitud del propietario se centra el nombre de la colección en el listado de elementos y se reserva una barra inferior para «Cancelar» a la izquierda y «Guardar» a la derecha en la creación de elementos. El formulario es desplazable y la barra se desplaza por encima del teclado. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual con teclado y contenido largo.

- Por solicitud del propietario, el formulario compartido de creación y edición de grupos sitúa «Cancelar» abajo a la izquierda y «Guardar» abajo a la derecha, fuera de la lista desplazable de etiquetas. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual con teclado y pantalla reducida.

- Por solicitud del propietario, las filas bajo «Prioridad de los grupos» quedan rodeadas por un contorno común, dibujado por segmentos para conservar las filas y controles de reordenación independientes. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual del contorno y del arrastre.

## Etiquetas asignadas en el listado de elementos

- Por decisión del propietario, debajo de cada elemento se muestran sus etiquetas asignadas con el círculo del color correspondiente, en el orden de prioridad guardado de los grupos; las asignaciones ausentes no se muestran. Las etiquetas que no caben continúan en otra línea. La lista se calcula a partir de los datos ya cargados y se actualiza al cambiar asociaciones o prioridades.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`, incluida una prueba del orden, ausencia de asignaciones y cambio de prioridad. El APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual en ambos temas, con etiquetas largas y tras cambios de asignaciones y prioridades; no se ejecutaron pruebas instrumentadas por el riesgo de pérdida de datos documentado anteriormente.

## Modo de edición de colecciones

- Por decisión del propietario, «Editar colección» activa un modo que muestra los iconos de editar y eliminar y bloquea la apertura de colecciones; un icono de confirmación sale del modo. La preferencia temporal se conserva ante recreaciones de la pantalla mediante `rememberSaveable`. El botón de creación y los ajustes conservan su comportamiento.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug`, `:app:testDebugUnitTest` y `:app:assembleDebugAndroidTest`. Las pruebas Compose se actualizaron para comprobar visibilidad y habilitación al entrar y salir, pero no se ejecutaron por el bloqueo visual y el riesgo de pérdida de datos documentados anteriormente. El APK se actualizó sobre la instalación existente en el teléfono; quedan pendientes la comprobación visual y las interacciones reales del modo.

- Ajuste del modo de edición por indicación del propietario: el tick ocupa un botón del mismo tamaño que «Editar colección» y se ocultan «Crear colección» y ajustes mientras el modo está activo. La anchura se obtiene del mismo texto del botón, invisible y excluido de accesibilidad; el tick conserva una descripción accesible. El contrato se ha actualizado.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug`, `:app:testDebugUnitTest` y `:app:assembleDebugAndroidTest`. Las pruebas de interfaz actualizadas compilan pero no se ejecutaron por las limitaciones del teléfono documentadas. El APK se actualizó sobre la instalación existente; queda pendiente la comprobación visual.

## Modo de edición de grupos de etiquetas

- Por decisión del propietario, «Editar etiqueta» activa el modo de edición de grupos, muestra los iconos de editar y eliminar y deshabilita la creación y la vuelta. Un botón del mismo tamaño con un tick permite salir. El retroceso del sistema se intercepta mientras la lista está activa en ese modo; el formulario de edición conserva su propia navegación. El estado se conserva ante recreaciones mediante `rememberSaveable`.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug`, `:app:testDebugUnitTest` y `:app:assembleDebugAndroidTest`. El APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual e interacción, incluido el retroceso del sistema y la vuelta desde edición; no se ejecutaron pruebas instrumentadas por las limitaciones documentadas.

- La cabecera de cada grupo reserva una altura mínima de 48 dp y el ancho de los dos iconos incluso fuera del modo edición, para mantener la posición de las etiquetas y el ajuste de los nombres al activar el modo. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual con nombres largos y texto ampliado.

- Por solicitud del propietario, la barra fija de configuración de ordenación muestra «Cancelar» a la izquierda y «Guardar» a la derecha. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual.

- La cabecera de colecciones conserva una altura mínima de 48 dp al ocultar ajustes en modo edición, para mantener la lista en su posición. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó sobre la instalación existente en el teléfono. Pendiente de comprobación visual.

## Identidad visual pendiente

- El propietario indica que falta crear un logo para la aplicación. Queda pendiente su diseño y su incorporación como icono de la app antes de preparar la distribución.

## Icono de lanzamiento

- El propietario eligió el diseño de fondo azul oscuro con documentos y letras PINAX en rojo, amarillo, verde, azul y violeta. Se ha dibujado como recurso vectorial y se ha configurado como icono adaptable, con el contenido dentro de la zona segura para las máscaras de los lanzadores. El manifiesto declara el mismo recurso para los iconos normal y redondo.
- Con JDK 17 se completaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó en el teléfono y Android aceptó la solicitud de abrir la actividad. La apariencia real del icono en el lanzador queda pendiente de revisión visual. No se ejecutaron pruebas instrumentadas por las limitaciones y el riesgo para los datos documentados anteriormente.
- Por decisión del propietario se añadió un contorno blanco grueso dentro de la zona segura del icono adaptable; el contenido se redujo para dejarle espacio. Esto mantiene el contorno visible con distintas máscaras, aunque su apariencia en el lanzador real queda pendiente de revisión visual. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK actualizado se instaló en el teléfono. No se ejecutaron pruebas instrumentadas.

## Separadores de colecciones

- Por solicitud del propietario se eliminó el contorno exterior de la lista de colecciones. Los separadores entre filas conservan el color anterior y se acortan con un margen horizontal de 24 dp a cada lado; el resto de las listas no cambia.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`, y se actualizó el APK en el teléfono. La apariencia queda pendiente de revisión visual; no se ejecutaron pruebas instrumentadas por las limitaciones y el riesgo para los datos documentados anteriormente.

## Separadores de elementos

- Por solicitud del propietario se eliminó el contorno exterior de la lista de elementos y se acortaron sus separadores con el mismo margen horizontal de 24 dp a cada lado usado en colecciones. Se conservan las etiquetas asignadas y la interacción de las filas.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`, y el APK actualizado se instaló en el teléfono. La apariencia queda pendiente de revisión visual; no se ejecutaron pruebas instrumentadas por las limitaciones y el riesgo para los datos documentados anteriormente.

## Separadores de grupos de etiquetas

- Por solicitud del propietario se eliminó el contorno exterior de la lista de grupos de etiquetas y se acortaron los separadores entre grupos con un margen horizontal de 24 dp, igual que en colecciones y elementos. Se conservan las etiquetas y controles de cada grupo.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. Tras un primer intento fallido sin detalle y una reconexión del teléfono, el APK se instaló correctamente. La apariencia queda pendiente de revisión visual; no se ejecutaron pruebas instrumentadas por las limitaciones y el riesgo para los datos documentados anteriormente.

## Actualización de la paleta

- El propietario modificó los valores RGB de amarillo, naranja y marrón y confirmó que se actualice la tabla P-04 con la paleta completa vigente. Se amplió la prueba local para verificar los ocho valores en ambos temas; la apreciación visual de los colores sigue pendiente de revisión en el teléfono.
- El APK normal se actualizó sobre la instalación existente y se confirmó que la aplicación sigue instalada. Para proteger sus datos se preparó una variante de pruebas con identificador independiente. `connectedDebugAndroidTest` no llegó a ejecutar pruebas: el teléfono rechazó la instalación de esa variante con `INSTALL_FAILED_USER_RESTRICTED`. La limitación previa de las pruebas visuales en MIUI sigue pendiente.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug`, las 13 pruebas de `:app:testDebugUnitTest` y `:app:assembleDebugAndroidTest`. No hubo fallos locales que requiriesen corrección; las pruebas instrumentadas compilaron, pero no se ejecutaron por el bloqueo indicado.
- El propietario cambió posteriormente el amarillo del tema claro a `#E5E917`; se actualizaron la tabla P-04 y la prueba de paleta. Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`; el APK se actualizó en el teléfono. La comprobación visual en modo claro queda pendiente. No se repitieron las pruebas instrumentadas por el bloqueo de instalación documentado anteriormente.

## Botón de eliminación en el detalle

- Por solicitud del propietario, «Eliminar elemento» queda fijo abajo a la izquierda; el contenido del detalle se desplaza de forma independiente. La confirmación y las condiciones de habilitación se mantienen.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` y `:app:testDebugUnitTest`. El APK se actualizó sobre la instalación existente en el teléfono conectado. Queda pendiente la comprobación visual, especialmente con muchos grupos; no se ejecutaron pruebas instrumentadas por las limitaciones y el riesgo para los datos documentados anteriormente.

## Revisión del contrato de Pinax 1.0.0

Se revisaron los 58 requisitos funcionales, los 15 no funcionales y los 66 criterios de aceptación contra la revisión `792199a`, junto con las reglas de negocio, las pantallas, el esquema, la arquitectura y el formato de intercambio. Las pruebas bloqueadas por MIUI se excluyeron del recuento. La revisión identifica los siguientes incumplimientos y límites sin cambiar el comportamiento de la aplicación.

### Casos reproducidos con las clases compiladas de la aplicación

- **Importación de JSON mal formado (FR-IO-05, AC-IO-05).** En el ejemplo del apartado 06.5, cambiar el nombre de la colección por `"L\'arte"` introduce un escape inválido. `BackupJsonDecoder.decode` lo acepta y devuelve `L'arte`. El apóstrofo sin barra es válido. De 21 variantes inválidas ensayadas, el lector rechazó las otras 20, incluidas las referencias cruzadas entre colecciones, las claves duplicadas y la hora `24:00`. Se probó el lector sin escribir datos.
- **Búsqueda parcial (FR-FIL-02).** Con `Ano` y `Año`, buscar `n` o `an` devuelve ambos elementos. Solo debería devolver `Ano`. También ocurre con la ñ escrita como n y virgulilla combinante. `NameRules.normalize` deja la ñ descompuesta y `ItemFilters.apply` encuentra la n mediante `contains`. La comparación de nombres completos sí distingue ambas letras.
- **Exclusión de emojis (apartado 01.5).** `NameRules.validate` y el lector de copias aceptan el modificador de tono U+1F3FB. El propietario había aplazado la detección exhaustiva. La regla común sigue vigente para las cuatro entidades.

### Hallazgos por revisión del código

- **Error del editor de grupos (FR-ITEM-01, FR-FIL-03 y apartado 03.4).** Al intentar guardar un grupo sin etiquetas, `TagTypesViewModel.save` establece `error = true`. Cancelar y volver al listado conserva ese valor. `CollectionEntryScreen` oculta los elementos, muestra un error de carga y deshabilita los filtros y la configuración de ordenación. Abrir de nuevo la colección reinicia el estado. Esta secuencia se deduce del código de navegación y del estado compartido.
- **Integridad de la importación (AC-ITEM-07, apartados 04.3 y 05.5).** `BackupJsonDecoder` comprueba la pertenencia a la colección, el mínimo de etiquetas y la unicidad antes de la escritura. `PinaxRepository.importBackup` confía en la lista recibida y usa un mapa global de etiquetas sin verificar esas invariantes dentro de la transacción. La ruta de archivo sí rechazó la referencia cruzada ensayada. Las altas y los cambios de asignación ordinarios sí comprueban la colección en la transacción. Véase la [corrección posterior de AC-ITEM-07](#corrección-de-ac-item-07).
- **Ciclo de vida (apartado 05.2).** `MainActivity` crea los cinco ViewModels con `ViewModelProvider(this, …)`. En particular, el de la colección vive durante toda la actividad y se reinicia manualmente al abrir otra colección. El contrato prevé vincular los ViewModels de pantalla a su entrada de Navigation 3.

### Alcance de las comprobaciones

Los rangos incluyen ambos extremos. La tabla resume la evidencia de implementación por bloque, con las salvedades anteriores. La inspección de la interfaz no acredita su funcionamiento en todos los móviles.

| Requisitos y criterios | Evidencia y límites |
|---|---|
| FR-NAM-01 a 02, AC-NAM-01 a 03 | Validación común, recorte exterior, límite de 50, espacios internos, acentos y ámbitos de unicidad. |
| FR-NAV-01, AC-NAV-01, FR-COL-01 a 06, AC-COL-01 a 05 | Navegación y acción de volver, lista por ID, diálogos, modo de edición, confirmación y borrado en cascada. |
| FR-TYP-01 a 06, AC-TYP-01 a 05, FR-TAG-01 a 06, AC-TAG-01 a 06 | Formulario integrado, modo de edición, borrador hasta guardar, identidad de etiquetas, mínimo de una por grupo y paleta cerrada. |
| FR-ITEM-01 a 06, AC-ITEM-01 a 08 | Nombre inmutable, etiquetas por prioridad, selección opcional por grupo, cambio inmediato y eliminación confirmada. |
| FR-FIL-01 a 09, AC-FIL-01 a 11 | Búsqueda, combinación AND, «Todas», «Sin etiqueta», aplicación y cancelación del panel, limpieza y conservación al volver del detalle. |
| FR-SORT-01 a 10, AC-SORT-01 a 12 | Arrastre implementado, prioridades guardadas, elementos sin etiqueta al final de cada grupo, desempate por ID y lectura por posición. El gesto y el desplazamiento automático requieren revisión visual. |
| FR-SET-01 a 04, AC-SET-01 a 04, NFR-UX-01 a 03 | Textos en español, menú, tema oscuro inicial y DataStore. Los ocho pares RGB coinciden con P-04. Queda por comprobar su distinción visual en ambos temas. |
| FR-IO-01 a 08, AC-IO-01 a 09 | Selector Android, JSON v1, confirmación, sustitución atómica, equivalencia de IDs, prioridades compactadas y reconstrucción de posiciones. El tema queda fuera. Consta comprobación manual del intercambio, sin constancia de restauración en otra instalación vacía. |
| NFR-PLAT-01, NFR-OFF-01 a 02, AC-OFF-01, NFR-DATA-01 a 02 | Android, sin cuentas, permisos de Internet ni acceso general al almacenamiento. Room local y reglas de exclusión de copias y transferencias automáticas. Falta evidencia del flujo completo en modo avión. |
| NFR-TECH-01 a 04, NFR-SCALE-01 | Kotlin, Compose, MVVM, repositorio, inyección manual y versiones acordadas. Se probaron los filtros y el intercambio JSON con el volumen orientativo. No se midió el rendimiento en móvil. |
| NFR-UX-04, AC-UX-04 | Sin verificación visual en varias dimensiones. En la lista de elementos y el editor de grupos solo se desplaza parte del contenido. Una pantalla baja, un título largo o el teclado pueden reducir el área útil. |
| NFR-TEST-01 | El último XML combinado de JaCoCo registra 634 de 1205 líneas (52,61 %), por debajo del 60 %. Es una medición anterior. El propietario aplazó ampliar la cobertura y no hay una medición combinada de esta versión. |

### Verificación local de esta revisión

- Con JDK 17 y Gradle sin conexión finalizaron correctamente `:app:assembleDebug`, `:app:lintDebug` (0 errores y 9 advertencias), `:app:testDebugUnitTest` (13 de 13) y `:app:assembleDebugAndroidTest`. Se compiló el APK de pruebas sin acceder al teléfono. Las 30 pruebas de datos superadas en Android 13 corresponden a una ejecución anterior.
- Se contrastó la versión 1 del esquema exportado por Room 3 con el SQL generado por KSP. En SQLite en memoria se verificaron las claves compuestas, las cascadas, la reversión de cambios, la consulta por posición y la no reutilización de IDs en las cuatro tablas con `AUTOINCREMENT`.
- En la JVM se probaron filtros combinados y la ida y vuelta por JSON con 5 colecciones, 20 grupos, 60 etiquetas, 200 elementos y 600 asignaciones. Estas comprobaciones adicionales se ejecutaron fuera de la suite de Gradle.
- `apksigner` verificó la firma del APK de distribución y `aapt2` confirmó `com.albertomrmekko.pinax`, versión `1.0.0`, código 1, SDK mínimo 26 y objetivo 37. La custodia de la clave y la compatibilidad de futuras actualizaciones quedan fuera de esta comprobación.

## Corrección de AC-ITEM-07

- La importación y la creación de elementos comparten `resolveItemTags`. Dentro de la transacción de escritura, `tagsInCollection` relaciona cada etiqueta con su grupo y limita el resultado a la colección del elemento. La importación consulta una vez por colección después de generar los nuevos IDs. Cada asignación se resuelve con los IDs de destino y el grupo real de la etiqueta.
- Si una etiqueta no pertenece a la colección o se repite un grupo, la operación falla antes de guardar esas asociaciones y Room revierte la transacción completa. Se mantienen la validación previa del JSON, las comprobaciones de edición y las claves compuestas del esquema actual.
- Se añadieron tres pruebas locales y dos instrumentadas. Las instrumentadas envían datos directamente al repositorio para comprobar que una referencia cruzada conserva los datos anteriores y que dos etiquetas del mismo grupo dejan intacta una base inicialmente vacía.
- En una comprobación local adicional se ejecutaron la consulta del DAO y la función Kotlin compilada sobre el esquema de Room en SQLite en memoria. Se rechazaron los dos casos inválidos y una reversión manual restauró los datos originales.
- Con JDK 17 pasaron `:app:assembleDebug`, `:app:lintDebug` (0 errores y 9 advertencias), `:app:testDebugUnitTest` (16 de 16) y `:app:assembleDebugAndroidTest`. Las pruebas instrumentadas compilaron. Queda sin ejecutar la comprobación de la reversión automática en Android por el bloqueo de instalación ya documentado.
