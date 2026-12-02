# Noticias UTEQ

![Noticias UTEQ](docs/banner.png)

Aplicación Android en Kotlin que muestra las últimas noticias, los videos de resúmenes semanales y las revistas mensuales de la Universidad Técnica Estatal de Quevedo. La información vive en Supabase y la app la consulta con el SDK oficial de Kotlin.

Trabajo de la asignatura Sistemas Móviles y Ubicuos, 9no nivel, paralelo B.
Autor: Hugo Isaac Guillén Chévez

## Qué hace la app

La app tiene tres pantallas y se cambia entre ellas con la barra inferior.

| Pantalla | Tabla en Supabase | Qué muestra |
|---|---|---|
| Noticias | `noticias` | Las 10 noticias más recientes con categoría, titular, portada, fecha y enlace a la nota completa |
| Videos | `videos_youtube` | Los 10 últimos resúmenes semanales con título, portada, fecha y enlace a YouTube |
| Revistas | `revistas` | Las 10 últimas ediciones con la portada a la izquierda, y a la derecha el año, el mes y el enlace al PDF |

En todas las pantallas el orden es descendente por fecha (en las revistas, por año y mes). Cada lista usa un `ListView` con su propio adaptador, las imágenes se cargan con Glide y los enlaces se abren con un `Intent` en el navegador o en la app de YouTube. El color de la categoría de cada noticia viene del campo `datos_api` que trae la API de la UTEQ.

## Tecnologías

Kotlin, Android SDK (minSdk 24, targetSdk 35), supabase-kt 3.0.3 con Postgrest, Ktor, Glide 4.16, Material Components y ViewBinding.

## Estructura

```
app/src/main/java/ec/edu/uteq/noticiasuteq/
├── MainActivity.kt            barra inferior y cambio de pantallas
├── data/
│   ├── SupabaseProvider.kt    URL y clave del proyecto Supabase
│   ├── Modelos.kt             Noticia, VideoYoutube, Revista
│   └── UteqRepository.kt      consultas a las tres tablas
└── ui/
    ├── ListaFragment.kt       fragmentos con el ListView
    ├── Adaptadores.kt         adaptadores personalizados
    └── Enlaces.kt             apertura de enlaces con Intent
supabase/                      scripts SQL de tablas y datos
docs/                          imágenes del README
```

## Cómo ponerla a funcionar

### 1. Base de datos

1. Crear un proyecto en [Supabase](https://supabase.com).
2. En SQL Editor pegar el contenido de [`supabase/00_TODO_EN_UNO.sql`](supabase/00_TODO_EN_UNO.sql) y ejecutarlo. Ese script crea las tablas con lectura pública (RLS) y carga 37 noticias, 100 videos y 70 revistas.
3. En Project Settings > API copiar la Project URL y la clave anon.
4. Poner esos dos valores en [`SupabaseProvider.kt`](app/src/main/java/ec/edu/uteq/noticiasuteq/data/SupabaseProvider.kt).

En los datos originales un video tenía la fecha 0026-11-17. La corregí a 2026-11-17 porque con el año mal ese video se iba al final de la lista.

### 2. Compilar

Con Android Studio basta con abrir la carpeta y darle a Run.

Sin Android Studio también se puede: cada push a `main` corre el workflow [`build-apk.yml`](.github/workflows/build-apk.yml), que compila el APK de depuración. Se descarga desde la pestaña Actions, en Artifacts, con el nombre `NoticiasUTEQ-apk`.

## Capturas

Las capturas de las tres pantallas en funcionamiento van en `docs/`.
