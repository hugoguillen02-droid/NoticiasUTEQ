# Noticias UTEQ

![Noticias UTEQ](docs/banner.png)

Aplicación Android en Kotlin que reúne en un solo lugar las noticias, los videos de resúmenes semanales, la revista mensual y las **revistas científicas** de la Universidad Técnica Estatal de Quevedo (UTEQ).

- Noticias, videos y revista mensual se leen desde Supabase con el SDK oficial de Kotlin.
- Las revistas científicas, sus ediciones y sus artículos se consultan **en tiempo real** a los servicios web REST de la UTEQ con **Volley**.

Trabajo de la asignatura Sistemas Móviles y Ubicuos, 9no nivel, paralelo B.
Autor: Hugo Isaac Guillén Chévez
Docente: Cristian Zambrano Vega, PhD

## Qué hace la app

La app abre en **Inicio** y todas las secciones se eligen desde un menú lateral (☰). El menú tiene siete opciones y un enlace a las revistas científicas.

| Opción del menú | Fragment | Contenido |
|---|---|---|
| Inicio | `HomeFragment` | Bienvenida y accesos rápidos |
| Clientes | `ClientesFragment` | Tarjetas de clientes; el botón *Ver detalles* abre `DetalleFragment` |
| Productos | `ProductosFragment` | Cuadrícula de artículos de la tienda UTEQ |
| Noticias UTEQ | `NoticiasFragment` | Las 10 noticias más recientes (Supabase, tabla `noticias`) |
| Revistas UTEQ | `RevistasFragment` | Revista mensual con enlace al PDF (Supabase, tabla `revistas`) |
| Videos UTEQ | `VideosFragment` | Resúmenes semanales; el video se reproduce dentro de la app (Supabase, tabla `videos_youtube`) |
| TikTok UTEQ | `TiktokFragment` | Presentación de la cuenta y botón para abrirla |
| Revistas científicas | `RevistasActivity` | Revistas, ediciones y artículos desde la API REST de la UTEQ |

## Menú lateral (DrawerLayout + NavigationView)

### Estructura de la pantalla

```
DrawerLayout (drawer_layout)
├── LinearLayout (main_content)
│   ├── MaterialToolbar (toolbar)        título de la sección y botón ☰
│   └── FrameLayout (content_frame)      aquí se cambian los fragments
└── NavigationView (nav_view)
    ├── nav_header.xml                   imagen UTEQ, foto circular y nombre de la app
    └── drawer_menu.xml                  7 opciones en un grupo checkableBehavior="single"
```

### Qué produce cada cambio en pantalla

| Lo que se ve | Recurso XML | Instrucción Kotlin (`MainActivity.kt`) |
|---|---|---|
| Barra superior con título | `MaterialToolbar` en `activity_main.xml` | `setSupportActionBar(binding.toolbar)` |
| Botón ☰ que abre y cierra el menú | `DrawerLayout` | `ActionBarDrawerToggle(...)` + `addDrawerListener(toggle)` |
| Cabecera del menú | `nav_header.xml` (`app:headerLayout`) | se carga sola desde el XML |
| Opciones del menú | `res/menu/drawer_menu.xml` (`app:menu`) | `navView.setNavigationItemSelectedListener(this)` |
| Cambio de contenido | `content_frame` | `supportFragmentManager.beginTransaction().replace(R.id.content_frame, fragment).commit()` |
| Opción activa resaltada | `checkableBehavior="single"` y `color/nav_drawer_item.xml` | `navView.setCheckedItem(id)` |
| Título de la sección | `MaterialToolbar` | `supportActionBar?.title = item.title` |
| Menú que se cierra solo | `DrawerLayout` | `drawerLayout.closeDrawer(GravityCompat.START)` |
| Detalle con flecha ← | `fragment_detalle.xml` | `addToBackStack("detalle")` y `toggle.isDrawerIndicatorEnabled = false` |
| Atrás cierra primero el menú | | `OnBackPressedCallback` |

Al rotar la pantalla no se vuelve a instalar el fragment de Inicio: solo se crea cuando `savedInstanceState == null`, y el título se guarda en `onSaveInstanceState`.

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

Kotlin, Android SDK (minSdk 24, targetSdk 35), Volley 1.2.1, RecyclerView 1.4, Glide 4.16, Material Components 3 (MaterialToolbar, NavigationView, MaterialCardView), DrawerLayout, CircleImageView 3.1, ViewBinding, supabase-kt 3.0.3 con Postgrest y Ktor.

## Estructura

```
app/src/main/java/ec/edu/uteq/noticiasuteq/
├── revistas/                       revistas científicas (API REST + Volley)
│   ├── Revista.kt · Issue.kt · Publicacion.kt        modelos
│   ├── Api.kt · Pantalla.kt · Enlaces.kt             compartidos
│   ├── RevistaAdapter.kt · IssueAdapter.kt · PublicacionAdapter.kt
│   └── RevistasActivity.kt · IssuesActivity.kt · PubsActivity.kt · HtmlActivity.kt
├── MainActivity.kt                 menú lateral y cambio de fragments
├── menu/                           Home, Clientes, Detalle, Productos y TikTok
│   └── Cliente.kt                  datos de ejemplo de Clientes
├── data/                           conexión y consultas a Supabase
├── ui/                             fragmentos con ListView y adaptadores de Supabase
└── video/VideoActivity.kt          reproductor de YouTube dentro de la app
app/src/main/res/layout/
├── activity_main.xml · nav_header.xml       menú lateral
├── fragment_home.xml · fragment_clientes.xml · fragment_detalle.xml
├── fragment_productos.xml · fragment_tiktok.xml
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

### Menú lateral abierto

<img src="docs/captura_menu_lateral.jpg" alt="Menú lateral de la app con la cabecera de la UTEQ y sus opciones" width="300">

Cabecera de `nav_header.xml` con la imagen institucional, la foto circular y el nombre de la app. Debajo están las 7 opciones de `drawer_menu.xml`, con *Revistas UTEQ* resaltada porque es la sección activa, y el submenú *Más* con Revistas científicas.

### Revistas científicas

<img src="docs/captura_revistas.jpg" alt="Listado de revistas científicas de la UTEQ" width="300">

Listado de las 3 revistas que devuelve `journals.php`, cada una con su portada, sigla, nombre y descripción.
