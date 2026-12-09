package ec.edu.uteq.noticiasuteq.revistas

import org.json.JSONObject

/** Paso 8. Revista científica que devuelve journals.php */
data class Revista(
    val id: String,
    val nombre: String,
    val sigla: String,
    val portada: String,
    val descripcion: String
) {
    companion object {
        fun desde(j: JSONObject) = Revista(
            j.optString("journal_id"),
            j.optString("name"),
            j.optString("abbreviation"),
            j.optString("portada"),
            j.optString("description")
        )
    }
}
