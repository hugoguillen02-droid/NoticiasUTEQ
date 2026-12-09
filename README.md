# Noticias UTEQ

![Noticias UTEQ](docs/banner.png)

Aplicación Android en Kotlin que reúne en un solo lugar las noticias, los videos de resúmenes semanales, la revista mensual y las **revistas científicas** de la Universidad Técnica Estatal de Quevedo (UTEQ).

- Noticias, videos y revista mensual se leen desde Supabase con el SDK oficial de Kotlin.
- Las revistas científicas, sus ediciones y sus artículos se consultan **en tiempo real** a los servicios web REST de la UTEQ con **Volley**.

Trabajo de la asignatura Sistemas Móviles y Ubicuos, 9no nivel, paralelo B.
Autor: Cristian Gabriel Zambrano Vega

## Qué hace la app

La app se maneja con la barra inferior, que tiene cuatro pestañas.

| Pestaña | Origen de los datos | Qué muestra |
|---|---|---|
| Noticias | Supabase, tabla `noticias` | Las 10 noticias más recientes con categoría, titular, portada, fecha y enlace |
| Videos | Supabase, tabla `videos_youtube` | Los 10 últimos resúmenes semanales. **El video se reproduce dentro de la app** |
| Revistas | Supabase, tabla `revistas` | Las 10 últimas ediciones de la revista mensual con enlace al PDF |
| Científicas | API REST de la UTEQ (Volley) | Revistas científicas → ediciones → artículos |

## Revistas científicas (Volley + RecyclerView)

### Servicios web consumidos

| Servicio | Parámetro | Devuelve |
|---|---|---|
| `https://revistas.uteq.edu.ec/ws/journals.php` | ninguno | Revistas: `journal_id`, `name`, `abbreviation`, `description`, `portada` |
| `https://revistas.uteq.edu.ec/ws/issues.php?j_id={journal_id}` | id de la revista | Ediciones: `issue_id`, `volume`, `number`, `year`, `date_published`, `doi`, `cover` |
| `https://revistas.uteq.edu.ec/ws/pubs.php?i_id={issue_id}` | id de la edición | Artículos: `title`, `section`, `doi`, `abstract`, `authors`, `keywords`, `galeys` (PDF, HTML) |

### Flujo de navegación

```
RevistasCientificasFragment ──Intent(journal_id)──▶ EdicionesActivity ──Intent(issue_id)──▶ ArticulosActivity
   journals.php                                       issues.php?j_id=…                         pubs.php?i_id=…
                                                                                                  │
                                                                         Ver HTML ─▶ ContenidoHtmlActivity (WebView)
                                                                         Descargar PDF ─▶ DownloadManager
```

Los identificadores no están fijos en el código: cada pantalla recibe el `journal_id` o el `issue_id` de la tarjeta que tocó el usuario, a través de los extras del `Intent`. Así se puede navegar por cualquier revista y cualquier edición.

### Pantallas

1. **Listado de revistas**: portada, nombre, sigla y descripción de cada revista, con el botón *Ver ediciones disponibles*.
2. **Listado de ediciones**: portada, volumen, número, año, fecha de publicación y DOI de cada edición, con el botón *Ver artículos científicos*.
3. **Listado de artículos**: sección, título, autores, fecha y DOI. Cada tarjeta permite desplegar el **resumen** y las palabras clave, abrir el **contenido HTML** dentro de la app y **descargar el PDF** cuando están disponibles.

### Arquitectura

- **Modelos de datos** (`revistas/data/ModelosRevistas.kt`): `Journal`, `Edicion`, `Articulo`, `Autor` y `Galeria`. Cada modelo se construye desde el `JSONObject` que devuelve la API.
- **Servicio común de Volley** (`revistas/data/VolleyService.kt`): una sola `RequestQueue` para toda la app (patrón singleton). Las tres pantallas llaman al mismo método `obtenerLista()`, así no se repite código. La petición lee la respuesta en UTF-8 para que las tildes y la ñ se vean bien, y traduce cada error de Volley a un mensaje claro.
- **Adaptadores independientes** (`JournalAdapter`, `EdicionAdapter`, `ArticuloAdapter`): cada uno con su propio `ViewHolder` y diseño XML de tarjeta (`MaterialCardView`). Las imágenes se cargan con **Glide**.
- **Manejo de errores** (`EstadoPantalla`): muestra *Cargando…*, el mensaje de sin conexión, de servidor lento o de sin resultados, con el botón **Reintentar**. El contador de cada lista también sirve para actualizar al tocarlo.
- Las peticiones se cancelan cuando el usuario cierra la pantalla.

## Videos dentro de la app

Al tocar la portada o el enlace de un video se abre `VideoActivity`, que reproduce el video con el reproductor oficial embebido de YouTube dentro de un `WebView`, sin salir a la app de YouTube. Funciona con enlaces normales, cortos (`youtu.be`) y Shorts, y permite pantalla completa en horizontal. Si el usuario lo prefiere, el botón *Abrir en YouTube* abre el video afuera.

## Tecnologías

Kotlin, Android SDK (minSdk 24, targetSdk 35), Volley 1.2.1, RecyclerView, Glide 4.16, Material Components 3, ViewBinding, supabase-kt 3.0.3 con Postgrest y Ktor.

## Estructura

```
app/src/main/java/ec/edu/uteq/noticiasuteq/
├── MainActivity.kt                 barra inferior y cambio de pestañas
├── data/                           Supabase: noticias, videos y revista mensual
├── ui/                             fragmentos con ListView y adaptadores de Supabase
├── revistas/
│   ├── data/
│   │   ├── ModelosRevistas.kt      Journal, Edicion, Articulo, Autor, Galeria
│   │   └── VolleyService.kt        servicio común de Volley y URLs de la API
│   └── ui/
│       ├── RevistasCientificasFragment.kt   pantalla 1: revistas
│       ├── EdicionesActivity.kt             pantalla 2: ediciones
│       ├── ArticulosActivity.kt             pantalla 3: artículos
│       ├── ContenidoHtmlActivity.kt         lectura del HTML del artículo
│       ├── JournalAdapter.kt / EdicionAdapter.kt / ArticuloAdapter.kt
│       └── Comunes.kt              estados de carga/error, cabecera y utilidades
└── video/
    └── VideoActivity.kt            reproductor de YouTube dentro de la app
supabase/                           scripts SQL de tablas y datos
docs/                               imágenes del README
```

## Cómo ponerla a funcionar

### 1. Base de datos (solo para Noticias, Videos y Revista mensual)

1. Crear un proyecto en [Supabase](https://supabase.com).
2. En SQL Editor pegar el contenido de [`supabase/00_TODO_EN_UNO.sql`](supabase/00_TODO_EN_UNO.sql) y ejecutarlo.
3. En Project Settings > API copiar la Project URL y la clave anon, y ponerlas en [`SupabaseProvider.kt`](app/src/main/java/ec/edu/uteq/noticiasuteq/data/SupabaseProvider.kt).

Las revistas científicas no necesitan configuración: se leen directamente de los servicios web de la UTEQ.

### 2. Compilar

Con Android Studio basta con abrir la carpeta y darle a Run.

Sin Android Studio también se puede: cada push a `main` corre el workflow [`build-apk.yml`](.github/workflows/build-apk.yml), que compila el APK de depuración y lo publica en la sección **Releases** del repositorio.

**Descargar el APK:** [NoticiasUTEQ.apk (última versión)](https://github.com/hugoguillen02-droid/NoticiasUTEQ/releases/latest/download/NoticiasUTEQ.apk)

## Capturas

Las capturas de las pantallas en funcionamiento van en `docs/`.
