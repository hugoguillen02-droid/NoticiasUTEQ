package ec.edu.uteq.noticiasuteq.revistas.data

import org.json.JSONArray
import org.json.JSONObject

/*
 * Modelos de datos de los servicios web de revistas científicas de la UTEQ.
 * Cada modelo sabe construirse a partir del JSONObject que devuelve la API.
 */

/** Una revista científica (journals.php). */
data class Journal(
    val id: String,
    val nombre: String,
    val sigla: String,
    val descripcion: String,
    val portada: String
) {
    companion object {
        fun desdeJson(o: JSONObject) = Journal(
            id = o.texto("journal_id"),
            nombre = o.texto("name"),
            sigla = o.texto("abbreviation"),
            descripcion = o.texto("description"),
            portada = o.texto("portada")
        )
    }
}

/** Una edición publicada de una revista (issues.php?j_id=...). */
data class Edicion(
    val id: String,
    val volumen: String,
    val numero: String,
    val anio: String,
    val fechaPublicacion: String,
    val titulo: String,
    val doi: String,
    val portada: String
) {
    /** Ej. "Vol. 19 · Núm. 2 (2026)" */
    val volumenNumero: String
        get() = buildString {
            if (volumen.isNotBlank()) append("Vol. ").append(volumen)
            if (numero.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append("Núm. ").append(numero)
            }
            if (anio.isNotBlank()) append(" (").append(anio).append(")")
        }

    companion object {
        fun desdeJson(o: JSONObject) = Edicion(
            id = o.texto("issue_id"),
            volumen = o.texto("volume"),
            numero = o.texto("number"),
            anio = o.texto("year"),
            fechaPublicacion = o.texto("date_published"),
            titulo = o.texto("title"),
            doi = o.texto("doi"),
            portada = o.texto("cover")
        )
    }
}

data class Autor(val nombres: String, val filiacion: String, val email: String)

/** Archivo de un artículo (PDF, HTML, XML...). En la API se llama "galeys". */
data class Galeria(val etiqueta: String, val urlVista: String) {

    val esPdf get() = etiqueta.contains("pdf", ignoreCase = true)
    val esHtml get() = etiqueta.contains("html", ignoreCase = true)

    /**
     * OJS muestra el archivo dentro de su visor con /article/view/...
     * y entrega el archivo directo con /article/download/...
     */
    val urlDescarga: String get() = urlVista.replace("/article/view/", "/article/download/")
}

/** Un artículo científico de una edición (pubs.php?i_id=...). */
data class Articulo(
    val id: String,
    val titulo: String,
    val seccion: String,
    val doi: String,
    val resumenHtml: String,
    val fechaPublicacion: String,
    val autores: List<Autor>,
    val palabrasClave: List<String>,
    val archivos: List<Galeria>
) {
    val nombresAutores: String get() = autores.joinToString(", ") { it.nombres }
    val pdf: Galeria? get() = archivos.firstOrNull { it.esPdf }
    val html: Galeria? get() = archivos.firstOrNull { it.esHtml }

    companion object {
        fun desdeJson(o: JSONObject) = Articulo(
            id = o.texto("publication_id"),
            titulo = o.texto("title"),
            seccion = o.texto("section"),
            doi = o.texto("doi"),
            resumenHtml = o.texto("abstract"),
            fechaPublicacion = o.texto("date_published"),
            autores = o.lista("authors") {
                Autor(it.texto("nombres"), it.texto("filiacion"), it.texto("email"))
            },
            palabrasClave = o.lista("keywords") { it.texto("keyword") }.filter { it.isNotBlank() },
            archivos = o.lista("galeys") {
                Galeria(it.texto("label"), it.texto("UrlViewGalley"))
            }.filter { it.urlVista.isNotBlank() }
        )
    }
}

// ---------- utilidades para leer JSON sin que falle con campos nulos ----------

/** Devuelve el campo como texto, o "" si no existe o es null. */
fun JSONObject.texto(campo: String): String =
    if (isNull(campo)) "" else optString(campo, "").trim()

/** Convierte un arreglo JSON de objetos en una lista de modelos. */
fun <T> JSONObject.lista(campo: String, convertir: (JSONObject) -> T): List<T> {
    val arreglo = optJSONArray(campo) ?: return emptyList()
    return arreglo.objetos().map(convertir)
}

fun JSONArray.objetos(): List<JSONObject> =
    (0 until length()).mapNotNull { optJSONObject(it) }
