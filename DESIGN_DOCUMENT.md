# Contrato maestro de requisitos y arquitectura

**Aplicación:** Pinax — clasificador local de elementos mediante etiquetas  
**Application ID:** `com.albertomrmekko.pinax`  
**Versión:** 1.0-draft  
**Fecha:** 25 de noviembre de 2026  
**Estado:** contrato funcional acordado para el MVP; detalles listados como pendientes.

Este archivo reúne la documentación especializada en un único documento para que pueda entregarse directamente a un agente implementador.

**Regla de interpretación:** solo las decisiones marcadas como confirmadas constituyen requisitos aprobados. Las propuestas técnicas y decisiones pendientes se identifican como tales. No inventar reglas para resolver pendientes. Ante contradicciones, consultar al Product Owner.

---



<!-- Inicio del documento 01_REQUISITOS.md -->

# 01. Requisitos del producto

**Estado:** requisitos funcionales principales acordados.  
**Ámbito:** primera versión (MVP) de una aplicación Android local para clasificar elementos mediante etiquetas.

## 1. Objetivo del producto

Proporcionar una aplicación Android que permita al usuario crear colecciones y organizar los elementos de cada colección mediante grupos de etiquetas. La aplicación debe permitir consultar, buscar, filtrar y ordenar los elementos sin depender de una conexión a Internet ni de una cuenta.

## 2. Alcance de la primera versión

### Incluido

- Creación, consulta, edición de nombre y eliminación de colecciones.
- Creación, consulta, edición y eliminación de grupos de etiquetas dentro de una colección.
- Creación, consulta, edición de nombre/color y eliminación de etiquetas dentro de una colección y asociadas a un grupo.
- Creación y eliminación de elementos dentro de una colección.
- Asignación opcional de cero o una etiqueta por cada grupo a cada elemento.
- Edición de las etiquetas asignadas a un elemento; el nombre del elemento no se puede editar después de crearlo.
- Búsqueda parcial por nombre de elemento.
- Filtrado mediante una condición por grupo de etiquetas, combinada mediante AND con el resto de condiciones.
- Ordenación lexicográfica configurable por colección, siempre terminada por fecha de creación ascendente.
- Tema visual oscuro por defecto y alternativa clara configurable.
- Importación y exportación de la información de clasificación del usuario mediante un archivo JSON; la preferencia visual local queda excluida.
- Interfaz visible exclusivamente en español.

### Fuera de alcance de la primera versión

- iOS, iPadOS, web, Windows y otras plataformas distintas de Android.
- Cuentas, autenticación, perfiles, backend, sincronización entre dispositivos o dependencia de Internet.
- Información adicional/campos personalizados de los elementos.
- Imágenes, archivos adjuntos o fotografías asociadas a elementos.
- Guardar vistas o configuraciones de filtros.
- Papelera, recuperación de elementos eliminados o deshacer eliminaciones.
- Renombrar elementos después de su creación.
- Otros idiomas de interfaz distintos del español.
- Soporte para tablets Android.

Estas funcionalidades no deben incorporarse al MVP por iniciativa del implementador.

## 3. Perfil de uso y volumen esperado

El volumen normal estimado para un usuario medio es:

- Aproximadamente 5 colecciones.
- Aproximadamente 4 grupos de etiquetas por colección.
- Aproximadamente 3 etiquetas por grupo.
- Aproximadamente 200 elementos en total en toda la aplicación.

Estas cifras representan una carga esperada, no límites máximos del producto.

## 4. Actores

Existe un único actor funcional: **Usuario**. No hay roles, permisos ni cuentas diferenciadas.

## 5. Requisitos funcionales

### Validación común de nombres

Se admiten tildes, ñ y signos como paréntesis. No se admiten emojis ni pictogramas similares.

- **FR-NAM-01 — Longitud máxima:** los nombres de colecciones, grupos de etiquetas, etiquetas y elementos tendrán una longitud máxima de 50 caracteres. El límite se comprobará después de eliminar los espacios en blanco iniciales y finales; los espacios internos cuentan como caracteres.
- **FR-NAM-02 — Nombre obligatorio:** no se permiten nombres vacíos ni nombres compuestos exclusivamente por espacios en blanco. La validación se realiza después de eliminar los espacios en blanco iniciales y finales.

### Navegación

- **FR-NAV-01 — Volver a la pantalla anterior:** todas las pantallas de la aplicación, excepto la pantalla inicial de lista de colecciones, deben disponer de una acción visible para volver a la pantalla anterior. La lista de colecciones es la pantalla raíz y no tendrá esta acción.

### Gestión de colecciones

- **FR-COL-01 — Listar colecciones:** la pantalla inicial debe mostrar todas las colecciones existentes.
- **FR-COL-02 — Crear colección:** el usuario podrá crear una colección proporcionando un nombre.
- **FR-COL-03 — Editar colección:** el usuario podrá cambiar el nombre de una colección existente. No se editará ninguna otra propiedad de la colección.
- **FR-COL-04 — Eliminar colección:** el usuario podrá eliminar una colección. La aplicación debe pedir confirmación y, tras confirmarse, eliminar permanentemente todos sus elementos, grupos, etiquetas y asociaciones.
- **FR-COL-06 — Modo de edición:** la lista dispone de «Editar colección» abajo a la izquierda. Al activarlo aparecen los iconos para editar y eliminar cada colección, se bloquea el acceso a las colecciones, se ocultan las acciones de crear colección y ajustes, y el botón se sustituye por otro del mismo tamaño con un icono de confirmación para salir del modo. Fuera de ese modo los iconos están ocultos y se puede acceder a las colecciones.
- **FR-COL-05 — Orden de colecciones:** la lista inicial de colecciones se mostrará por orden de creación, de más antiguas a más recientes.

### Gestión de grupos de etiquetas

- **FR-TYP-01 — Listar grupos:** el usuario podrá consultar los grupos de etiquetas de una colección.
- **FR-TYP-02 — Crear grupo:** el usuario podrá crear un grupo de etiquetas dentro de una colección indicando su nombre y añadiendo una o más etiquetas. Cada etiqueta requiere nombre y color de la paleta predefinida. No se podrá crear un grupo sin al menos una etiqueta.
- **FR-TYP-03 — Editar grupo:** el usuario podrá modificar el nombre de un grupo existente y, dentro de la misma pantalla de edición, añadir, editar y eliminar sus etiquetas. El grupo deberá conservar al menos una etiqueta.
- **FR-TYP-04 — Eliminar grupo:** el usuario podrá eliminar un grupo. La aplicación debe pedir confirmación. La eliminación borra permanentemente todas las etiquetas del grupo y todas las asociaciones de esas etiquetas con elementos.
- **FR-TYP-05 — Orden de grupos:** el usuario podrá modificar el orden de prioridad de los grupos para la ordenación de elementos mediante arrastrar y soltar.
- **FR-TYP-06 — Mínimo de etiquetas:** todo grupo existente debe contener al menos una etiqueta. No se permitirá crear ni completar la edición de un grupo sin etiquetas.

### Gestión de etiquetas

La gestión CRUD de las etiquetas está integrada en la pantalla de creación y edición del grupo al que pertenecen; no existe una pantalla independiente para gestionar etiquetas.

- **FR-TAG-01 — Listar etiquetas:** el usuario podrá consultar las etiquetas de un grupo desde la pantalla de visualización y edición de grupos de etiquetas.
- **FR-TAG-02 — Crear etiqueta:** el usuario podrá añadir una o más etiquetas únicamente durante la creación o edición de su grupo, proporcionando nombre y un color elegido de la paleta predefinida.
- **FR-TAG-03 — Editar etiqueta:** el usuario podrá cambiar el nombre y/o el color de una etiqueta desde la edición de su grupo. La identidad de la etiqueta y sus relaciones con elementos se conservarán.
- **FR-TAG-04 — Eliminar etiqueta:** el usuario podrá eliminar una etiqueta desde la edición de su grupo sin confirmación individual. La eliminación y la de sus asociaciones se aplican al guardar el formulario; al cancelarlo no se modifican los datos. El grupo debe conservar al menos una etiqueta.
- **FR-TAG-05 — Orden de etiquetas:** el usuario podrá establecer el orden de las etiquetas dentro de cada grupo para la ordenación de elementos mediante arrastrar y soltar desde la pantalla de configuración de ordenación.
- **FR-TAG-06 — Paleta controlada:** no se permitirá seleccionar cualquier valor RGB arbitrario; solo colores de una paleta predefinida compatible con los temas visuales oscuro y claro.

### Gestión de elementos

- **FR-ITEM-01 — Listar elementos:** dentro de una colección se mostrarán sus elementos aplicando la configuración de ordenación de esa colección. Debajo del nombre de cada elemento se mostrarán sus etiquetas asignadas con un círculo de su color, en el orden de prioridad de sus grupos; no se mostrarán los grupos sin etiqueta seleccionada.
- **FR-ITEM-02 — Crear elemento:** el usuario podrá crear un elemento indicando su nombre y, opcionalmente, una etiqueta por cada grupo existente.
- **FR-ITEM-03 — Nombre inmutable:** una vez creado, el nombre del elemento será de solo lectura y no podrá editarse desde la aplicación.
- **FR-ITEM-04 — Consultar elemento:** al pulsar un elemento se abrirá su pantalla de detalle. El nombre aparecerá como título no editable y se mostrarán todos los grupos de etiquetas de la colección con su etiqueta asignada o el texto «No seleccionada».
- **FR-ITEM-05 — Editar asociaciones:** al pulsar el selector de un grupo en la pantalla de detalle, el usuario podrá elegir una de las etiquetas de ese grupo o «No seleccionada» para eliminar la asociación actual. La selección de una opción distinta a la asignada previamente se guardará inmediatamente, sin requerir una acción posterior de guardado.
- **FR-ITEM-06 — Eliminar elemento:** el usuario podrá eliminar un elemento desde su pantalla de detalle. La aplicación debe pedir confirmación y eliminar permanentemente el elemento y sus asociaciones.

### Búsqueda y filtrado

- **FR-FIL-01 — Búsqueda por nombre:** la pantalla de la colección tendrá un campo de búsqueda visible que permita buscar por coincidencia parcial en el nombre del elemento.
- **FR-FIL-02 — Búsqueda insensible:** la búsqueda no distinguirá mayúsculas/minúsculas ni diferencias de acentuación diacrítica, excepto la distinción entre `n` y `ñ`, conforme a las reglas de normalización del documento 02.
- **FR-FIL-03 — Panel de filtros:** un control separado abrirá el panel de filtros por etiquetas.
- **FR-FIL-04 — Un selector por grupo:** el panel mostrará un selector para cada grupo de etiquetas de la colección. Cada selector permitirá elegir exactamente una de estas opciones conceptuales: «Todas», «Sin etiqueta» o una etiqueta concreta del grupo.
- **FR-FIL-05 — Filtros AND:** todas las condiciones activas se combinarán mediante AND. La búsqueda por nombre, cuando no esté vacía, también se combinará mediante AND.
- **FR-FIL-06 — Aplicar:** el usuario podrá aplicar las condiciones del panel de filtros mediante una acción explícita de búsqueda/aplicación.
- **FR-FIL-07 — No guardar filtros:** las configuraciones de filtro no se guardarán como vistas persistentes. No debe existir una función de guardar/recuperar búsquedas en el MVP.
- **FR-FIL-08 — Conservación temporal de búsqueda y filtros:** el texto de búsqueda y los filtros aplicados se conservarán mientras el usuario permanezca en la lista de elementos de una colección o consulte el detalle de uno de sus elementos. Al regresar desde el detalle, los criterios se volverán a aplicar sobre los datos actuales y el resultado y su ordenación reflejarán las modificaciones. Al acceder a cualquier otra pantalla, se descartarán el texto de búsqueda y los filtros aplicados; al regresar al listado, aparecerá sin criterios activos.
- **FR-FIL-09 — Limpiar búsqueda y filtros:** cuando exista algún criterio de búsqueda o filtrado activo, se mostrará una acción para limpiar dichos criterios, situada junto al control de acceso al panel de filtros. Al utilizarla, se eliminará el texto de búsqueda y se restablecerán todos los selectores de filtros a «Todas». La lista mostrará nuevamente todos los elementos de la colección, aplicando su configuración de ordenación habitual.

### Ordenación

- **FR-SORT-01 — Configuración por colección:** cada colección tendrá su propia configuración de ordenación.
- **FR-SORT-02 — Criterio final invariable:** toda configuración incluirá siempre, como último criterio, la fecha de creación ascendente (más antiguos primero).
- **FR-SORT-03 — Prioridades:** antes de la fecha de creación se aplicarán, en orden, los grupos de etiquetas configurados por prioridad.
- **FR-SORT-04 — Orden interno:** para cada grupo, el orden relativo de sus etiquetas determinará la prioridad de los elementos con etiqueta asignada.
- **FR-SORT-05 — Sin etiqueta al final:** para un criterio de grupo de etiquetas, los elementos sin etiqueta en ese grupo se situarán después de los que sí tengan una etiqueta.
- **FR-SORT-06 — Persistencia:** la configuración de ordenación se conservará al cerrar y volver a abrir la aplicación.
- **FR-SORT-07 — Aplicación universal:** la ordenación se aplicará tanto cuando no existan filtros como cuando haya filtros activos.
- **FR-SORT-08 — Grupo nuevo:** al crear un grupo de etiquetas, se añadirá como criterio de menor prioridad que los grupos ya existentes, pero por delante del criterio fijo de fecha de creación.
- **FR-SORT-09 — Etiqueta nueva:** al crear una etiqueta, se añadirá al final del orden de etiquetas de su grupo.
- **FR-SORT-10 — Borrados:** eliminar un grupo o etiqueta eliminará también su entrada de la configuración de ordenación.

### Ajustes generales

- **FR-SET-01 — Acceso a ajustes:** la pantalla inicial de colecciones tendrá un icono de ajustes que abrirá un menú desplegable en esa misma pantalla. No habrá una pantalla de ajustes independiente.
- **FR-SET-02 — Opciones:** el menú desplegable permitirá cambiar entre tema claro y oscuro, importar datos y exportar datos.
- **FR-SET-03 — Tema visual:** el modo oscuro será el modo predeterminado. El usuario podrá seleccionar modo oscuro o claro.
- **FR-SET-04 — Persistencia de preferencia:** la preferencia visual se conservará al reiniciar la aplicación.

### Importación y exportación

- **FR-IO-01 — Exportar:** el usuario podrá exportar toda la información de clasificación de la aplicación a un archivo JSON. La preferencia visual (tema oscuro/claro) queda excluida.
- **FR-IO-02 — Importar:** el usuario podrá importar un archivo JSON compatible.
- **FR-IO-03 — Estado vacío:** si la aplicación no contiene datos, la importación podrá crear el estado a partir del archivo.
- **FR-IO-04 — Sobrescritura:** si la aplicación ya contiene datos, se advertirá al usuario de que la importación sustituirá todos los datos de clasificación actuales. Si cancela, se conservan; si confirma, se eliminan y se importan los nuevos en una misma transacción.
- **FR-IO-05 — Archivo inválido:** un archivo inválido o incompatible se rechazará sin alterar los datos actuales.
- **FR-IO-06 — Integridad:** la importación debe preservar las relaciones y la configuración de ordenación del archivo.
- **FR-IO-07 — Portabilidad:** un archivo exportado debe poder importarse en otra instalación vacía de la aplicación.
- **FR-IO-08 — Preferencia visual local:** la importación no modificará la preferencia visual (tema oscuro/claro) configurada en el dispositivo donde se realiza.

## 6. Requisitos no funcionales

- **NFR-PLAT-01:** aplicación nativa destinada exclusivamente a móviles Android. No se contempla soporte para tablets ni para otras plataformas como iOS, web o Windows.
- **NFR-OFF-01:** las funciones principales deben operar sin acceso a Internet.
- **NFR-OFF-02:** no debe requerirse cuenta ni autenticación.
- **NFR-DATA-01:** la fuente persistente de datos de la aplicación será local en el dispositivo.
- **NFR-DATA-02:** se utilizará Room sobre SQLite.
- **NFR-UX-01:** la interfaz visible estará en español; no se requiere soporte de otros idiomas.
- **NFR-UX-02:** la aplicación tendrá tema oscuro predeterminado y tema claro opcional.
- **NFR-UX-03:** los colores de las etiquetas deben seguir siendo distinguibles y legibles en ambos temas.
- **NFR-UX-04 — Diseño responsive:** la interfaz debe adaptarse a los diferentes tamaños de pantalla de los móviles Android. La distribución y las dimensiones de los componentes deben ajustarse al espacio disponible, evitando solapamientos, contenido cortado o elementos inaccesibles. Este requisito no implica soporte para tablets.
- **NFR-TECH-01:** lenguaje Kotlin y toolkit de interfaz Jetpack Compose.
- **NFR-TECH-02:** arquitectura MVVM con Repository.
- **NFR-TECH-03:** el formato de intercambio de datos será JSON.
- **NFR-TECH-04 — Claridad y rendimiento:** las implementaciones priorizarán la claridad y legibilidad del código. En segundo lugar, se cuidará el rendimiento, especialmente en operaciones críticas o repetitivas. Las optimizaciones que compliquen significativamente el código deberán responder a una necesidad identificada y, cuando proceda, apoyarse en mediciones.
- **NFR-TEST-01 — Cobertura de pruebas:** el proyecto deberá alcanzar una cobertura mínima del 60 % de líneas de código de producción, medida globalmente sobre el proyecto. El código de pruebas no forma parte del código de producción medido.
- **NFR-SCALE-01:** el volumen orientativo esperado es de unos 200 elementos totales, 5 colecciones, 4 grupos por colección y 3 etiquetas por grupo.

No se establece un objetivo numérico de rendimiento para el MVP.

## 7. Decisiones de producto expresamente pospuestas

- Añadir campos personalizados a los elementos.
- Incorporar información adicional (duración, descripción, imágenes, etc.).
- Guardar configuraciones de filtros.
- Renombrar elementos existentes.
- Versiones iOS.


<!-- Fin del documento 01_REQUISITOS.md -->

---


<!-- Inicio del documento 02_REGLAS_DE_NEGOCIO.md -->

# 02. Reglas de negocio

Este documento establece reglas que deben mantenerse independientemente de la pantalla desde la que se ejecute una operación. La UI no es la única responsable de hacer cumplir estas reglas: también deben protegerse en la capa de dominio/repositorio y, cuando proceda, en Room/SQLite.

## 1. Jerarquía de datos

```text
Aplicación (un único usuario local)
└── Colección
    ├── Grupos de etiquetas
    │   └── Etiquetas
    ├── Elementos
    │   └── Asociaciones elemento-etiqueta
    └── Configuración de ordenación
```

Las colecciones son independientes entre sí. Dos colecciones pueden contener grupos o etiquetas con el mismo nombre; cada registro pertenece exclusivamente a su colección.

## 2. Reglas de nombres y unicidad

### 2.1. Alcance de unicidad

| Recurso | Ámbito de unicidad |
|---|---|
| Colección | En toda la aplicación |
| Grupo de etiquetas | Dentro de su colección |
| Etiqueta | Dentro de su colección completa, no solamente dentro de su grupo |
| Elemento | Dentro de su colección |

Por tanto, dos etiquetas con el mismo nombre no pueden coexistir en dos grupos distintos de la misma colección. Sí pueden existir en colecciones diferentes.

### 2.2. Normalización acordada

- Se eliminan los espacios en blanco al principio y al final del nombre antes de guardarlo.
- La comparación de unicidad no distingue mayúsculas/minúsculas.
- Se ignoran las diferencias de acentuación diacrítica, excepto la virgulilla de la `ñ`, que se conserva porque distingue dos letras diferentes.
- La búsqueda por nombre de elemento es parcial y aplica exactamente las mismas reglas de normalización que la comparación de unicidad.
- Por tanto, `N` y `n` se consideran equivalentes; `Ñ` y `ñ` también, pero `N` y `Ñ` se consideran diferentes.
- El nombre mostrado debe conservar su escritura y capitalización originales después de quitar espacios exteriores.

Ejemplo confirmado: `Canción`, `cancion` y ` CANCIÓN ` se tratan como el mismo nombre a efectos de unicidad y búsqueda. En cambio, `Año` y `Ano` se consideran nombres diferentes.

Los espacios internos forman parte del nombre y se conservan exactamente tal como los introduce el usuario. No se colapsan espacios consecutivos. `Toy Story`, `Toy  Story` y `Toy   Story` son nombres diferentes a efectos de unicidad. La búsqueda es parcial: `Toy` encuentra los tres; cuando el texto buscado contiene espacios, se respeta su número.

### 2.3. Validación básica

**Validación:** tras eliminar espacios exteriores, el nombre debe contener al menos un carácter y no superar los 50 caracteres. Una cadena vacía o compuesta únicamente por espacios en blanco debe rechazarse. El límite se aplica a nombres de colecciones, grupos de etiquetas, etiquetas y elementos. Los espacios internos cuentan como caracteres y se conservan exactamente; no se colapsan espacios consecutivos.

## 3. Grupos y etiquetas

- Un grupo de etiquetas pertenece a exactamente una colección.
- Todo grupo de etiquetas existente debe contener una o más etiquetas; no puede persistir un grupo sin etiquetas.
- Una etiqueta pertenece a exactamente un grupo de etiquetas y, por transitividad, a exactamente una colección.
- Cada etiqueta tiene identidad estable, nombre y color de la paleta permitida.
- Cambiar el nombre o color de una etiqueta no crea otra etiqueta ni rompe asociaciones existentes.
- Cambiar el nombre de un grupo tampoco cambia la identidad ni las relaciones de sus etiquetas.
- El nombre de la etiqueta es único dentro de la colección completa.
- El color no participa en las reglas de unicidad.
- Crear un grupo y sus etiquetas iniciales es una única operación lógica: se deben proporcionar al menos una etiqueta y el grupo junto con todas sus etiquetas se persisten en una única transacción.
- Editar un grupo permite modificar su nombre y añadir, editar o eliminar sus etiquetas; el conjunto final de etiquetas debe contener al menos una.
- Al eliminar una etiqueta se deben eliminar también sus asociaciones con elementos. No se puede eliminar la última etiqueta de un grupo existente; para retirar todas las etiquetas se debe eliminar el grupo completo.
- Al crear un grupo con varias etiquetas, su orden inicial será el orden en que el usuario las añadió durante el formulario. Posteriormente, ese orden podrá modificarse desde la configuración de ordenación.
- Las etiquetas añadidas al editar un grupo se incorporan al final del orden existente de ese grupo.

## 4. Asignación de etiquetas a elementos

- Un elemento pertenece a exactamente una colección.
- Un elemento puede tener cero o una etiqueta asignada por cada grupo existente en su colección.
- No se puede asociar a un elemento una etiqueta de otra colección.
- No se puede asignar más de una etiqueta del mismo grupo a un mismo elemento.
- La ausencia de asociación representa «No seleccionada».
- No es obligatorio que un elemento tenga una etiqueta en todos los grupos.
- La creación de un elemento puede incluir asignaciones iniciales de etiquetas.
- Las asignaciones pueden modificarse después desde el detalle del elemento.
- El nombre del elemento no se puede modificar tras la creación.

La restricción «máximo una etiqueta por grupo» debe ser una invariante de datos, no solo una limitación visual del selector.

## 5. Eliminaciones y cambios en cascada

Las eliminaciones de colecciones, grupos y elementos requieren confirmación explícita. La eliminación de etiquetas se confirma mediante el guardado del formulario de edición del grupo, sin confirmación individual. La eliminación es definitiva: no hay papelera ni recuperación desde la aplicación.

| Operación | Efectos obligatorios |
|---|---|
| Eliminar elemento | Elimina el elemento y todas sus asociaciones con etiquetas |
| Eliminar etiqueta | Elimina la etiqueta y todas sus asociaciones de elementos que la utilizaban, siempre que el grupo conserve al menos una etiqueta |
| Eliminar grupo | Elimina el grupo, todas sus etiquetas y todas las asociaciones relacionadas; esta eliminación completa sí puede retirar todas las etiquetas del grupo |
| Eliminar colección | Elimina sus elementos, grupos, etiquetas y todas las asociaciones/configuraciones dependientes |

Editar el nombre/color de una etiqueta no elimina ni modifica las asociaciones. Editar el nombre de una colección o grupo conserva sus hijos.

## 6. Configuración de ordenación

### 6.1. Configuración inicial

Cada colección nace con una configuración de ordenación. Al crear una colección, el único criterio inicial es:

1. Fecha de creación del elemento, ascendente (más antiguos primero).

El criterio funcional «Fecha de creación» es obligatorio, permanente y siempre el último criterio. No se puede eliminar ni mover por delante de los criterios de etiquetas.

No se almacenará un atributo temporal de creación en `Item`. La implementación técnica de este criterio será `Item.id ASC`: dado que los IDs se generan con `INTEGER PRIMARY KEY AUTOINCREMENT`, su orden ascendente representa el orden de inserción de los elementos existentes. El criterio es implícito y no se muestra en la interfaz.

### 6.2. Prioridad de grupos

Los grupos de etiquetas se ordenan por prioridad. El usuario puede cambiar esa prioridad.

Al crear una colección nueva no existen grupos, por lo que la configuración contiene solo fecha de creación.

Al crear un grupo de etiquetas nuevo, este se inserta en la última posición entre los grupos de etiqueta, inmediatamente antes del criterio fijo de fecha de creación. Por tanto:

```text
Antes de crear el nuevo grupo:
  Grupo A → Grupo B → Fecha de creación

Después de crear Grupo C:
  Grupo A → Grupo B → Grupo C → Fecha de creación
```

Los grupos previamente existentes conservan su prioridad. El nuevo grupo tiene menor prioridad que todos ellos y mayor prioridad que la fecha.

### 6.3. Prioridad de etiquetas dentro de un grupo

- Cada grupo dispone de un orden de sus etiquetas.
- El usuario puede reordenar esas etiquetas.
- Una etiqueta nueva se añade al final del orden de su grupo.
- Renombrar o cambiar el color de una etiqueta no cambia su posición.
- Eliminar una etiqueta elimina su posición de la configuración.

### 6.4. Algoritmo de ordenación

La ordenación de elementos es lexicográfica y sigue esta secuencia:

1. Primer grupo de etiquetas configurado.
2. Segundo grupo de etiquetas configurado.
3. Siguientes grupos de etiqueta, en su orden de prioridad.
4. Fecha de creación ascendente, como criterio final obligatorio.

Para cada grupo:

- Las etiquetas asignadas se comparan según el orden de etiquetas de ese grupo.
- Un elemento sin etiqueta en ese grupo se coloca después de los elementos que sí tienen etiqueta en ese grupo.
- Si dos elementos empatan en el criterio actual, se continúa con el siguiente criterio.

Ejemplo: si dos elementos no tienen etiqueta en Visualización, se comparan por el siguiente grupo configurado; si también empatan, se utiliza el criterio funcional «Fecha de creación», implementado mediante `Item.id ASC`. Como cada ID es único dentro de la tabla de elementos, este criterio proporciona un orden total entre los elementos existentes.

El resultado de este algoritmo se materializa en `Item.position`, único dentro de cada colección. Las consultas de listado recuperan los elementos mediante `ORDER BY position ASC`, sin volver a calcular la ordenación lexicográfica.

### 6.5. Ámbito

La misma configuración se aplica al listado de la colección tanto cuando no hay filtros activos como cuando se filtra por nombre o etiquetas.

## 7. Filtrado

### 7.1. Condiciones disponibles

- Coincidencia parcial del nombre del elemento (si el texto de búsqueda no está vacío).
- Una condición por cada grupo de etiquetas.

Para cada grupo, el selector ofrece tres clases de selección:

- **Todas:** no añade condición para ese grupo. Incluye elementos con etiqueta y sin etiqueta.
- **Sin etiqueta:** solo incluye elementos que no tienen asociación para ese grupo.
- **Etiqueta concreta:** solo incluye elementos cuya etiqueta asignada en ese grupo es la seleccionada.

### 7.2. Combinación

Todas las condiciones activas se combinan mediante AND:

- Nombre AND Visualización AND Valoración AND …
- Si un selector está en «Todas», ese grupo no añade condición.
- Cada grupo permite como máximo una selección de filtro, por lo que no existe OR entre varias etiquetas de un mismo grupo.

Ejemplo: `Nombre contiene "Toy"` AND `Visualización = Vista` AND `Valoración = 5 estrellas`.

### 7.3. Estado inicial

Cuando no hay filtros activos, cada selector comienza en «Todas». Al volver a abrir el panel, cada selector muestra el filtro activo de su grupo; las modificaciones solo se aplican al confirmar. La opción «Sin etiqueta» es distinta de «Todas».

Los filtros no se guardan como vistas persistentes en el MVP.

## 8. Paleta de colores y temas visuales

- Las etiquetas solo pueden usar colores de una paleta predefinida.
- La paleta debe ser legible sobre el fondo oscuro predeterminado y también sobre el fondo claro opcional.
- Cada etiqueta debe tener asociado exactamente un color de la paleta.
- La paleta inicial está formada por los identificadores `YELLOW`, `RED`, `BLUE`, `GREEN`, `PURPLE`, `ORANGE`, `BROWN` y `PINK`; sus valores por tema figuran en la decisión P-04.
- Cada identificador tendrá asociados en la implementación dos valores hexadecimales: uno para el tema claro y otro para el tema oscuro. Los valores exactos están pendientes de decisión y deberán permitir una buena visibilidad y distinción de los colores en cada tema.
- La selección de color de cada etiqueta se almacenará mediante un identificador de texto estable, por ejemplo `GREEN`, no mediante un valor hexadecimal.
- El mismo identificador se incluirá en la exportación y se validará contra la paleta admitida durante la importación.

## 9. Ajustes y persistencia

- La preferencia visual inicial es oscuro.
- El usuario puede seleccionar oscuro o claro.
- La selección debe persistir entre ejecuciones.
- El icono de ajustes de la lista de colecciones abre un menú desplegable con las opciones de tema visual, importar datos y exportar datos; no existe una pantalla de ajustes independiente.
- La preferencia visual queda excluida del archivo de exportación e importación; importar datos no modifica el tema visual configurado localmente.


<!-- Fin del documento 02_REGLAS_DE_NEGOCIO.md -->

---


<!-- Inicio del documento 03_UX_Y_NAVEGACION.md -->

# 03. UX, pantallas y navegación

Este documento recoge la estructura de pantallas acordada. No constituye un diseño gráfico final: dimensiones, tipografía, iconografía, animaciones y detalles visuales menores no están especificados.

## 1. Principios de interfaz

- La interfaz visible debe estar en español.
- El fondo y apariencia predeterminados son oscuros.
- Debe existir una alternativa de tema claro, accesible desde los ajustes generales.
- La paleta de etiquetas será predefinida y adecuada para ambos temas.
- La navegación debe ser sencilla y centrada en el flujo colecciones → elementos → grupos de etiquetas, con la gestión CRUD de etiquetas integrada en la pantalla de creación y edición de cada grupo.
- Todas las pantallas de la aplicación, excepto la lista inicial de colecciones, deben disponer de una acción visible para volver a la pantalla anterior.
- El diseño debe ser responsive y adaptarse a los diferentes tamaños de pantalla de los móviles Android, sin solapamientos ni contenido inaccesible. El alcance no incluye tablets.
- Los nombres de entidades y componentes del código se escribirán en inglés.

## 2. Mapa general de navegación

```mermaid
flowchart TD
    A[Lista de colecciones] -->|Crear colección| DLG[Diálogo de creación]
    DLG -->|Guardar / cancelar| A
    A -->|Editar colección| B[Diálogo de edición de colección]
    B -->|Guardar / cancelar| A
    A -->|Abrir colección| C[Lista de elementos de la colección]
    C -->|Volver| A
    A -->|Icono de ajustes| S[Menú desplegable de ajustes]
    C -->|Crear elemento| D[Crear elemento]
    C -->|Pulsar elemento| E[Detalle del elemento]
    C -->|Gestionar grupos y etiquetas| F["Gestión de grupos de etiquetas (etiquetas integradas)"]
    C -->|Configurar ordenación| G[Configuración de ordenación]
    C -->|Buscar / filtrar| C
    D -->|Guardar| C
    D -->|Volver / cancelar| C
    E -->|Volver| C
    F -->|Volver| C
    G -->|Guardar / volver| C
    S -->|Importar| I[Selector de archivo Android]
    S -->|Exportar| X[Selector de destino Android]
    S -->|Cerrar menú o cambiar tema| A
```

La acción para acceder a la configuración de ordenación está ubicada en la pantalla del listado de elementos de la colección.

## 3. Pantalla 1 — Lista de colecciones

### Contenido

- Lista de todas las colecciones.
- Nombre de cada colección.
- Acciones para crear, editar el nombre y eliminar colecciones.
- Icono que abre el menú desplegable de ajustes en la misma pantalla.

### Comportamiento

- Las colecciones se muestran por orden de creación, de más antiguas a más recientes. Las colecciones creadas posteriormente aparecerán después de las existentes. Cambiar el nombre de una colección no modificará su posición en la lista.
- Crear colección: abre un diálogo sobre la lista para introducir el nombre. Cancelar cierra el diálogo sin cambios; guardar un nombre válido crea la colección y cierra el diálogo mostrando la lista actualizada. La configuración inicial de ordenación tiene como único criterio la fecha de creación ascendente. Los errores de validación se muestran en el diálogo para poder corregirlos.
- Editar colección: abre un diálogo sobre la lista y solo permite modificar el nombre. Cancelar cierra el diálogo sin cambios; guardar un nombre válido lo cierra y muestra la lista actualizada. Los errores se muestran en el diálogo.
- En modo edición, activado mediante «Editar colección» abajo a la izquierda, no se puede abrir ninguna colección. El botón de confirmación tiene el mismo tamaño que «Editar colección», termina el modo y restablece el acceso, la creación de colecciones y los ajustes; estas dos acciones se ocultan durante la edición. Fuera del modo se ocultan los iconos de edición y eliminación.
- Las acciones de edición y eliminación se muestran como iconos: lápiz blanco en tema oscuro y negro en tema claro, y símbolo de prohibido rojo para eliminar.
- Eliminar colección: requiere advertencia y confirmación; al confirmar elimina todo el contenido dependiente de la colección.
- Al pulsar una colección se abre su pantalla de elementos.

## 4. Pantalla 2 — Lista de elementos de una colección

### Contenido

- El nombre de la colección como título.
- Lista de elementos de la colección, ya ordenada según la configuración de la colección. Debajo de cada nombre aparecen las etiquetas asignadas con su círculo de color, ordenadas por la prioridad de sus grupos; se omiten los grupos sin selección. Si no caben en una línea, continúan en la siguiente.
- Campo de búsqueda visible por nombre.
- Acción para abrir el panel de filtros por etiquetas.
- Acción para limpiar búsqueda y filtros, visible únicamente cuando exista algún criterio de búsqueda o filtrado activo y situada junto al control de filtros.
- Acción para crear un elemento.
- Acción para gestionar grupos de etiquetas y etiquetas.
- Acción para abrir la configuración de ordenación.

La acción para acceder a la configuración de ordenación está ubicada en esta pantalla.

### Búsqueda y filtros

- El usuario escribe en el buscador visible para filtrar por coincidencia parcial del nombre.
- La búsqueda ignora mayúsculas/minúsculas y diferencias de acentuación diacrítica, pero distingue `n` de `ñ`.
- Al pulsar el control de filtros se abre un panel independiente de filtros por etiquetas.
- El panel contiene un selector para cada grupo de etiquetas.
- Los valores disponibles en cada selector son «Todas», «Sin etiqueta» y todas las etiquetas de ese grupo.
- Si no hay filtros activos, el estado inicial es «Todas» para todos los grupos. Al abrir el panel con filtros activos, se muestran las selecciones aplicadas.
- El usuario aplica los filtros mediante una acción explícita.
- Los filtros elegidos se combinan mediante AND con el texto de búsqueda.
- La ordenación se conserva sobre el resultado filtrado.
- El texto de búsqueda y los filtros aplicados se conservan al abrir el detalle de un elemento y regresar al listado.
- Al regresar desde el detalle, los criterios se vuelven a aplicar sobre los datos actuales. El listado refleja las modificaciones realizadas en el detalle, incluida la desaparición de elementos que ya no cumplen los criterios y la actualización de su posición de ordenación.
- Al acceder a cualquier pantalla distinta del listado de elementos y el detalle de un elemento, se descartan el texto de búsqueda y los filtros aplicados. Al regresar al listado, aparece sin criterios activos.
- Cuando exista algún criterio de búsqueda o filtrado activo, se muestra una acción «Limpiar» junto al control de filtros. Al utilizarla, se vacía el texto de búsqueda y todos los selectores vuelven a «Todas», mostrando todos los elementos de la colección según su ordenación.

## 5. Pantalla 3 — Crear elemento

### Contenido

- Campo para introducir el nombre del elemento.
- Un selector opcional para cada grupo de etiquetas existente en la colección.
- En cada grupo se puede elegir una etiqueta o dejarlo sin selección.
- Acción para confirmar la creación.

### Comportamiento

- El nombre es obligatorio y único dentro de la colección según las reglas de normalización.
- El elemento puede crearse sin etiquetas.
- La asignación inicial de etiquetas es opcional; se puede cambiar después.
- Tras crear el elemento, vuelve al listado de la colección y aparece en su posición de ordenación correspondiente.
- Esta pantalla dispone de una acción visible para volver al listado de la colección sin crear el elemento.

## 6. Pantalla 4 — Detalle del elemento

### Contenido

- Nombre del elemento como título, no editable.
- Una fila/sección por cada grupo de etiquetas de la colección.
- Cada fila muestra la etiqueta seleccionada o «No seleccionada».
- Acción para eliminar el elemento.

### Edición de etiquetas

Al pulsar una fila/grupo:

- Se muestra un desplegable o selector con todas las etiquetas de ese grupo.
- Se incluye una opción «No seleccionada» para retirar una asociación existente.
- La selección debe impedir elegir etiquetas de otros grupos.
- Solo puede quedar una etiqueta seleccionada por grupo.
- Al seleccionar una opción distinta de la asignada previamente, o «No seleccionada», el cambio se guarda inmediatamente en la base de datos. No se requiere una acción posterior de guardado.

### Eliminación

- La acción de eliminar solicita confirmación.
- Si el usuario confirma, el elemento y todas sus asociaciones se eliminan definitivamente.

## 7. Pantalla 5 — Visualización y edición de grupos de etiquetas

Esta es la única pantalla para gestionar grupos de etiquetas y las etiquetas que pertenecen a ellos. No existe una pantalla independiente para la gestión CRUD de etiquetas.

### Modo de edición de grupos

En la lista de grupos, «Editar etiqueta» activa el modo de edición y muestra los iconos para editar y eliminar grupos. En ese modo se deshabilitan «Crear etiqueta» y la acción de volver, incluido el regreso del sistema. Un botón del mismo tamaño con un tick sustituye a «Editar etiqueta» y permite salir del modo. Fuera del modo se ocultan los iconos de edición y eliminación.

### Lista de grupos

- Listar los grupos existentes en la colección.
- Permitir crear un grupo nuevo.
- Permitir abrir un grupo existente para editarlo.
- Permitir eliminar un grupo completo con confirmación.

### Crear un grupo

- El usuario introduce el nombre del grupo.
- Dentro del mismo formulario añade una o más etiquetas.
- Cada etiqueta requiere un nombre y un color seleccionado de la paleta predefinida.
- No se puede completar la creación sin al menos una etiqueta.
- Cuando se añaden varias etiquetas, el orden inicial será el mismo en que se incorporaron al formulario.
- El grupo y todas sus etiquetas iniciales se crean como una única operación lógica.

### Editar un grupo

- El usuario puede modificar el nombre del grupo.
- Se muestran todas las etiquetas que pertenecen al grupo.
- Desde esta misma pantalla puede añadir nuevas etiquetas con nombre y color, modificar el nombre y/o color de las existentes y eliminar etiquetas.
- Retirar una etiqueta es un cambio pendiente, sin confirmación individual. Al guardar el formulario se eliminan la etiqueta y sus asociaciones y se actualiza el orden afectado en la misma transacción; al cancelar o abandonar el formulario no se aplica ningún cambio pendiente.
- No se puede guardar la edición si el resultado deja el grupo sin etiquetas.
- Las etiquetas modificadas conservan su identidad y sus relaciones con elementos.
- Las etiquetas añadidas durante la edición se incorporan al final del orden existente.

### Orden de las etiquetas

La gestión CRUD de etiquetas se realiza en esta pantalla, pero su prioridad de ordenación se modifica exclusivamente desde la pantalla de configuración de ordenación, mediante arrastrar y soltar. El orden inicial de las etiquetas de un grupo nuevo es el orden en que se añadieron en su formulario de creación.

### Eliminación de grupos

- Eliminar un grupo completo requiere confirmación.
- Si se confirma, se eliminan el grupo, todas sus etiquetas y todas las asociaciones correspondientes.
- La regla de conservar al menos una etiqueta se aplica mientras el grupo exista; no impide eliminar el grupo completo.

La creación y todos los cambios guardados del grupo y sus etiquetas, incluidas las eliminaciones, deben validarse y persistirse de forma transaccional.

## 8. Pantalla 6 — Configuración de ordenación

La configuración es propia de cada colección.

Debe permitir:

1. Reordenar los grupos de etiquetas por prioridad.
2. Reordenar las etiquetas dentro de cada grupo.

El orden de inserción permanece siempre como último criterio implícito y no se muestra en la interfaz.

La interacción para modificar las prioridades de los grupos y el orden de las etiquetas dentro de cada grupo será mediante arrastrar y soltar. Al guardar, la nueva prioridad se aplica al listado de la colección, con o sin filtros.

## 9. Menú desplegable de ajustes

El icono de ajustes de la lista de colecciones abre un desplegable en esa misma pantalla. No existe una pantalla de ajustes independiente.

El menú ofrece estas funciones:

1. **Tema visual:** el menú muestra únicamente la opción para activar el modo contrario al actual: «Modo claro» cuando está activo el oscuro y «Modo oscuro» cuando está activo el claro. Oscuro predeterminado. La selección persiste localmente.
2. **Importar datos:** inicia el selector de documentos Android para elegir un JSON; valida y, si hay datos actuales, solicita confirmación de sustitución.
3. **Exportar datos:** genera un JSON con toda la información de clasificación del usuario, excluyendo la preferencia visual, y permite elegir ubicación/nombre mediante el selector de documentos Android.

## 10. Estados de interfaz que deben contemplarse

La implementación debe contemplar al menos:

- Lista vacía de colecciones.
- Colección sin elementos.
- Colección sin grupos de etiquetas.
- Formulario de creación o edición de grupo sin etiquetas añadidas todavía; no permite completar la operación hasta incorporar al menos una etiqueta.
- Elemento sin ninguna etiqueta.
- Búsqueda sin resultados.
- Filtro sin resultados.
- Error de validación de nombre duplicado o vacío.
- Error al importar archivo.
- Cancelación del selector de archivos.
- Confirmación/cancelación de operaciones destructivas.

El texto exacto de los mensajes y el tratamiento visual detallado de cada estado aún no están definidos.


<!-- Fin del documento 03_UX_Y_NAVEGACION.md -->

---


<!-- Inicio del documento 04_MODELO_DE_DOMINIO_Y_DATOS.md -->

# 04. Modelo de dominio y datos

## 1. Entidades del dominio

El modelo funcional comprende cinco entidades principales y una entidad de asociación.

### Collection (Colección)

Representa un conjunto independiente de elementos y taxonomías de etiquetas.

Atributos lógicos:
- `id: Long`: clave primaria autogenerada.
- `name`: nombre visible.

Reglas:
- El nombre debe ser único globalmente según las reglas de normalización.
- Contiene cero o más `TagType`.
- Contiene cero o más `Item`.
- Tiene una configuración de ordenación siempre existente, representada por el orden de los grupos y el criterio de fecha fijo.

### TagType (Grupo de etiquetas)

Representa una dimensión de clasificación de una colección, por ejemplo «Visualización» o «Valoración».

Atributos lógicos:
- `id: Long`: clave primaria autogenerada.
- `collectionId: Long`.
- `name`.
- `priorityOrder`: posición relativa del grupo en la configuración de ordenación.

Reglas:
- Pertenece a exactamente una colección.
- El nombre debe ser único dentro de la colección según las reglas de normalización.
- Contiene una o más `Tag`; un grupo sin etiquetas no es un estado persistente válido.
- Al crearse, se añade al final de las prioridades de grupos, antes de la fecha de creación fija.

### Tag (Etiqueta)

Representa un valor seleccionable dentro de un grupo.

Atributos lógicos:
- `id: Long`: clave primaria autogenerada.
- `tagTypeId: Long`.
- La colección a la que pertenece se obtiene a través de `TagType.collectionId`; no se almacena un `collectionId` redundante en `Tag`.
- `name`.
- `color`: identificador de texto estable y obligatorio que referencia un color de la paleta definida en la implementación. No almacena los valores hexadecimales ni la definición visual del color.
- `priorityOrder`: posición relativa dentro de las etiquetas de su grupo.

Reglas:
- Pertenece a exactamente un grupo y, por transitividad, a una colección.
- El nombre debe ser único dentro de toda la colección, incluso entre grupos diferentes, según las reglas de normalización.
- El color debe pertenecer a la paleta aprobada.
- Al crearse, se añade al final del orden de su grupo.

### Item (Elemento)

Representa el objeto que el usuario quiere clasificar.

Atributos lógicos:
- `id: Long`: clave primaria autogenerada.
- `collectionId: Long`.
- `name`.
- `position: Long`: posición materializada del elemento en el orden de su colección.

Reglas:
- Pertenece a exactamente una colección.
- El nombre debe ser único dentro de esa colección según las reglas de normalización.
- El nombre no puede editarse tras la creación.
- Puede tener cero o más asociaciones de etiqueta, con como máximo una por cada grupo.
- `position` es un dato derivado de las asignaciones, las prioridades y `Item.id`; su valor debe ser único dentro de la colección y respetar el orden lexicográfico acordado.

### ItemTag (Asociación elemento-etiqueta)

Relaciona un elemento con una etiqueta seleccionada.

Atributos lógicos:
- `itemId`: identificador del elemento; forma parte de la clave primaria compuesta.
- `tagTypeId`: identificador del grupo de etiquetas; forma parte de la clave primaria compuesta.
- `tagId`: identificador de la etiqueta seleccionada.

Reglas:
- La clave primaria es compuesta por (`itemId`, `tagTypeId`), de modo que un elemento solo puede tener una asociación por grupo.
- `tagId` y `tagTypeId` deben identificar conjuntamente una etiqueta y el grupo al que realmente pertenece.
- Cada asociación conecta un elemento y una etiqueta de la misma colección. Como `collectionId` no se almacena en `ItemTag` ni en `Tag`, la capa de aplicación debe obtener la colección de la etiqueta a través de `Tag.tagTypeId` → `TagType.collectionId` y comprobar que coincide con `Item.collectionId` antes de insertar o modificar la asociación, dentro de la misma transacción.
- La ausencia de fila significa que el elemento no tiene etiqueta seleccionada para ese grupo.

## 2. Diagrama entidad-relación

```mermaid
erDiagram
    COLLECTION ||--o{ TAG_TYPE : contains
    COLLECTION ||--o{ ITEM : contains
    TAG_TYPE ||--|{ TAG : defines
    ITEM ||--o{ ITEM_TAG : has
    TAG ||--o{ ITEM_TAG : assigned_to

    COLLECTION {
        id Long PK
        name string
    }
    TAG_TYPE {
        id Long PK
        collectionId Long FK
        name string
        priorityOrder integer
    }
    TAG {
        id Long PK
        tagTypeId Long FK
        name string
        color string
        priorityOrder integer
    }
    ITEM {
        id Long PK
        collectionId Long FK
        name string
        position Long
    }
    ITEM_TAG {
        itemId Long PK, FK
        tagTypeId Long PK
        tagId Long FK
    }
```

La relación de `ItemTag` con `Tag` utiliza una clave foránea compuesta por (`tagId`, `tagTypeId`); `tagTypeId` no constituye una clave foránea independiente de `ItemTag` hacia `TagType`.

## 3. Cardinalidades y restricciones

- `Collection 1 — N TagType`.
- `Collection 1 — N Item`.
- `TagType 1 — 1..N Tag`.
- `Item N — M Tag` mediante `ItemTag`, restringido a una etiqueta por grupo para cada elemento.
- Un elemento no tiene una fila de asociación para grupos no seleccionados.

Reglas de unicidad de nombres (gestionadas por la capa de aplicación):

- `Collection`: nombre único en toda la aplicación.
- `TagType`: nombre único dentro de su colección.
- `Tag`: nombre único dentro de su colección completa, independientemente del grupo al que pertenezca.
- `Item`: nombre único dentro de su colección.

La capa de aplicación comprobará estas reglas mediante la normalización temporal de los nombres. No se definirán restricciones `UNIQUE` en SQLite para los nombres.

La clave primaria de `ItemTag` es compuesta por (`itemId`, `tagTypeId`). Esta clave garantiza que no pueda existir más de una asociación para un mismo elemento y grupo de etiquetas.

La tabla `ItemTag` debe tener:
- Una clave foránea de `itemId` a `Item.id`, con eliminación en cascada.
- Una clave foránea compuesta de (`tagId`, `tagTypeId`) a (`Tag.id`, `Tag.tagTypeId`), con eliminación en cascada. Esta relación garantiza que la etiqueta seleccionada pertenece al grupo indicado.

Para que SQLite admita la clave foránea compuesta, `Tag` debe declarar también una restricción o índice único sobre (`id`, `tagTypeId`), aunque `id` ya sea su clave primaria individual.

La coincidencia entre la colección del elemento y la colección de la etiqueta no queda garantizada mediante las claves foráneas de `ItemTag`, ya que esta tabla no almacena `collectionId` y `Tag` tampoco almacena ese dato redundante. La capa de aplicación debe obtener la colección de la etiqueta mediante `Tag.tagTypeId` → `TagType.collectionId` y comprobar que `Item.collectionId == TagType.collectionId` antes de insertar o modificar una asociación, dentro de la misma transacción.

La cardinalidad mínima de una etiqueta por grupo no queda garantizada por una clave foránea ordinaria. La capa de dominio/repositorio debe validarla en las operaciones transaccionales de creación, edición e importación; nunca debe confirmarse un estado persistido con un grupo sin etiquetas.

## 4. Propuesta de esquema físico Room/SQLite

La siguiente estructura fija las reglas obligatorias de identificación e integridad en SQLite. Los nombres exactos de las columnas que no se muestran podrán concretarse durante la implementación, respetando las restricciones indicadas.

Para `collections`, `tag_types`, `tags` e `items`, la columna `id` debe declararse obligatoriamente como `INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`. En Kotlin/Room, el atributo correspondiente será `Long` con `@PrimaryKey(autoGenerate = true)`. El esquema SQLite generado por Room deberá verificarse para confirmar que incluye literalmente `AUTOINCREMENT`.

| Tabla | Campos principales | Restricciones importantes |
|---|---|---|
| `collections` | `id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`, `name` | `id` Kotlin `Long`; unicidad del nombre gestionada por la capa de aplicación |
| `tag_types` | `id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`, `collection_id`, `name`, `priority_order` | `id` Kotlin `Long`; FK a collection ON DELETE CASCADE; unicidad del nombre gestionada por la capa de aplicación dentro de la colección |
| `tags` | `id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`, `tag_type_id`, `name`, `color`, `priority_order` | `id` Kotlin `Long`; FK a grupo; la colección se obtiene a través de `tag_type_id` y `tag_types.collection_id`; `UNIQUE(id, tag_type_id)` para poder ser destino de la FK compuesta de `item_tags`; unicidad del nombre gestionada por la capa de aplicación dentro de la colección completa |
| `items` | `id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`, `collection_id`, `name`, `position INTEGER NOT NULL` | `id` y `position` Kotlin `Long`; FK a collection ON DELETE CASCADE; índice compuesto no único (`collection_id`, `position`); unicidad de `position` dentro de la colección mantenida por la capa de aplicación; unicidad del nombre gestionada por la capa de aplicación dentro de la colección |
| `item_tags` | `item_id INTEGER NOT NULL`, `tag_type_id INTEGER NOT NULL`, `tag_id INTEGER NOT NULL` | Sin ID sustituto; `PRIMARY KEY(item_id, tag_type_id)`; FK `item_id` a `items(id)` y FK compuesta `(tag_id, tag_type_id)` a `tags(id, tag_type_id)`, ambas con eliminación en cascada |

Además de los índices explícitos de `tags(id, tag_type_id)` e `items(collection_id, position)` indicados arriba, la implementación declara los siguientes índices no únicos para las columnas hijas de claves foráneas:

- `tag_types(collection_id)`: facilita localizar los grupos de una colección y sus filas hijas al eliminar la colección.
- `tags(tag_type_id)`: facilita localizar las etiquetas de un grupo y sus filas hijas al eliminar el grupo. El índice único `(id, tag_type_id)` no sustituye este acceso por `tag_type_id` porque esa columna no es su prefijo inicial.
- `item_tags(tag_id, tag_type_id)`: facilita localizar las asociaciones de una etiqueta al comprobar la clave foránea compuesta y propagar su eliminación. La clave primaria `(item_id, tag_type_id)` cubre el acceso por `item_id`, pero no el acceso por `tag_id`.

Estos índices favorecen consultas y comprobaciones de integridad sin imponer unicidad adicional. Suponen espacio adicional y trabajo de mantenimiento al escribir; no se ha medido una mejora de rendimiento concreta.

### Notas de integridad

1. La capa de aplicación debe impedir que una etiqueta se asigne a un elemento de otra colección. Como `collection_id` no se almacena en `item_tags` ni en `tags`, debe obtener la colección de la etiqueta mediante la relación `tags.tag_type_id` → `tag_types.id` y comparar `items.collection_id` con `tag_types.collection_id` antes de insertar o modificar la asociación. La comprobación debe realizarse dentro de la misma transacción.
2. `PRIMARY KEY(item_id, tag_type_id)` impide que un elemento tenga dos etiquetas del mismo grupo, incluso si una operación llega desde una ruta distinta de la UI.
3. La FK compuesta `(tag_id, tag_type_id)` a `tags(id, tag_type_id)` impide que la asociación indique un grupo distinto del grupo real de la etiqueta. La tabla `tags` debe declarar `UNIQUE(id, tag_type_id)` para habilitar esta referencia compuesta.
4. Las eliminaciones deben propagarse mediante claves foráneas `ON DELETE CASCADE` o una estrategia transaccional equivalente bien probada. En particular, eliminar un elemento elimina sus asociaciones; eliminar una etiqueta elimina las asociaciones que la referencian; y eliminar un grupo elimina sus etiquetas y, por cascada, sus asociaciones.
5. La configuración de ordenación se persistirá mediante `priority_order` en `tag_types` y `priority_order` en `tags`. No se creará una tabla `OrderConfiguration`.
6. El criterio funcional «Fecha de creación» es implícito, fijo y no editable; se implementa mediante `items.id ASC`, por lo que no requiere un atributo temporal ni una fila configurable.
7. Para las entidades `Collection`, `TagType`, `Tag` e `Item`, el SQL generado debe declarar `id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`. No se permite omitir `AUTOINCREMENT`.
8. La importación genera nuevos IDs mediante `AUTOINCREMENT`, conserva el orden ascendente de los IDs de origen dentro de cada entidad y reconstruye las asociaciones mediante equivalencias temporales. No se reinicia manualmente `sqlite_sequence`.

En Kotlin/Room, el atributo de ID de esas entidades se representará como `Long` con `@PrimaryKey(autoGenerate = true)`. Se debe inspeccionar el esquema exportado/generado por Room como parte de la verificación técnica para confirmar la declaración SQL requerida.

Room permite definir entidades, DAOs y relaciones sobre SQLite; debe utilizarse para gestionar el acceso y las migraciones, no acceder a SQLite directamente desde ViewModels o Composables.

## 5. Normalización de nombres

No se almacenará una representación normalizada del nombre en la base de datos. La normalización se realizará temporalmente en la capa de aplicación mediante una función común utilizada para las comprobaciones de unicidad y la búsqueda por nombre.

El nombre original se conservará en la base de datos y será el único valor almacenado correspondiente al nombre de cada entidad. La representación normalizada se calculará en memoria cuando sea necesario y no se persistirá.

Reglas confirmadas:
- `trim` de espacios exteriores.
- comparación sin distinción de mayúsculas/minúsculas.
- se ignoran las diferencias de acentuación diacrítica, excepto la virgulilla de la `ñ`, que se conserva.
- `N` y `n` son equivalentes; `Ñ` y `ñ` son equivalentes; `N` y `Ñ` son diferentes.
- la misma función de normalización se utiliza temporalmente en memoria para las comprobaciones de unicidad y la búsqueda.
- los espacios internos se conservan exactamente; las secuencias de espacios consecutivos no se colapsan y, por ello, forman parte de las comparaciones de unicidad y del texto de búsqueda.

La implementación debe respetar la distinción entre `n` y `ñ` incluso cuando la `ñ` se represente mediante una `n` seguida de un signo combinante de tilde. No se deben eliminar indiscriminadamente los signos combinantes de forma que `ñ` se convierta en `n`.

## 6. Identificadores

Las cuatro entidades principales persistidas (`Collection`, `TagType`, `Tag` e `Item`) tendrán una clave primaria `id` de tipo Kotlin `Long` (entero con signo de 64 bits). Cada tabla tendrá su propia secuencia; no se requiere unicidad global de IDs entre tablas diferentes.

La declaración SQLite obligatoria para la clave primaria de cada una de esas cuatro tablas será exactamente: **`id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`**. No se permite sustituirla por `INTEGER PRIMARY KEY` sin `AUTOINCREMENT`, porque se requiere que SQLite no reutilice IDs previamente asignados en transacciones confirmadas de la misma tabla. Se permiten saltos en la secuencia; no se exige que los IDs sean consecutivos.

`ItemTag` no tiene un identificador sustituto propio. Su clave primaria física y lógica es compuesta por (`itemId`, `tagTypeId`); `tagId` identifica la etiqueta seleccionada y participa junto con `tagTypeId` en una clave foránea compuesta hacia `Tag(id, tagTypeId)`. `collectionId` no se almacena en `ItemTag`: la coincidencia entre la colección del elemento y la de la etiqueta se comprueba en la capa de aplicación dentro de la transacción.

Tanto en operaciones normales de creación como durante la importación, Room solicitará la generación automática de IDs para `Collection`, `TagType`, `Tag` e `Item`. Durante la importación se respeta el orden ascendente de los IDs de origen dentro de cada entidad y se mantienen equivalencias temporales para reconstruir las relaciones. No se debe reiniciar manualmente `sqlite_sequence`.

## 7. Persistencia de ordenación

La prioridad de grupos y etiquetas se conserva en sus respectivas columnas de orden. Para cada colección:

- La lista ordenada de `TagType.priorityOrder` define la prioridad de dimensiones.
- Dentro de cada grupo, `Tag.priorityOrder` define el ranking de etiquetas.
- El criterio funcional «Fecha de creación» se añade siempre como último criterio implícito y se implementa técnicamente mediante `Item.id ASC`.

### 7.1. Asignación de prioridades

- Las prioridades son enteros únicos dentro de su ámbito: grupos de una colección y etiquetas de un grupo. Los valores menores tienen mayor prioridad.
- Al crear o reordenar una colección, las prioridades nuevas o reasignadas se generan sin reservar huecos deliberadamente. Al añadir al final se utiliza la prioridad máxima existente más uno (o uno si no hay registros).
- La eliminación de un grupo o etiqueta puede dejar huecos en las prioridades restantes; no es obligatorio compactarlas si su orden relativo se conserva.
- Al guardar una reordenación explícita, se asignan prioridades consecutivas desde uno en cada colección reordenada.

### 7.2. Materialización del orden de elementos

- `Item.position` se persiste como entero `Long` positivo y su unicidad dentro de cada colección se garantiza en la capa de aplicación. No es una preferencia independiente ni editable por el usuario.
- Al crear un elemento o cambiar o retirar sus asignaciones, se calcula el orden lexicográfico de la colección y se actualizan las posiciones necesarias. Se permite recalcular todas las posiciones de la colección, asignando valores consecutivos desde uno; no se reservan huecos para futuras inserciones.
- Al eliminar un elemento no es necesario modificar las posiciones restantes; los huecos resultantes son válidos.
- Al eliminar etiquetas o grupos, o guardar una modificación de prioridades, se recalcula el orden de la colección afectada y se actualizan las posiciones necesarias. Crear grupos o etiquetas sin asignaciones, o cambiar sus nombres o colores, no requiere actualizar posiciones si el orden relativo de los elementos no cambia.
- El cálculo y la persistencia de posiciones deben completarse dentro de la misma transacción que la operación que afecta al orden. No se debe confirmar un estado con posiciones que contradigan el orden lexicográfico.
- Las consultas de listado usarán `WHERE collection_id = :collectionId ORDER BY position ASC`, aprovechando el índice compuesto (`collection_id`, `position`). Los filtros conservan el orden relativo y no modifican las posiciones persistidas.

## 8. Relaciones y consultas principales

El repositorio necesitará soportar como mínimo:

- Listar colecciones por orden de creación ascendente, utilizando `Collection.id ASC` como criterio técnico.
- Listar grupos de una colección por prioridad de ordenación.
- Listar etiquetas de un grupo por su orden.
- Listar elementos de una colección con sus asignaciones, recuperando los elementos de la base de datos mediante `ORDER BY position ASC`.
- Buscar elementos por coincidencia parcial normalizada del nombre, realizando la normalización y comparación en la capa de aplicación.
- Filtrar por `TagType` mediante una etiqueta concreta o ausencia de asociación.
- Combinar el texto de búsqueda y todas las condiciones de filtros mediante AND.
- Recuperar el detalle de un elemento con todos los grupos y la etiqueta seleccionada o ausencia.
- Importar/exportar el grafo completo de datos.

## 9. Migraciones

Room debe mantener el esquema versionado y las migraciones explícitas. No se debe usar destrucción de base de datos como mecanismo ordinario para actualizar la app, porque los datos del usuario son importantes y locales.


<!-- Fin del documento 04_MODELO_DE_DOMINIO_Y_DATOS.md -->

---


<!-- Inicio del documento 05_ARQUITECTURA_TECNICA.md -->

# 05. Arquitectura técnica

## 1. Decisiones tecnológicas acordadas

| Área | Decisión |
|---|---|
| Nombre del proyecto y de la aplicación | Pinax |
| Application ID | `com.albertomrmekko.pinax` |
| Namespace de Android y paquete raíz del código Kotlin | `com.albertomrmekko.pinax` |
| Plataforma | Android (móviles) |
| Lenguaje | Kotlin |
| UI | Jetpack Compose |
| Navegación entre pantallas | Jetpack Navigation 3 |
| Preferencias locales | Jetpack DataStore Preferences |
| Persistencia estructurada | Room sobre SQLite |
| Patrón de presentación | MVVM |
| Acceso a datos | Repository |
| Formato de intercambio | JSON |
| Operación | Local, sin cuenta y sin necesidad de Internet |

Estas decisiones han sido aceptadas por el Product Owner.

## 2. Arquitectura lógica propuesta

Se propone una arquitectura sencilla de dos capas principales (UI y datos), con reglas de negocio coordinadas en repositorios/servicios. Una capa de dominio independiente o casos de uso específicos se pueden introducir cuando ayuden a mantener reglas complejas compartidas; no es necesario crear capas o módulos adicionales sin beneficio claro.

```mermaid
flowchart TD
    UI[Jetpack Compose UI]
    VM[ViewModels - MVVM]
    DOMAIN[Reglas de negocio / servicios de aplicación]
    REPO[Repositories]
    DAO[Room DAOs]
    DB[(Room Database / SQLite)]
    PREF[Preferencias locales - DataStore Preferences]
    FILE[Adaptador SAF / JSON]

    UI -->|acciones del usuario| VM
    VM -->|comandos / observación| DOMAIN
    DOMAIN --> REPO
    REPO --> DAO
    DAO --> DB
    REPO --> PREF
    VM -->|estado UI| UI
    DOMAIN --> FILE
    FILE -->|JSON + URI concedida| REPO
```

La dirección de dependencias debe mantenerse: Composables no acceden directamente a DAOs ni a Room; ViewModels no deben ejecutar SQL; los repositorios encapsulan los orígenes de datos.

### Inyección de dependencias

Se utilizará inyección de dependencias manual. Un contenedor de aplicación construirá y compartirá las dependencias de larga duración, como la base de datos Room y los repositorios. Las clases recibirán sus dependencias preferentemente por constructor, lo que permitirá sustituirlas por implementaciones de prueba.

Los ViewModels se crearán mediante factories y se vincularán al ciclo de vida de la pantalla o de navegación correspondiente; no se mantendrán como objetos globales en el contenedor. Se integrarán con Navigation 3 y con el ciclo de vida de la entrada de navegación correspondiente.

Si la aplicación crece y la gestión manual de dependencias o de sus ciclos de vida se vuelve difícil de mantener, se podrá reconsiderar el uso de Hilt. Su adopción no está decidida.

### Navegación

La navegación entre pantallas se implementará con Jetpack Navigation 3. La pila de navegación y el ciclo de vida de los ViewModels deberán respetar el comportamiento de búsqueda y filtros acordado: conservar los criterios al visitar el detalle de un elemento y volver a la lista de la colección, y descartarlos al salir de dicho contexto.

## 3. Responsabilidades

### UI — Jetpack Compose

- Renderizar las pantallas descritas en `03_UX_Y_NAVEGACION.md`.
- Capturar acciones del usuario.
- Mostrar listas, menús, selectores, formularios, confirmaciones, errores y estados vacíos.
- Recoger un estado observable desde ViewModels.
- No contener reglas de unicidad, cascada, filtrado o persistencia.

### ViewModels — MVVM

- Exponer el estado de cada pantalla.
- Recibir acciones de UI y delegar operaciones a repositorios/servicios.
- Coordinar estados de carga, validación y errores de operaciones.
- No mantener referencias directas a `Activity`, `Context` ni a DAOs si no es estrictamente necesario.
- No implementar directamente lógica SQL.

### Reglas de negocio / servicios de aplicación

Responsabilidades sugeridas:
- Validar los nombres y normalizarlos temporalmente mediante una función común, sin persistir la representación normalizada.
- Verificar la unicidad según el ámbito de cada entidad, comparando en memoria los nombres normalizados.
- Asegurar que la comprobación de unicidad y la correspondiente escritura se ejecuten dentro de la misma transacción.
- Mantener la regla de máximo una etiqueta por grupo y elemento.
- Inicializar y actualizar prioridades de ordenación.
- Centralizar el cálculo de la ordenación lexicográfica y el mantenimiento transaccional de `Item.position` cuando cambien los datos que determinan el orden.
- Construir condiciones de filtro AND.
- Validar consistencia del grafo al importar.

Estas responsabilidades pueden estar dentro de métodos de repositorio o en servicios/casos de uso dedicados. La separación exacta no está cerrada; las reglas de normalización y unicidad deben centralizarse en la capa de aplicación, evitando duplicar su implementación en UI y repositorios. La base de datos no impondrá restricciones de unicidad sobre los nombres.

### Repositories

Repositorios recomendados por responsabilidad (la agrupación final puede ser más compacta):

- `CollectionRepository`: CRUD y listado de colecciones.
- `TagTypeRepository`: CRUD y orden de grupos.
- `TagRepository`: CRUD y orden de etiquetas.
- `ItemRepository`: creación, eliminación, detalle, búsqueda, filtrado y asignaciones.
- `BackupRepository` o `DataTransferService`: importación/exportación completa.
- `UserPreferencesRepository`: preferencia visual.

Los repositorios actúan como frontera entre la UI/dominio y las fuentes de datos.

### Persistencia — Room / SQLite

La base de datos local de Pinax no tendrá una capa adicional de cifrado. No se requiere gestión de claves de cifrado ni protección adicional específica de la base de datos para el MVP.

- Entidades Room para `Collection`, `TagType`, `Tag`, `Item` e `ItemTag`.
- `Collection`, `TagType`, `Tag` e `Item` tendrán `id: Long` con `@PrimaryKey(autoGenerate = true)`; su DDL SQLite obligatorio será `INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`.
- `ItemTag` no recibe un ID sustituto; su clave primaria compuesta es (`itemId`, `tagTypeId`). `tagId` se valida mediante una clave foránea compuesta (`tagId`, `tagTypeId`) hacia (`Tag.id`, `Tag.tagTypeId`).
- La entidad `Tag` debe declarar una restricción o índice único sobre (`id`, `tagTypeId`) para que pueda ser referenciada por la clave foránea compuesta de `ItemTag`.
- `ItemTag` y `Tag` no almacenan `collectionId`; la capa de aplicación obtiene la colección de la etiqueta mediante `Tag.tagTypeId` → `TagType.collectionId` y comprueba, dentro de la transacción de asignación, que coincide con `Item.collectionId`.
- DAOs para consultas y operaciones.
- Claves foráneas, índices y restricciones para proteger integridad.
- Índice compuesto (`collection_id`, `position`) en `items` para recuperar los elementos de cada colección ya ordenados.
- Transacciones para operaciones compuestas: crear colección junto a su configuración; crear elemento junto con asignaciones; eliminar jerarquías; importar un conjunto completo.
- Exportación del esquema Room y migraciones versionadas.

### Preferencias visuales

La preferencia claro/oscuro es configuración de aplicación, no una entidad de dominio. Se persistirá mediante Jetpack DataStore Preferences, a través de un repositorio de preferencias. La UI observará el valor a través de un ViewModel. El valor predeterminado será DARK.

### Importación/exportación

- El acceso a archivos del usuario se hará mediante el Storage Access Framework de Android.
- El formato es JSON.
- Un componente dedicado de exportación obtiene una instantánea coherente y construye el JSON sin modificar los datos de origen.
- Un componente dedicado de importación lee, valida y transforma el JSON, prepara las equivalencias de IDs y coordina con la capa de datos la reconstrucción consistente. La lógica de validación y mapeo JSON no debe residir en Composables.
- La sustitución de los datos debe ejecutarse como operación atómica en la base de datos.

## 4. Flujos internos principales

### Crear una colección

1. UI envía el nombre al ViewModel.
2. ViewModel delega en el servicio/repositorio.
3. Dentro de una única transacción, la capa de aplicación normaliza temporalmente el nombre y comprueba su unicidad global comparándolo con los nombres de las colecciones existentes, también normalizados en memoria.
4. Si la validación es satisfactoria, se inserta la colección.
5. En la misma transacción se crea la configuración implícita de ordenación: fecha de creación ascendente como único criterio.
6. Se actualiza el estado de UI.

### Editar colección

1. UI envía el identificador de la colección y el nuevo nombre al ViewModel.
2. ViewModel delega en el servicio/repositorio.
3. Dentro de una única transacción, la capa de aplicación normaliza temporalmente el nuevo nombre y comprueba su unicidad global comparándolo con los nombres de las demás colecciones, excluyendo la propia colección de la comparación.
4. Si la validación es satisfactoria, se actualiza únicamente el nombre de la colección.
5. Si la validación o la actualización falla, la operación no debe dejar cambios parciales.

### Crear grupo de etiquetas con sus etiquetas iniciales

1. Recibir el nombre del grupo y una lista de una o más etiquetas, cada una con nombre y color.
2. Iniciar una única transacción para las comprobaciones y la escritura.
3. Validar que el nombre del grupo sea válido y único dentro de la colección, comparándolo tras normalización temporal con los nombres de los grupos existentes en esa colección.
4. Validar que la lista contiene al menos una etiqueta.
5. Validar los nombres de todas las etiquetas y su unicidad en toda la colección, no solo dentro del grupo. La comprobación debe comparar los nombres normalizados de las etiquetas nuevas entre sí y con los nombres de todas las etiquetas existentes en la colección.
6. Validar que cada color pertenece a la paleta permitida.
7. Insertar el grupo y todas sus etiquetas iniciales en la misma transacción.
8. Calcular la prioridad del grupo como último grupo existente, inmediatamente antes de la fecha de creación fija.
9. Asignar a las etiquetas su `priorityOrder` siguiendo exactamente el orden en que se añadieron al formulario.
10. Si cualquier validación o inserción falla, revertir la operación completa.

### Editar grupo y sus etiquetas

1. Recibir el grupo existente y el conjunto final de cambios: nombre del grupo, etiquetas nuevas, etiquetas modificadas y etiquetas que se eliminarán.
2. Iniciar una única transacción para las comprobaciones y la escritura.
3. Validar el nombre del grupo y su unicidad dentro de la colección mediante normalización temporal, excluyendo el propio grupo de la comparación.
4. Validar que el conjunto final de etiquetas contiene al menos una etiqueta.
5. Validar los nombres y colores de las etiquetas resultantes, aplicando la unicidad de nombre en toda la colección. La comprobación debe considerar el conjunto final de etiquetas, comparando los nombres normalizados entre sí y con las etiquetas del resto de la colección; cada etiqueta existente que se esté modificando no debe compararse consigo misma.
6. Actualizar el nombre del grupo si corresponde.
7. Insertar las etiquetas nuevas al final del orden existente; las etiquetas modificadas conservan sus IDs y asociaciones.
8. Eliminar las etiquetas retiradas y sus asociaciones con elementos, siempre que quede al menos una etiqueta en el grupo.
9. Si se han eliminado etiquetas y ello puede afectar al orden, recalcular y actualizar `Item.position` de la colección.
10. Persistir todas las modificaciones en la misma transacción; si falla una validación o escritura, revertir la operación completa.

No existe un flujo independiente de UI para crear, editar o eliminar etiquetas: esas operaciones se realizan desde la pantalla de creación/edición del grupo. La reordenación de las etiquetas se realiza por separado desde la configuración de ordenación de la colección.

### Crear elemento

1. UI envía el nombre del elemento y las asignaciones iniciales al ViewModel.
2. ViewModel delega en el servicio/repositorio.
3. Iniciar una única transacción para la comprobación de unicidad y la creación.
4. La capa de aplicación normaliza temporalmente el nombre y comprueba que no exista otro elemento con un nombre equivalente dentro de la misma colección, comparándolo con los nombres de los elementos existentes en esa colección.
5. Si la validación es satisfactoria, insertar el elemento junto con sus asignaciones iniciales en la misma transacción.
6. Calcular el orden de la colección con el nuevo elemento y persistir las posiciones necesarias antes de confirmar la transacción.
7. Si la validación, la inserción o la actualización de posiciones falla, revertir la operación completa.

### Asignar etiqueta a elemento

1. Iniciar una transacción y obtener el grupo real de la etiqueta mediante `Tag.tagTypeId`.
2. Comprobar en la capa de aplicación que el elemento y la etiqueta pertenecen a la misma colección (`Item.collectionId == TagType.collectionId`).
3. Insertar o sustituir la asociación identificada por (`itemId`, `tagTypeId`), utilizando el `tagId` seleccionado.
4. La clave primaria compuesta de `ItemTag` garantiza que no existan dos asociaciones para el mismo elemento y grupo; la clave foránea compuesta garantiza que `tagId` pertenece al `tagTypeId` indicado.
5. Recalcular el orden de la colección y actualizar las posiciones necesarias dentro de la misma transacción. La retirada de una asociación también requiere este mantenimiento.
6. Si la comprobación o la escritura falla, revertir la transacción.

### Filtrar elementos y recuperar su orden materializado

1. Obtener texto de búsqueda y selecciones activas del panel.
2. Recuperar los elementos candidatos de la colección mediante el repositorio/DAO con `ORDER BY position ASC` y, en la capa de aplicación, normalizar temporalmente tanto el texto de búsqueda como los nombres de los elementos para realizar la coincidencia parcial.
3. Convertir `Todas` en ausencia de condición, `Sin etiqueta` en ausencia de asociación y una etiqueta concreta en igualdad por ID.
4. Combinar el resultado de la búsqueda por nombre y las condiciones de todos los grupos mediante AND.
5. Conservar el orden relativo por `position` de los elementos resultantes, sin recalcular la ordenación lexicográfica durante la lectura.

La comparación normalizada de nombres se realizará en Kotlin, en la capa de aplicación, y no mediante una consulta SQL que intente reproducir estas reglas. El resto de filtros puede ejecutarse con SQL, en memoria o de forma híbrida, manteniendo el orden por `position` recuperado de la base de datos.

## 5. Concurrencia y transacciones

Aunque el uso esperado es de un único usuario y una sola instalación, operaciones compuestas deben ser transaccionales. Las comprobaciones de unicidad de nombres y la correspondiente inserción o actualización deben ejecutarse dentro de la misma transacción. Todas las operaciones de creación o edición que afecten a nombres deben pasar por la capa de aplicación, evitando rutas de escritura que eludan esas comprobaciones.

- Crear colección + configuración inicial.
- Crear elemento + asociaciones iniciales.
- Crear un grupo + una o más etiquetas iniciales.
- Editar un grupo + añadir, modificar o eliminar sus etiquetas, manteniendo al menos una.
- Modificar las asociaciones de un elemento.
- Eliminar colección/grupo/etiqueta/elemento y sus dependencias.
- Importar la colección completa.
- Guardar cambios de prioridad y actualizar las posiciones de los elementos de la colección.

Toda operación que afecte al orden debe incluir el mantenimiento de `Item.position` en su misma transacción, según las reglas del apartado 04.7.

Una operación que falle no debe dejar un estado parcialmente actualizado.

## 6. Pruebas recomendadas

- Unitarias de la función común de normalización, incluidos acentos, mayúsculas/minúsculas, distinción entre `n` y `ñ` y conservación de espacios internos.
- Pruebas de repositorio para la unicidad de colecciones, grupos, etiquetas y elementos según sus respectivos ámbitos.
- Pruebas de creación y edición que comprueben duplicidades entre registros existentes y entre varios nombres incluidos en una misma operación.
- Unitarias de algoritmo de búsqueda parcial normalizada.
- Unitarias de algoritmo de ordenación, incluidos elementos sin etiqueta.
- Pruebas de DAO/Room y repositorio que verifiquen el orden por `position`, el mantenimiento transaccional de posiciones y prioridades, los huecos permitidos tras eliminaciones y la reconstrucción durante la importación.
- Unitarias de construcción de filtros AND.
- Pruebas de DAO/Room para la clave primaria compuesta de `ItemTag`, la clave foránea compuesta hacia `Tag`, las cascadas y la restricción `UNIQUE(id, tag_type_id)` de `Tag`.
- Pruebas de repositorio para comprobar que las asociaciones no conectan elementos y etiquetas de colecciones distintas; verificar que la comprobación se realiza dentro de la transacción.
- Pruebas de repositorio para operaciones transaccionales.
- Pruebas de importación/exportación con archivo válido, archivo truncado, versión desconocida, relaciones inválidas y nombres duplicados según las reglas de normalización.
- Pruebas de importación con datos existentes: cancelación sin cambios, sustitución completa confirmada, generación de IDs con historial previo sin exigir que empiecen en uno, conservación del orden y de las relaciones, y reversión ante un fallo después de eliminar los datos anteriores.
- Pruebas de UI para flujos principales, mensajes de confirmación y estados vacíos.

La cobertura mínima exigida es del 60 % de líneas de código de producción, medida globalmente sobre el proyecto. El porcentaje se refiere a cobertura de líneas, no a cobertura de ramas o instrucciones.

## 7. Versiones técnicas acordadas

- Android: `minSdk = 26` (Android 8.0), `targetSdk = 37` (Android 17) y `compileSdk = 37.1`. El nivel menor 1 de compilación permite usar el BOM de Compose acordado; no modifica `targetSdk` ni `minSdk`.
- Kotlin: `2.4.21`. El plugin del compilador de Compose usará la misma versión.
- Jetpack Compose: BOM estable `2026.12.00`.
- Room 3: `3.0.3`, con KSP para la generación de código.
- Gradle: `9.6.1`; Android Gradle Plugin (AGP): `9.3.1`; KSP: `2.3.12`; JDK para la compilación: `17`.

La compatibilidad conjunta de estas versiones y de las herramientas de compilación deberá comprobarse mediante una compilación, la generación de código de Room y una prueba básica de base de datos.

### Distribución, firma y actualización

Pinax se distribuirá fuera de tiendas mediante un archivo APK compartido e instalado manualmente en el dispositivo. Las actualizaciones se entregarán e instalarán de la misma manera, sin descarga automática ni aviso de actualización en la aplicación.

Los APK de distribución se firmarán con una clave de release propia. La clave y sus contraseñas se conservarán de forma segura para poder firmar las siguientes versiones. Cada actualización conservará el identificador de aplicación `com.albertomrmekko.pinax` y una firma compatible, e incrementará `versionCode`. `versionName` identificará la versión visible para el usuario.

## 7.1. Decisiones técnicas aún no cerradas

Consultar `08_DECISIONES_PENDIENTES.md` para las decisiones aún no cerradas. Las versiones concretas de Navigation 3 y DataStore Preferences deberán seleccionarse y verificarse con el conjunto de dependencias acordado.

## 8. Referencias oficiales

Las tecnologías elegidas tienen documentación oficial mantenida por Android:

- [Jetpack Compose](https://developer.android.com/compose) — toolkit moderno recomendado para interfaces nativas Android.
- [Room](https://developer.android.com/training/data-storage/room) — abstracción sobre SQLite, con validación de consultas en compilación y soporte para migraciones.
- [Recomendaciones de arquitectura Android](https://developer.android.com/topic/architecture/recommendations) — UI/data layers, Repository, ViewModel, Flows y flujo unidireccional.
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) — persistencia de preferencias simples.


<!-- Fin del documento 05_ARQUITECTURA_TECNICA.md -->

---


<!-- Inicio del documento 06_IMPORTACION_EXPORTACION.md -->

# 06. Importación y exportación

## 1. Objetivo

Permitir que el usuario genere una copia portable de toda la información de la aplicación y pueda restaurarla en otra instalación vacía. La información se intercambia en un archivo JSON.

La importación está disponible tanto en una instalación nueva como en una aplicación que ya contiene datos. En este último caso, se requiere una advertencia y la confirmación del usuario antes de sustituir completamente los datos de clasificación.

## 2. Interacción Android recomendada

Se recomienda utilizar el **Storage Access Framework (SAF)** de Android. No es necesario pedir permiso general de lectura/escritura del almacenamiento: el usuario elige un documento o destino mediante el selector del sistema y la aplicación recibe acceso al URI seleccionado.

### Importar

Flujo:

1. En el menú desplegable de ajustes de la lista de colecciones, el usuario pulsa «Importar datos».
2. La app abre el selector del sistema para seleccionar un documento JSON, preferentemente mediante `ACTION_OPEN_DOCUMENT`.
3. El usuario elige el archivo en Descargas u otra ubicación/proveedor disponible.
4. La app lee el contenido desde el URI concedido.
5. La app valida sintaxis JSON, versión de formato, campos obligatorios, tipos, IDs, unicidad, referencias y reglas de negocio.
6. Si la app ya tiene datos de clasificación, muestra una advertencia indicando que se sustituirán todos por los del archivo. Si el usuario cancela, termina el proceso sin cambiar los datos.
7. Si no existen datos, o si el usuario confirma la sustitución, se importan los datos del archivo.
8. La eliminación de los datos anteriores, cuando existan, y la inserción de los nuevos se realizan en una misma transacción. Si falla cualquier paso, la base de datos conserva íntegramente el estado anterior.
9. Se informa del resultado al usuario.

Si la aplicación está vacía, la importación no necesita advertencia de pérdida de datos, aunque se recomienda mostrar un resumen/confirmación de importación.

### Exportar

Flujo:

1. En el menú desplegable de ajustes de la lista de colecciones, el usuario pulsa «Exportar datos».
2. La app construye una instantánea completa de los datos.
3. Serializa la instantánea a JSON.
4. Abre el selector del sistema para crear un documento, mediante `ACTION_CREATE_DOCUMENT`.
5. Propone un nombre de archivo que incluya una fecha, por ejemplo `clasificador_backup_2026-11-25.json`.
6. El usuario elige la ubicación: puede ser Descargas, almacenamiento local u otra ubicación proporcionada por el sistema.
7. La app escribe el JSON en el URI concedido e informa del resultado.

`ACTION_CREATE_DOCUMENT` no reemplaza silenciosamente un archivo existente del mismo nombre; Android puede proponer un nombre con sufijo. La app no debe asumir que el destino será siempre Descargas.

## 3. Reglas de sustitución

- Una exportación correcta debe incluir toda la información necesaria para una importación correcta según la versión del formato.
- En la versión 1 todos los campos son obligatorios; no hay campos opcionales ni se admite `null`.
- Se rechazará el archivo si contiene campos desconocidos o referencias inválidas. Se informará del error y no se modificarán los datos existentes.
- Los arrays vacíos serán válidos cuando representen un estado permitido por las reglas de negocio. Por ejemplo, una colección puede no tener elementos. Un grupo de etiquetas existente debe conservar al menos una etiqueta.
- Se rechazarán valores `null` y claves duplicadas en cualquier objeto.

- La importación no fusiona datos automáticamente.
- Si existen datos de clasificación, se avisa de que se sustituirán todos; tras la confirmación se reemplazan por completo, sin fusionarlos con los importados.
- Si el usuario cancela la confirmación, no se modifica nada.
- Si el usuario cancela el selector, no se modifica nada.
- Un archivo mal formado, incompleto, incompatible o con referencias incoherentes se rechaza.
- La validación debe completarse antes de eliminar los datos actuales.
- La capa de aplicación comprobará la unicidad de todos los nombres del archivo mediante la misma función de normalización y respetando el ámbito de unicidad de cada entidad.
- La eliminación de los datos anteriores y la reconstrucción de los datos importados deben ser una única operación atómica/transaccional.
- Los errores de lectura, parseo, validación o escritura no deben producir una importación parcial.

## 4. Contenido que debe exportarse

El archivo debe permitir reconstruir toda la información funcional:

- Colecciones y sus IDs/nombres.
- Grupos de etiquetas y sus IDs/nombres/prioridades.
- Etiquetas y sus IDs, nombres, identificadores de color y prioridades dentro del grupo.
- Elementos y sus IDs/nombres.
- Asociaciones entre elementos y etiquetas, representadas mediante referencias a los IDs de las etiquetas asignadas. `ItemTag` no incluye un ID propio en el formato actual.
- La prioridad de ordenación de grupos y etiquetas.

Los IDs de origen de `Collection`, `TagType`, `Tag` e `Item` se exportan como referencias y para conservar su orden. Al importar se generan IDs nuevos en orden ascendente de los IDs de origen dentro de cada entidad. La importación mantiene una equivalencia temporal por entidad entre el ID de origen y el generado, y reconstruye cada asociación `ItemTag` con los nuevos IDs del elemento, grupo y etiqueta; `ItemTag` no tiene identificador propio. La validación de que elemento y etiqueta pertenecen a la misma colección se realiza antes de confirmar la importación.

El criterio funcional «Fecha de creación» no requiere un campo temporal en el JSON: se reconstruye mediante el orden ascendente de los IDs de los elementos (`Item.id ASC`).

`Item.position` no forma parte del formato JSON de importación ni de exportación: es un dato derivado. Durante la importación se reconstruirá para cada colección a partir de las prioridades, las asociaciones y el orden de los IDs de origen, asignando posiciones consecutivas desde uno. La escritura de los datos, las asociaciones y las posiciones se realizará de forma transaccional.

La preferencia visual (tema oscuro/claro) no se exporta ni forma parte de los datos importables. Una importación no debe modificar la preferencia visual configurada localmente en el dispositivo.

## 5. Formato JSON versión 1

**Estado: APROBADO.** El archivo utiliza UTF-8 y la estructura y los nombres exactos de campos del siguiente ejemplo. Todos los campos son obligatorios y no admiten `null`; se rechazan propiedades desconocidas o duplicadas. `format` es siempre `pinax-backup` y `schemaVersion` es el entero `1`. `exportedAt` es una fecha UTC válida con milisegundos y sufijo `Z`, con formato `yyyy-MM-dd'T'HH:mm:ss.SSS'Z'`. Los IDs de origen de `Collection`, `TagType`, `Tag` e `Item` son números enteros `Long` y se sustituyen durante la importación por IDs nuevos, conservando el orden de origen. `ItemTag` no tiene ID propio. No existe un campo `creationDate`; el criterio funcional de antigüedad se basa en `Item.id ASC`. La preferencia visual queda expresamente excluida.

```json
{
  "format": "pinax-backup",
  "schemaVersion": 1,
  "exportedAt": "2026-11-25T14:00:00.000Z",
  "collections": [
    {
      "id": 1,
      "name": "Películas",
      "tagTypes": [
        {
          "id": 10,
          "name": "Visualización",
          "priorityOrder": 1,
          "tags": [
            {
              "id": 100,
              "name": "Vista",
              "color": "GREEN",
              "priorityOrder": 1
            },
            {
              "id": 101,
              "name": "No Vista",
              "color": "RED",
              "priorityOrder": 2
            }
          ]
        }
      ],
      "items": [
        {
          "id": 1000,
          "name": "Toy Story",
          "tagIds": [100]
        }
      ]
    }
  ]
}
```

### Semántica de la versión 1

- `format`: identificador del formato para detectar otros JSON.
- `schemaVersion`: versión entera del esquema; cambios incompatibles requieren migración/versionado.
- `exportedAt`: instante en que se generó el archivo.
- `collections`: colección completa de colecciones.
- `tagTypes`: colección de grupos de la colección. El orden físico del array no determina la prioridad.
- `priorityOrder` de `tagTypes`: posición entre grupos; la fecha de creación no aparece como grupo y se añade al final automáticamente.
- `tags`: array no vacío de etiquetas de un grupo; todo grupo incluido en el archivo debe contener al menos una etiqueta.
- `color`: identificador de texto obligatorio de un color de la paleta admitida; por ejemplo, `GREEN`. No contiene un valor hexadecimal ni la definición visual del color.
- `priorityOrder` de `tags`: posición de la etiqueta dentro de su grupo. El orden físico del array `tags` no determina la prioridad; para grupos y etiquetas, `priorityOrder` determina el orden relativo.
- `items`: elementos de la colección.
- Los campos `id` de `collections`, `tagTypes`, `tags` e `items` contienen los IDs `Long` originales como números enteros JSON.
- `tagIds`: IDs numéricos de las etiquetas asignadas al elemento; se omiten grupos sin selección. Cada referencia se resuelve dentro de la misma colección.
- No existe un ID independiente para una asociación `ItemTag`; las referencias del archivo se traducen mediante las equivalencias de IDs del elemento, su grupo y sus etiquetas. Los IDs nuevos de elemento y grupo forman la clave primaria compuesta de la asociación.
- No se exporta una fecha de creación del elemento. El orden de antigüedad se reconstruye mediante `items.id` ascendente.

### Validaciones

- El identificador de formato debe ser reconocido.
- La versión debe estar soportada por la aplicación.
- Los IDs de `Collection`, `TagType`, `Tag` e `Item` deben ser únicos para cada entidad en todo el archivo. Las referencias deben existir y respetar las relaciones y ámbitos del modelo.
- Las asociaciones `ItemTag` se reconstruirán con la clave compuesta (`itemId`, `tagTypeId`), que no puede repetirse.
- Cada etiqueta debe pertenecer a un grupo de la misma colección.
- Cada grupo de etiquetas debe contener al menos una etiqueta; se rechaza un grupo cuyo array `tags` esté vacío o ausente.
- Cada elemento y sus etiquetas asociadas deben pertenecer a la misma colección.
- Un elemento no puede tener dos etiquetas del mismo grupo.
- La capa de aplicación debe comprobar la unicidad de todos los nombres del archivo, aplicando las reglas de normalización y el ámbito de unicidad correspondiente a cada entidad.
- `color` debe contener un identificador de la paleta admitida.
- Los valores de prioridad deben ser enteros positivos y únicos dentro de su ámbito; se admiten huecos en el archivo, que se compactarán durante la importación conservando el orden relativo.
- `exportedAt` debe ser un instante UTC válido con milisegundos y sufijo `Z`. No existe una fecha de creación por elemento.

### Validación y reconstrucción durante la importación

Un componente dedicado leerá y validará el JSON y transformará su contenido para preparar la reconstrucción. La capa de datos ejecutará las inserciones y la sustitución en una transacción.

Para cada colección, se calcula el nuevo orden de los grupos según `priorityOrder`. Para cada grupo, se calcula también el nuevo orden de sus etiquetas según `priorityOrder`. Estos cálculos son independientes del orden de inserción por ID de origen.

La importación conservará el orden relativo de prioridad, pero reconstruirá prioridades consecutivas desde uno dentro de cada ámbito. Por ejemplo, las prioridades exportadas 1 y 3 se importarán como 1 y 2. El orden físico de los arrays no influirá en el resultado.

Las colecciones, grupos, etiquetas y elementos se insertarán respetando el orden ascendente de sus IDs de origen dentro de cada entidad, y las claves de destino serán generadas por la base de datos. Si esta tenía datos anteriormente, los IDs generados pueden no empezar por uno ni ser consecutivos; lo obligatorio es conservar su orden relativo, sin reiniciar `sqlite_sequence`. Primero se insertarán los padres necesarios; las equivalencias de IDs de origen a IDs nuevos permitirán reconstruir las referencias y las asociaciones una vez disponibles las entidades correspondientes. `Item.position` se recalculará conforme a las reglas ya establecidas. Si la validación o la escritura falla, se conservará íntegro el estado anterior.

## 6. Compatibilidad futura

El archivo debe estar versionado desde la primera versión. Si una futura versión cambia el esquema:

- La app debe identificar la versión del archivo antes de modificar la base de datos.
- Debe migrar versiones antiguas explícitamente o rechazarlas con un mensaje comprensible.
- Nunca debe interpretar silenciosamente un formato desconocido como si fuera el actual.
- La importación debe conservar los datos existentes si no se puede completar la migración/validación.

## 7. Seguridad y privacidad

- No se envían los datos a un servidor de la aplicación.
- El proceso usa el URI concedido por el selector del sistema.
- No se requieren permisos amplios de almacenamiento para el flujo descrito.
- La copia, recuperación y transferencia de los datos de clasificación se realizarán mediante la exportación e importación manual de archivos JSON. La aplicación excluirá sus datos de los mecanismos automáticos de copia y transferencia de Android, mediante la configuración aplicable a las versiones compatibles. La preferencia visual permanece local y queda excluida del archivo JSON.

## 8. Referencia oficial Android

- [Acceder a documentos y archivos mediante Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files) — describe `ACTION_OPEN_DOCUMENT`, `ACTION_CREATE_DOCUMENT`, el selector del sistema y el acceso mediante URI sin permisos generales.


<!-- Fin del documento 06_IMPORTACION_EXPORTACION.md -->

---


<!-- Inicio del documento 07_CRITERIOS_DE_ACEPTACION.md -->

# 07. Criterios de aceptación y pruebas

Los siguientes escenarios convierten los requisitos funcionales en comportamientos verificables. Cuando un criterio dependa de una decisión pendiente, se indica expresamente.

## Validación común de nombres

### AC-NAM-01 — Longitud máxima

Los nombres de colecciones, grupos de etiquetas, etiquetas y elementos de hasta 50 caracteres se aceptan si cumplen el resto de validaciones. Los nombres que superen 50 caracteres se rechazan. La comprobación se realiza después de eliminar los espacios iniciales y finales; los espacios internos cuentan como caracteres.

### AC-NAM-02 — Nombres obligatorios

Una cadena vacía o compuesta únicamente por espacios en blanco se rechaza para cualquiera de las cuatro entidades. Un nombre con espacios exteriores y al menos un carácter no blanco después de eliminarlos se valida normalmente.

### AC-NAM-03 — Conservación de espacios internos

Los espacios internos consecutivos se conservan y no se colapsan. `Toy Story`, `Toy  Story` y `Toy   Story` son diferentes a efectos de unicidad. Buscar `Toy` encuentra los tres; buscar `Toy  Story` respeta los dos espacios.

## 1. Colecciones

### AC-COL-01 — Crear colección

**Dado** que el usuario está en la pantalla de colecciones,  
**cuando** crea una colección con un nombre válido,  
**entonces** la colección aparece en la lista y dispone de una configuración de ordenación inicial cuyo único criterio es fecha de creación ascendente.

### AC-COL-02 — Unicidad global

**Dado** que ya existe una colección con un nombre,  
**cuando** el usuario intenta crear o renombrar otra colección con el mismo nombre tras normalización,  
**entonces** la operación se rechaza y se informa del conflicto.

### AC-COL-03 — Editar nombre

**Dada** una colección existente,  
**cuando** el usuario cambia su nombre por uno válido y único,  
**entonces** el nombre se actualiza sin modificar sus elementos, grupos, etiquetas ni configuración.

### AC-COL-04 — Eliminar colección

**Dada** una colección con elementos y etiquetas,  
**cuando** el usuario solicita eliminarla,  
**entonces** aparece una confirmación; si confirma, desaparece la colección y todos sus datos dependientes; si cancela, nada cambia.

### AC-COL-05 — Orden cronológico de colecciones

**Dado** que existen varias colecciones creadas en momentos diferentes,  
**cuando** se muestra la lista inicial de colecciones,  
**entonces** aparecen ordenadas desde la más antigua hasta la más reciente. Cambiar el nombre de una colección no altera su posición en la lista.

## 2. Grupos y etiquetas

### AC-TAG-01 — Unicidad de grupo

Un grupo de etiquetas no puede compartir nombre normalizado con otro grupo de la misma colección, aunque sí puede existir el mismo nombre en otra colección.

### AC-TAG-02 — Unicidad de etiqueta a nivel de colección

Una etiqueta llamada `Vista` en un grupo impide crear otra etiqueta llamada `vista` o `VÍSTA` en otro grupo de la misma colección, pero no impide crear una etiqueta equivalente en otra colección.

### AC-TAG-03 — Cambiar nombre/color

Al cambiar nombre o color de una etiqueta ya asignada, los elementos siguen apuntando a la misma etiqueta y muestran el nuevo nombre/color.

### AC-TAG-04 — Eliminar etiqueta

Al retirar una etiqueta en el formulario no aparece confirmación individual ni se alteran los datos persistidos. Al guardar, si el grupo conserva al menos una etiqueta, la etiqueta retirada y sus asociaciones desaparecen; al cancelar, permanecen intactas. No se puede guardar un grupo sin etiquetas.

### AC-TAG-05 — Eliminar grupo

Al eliminar un grupo aparece confirmación. Si se confirma, desaparecen el grupo, todas sus etiquetas y todas las asociaciones correspondientes; los demás grupos mantienen su orden relativo.

### AC-TAG-06 — Color limitado

El selector de color solo ofrece entradas de la paleta predefinida; no acepta un valor libre. Los colores deben ser legibles en ambos temas visuales.

### AC-TYP-01 — Crear grupo con una o más etiquetas

Al crear un grupo, el usuario debe proporcionar su nombre y al menos una etiqueta con nombre y color válido. El grupo y sus etiquetas se crean conjuntamente. Si no se añade ninguna etiqueta, la operación se rechaza y no se crea el grupo.

### AC-TYP-02 — Editar grupo y gestionar sus etiquetas

Desde la pantalla de edición de un grupo, el usuario puede modificar el nombre del grupo, añadir etiquetas, modificar el nombre y/o color de etiquetas existentes y eliminar etiquetas. Las etiquetas modificadas conservan sus IDs y asociaciones con elementos.

### AC-TYP-03 — El grupo conserva al menos una etiqueta

No se puede completar la edición de un grupo si el conjunto final de etiquetas está vacío. La eliminación del grupo completo sí puede eliminar todas sus etiquetas.

### AC-TYP-04 — Orden inicial de etiquetas

Al crear un grupo con varias etiquetas, el orden inicial de estas coincide con el orden en que se añadieron al formulario. Posteriormente, el usuario puede modificarlo mediante arrastrar y soltar desde la configuración de ordenación.

### AC-TYP-05 — Gestión integrada de etiquetas

La creación, consulta, edición y eliminación de etiquetas se realiza desde la pantalla de creación/edición del grupo. No existe una pantalla independiente para la gestión CRUD de etiquetas. La reordenación sigue estando en la configuración de ordenación.

## 3. Elementos y asignaciones

### AC-ITEM-01 — Crear elemento sin etiquetas

El usuario puede crear un elemento con un nombre válido sin seleccionar ninguna etiqueta.

### AC-ITEM-02 — Crear elemento con etiquetas

Durante la creación, el usuario puede seleccionar una etiqueta o ninguna para cada grupo; no puede seleccionar dos etiquetas del mismo grupo.

### AC-ITEM-03 — Nombre único por colección

No se permiten dos elementos con el mismo nombre normalizado dentro de una colección. El mismo nombre puede existir en otra colección.

### AC-ITEM-04 — Nombre inmutable

En el detalle de un elemento, el nombre se muestra como título no editable. No hay acción para renombrarlo.

### AC-ITEM-05 — Editar asociación

En detalle, cada grupo muestra la etiqueta asignada o «No seleccionada». Al abrir su selector se puede elegir otra etiqueta del mismo grupo o «No seleccionada».

### AC-ITEM-06 — Eliminar elemento

La eliminación requiere confirmación. Si se confirma, el elemento y sus asociaciones desaparecen definitivamente. Si se cancela, no cambia nada.

### AC-ITEM-07 — Integridad de grupo/colección

La capa de aplicación rechaza, dentro de la transacción correspondiente, cualquier asignación que conecte un elemento con una etiqueta de una colección distinta. La base de datos impide que un elemento tenga más de una etiqueta del mismo grupo mediante la clave primaria compuesta (`itemId`, `tagTypeId`) de `ItemTag`, y garantiza que `tagId` pertenece al `tagTypeId` indicado mediante la clave foránea compuesta hacia `Tag`.

### AC-ITEM-08 — Guardado inmediato de asociación

Al cambiar la etiqueta de un grupo en el detalle del elemento, o seleccionar «No seleccionada», la modificación queda persistida inmediatamente sin pulsar un botón adicional de guardado. Al salir y volver a abrir el detalle, se muestra la nueva asignación.

## 4. Búsqueda y filtros

### AC-FIL-01 — Búsqueda parcial

Con elementos `Toy Story`, `Toy Story 2` y `Matrix`, buscar `Toy` muestra los dos primeros y excluye `Matrix`.

### AC-FIL-02 — Búsqueda insensible a mayúsculas/tildes

Buscar `cancion` encuentra un elemento llamado `Canción`. Buscar `TOY` encuentra `Toy Story`.

### AC-FIL-03 — «Todas»

Un grupo con filtro «Todas» no restringe el resultado por ese grupo; incluye elementos con etiqueta y sin etiqueta.

### AC-FIL-04 — «Sin etiqueta»

Un grupo con filtro «Sin etiqueta» solo incluye elementos que no tengan asociación para ese grupo.

### AC-FIL-05 — AND entre condiciones

Si se selecciona Visualización = Vista y Valoración = 5 estrellas, solo aparecen elementos que cumplen ambas condiciones.

### AC-FIL-06 — AND con búsqueda

Si además se busca `Toy`, el resultado debe cumplir simultáneamente la coincidencia del nombre y todos los filtros activos.

### AC-FIL-07 — Una selección por grupo

El panel no permite seleccionar simultáneamente dos etiquetas diferentes del mismo grupo.

Al abrir el panel se muestran los filtros activos. Si no existen filtros activos, cada selector muestra «Todas». Cancelar conserva los filtros ya aplicados.

### AC-FIL-08 — Actualización de resultados al regresar del detalle

Dado un listado con búsqueda y filtros aplicados, cuando el usuario accede al detalle de un elemento y modifica sus asociaciones de etiquetas, al regresar se mantienen los criterios y se recalcula el resultado sobre los datos actuales. Si el elemento deja de cumplirlos, desaparece del listado. Si continúa cumpliéndolos, aparece en la posición que le corresponda según la ordenación actual.

### AC-FIL-09 — Restablecimiento al regresar a colecciones

Dada una colección con búsqueda o filtros activos, cuando el usuario vuelve desde su lista de elementos a la lista de colecciones y posteriormente vuelve a abrir esa colección, el listado aparece sin búsqueda ni filtros activos.

### AC-FIL-11 — Salida del contexto de elementos

Al acceder a cualquier pantalla distinta de la lista de elementos y el detalle de un elemento, se descartan el texto de búsqueda y los filtros activos. Al volver al listado, este aparece sin criterios activos.

### AC-FIL-10 — Limpiar búsqueda y filtros

Dado un listado con algún criterio de búsqueda o filtrado activo, cuando el usuario pulsa «Limpiar», se vacía el texto de búsqueda, todos los selectores vuelven a «Todas» y se muestran todos los elementos de la colección en su orden correspondiente.

## 5. Ordenación

### AC-SORT-01 — Orden inicial

En una colección recién creada sin grupos, los elementos se muestran del más antiguo al más reciente.

### AC-SORT-02 — Nuevo grupo

Si el orden es Grupo A → Grupo B → fecha y se crea Grupo C, el nuevo orden queda Grupo A → Grupo B → Grupo C → fecha.

### AC-SORT-03 — Nuevo tag

Una etiqueta nueva se añade al final del orden de etiquetas de su grupo.

### AC-SORT-04 — Orden lexicográfico

Los elementos se comparan primero por el primer grupo, después por el segundo, etc.; el criterio funcional «Fecha de creación» es el último. Su implementación técnica es `Item.id ASC`.

### AC-SORT-05 — Sin etiqueta al final

Para un grupo concreto, los elementos con una etiqueta asignada aparecen antes que los elementos sin etiqueta en ese grupo. Si dos elementos empatan en el criterio actual, se continúa con el siguiente criterio.

### AC-SORT-06 — Orden con filtros

Aplicar filtros no elimina ni modifica la configuración de ordenación; el subconjunto resultante conserva el mismo orden relativo.

### AC-SORT-07 — Persistencia

Tras modificar el orden y cerrar/reabrir la aplicación, la prioridad de grupos y etiquetas se conserva.

### AC-SORT-08 — Reordenación mediante arrastrar y soltar

El usuario puede cambiar mediante arrastrar y soltar el orden de prioridad de los grupos y, dentro de cada grupo, el orden de sus etiquetas. Al guardar y volver a abrir la configuración, se conserva el nuevo orden. El orden de inserción permanece como último criterio implícito y no se muestra en la interfaz.

### AC-SORT-09 — Antigüedad mediante ID

Cuando dos elementos empatan en todos los criterios de etiquetas, el elemento con menor `Item.id` aparece primero. Las nuevas inserciones reciben IDs superiores a los IDs asignados previamente en la tabla de elementos dentro de esa base de datos.

### AC-SORT-10 — Orden materializado

Los elementos se recuperan de Room mediante `ORDER BY position ASC`. Su orden coincide con el algoritmo lexicográfico completo, incluido el desempate por ID, con y sin filtros. Las posiciones son únicas dentro de la colección.

### AC-SORT-11 — Mantenimiento de posiciones y prioridades

Al crear un elemento, cambiar o retirar una asignación, eliminar una etiqueta o grupo, o modificar las prioridades, el orden materializado refleja el estado final de la operación. Las modificaciones necesarias se confirman en la misma transacción. No se reservan huecos deliberadamente en posiciones ni prioridades; las eliminaciones pueden dejar huecos válidos sin alterar el orden relativo restante.

### AC-SORT-12 — Reconstrucción durante la importación

Una importación válida reconstruye las posiciones de cada colección antes de confirmar la transacción, sin requerir `position` en el JSON exportado. El listado recuperado conserva el orden definido por las prioridades, las asignaciones y el orden relativo de los IDs de origen.

## 6. Ajustes

### AC-SET-01 — Tema predeterminado

En una instalación nueva, la interfaz se inicia en modo oscuro.

### AC-SET-02 — Cambio de tema

El usuario puede cambiar a modo claro y volver a modo oscuro desde el menú desplegable de ajustes. La selección se mantiene al reiniciar.

### AC-SET-04 — Menú de ajustes

Al pulsar el icono de ajustes de la lista de colecciones se abre un menú desplegable en esa pantalla con opciones para cambiar el tema, importar y exportar. No se navega a una pantalla de ajustes independiente.

### AC-SET-03 — Localización

Todos los textos visibles al usuario están en español. No se requiere idioma adicional.

## Navegación y adaptación de interfaz

### AC-NAV-01 — Volver a la pantalla anterior

Todas las pantallas de la aplicación excepto la lista inicial de colecciones disponen de una acción visible para volver a la pantalla anterior. La lista de elementos vuelve a la lista de colecciones; los formularios y pantallas secundarias vuelven a la pantalla desde la que se abrieron.

### AC-UX-04 — Diseño responsive en móviles Android

La interfaz se adapta a los diferentes tamaños de pantalla de móviles Android. En las distintas dimensiones probadas, los componentes no se solapan, el contenido no queda cortado y las acciones siguen siendo accesibles. Este criterio no extiende el alcance a tablets.

## 7. Importación y exportación

### AC-IO-01 — Exportación completa

La exportación contiene colecciones, grupos, etiquetas, colores, prioridades, IDs originales, nombres de elementos y asociaciones suficientes para reconstruir el estado de clasificación. No contiene fechas de creación individuales.

### AC-IO-08 — Reconstrucción de identificadores y relaciones

Al exportar se incluyen los IDs originales de `Collection`, `TagType`, `Tag` e `Item`. Al importar se generan IDs nuevos respetando el orden ascendente de origen dentro de cada entidad y se reconstruyen las asociaciones usando equivalencias temporales. En una base que ya tuvo datos, los IDs nuevos pueden no comenzar en uno. `ItemTag` no tiene ID propio. Los IDs posteriores se generan mediante `AUTOINCREMENT` sin reiniciar manualmente la secuencia.

### AC-IO-02 — Importación a aplicación vacía

Un archivo válido crea en la instalación destino todas las colecciones y datos contenidos.

### AC-IO-03 — Sustitución confirmada

Si ya existen datos de clasificación, la app advierte que todos serán sustituidos por los del archivo. Solo tras confirmación se eliminan los datos anteriores y se importan los nuevos en una misma transacción, sin fusionarlos. La preferencia de tema se conserva.

### AC-IO-04 — Cancelar sustitución

Si el usuario cancela, los datos existentes permanecen intactos y no se importa el archivo.

### AC-IO-05 — Archivo inválido

Un JSON mal formado, una versión no admitida o referencias inconsistentes se rechazan sin alterar ningún dato existente.

### AC-IO-06 — Fallo durante importación

Si se produce un error durante la eliminación o la escritura, la transacción completa se revierte: se conservan los datos anteriores y no queda una importación parcial.

### AC-IO-07 — Selección de archivo/destino

La app utiliza el selector de documentos Android; no presupone que los archivos estén en Descargas y no solicita acceso general al almacenamiento para esta operación.

### AC-IO-09 — Importación rechaza grupos sin etiquetas

Un archivo que contenga un grupo de etiquetas cuyo array de etiquetas esté vacío o ausente se rechaza íntegramente. La base de datos actual permanece sin cambios.

## 8. Operación offline

### AC-OFF-01

Con el dispositivo en modo avión, las funciones de consulta, creación, edición de etiquetas, eliminación, búsqueda, filtrado, ordenación e importación/exportación de archivos locales siguen funcionando (exceptuando proveedores de archivos que dependan de red, que son externos al funcionamiento local de la app).


<!-- Fin del documento 07_CRITERIOS_DE_ACEPTACION.md -->

---


<!-- Inicio del documento 08_DECISIONES_PENDIENTES.md -->

# 08. Decisiones pendientes del Product Owner

Este documento evita que el agente implementador invente detalles. Los requisitos funcionales centrales están acordados, pero los siguientes asuntos siguen abiertos o solo cuentan con una propuesta técnica.

## A. Decisiones de producto pendientes

| ID | Asunto | Estado actual / opciones | Impacto |
|---|---|---|---|
| P-04 | Paleta de colores | Decidida inicialmente por delegación del propietario el 18 de diciembre de 2026; revisable posteriormente. Ver tabla siguiente. | UI, almacenamiento, JSON. |
| P-11 | Mensajes exactos | El propietario delega la redacción de los mensajes visibles en español; serán revisables. Los logs técnicos de depuración se escribirán en inglés. | UX/copy y depuración. |
| T-17 | Creación de pipeline CI/CD | Pendiente de definir. No se ha decidido todavía la herramienta, el alcance ni las comprobaciones y automatizaciones que incluirá. | Automatización del build, pruebas y controles de calidad del proyecto. |

## B. Decisiones técnicas pendientes

Paleta inicial aprobada por delegación (hexadecimal RGB):

| Identificador | Tema claro | Tema oscuro |
|---|---|---|
| YELLOW | `#805600` | `#FFCA62` |
| RED | `#BA1A1A` | `#FFB4AB` |
| BLUE | `#005AC1` | `#ADC6FF` |
| GREEN | `#386A20` | `#A1D67C` |
| PURPLE | `#6750A4` | `#D0BCFF` |
| ORANGE | `#9C4300` | `#FFB68C` |
| BROWN | `#795548` | `#E7BDB0` |
| PINK | `#A33768` | `#FFB0CB` |

| ID | Asunto | Propuesta que se puede evaluar | Impacto |
|---|---|---|---|
| T-08 | Formato JSON de importación/exportación | Aprobada la versión 1: estructura, campos obligatorios no nulos, codificación UTF-8, fecha UTC y rechazo de propiedades desconocidas o duplicadas. | Importación y exportación interoperables. |

## C. Cómo gestionar estos pendientes

- No bloquean la elaboración de los documentos ni la implementación de las funcionalidades que no dependen de ellos.
- Antes de implementar una parte afectada, el agente debe presentar al Product Owner las opciones y una recomendación breve.
- Tras una decisión, registrar el resultado en el contrato y actualizar los diagramas/modelo si corresponde.
- No convertir una recomendación del agente en requisito aprobado sin aceptación expresa.

## D. Aclaración importante sobre backup automático de Android

La exportación e importación manual de JSON es el mecanismo acordado para respaldar, recuperar y transferir los datos de clasificación. La aplicación excluirá sus datos de los mecanismos automáticos de copia y transferencia de Android mediante la configuración aplicable a las versiones compatibles. La preferencia visual permanece local y queda excluida del JSON.


<!-- Fin del documento 08_DECISIONES_PENDIENTES.md -->

---
