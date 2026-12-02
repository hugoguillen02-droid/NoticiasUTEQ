package ec.edu.uteq.noticiasuteq.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Consultas a las tablas de Supabase usando el SDK de Kotlin. */
object UteqRepository {

    private const val LIMITE = 10L
    private val supabase get() = SupabaseProvider.client

    /** Últimas 10 noticias, de la más reciente a la más antigua. */
    suspend fun obtenerNoticias(): List<Noticia> = withContext(Dispatchers.IO) {
        supabase.from("noticias")
            .select(Columns.list("id", "titulo", "categoria", "fecha_publicacion", "url", "imagen", "datos_api")) {
                order("fecha_publicacion", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<Noticia>()
    }

    /** Últimos 10 videos de resúmenes semanales. */
    suspend fun obtenerVideos(): List<VideoYoutube> = withContext(Dispatchers.IO) {
        supabase.from("videos_youtube")
            .select(Columns.list("id", "titulo", "fecha_publicacion", "url", "imagen")) {
                order("fecha_publicacion", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<VideoYoutube>()
    }

    /** Últimas 10 ediciones de la revista, ordenadas por año y mes. */
    suspend fun obtenerRevistas(): List<Revista> = withContext(Dispatchers.IO) {
        supabase.from("revistas")
            .select(Columns.list("id", "titulo", "anio", "mes", "url", "imagen")) {
                order("anio", Order.DESCENDING)
                order("mes", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<Revista>()
    }
}
