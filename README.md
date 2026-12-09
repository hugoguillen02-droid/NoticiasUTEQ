# Noticias UTEQ

![Noticias UTEQ](docs/banner.png)

Aplicación Android en Kotlin que reúne en un solo lugar las noticias, los videos de resúmenes semanales, la revista mensual y las **revistas científicas** de la Universidad Técnica Estatal de Quevedo (UTEQ).

- Noticias, videos y revista mensual se leen desde Supabase con el SDK oficial de Kotlin.
- Las revistas científicas, sus ediciones y sus artículos se consultan **en tiempo real** a los servicios web REST de la UTEQ con **Volley**.

Trabajo de la asignatura Sistemas Móviles y Ubicuos, 9no nivel, paralelo B.
Autor: Cristian Gabriel Zambrano Vega

## Qué hace la app

Al abrir la app se muestran las **revistas científicas** de la UTEQ. Desde ahí se navega a sus ediciones y a sus artículos. El botón *Noticias y videos* del encabezado abre la sección de noticias, videos y revista mensual.

| Sección | Origen de los datos | Qué muestra |
|---|---|---|
| Revistas científicas | API REST de la UTEQ con Volley | Revistas → ediciones → artículos (resumen, HTML y PDF) |
| Noticias | Supabase, tabla `noticias` | Las 10 noticias más recientes con categoría, titular, portada, fecha y enlace |
| Videos | Supabase, tabla `videos_youtube` | Los 10 últimos resúmenes semanales. **El video se reproduce dentro de la app** |
| Revista mensual | Supabase, tabla `revistas` | Las 10 últimas ediciones de la revista mensual con enlace al PDF |

## Revistas científicas (Volley + RecyclerView)

Se implementó siguiendo el taller guiado *API REST en Kotlin*: un servicio REST común, tres modelos, tres plantillas de tarjeta, tres adaptadores y tres pantallas.

### Servicios web consumidos

| Servicio | Parámetro | Campos que se usan |
|---|---|---|
| `https://revistas.uteq.edu.ec/ws/journals.php` | ninguno | `journal_id`, `name`, `abbreviation`, `portada`, `description` |
| `https://revistas.uteq.edu.ec/ws/issues.php?j_id={journal_id}` | id de la revista | `issue_id`, `title`, `volume`, `number`, `year`, `date_published`, `doi`, `cover` |
| `https://revistas.uteq.edu.ec/ws/pubs.php?i_id={issue_id}` | id de la edición | `title`, `section`, `authors`, `date_published`, `doi`, `abstract`, `galeys` |

### Navegación

```
RevistasActivity ──journal_id──▶ IssuesActivity ──issue_id──▶ PubsActivity ──┬─▶ HtmlActivity (visor web)
  journals.php                   issues.php?j_id=…            pubs.php?i_id=…  └─▶ DownloadManager (PDF)
```

`journal_id` e `issue_id` se leen del JSON del elemento que el usuario toca y viajan por `Intent`. No hay identificadores fijos en el código: se puede navegar por cualquier revista y cualquier edición.

### Relación entre archivos

| Modelo | Plantilla XML | Adaptador | Activity |
|---|---|---|---|
| `Revista.kt` | `item_revista.xml` | `RevistaAdapter.kt` | `RevistasActivity.kt` |
| `Issue.kt` | `item_issue.xml` | `IssueAdapter.kt` | `IssuesActivity.kt` |
| `Publicacion.kt` | `item_pub.xml` | `PublicacionAdapter.kt` | `PubsActivity.kt` |

**Compartidos:** `Api.kt` + `Pantalla.kt` + `activity_lista.xml` + `Enlaces.kt`

- **`Api.kt`**: objeto con una sola `RequestQueue` de Volley para las tres pantallas. Hace la petición GET, quita el BOM, lee la respuesta en UTF-8, construye el `JSONArray` y convierte cada error (tiempo agotado, sin conexión, 401/403, error del servidor, JSON inválido) en un mensaje claro. Cada Activity usa su propia etiqueta para cancelar sus peticiones al cerrarse.
- **`Pantalla.kt`**: `configurarLista()` prepara el layout común: título, `RecyclerView` con `LinearLayoutManager`, el texto de estado que vuelve a consultar al tocarlo y los márgenes de las barras del sistema.
- **`Enlaces.kt`**: `seguro()` solo acepta enlaces HTTPS del dominio `revistas.uteq.edu.ec`. `descargar()` cambia `/article/view/` por `/article/download/` y baja el PDF con `DownloadManager` a la carpeta Descargas.
- **`Publicacion.kt`**: une los nombres del arreglo `authors` y busca el PDF y el HTML dentro de `galeys` por su campo `label`, no por su posición.
- **`HtmlActivity.kt`**: muestra la galerada HTML en un `WebView` con JavaScript y acceso a archivos deshabilitados, sin salir del dominio permitido.

### Pantallas

1. **Revistas**: portada, sigla, nombre y descripción. Tocar la tarjeta abre sus ediciones.
2. **Ediciones**: portada, volumen, número, año, fecha y DOI. Tocar la tarjeta abre sus artículos.
3. **Artículos**: sección, título, autores, fecha y DOI. Tocar la tarjeta muestra el **resumen**. Los botones **PDF** y **HTML** solo se activan si el artículo tiene ese formato.

Cada pantalla muestra *Cargando…*, la cantidad de resultados, *Sin resultados* o el error, siempre con la opción de tocar para reintentar.

## Videos dentro de la app

Al tocar la portada o el enlace de un video se abre `VideoActivity`, que reproduce el video con el reproductor oficial embebido de YouTube dentro de un `WebView`, sin salir a la app de YouTube. Funciona con enlaces normales, cortos (`youtu.be`) y Shorts, y permite pantalla completa en horizontal. Si el usuario lo prefiere, el botón *Abrir en YouTube* abre el video afuera.

## Tecnologías

Kotlin, Android SDK (minSdk 24, targetSdk 35), Volley 1.2.1, RecyclerView 1.4, Glide 4.16, Material Components 3 (MaterialCardView y botones delineados), ViewBinding, supabase-kt 3.0.3 con Postgrest y Ktor.

## Estructura

```
app/src/main/java/ec/edu/uteq/noticiasuteq/
├── revistas/                       revistas científicas (API REST + Volley)
│   ├── Revista.kt · Issue.kt · Publicacion.kt        modelos
│   ├── Api.kt · Pantalla.kt · Enlaces.kt             compartidos
│   ├── RevistaAdapter.kt · IssueAdapter.kt · PublicacionAdapter.kt
│   └── RevistasActivity.kt · IssuesActivity.kt · PubsActivity.kt · HtmlActivity.kt
├── MainActivity.kt                 noticias, videos y revista mensual (barra inferior)
├── data/                           conexión y consultas a Supabase
├── ui/                             fragmentos con ListView y adaptadores de Supabase
└── video/VideoActivity.kt          reproductor de YouTube dentro de la app
app/src/main/res/layout/
├── activity_lista.xml              pantalla común de las tres listas
├── item_revista.xml · item_issue.xml · item_pub.xml
└── activity_html.xml               visor HTML
supabase/                           scripts SQL de tablas y datos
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

### Pantalla 1: Revistas científicas

<img src="docs/captura_revistas.jpg" alt="Listado de revistas científicas de la UTEQ" width="300">

Listado de las 3 revistas que devuelve `journals.php`, cada una con su portada, sigla, nombre y descripción.
