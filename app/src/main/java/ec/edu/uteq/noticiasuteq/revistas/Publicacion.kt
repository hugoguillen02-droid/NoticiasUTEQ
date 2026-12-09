package ec.edu.uteq.noticiasuteq.revistas

import org.json.JSONObject

/**
 * Paso 10. Artículo científico que devuelve pubs.php?i_id=...
 * Los autores llegan como arreglo y se unen en un texto.
 * Las URLs de PDF y HTML se buscan en el arreglo "galeys" por su campo "label",
 * nunca por una posición fija.
 */
data class Publicacion(
    val titulo: String,
    val seccion: String,
    val autores: String,
    val fecha: String,
    val doi: String,
    val resumen: String,
    val pdf: String,
    val html: String
) {
    companion object {
        fun desde(j: JSONObject): Publicacion {
            val lista = j.optJSONArray("authors")
            val autores = (0 until (lista?.length() ?: 0))
                .mapNotNull { lista?.optJSONObject(it)?.optString("nombres") }
                .filter { it.isNotBlank() }
                .joinToString(", ")
            return Publicacion(
                j.optString("title"),
                j.optString("section"),
                autores,
                j.optString("date_published"),
                j.optString("doi"),
                j.optString("abstract"),
                formato(j, "PDF"),
                formato(j, "HTML")
            )
        }

        private fun formato(j: JSONObject, tipo: String): String {
            val g = j.optJSONArray("galeys") ?: return ""
            for (i in 0 until g.length()) {
                val item = g.optJSONObject(i) ?: continue
                val url = item.optString("UrlViewGalley")
                if (item.optString("label").equals(tipo, true) && Enlaces.seguro(url)) return url
            }
            return ""
        }
    }
}
