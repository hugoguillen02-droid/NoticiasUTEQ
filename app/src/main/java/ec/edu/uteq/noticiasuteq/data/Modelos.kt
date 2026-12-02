package ec.edu.uteq.noticiasuteq.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
data class Noticia(
    val id: Long,
    val titulo: String? = null,
    val categoria: String? = null,
    @SerialName("fecha_publicacion") val fechaPublicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null,
    @SerialName("datos_api") val datosApi: JsonObject? = null
) {
    /** Color que la API de la UTEQ asigna a cada categoría (ej. "#5A884B"). */
    val colorCategoria: String?
        get() {
            val categoriaApi = datosApi?.get("objCategoriaNotc") as? JsonObject
            return (categoriaApi?.get("gtColorIdentf") as? JsonPrimitive)?.contentOrNull
        }
}

@Serializable
data class VideoYoutube(
    val id: Long,
    val titulo: String? = null,
    @SerialName("fecha_publicacion") val fechaPublicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null
)

@Serializable
data class Revista(
    val id: Long,
    val titulo: String? = null,
    val anio: Int? = null,
    val mes: Int? = null,
    val url: String? = null,
    val imagen: String? = null
)
